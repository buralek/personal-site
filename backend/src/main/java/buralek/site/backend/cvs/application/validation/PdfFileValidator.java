package buralek.site.backend.cvs.application.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Checks {@link PdfFile}: compares the first bytes with the PDF signature.
 */
public class PdfFileValidator implements ConstraintValidator<PdfFile, byte[]> {

    private static final byte[] SIGNATURE = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    @Override
    public boolean isValid(byte[] file, ConstraintValidatorContext context) {
        if (file == null) {
            return true;
        }
        return file.length >= SIGNATURE.length
                && Arrays.equals(file, 0, SIGNATURE.length, SIGNATURE, 0, SIGNATURE.length);
    }
}
