package eu.pm.validation.notblank;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The value must not be {@code null} and must contain at least one
 * non-whitespace character. Put it on record components or constructor
 * parameters; {@link notBlankProcessor} generates the check at compile time
 * (e.g. {@code PersonNotBlankValidator}), and
 * {@code ValidatorServiceRegistry.get().getValidatorService(Person.class)}
 * runs it.
 * <p>
 * Accepts {@link CharSequence} (e.g. {@code String}); any other type is a
 * compile error.
 *
 * @author silviu ilie
 * @see <a href="https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1.html#builtinconstraints-notblank">@NotBlank</a>
 **/
@Target(ElementType.PARAMETER)
@Retention(value = RetentionPolicy.SOURCE)
public @interface notBlank {

    /** Reported as {@code "<field name> <message>"}. */
    String message() default "must not be blank";

}
