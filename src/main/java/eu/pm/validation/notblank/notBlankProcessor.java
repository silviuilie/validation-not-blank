package eu.pm.validation.notblank;

import eu.pm.validation.processor.ConstraintProcessor;

import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeMirror;

/**
 * Generates a {@link NotBlankValidatorService} (e.g. {@code PersonNotBlankValidator})
 * for every type with {@link notBlank @notBlank} record components or constructor
 * parameters, and lists them in
 * {@code META-INF/services/eu.pm.validation.notblank.NotBlankValidatorService}.
 * Everything but the CharSequence rule is in {@link ConstraintProcessor}.
 *
 * @author silviu ilie
 * @since on notBlank
 **/
public class notBlankProcessor extends ConstraintProcessor {

    public notBlankProcessor() {
        super(notBlank.class.getName(), "NotBlank", NotBlankValidatorService.class.getName(), notBlankValidator.class.getName());
    }

    /** Only text can be blank: anything but a {@link CharSequence} is a compile error. */
    @Override
    protected Problem check(VariableElement parameter) {
        TypeMirror charSequence = processingEnv.getElementUtils()
                .getTypeElement(CharSequence.class.getCanonicalName())
                .asType();
        if (!processingEnv.getTypeUtils().isAssignable(parameter.asType(), charSequence)) {
            return Problem.error("@notBlank supports only CharSequence (e.g. String), not " + parameter.asType());
        }
        return null;
    }
}
