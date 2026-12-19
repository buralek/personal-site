package buralek.site.backend.controlpanels.infrastructure.persistent.adapter;

import buralek.site.backend.controlpanels.domain.model.Stack;
import buralek.site.backend.controlpanels.domain.model.StackBuilder;
import buralek.site.backend.controlpanels.domain.model.StackChannelBuilder;
import buralek.site.backend.controlpanels.infrastructure.persistent.entity.StackChannelEntity;
import buralek.site.backend.controlpanels.infrastructure.persistent.mapper.ControlPanelEntityMapper;
import buralek.site.backend.controlpanels.infrastructure.persistent.repository.StackChannelJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

// Mockito, not @DataJpaTest: this test proves which Spring Data methods the
// adapter calls, and in which order. The mapper is a spy over the real one,
// so the rows handed to saveAll carry the real sort_order numbering.
@ExtendWith(MockitoExtension.class)
class StackPersistentRepositoryTest {

    @Mock
    private StackChannelJpaRepository stackChannelJpaRepository;

    @Spy
    private ControlPanelEntityMapper controlPanelEntityMapper = new ControlPanelEntityMapper();

    @InjectMocks
    private StackPersistentRepository stackPersistentRepository;

    @Test
    @DisplayName("WHEN calling find, THEN the rows ordered by sort_order become the stack in that order")
    void find1() {
        when(stackChannelJpaRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(
                buildRow(1, "AI engineering", 70),
                buildRow(2, "Java", 100)));

        Stack result = stackPersistentRepository.find();

        assertThat(result).isEqualTo(buildStack("AI engineering", 70, "Java", 100));
    }

    @Test
    @DisplayName("WHEN the table holds no channels, THEN find returns an empty stack")
    void find2() {
        when(stackChannelJpaRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of());

        Stack result = stackPersistentRepository.find();

        assertThat(result.channels()).isEmpty();
    }

    @Test
    @DisplayName("WHEN calling replaceAll, THEN every row is deleted before the new rows are saved")
    void replaceAll1() {
        when(stackChannelJpaRepository.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));

        stackPersistentRepository.replaceAll(buildStack("Java", 90, "Kotlin", 40));

        InOrder order = inOrder(stackChannelJpaRepository);
        order.verify(stackChannelJpaRepository).deleteAllRows();
        order.verify(stackChannelJpaRepository).saveAll(anyList());
    }

    @Test
    @DisplayName("WHEN calling replaceAll, THEN the saved rows number sort_order 1, 2 from the list position")
    @SuppressWarnings("unchecked")
    void replaceAll2() {
        ArgumentCaptor<List<StackChannelEntity>> saved = ArgumentCaptor.forClass(List.class);
        when(stackChannelJpaRepository.saveAll(saved.capture())).thenAnswer(call -> call.getArgument(0));

        stackPersistentRepository.replaceAll(buildStack("Kotlin", 40, "Java", 90));

        assertThat(saved.getValue()).extracting(StackChannelEntity::getSortOrder).containsExactly(1, 2);
        assertThat(saved.getValue()).extracting(StackChannelEntity::getLabel).containsExactly("Kotlin", "Java");
    }

    @Test
    @DisplayName("WHEN calling replaceAll, THEN the stack built from the saved rows is returned")
    void replaceAll3() {
        when(stackChannelJpaRepository.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
        Stack requested = buildStack("Kotlin", 40, "Java", 90);

        Stack result = stackPersistentRepository.replaceAll(requested);

        assertThat(result).isEqualTo(requested);
    }

    private StackChannelEntity buildRow(int sortOrder, String label, int level) {
        return StackChannelEntity.builder().sortOrder(sortOrder).label(label).level(level).build();
    }

    private Stack buildStack(String firstLabel, int firstLevel, String secondLabel, int secondLevel) {
        return new StackBuilder()
                .channels(List.of(
                        new StackChannelBuilder().label(firstLabel).level(firstLevel).build(),
                        new StackChannelBuilder().label(secondLabel).level(secondLevel).build()))
                .build();
    }
}
