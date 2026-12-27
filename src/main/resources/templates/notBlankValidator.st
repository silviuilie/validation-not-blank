package {package};

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import eu.pm.validation.*;
import {package}.*;

/**
 * @author eu.pm.validation:notBlank generator
 **/
public class {className}ValidatorService implements ValidatorService<{className}> \{

    private final notBlankValidator notBlank = new notBlankValidator();

    public {className}ValidatorService() \{
        register({className}.class);
    \}


    @Override
    public List<String> validate({className} object) \{
        List<String> errors = new ArrayList<>();

        {constructorArguments:{argument| errors.addAll(notBlank.validate(object.{argument}{if(isRecord)}(){endif}, "{argument}"));
        }}

        return errors;
    \}

\}
