[![Latest Release](https://gitlab.com/mt4321138/validation/notblank/-/badges/release.svg)](https://gitlab.com/mt4321138/validation/notblank/-/releases)



# notBlank



annotation [Processor](https://docs.oracle.com/en/java/javase/25/docs/api/java.compiler/javax/annotation/processing/Processor.html) to be used at compile time to add [@NotBlank](https://jakarta.ee/specifications/bean-validation/3.1/jakarta-validation-spec-3.1.html#builtinconstraints-notblank) like support by generating validator services.

## How To Use 

add the dependency (it brings `validation-api`, the runtime part shared by all
`eu.pm.validation` validators, see [validation commons](https://gitlab.com/mt4321138/validation/commons)):

```xml

<dependency>
    <groupId>eu.pm.validation</groupId>
    <artifactId>notBlank</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>

```

and the repository it is published in:

```xml

<repositories>
    <repository>
        <id>gitlab-validation</id>
        <url>https://gitlab.com/api/v4/groups/121471238/-/packages/maven</url>
    </repository>
</repositories>

```

enable the annotation processor (since JDK 23 javac no longer runs processors it finds on the class path):

```xml

<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <path>
                <groupId>eu.pm.validation</groupId>
                <artifactId>notBlank</artifactId>
                <version>0.0.1-SNAPSHOT</version> <!-- same version as the dependency -->
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>

```

The shared processor base is bundled inside the notBlank jar, so this one entry is
enough.
(without Maven: `javac --processor-path notBlank.jar:validation-api.jar ...`)

mark your record components (or constructor parameters) with `@notBlank`
```java

import eu.pm.validation.notblank.notBlank;

public record Person(
        @notBlank String firstName,
        String lastName,
        @notBlank(message = "is required") String address
) {}

```

The type must be a `CharSequence` (e.g. `String`); anything else is a compile
error. A value is blank if it is `null`, empty, or only whitespace.

The processor generates `PersonNotBlankValidator` next to `Person`. Ask the
registry for a type's validation; it combines the checks of every
`eu.pm.validation` validator on the class path:

```java

import eu.pm.validation.ValidatorServiceRegistry;

        List<String> errors = ValidatorServiceRegistry.get()
                .getValidatorService(Person.class)
                .validate(new Person("  ", null, null));

        System.out.println(errors);   // [firstName must not be blank, address is required]
        
```

## Contributing

Building, commit messages and releases: see [CONTRIBUTING.md](CONTRIBUTING.md).
