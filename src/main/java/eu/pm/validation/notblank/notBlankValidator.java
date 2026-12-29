package eu.pm.validation.notblank;


import eu.pm.validation.Validator;

import java.util.List;

/**
 * The {@code @notBlank} check, called by the generated validators once per
 * annotated field: the value must not be {@code null} and must contain at
 * least one non-whitespace character. Like Hibernate Validator's
 * {@code NotBlankValidator}, whitespace is what {@link String#trim()} removes.
 *
 * @author silviu ilie
 * @since on notBlank
 **/
public class notBlankValidator implements Validator {

    @Override
    public List<String> validate(Object object, String name) {
        return validate(object, name, "must not be blank");
    }

    /**
     * @param message the {@code @notBlank(message = ...)} text, reported as
     *                {@code "<name> <message>"}
     */
    public List<String> validate(Object object, String name, String message) {
        if (object == null || isBlank(object)) {
            return List.of(name + " " + message);
        }
        return List.of();
    }

    private static boolean isBlank(Object object) {
        return object instanceof CharSequence charSequence
                && charSequence.toString().trim().isEmpty();
    }

}
