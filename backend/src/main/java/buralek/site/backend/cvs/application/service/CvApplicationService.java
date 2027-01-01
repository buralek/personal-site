package buralek.site.backend.cvs.application.service;

import buralek.site.backend.cvs.domain.model.CvBuilder;
import buralek.site.backend.cvs.domain.service.CvService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * The CV use cases: translates between the wire and the domain.
 *
 * <p>The wire carries the PDF itself, so the file's bytes take the place of
 * a request or response DTO.
 */
@Service
@RequiredArgsConstructor
public class CvApplicationService {

    private final CvService cvService;

    public byte[] getCv() {
        return cvService.getCv().content();
    }

    /** @return {@code true} when no CV was stored before */
    public boolean putCv(byte[] file) {
        return cvService.putCv(new CvBuilder().content(file).build()).created();
    }

    public void deleteCv() {
        cvService.deleteCv();
    }
}
