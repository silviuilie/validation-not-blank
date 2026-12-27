package eu.pm.validation;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The annotated element must not be {@code null} and must contain at least one
 * non-whitespace character.
 * <p>
 * Accepts {@link CharSequence} (e.g. {@code String}); any other parameter type is
 * a compile error raised by {@link notBlankProcessor}.
 *
 * @see <a href="https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1.html#builtinconstraints-notblank">@NotBlank</a>
 **/
@Target(ElementType.PARAMETER)
@Retention(value = RetentionPolicy.SOURCE)
public @interface notBlank {

    String message() default "must not be blank";

}
