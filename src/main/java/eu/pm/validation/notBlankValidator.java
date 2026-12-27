package eu.pm.validation;


import java.util.List;

/**
 * {@code @NotBlank} check: the value must not be {@code null} and must contain at
 * least one non-whitespace character. Like Hibernate Validator's
 * {@code NotBlankValidator}, whitespace is what {@link String#trim()} removes.
 *
 * @author silviu ilie
 * @since on notBlank
 **/
public class notBlankValidator implements Validator {

    @Override
    public List<String> validate(Object object, String name) {
        if (object == null || isBlank(object)) {
            return List.of(name + " must not be blank");
        }
        return List.of();
    }

    private static boolean isBlank(Object object) {
        return object instanceof CharSequence charSequence
                && charSequence.toString().trim().isEmpty();
    }

}
