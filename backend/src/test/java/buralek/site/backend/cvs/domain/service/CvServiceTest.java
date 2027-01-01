package buralek.site.backend.cvs.domain.service;

import buralek.site.backend.common.error.domain.exception.ResourceNotFoundException;
import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.model.CvBuilder;
import buralek.site.backend.cvs.domain.model.SavedCv;
import buralek.site.backend.cvs.domain.port.CvRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CvServiceTest {

    @Mock
    private CvRepository cvRepository;

    @InjectMocks
    private CvService cvService;

    @Test
    @DisplayName("WHEN a CV is stored, THEN getCv returns it")
    void getCv1() {
        Cv cv = buildCv("first");
        when(cvRepository.find()).thenReturn(Optional.of(cv));

        Cv result = cvService.getCv();

        assertThat(result).isSameAs(cv);
    }

    @Test
    @DisplayName("WHEN no CV is stored, THEN getCv throws ResourceNotFoundException naming the cv")
    void getCv2() {
        when(cvRepository.find()).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> cvService.getCv());

        assertThat(exception.getResourceType()).isEqualTo("cv");
    }

    @Test
    @DisplayName("WHEN calling putCv and no CV is stored, THEN the CV is saved and reported as created")
    void putCv1() {
        Cv cv = buildCv("first");
        when(cvRepository.exists()).thenReturn(false);
        when(cvRepository.save(cv)).thenReturn(cv);

        SavedCv result = cvService.putCv(cv);

        assertThat(result.cv()).isSameAs(cv);
        assertThat(result.created()).isTrue();
        verify(cvRepository).save(cv);
    }

    @Test
    @DisplayName("WHEN calling putCv and a CV is stored, THEN the CV is saved and reported as replaced")
    void putCv2() {
        Cv cv = buildCv("second");
        when(cvRepository.exists()).thenReturn(true);
        when(cvRepository.save(cv)).thenReturn(cv);

        SavedCv result = cvService.putCv(cv);

        assertThat(result.created()).isFalse();
        verify(cvRepository).save(cv);
    }

    @Test
    @DisplayName("WHEN the port returns a stored CV that differs from the input, THEN the stored one is returned")
    void putCv3() {
        Cv cv = buildCv("input");
        Cv stored = buildCv("stored");
        when(cvRepository.exists()).thenReturn(true);
        when(cvRepository.save(cv)).thenReturn(stored);

        SavedCv result = cvService.putCv(cv);

        assertThat(result.cv()).isSameAs(stored);
    }

    @Test
    @DisplayName("WHEN calling deleteCv, THEN the port deletes the CV without an existence check")
    void deleteCv1() {
        cvService.deleteCv();

        verify(cvRepository).delete();
        verifyNoMoreInteractions(cvRepository);
    }

    private static Cv buildCv(String text) {
        return new CvBuilder()
                .content(("%PDF-" + text).getBytes(StandardCharsets.US_ASCII))
                .build();
    }
}
