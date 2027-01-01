package buralek.site.backend.cvs.application.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

// The validator never reads its context, so the tests pass null.
class PdfFileValidatorTest {

    private final PdfFileValidator pdfFileValidator = new PdfFileValidator();

    @Test
    @DisplayName("WHEN the file starts with the PDF signature, THEN it is valid")
    void isValid1() {
        assertThat(pdfFileValidator.isValid(toBytes("%PDF-1.7 rest"), null)).isTrue();
    }

    @Test
    @DisplayName("WHEN the file starts with anything else, THEN it is invalid")
    void isValid2() {
        assertThat(pdfFileValidator.isValid(toBytes("plain text"), null)).isFalse();
    }

    @Test
    @DisplayName("WHEN the signature is not at the start, THEN the file is invalid")
    void isValid3() {
        assertThat(pdfFileValidator.isValid(toBytes("x%PDF-1.7"), null)).isFalse();
    }

    @Test
    @DisplayName("WHEN the file is shorter than the signature, THEN it is invalid")
    void isValid4() {
        assertThat(pdfFileValidator.isValid(toBytes("%PDF"), null)).isFalse();
    }

    @Test
    @DisplayName("WHEN the file is null, THEN it is valid: another constraint decides about null")
    void isValid5() {
        assertThat(pdfFileValidator.isValid(null, null)).isTrue();
    }

    private static byte[] toBytes(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }
}
