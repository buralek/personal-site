package buralek.site.backend.cvs.application.service;

import buralek.site.backend.cvs.domain.model.Cv;
import buralek.site.backend.cvs.domain.model.CvBuilder;
import buralek.site.backend.cvs.domain.model.SavedCvBuilder;
import buralek.site.backend.cvs.domain.service.CvService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CvApplicationServiceTest {

    private static final byte[] FILE = "%PDF-test".getBytes(StandardCharsets.US_ASCII);

    @Mock
    private CvService cvService;

    @InjectMocks
    private CvApplicationService cvApplicationService;

    @Captor
    private ArgumentCaptor<Cv> cvCaptor;

    @Test
    @DisplayName("WHEN calling getCv, THEN the stored file's bytes are returned")
    void getCv1() {
        when(cvService.getCv()).thenReturn(buildCv());

        byte[] result = cvApplicationService.getCv();

        assertThat(result).containsExactly(FILE);
    }

    @Test
    @DisplayName("WHEN putCv stores the first CV, THEN the bytes reach the domain and the result is true")
    void putCv1() {
        when(cvService.putCv(any())).thenReturn(new SavedCvBuilder().cv(buildCv()).created(true).build());

        boolean created = cvApplicationService.putCv(FILE);

        assertThat(created).isTrue();
        verify(cvService).putCv(cvCaptor.capture());
        assertThat(cvCaptor.getValue().content()).containsExactly(FILE);
    }

    @Test
    @DisplayName("WHEN putCv replaces a CV, THEN the result is false")
    void putCv2() {
        when(cvService.putCv(any())).thenReturn(new SavedCvBuilder().cv(buildCv()).created(false).build());

        boolean created = cvApplicationService.putCv(FILE);

        assertThat(created).isFalse();
    }

    @Test
    @DisplayName("WHEN calling deleteCv, THEN the domain deletes the CV")
    void deleteCv1() {
        cvApplicationService.deleteCv();

        verify(cvService).deleteCv();
    }

    private static Cv buildCv() {
        return new CvBuilder().content(FILE).build();
    }
}
