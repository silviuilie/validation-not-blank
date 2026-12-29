package eu.pm.validation.notblank;

import eu.pm.validation.ValidatorProvider;
import eu.pm.validation.ValidatorService;

import java.util.List;
import java.util.ServiceLoader;

/**
 * Hands notBlank's generated validators to the registry
 * ({@code ValidatorServiceRegistry.get()}), which combines them with those of
 * other validator libraries. Listed in
 * {@code META-INF/services/eu.pm.validation.ValidatorProvider}.
 *
 * @author silviu ilie
 **/
public class NotBlankProvider implements ValidatorProvider {

    /** The validators listed in {@code META-INF/services/eu.pm.validation.notblank.NotBlankValidatorService}, found with the context class loader. */
    @Override
    public List<ValidatorService<?>> services() {
        return ServiceLoader.load(NotBlankValidatorService.class).stream()
                .<ValidatorService<?>>map(ServiceLoader.Provider::get)
                .toList();
    }
}
