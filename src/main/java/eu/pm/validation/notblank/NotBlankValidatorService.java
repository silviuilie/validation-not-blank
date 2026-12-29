package eu.pm.validation.notblank;

import eu.pm.validation.ValidatorService;

/**
 * Implemented by the validators {@link notBlankProcessor} generates (e.g.
 * {@code PersonNotBlankValidator}) and listed in the user's
 * {@code META-INF/services/eu.pm.validation.notblank.NotBlankValidatorService}.
 * Only notBlank's own services are loaded through this interface, so they
 * never mix with other validator libraries' services file.
 *
 * @param <T> the validated type
 * @author silviu ilie
 **/
public interface NotBlankValidatorService<T> extends ValidatorService<T> {
}
