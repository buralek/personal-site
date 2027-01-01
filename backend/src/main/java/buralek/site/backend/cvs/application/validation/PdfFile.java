package buralek.site.backend.cvs.application.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The bytes must start with the PDF signature, {@code %PDF-}.
 *
 * <p>This catches a wrong file sent as {@code application/pdf}. It does not
 * prove that the rest of the file is a readable PDF.
 *
 * <p>{@code null} is valid, as in every standard constraint but
 * {@code @NotNull}.
 */
@Documented
@Constraint(validatedBy = PdfFileValidator.class)
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface PdfFile {

    String message() default "must be a PDF file";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
