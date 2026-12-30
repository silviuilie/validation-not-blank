# Tasks

> tasks-md v0.1 — format: ~/.claude/skills/tasks/references/spec.md

## Active

## Waiting On

## Someday

## Done

- [x] ~~**T-024 Upgrade to the commons release without StringTemplate**~~ (2026-12-29) - build
  - verify: repo: ! grep -q 'org.antlr' pom.xml
  - verify: repo: ! grep -q 'and StringTemplate' README.md
  - notes: Moved to commons 0.2.0: no StringTemplate or antlr in the jar (470 KB to about 21 KB), and validate returns a read-only list.
  - added: 2026-12-29 by claude

- [x] ~~**T-023 Publish the first notBlank release**~~ (2026-12-29) - release
  - verify: manual: a notBlank release is in the GitLab package registry and resolves from a clean ~/.m2
  - notes: Never released so far. Needs CI variables GITLAB_TOKEN, GIT_USER_NAME, GIT_PASSWORD on the notblank project (or group). Decide the first version (README shows 0.0.1-SNAPSHOT; update it with the release).
  - added: 2026-12-29 by claude
  - confirmed: manual by user 2026-12-29

- [x] ~~**T-019 Make notBlank and notnull usable in the same project**~~ (2026-12-29) - design
  - verify: manual: a consumer module depending on both notnull and notBlank, with a record using @notNull and @notBlank, compiles and both validations run
  - blocked-by: T-020 - needs the shared commons lib and its aggregating registry
  - area: design
  - added: 2026-12-25 by claude
  - notes: Three clashes today. (1) Runtime classes: both jars ship
    Validator, ValidatorService, ValidatorServiceRegistry,
    DefaultValidatorServiceRegistry, validatorClass and
    META-INF/services/eu.pm.validation.ValidatorServiceRegistry in package
    eu.pm.validation; on one classpath the first jar wins (its
    KNOWN_VALIDATORS), on the module path it's a split package. Fixed by
    T-020. (2) Compile time: both processors create the resource
    META-INF/services/eu.pm.validation.ValidatorService in the same
    compilation; javac's Filer refuses the second (FilerException). Fixed by
    T-020's per-constraint SPI. (3) Both generate
    <package>.<Class>ValidatorService for a record using both annotations
    (duplicate class). Rename generated classes per constraint:
    <Class>NotBlankValidatorService here, <Class>NotNullValidatorService in
    notnull. Move notBlank's own classes (notBlank, notBlankProcessor,
    notBlankValidator) to eu.pm.validation.notblank so the commons package
    is not split. Also see T-001 (module file TODO in the processor javadoc).
  - confirmed: manual by user 2026-12-29

- [x] ~~**T-022 Resolve validation-commons from the GitLab package registry**~~ (2026-12-29) - build
  - verify: repo: grep -q 'api/v4/groups/' pom.xml
  - notes: Group-level repositories entry in the pom, as notnull T-027, so CI and users resolve validation-api and validation-processor.
  - added: 2026-12-29 by claude

- [x] ~~**T-021 Give notBlank a stable JPMS module name**~~ (2026-12-29) - build
  - verify: repo: grep -q 'Automatic-Module-Name.eu.pm.validation.notblank./Automatic-Module-Name' pom.xml
  - notes: Automatic-Module-Name eu.pm.validation.notblank in the jar manifest, as notnull T-028. A real module-info later (needs commons 0.1.1+) must keep this name.
  - added: 2026-12-29 by claude

- [x] ~~**T-018 Add the GitLab CI / release setup (as in notnull)**~~ (2026-12-29) - build
  - verify: repo: test -f .gitlab-ci.yml
  - verify: repo: test -f .m2/settings.xml
  - area: build
  - added: 2026-12-25 by claude
  - notes: pom.xml already has <scm> for maven-release-plugin and a
    distributionManagement pointing at ${env.CI_SERVER_URL} /
    ${env.CI_PROJECT_ID}, and the README shows a release badge, but there is
    no .gitlab-ci.yml or .m2/settings.xml (job-token server for
    gitlab-maven), so nothing builds or publishes. Copy both from
    ../notnull (to-be-continuous maven + semantic-release components, the
    gitlab-release job) and set the CI variables GITLAB_TOKEN, GIT_USER_NAME,
    GIT_PASSWORD. Add `.m2/repository/` to .gitignore.

- [x] ~~**T-017 Clean up the README**~~ (2026-12-29) - docs
  - verify: repo: ! grep -q 'Getting started' README.md
  - verify: repo: ! grep -q 'makeareadme' README.md
  - area: docs
  - added: 2026-12-25 by claude
  - notes: Remove the commented-out GitLab template (lines 61 onwards).
    Document the processor setup from T-001, the supported targets
    (record components / canonical constructor parameters of CharSequence
    type) and the error behaviour. URLs use `notBlank` while the git remote
    is `notblank`; GitLab is case-insensitive here, but pick one spelling
    across README, pom <url> and <scm>.

- [x] ~~**T-016 Small code cleanups**~~ (2026-12-29) - cleanup
  - verify: repo: ! grep -q 'import java.util.ServiceLoader;' src/main/resources/templates/notBlankValidator.st
  - verify: repo: ! grep -rq '@since on notnull' src/main/java
  - verify: repo: ! grep -rq 'TODO: document' src/main/java
  - area: cleanup
  - added: 2026-12-25 by claude
  - notes: writeSPI: open the writer in try-with-resources (it leaks on
    error), and the AtomicInteger newline dance can be String.join("\n", ...).
    Template: unused ServiceLoader import and `import {package}.*` of its own
    package. Javadocs: `@since on notnull` copied from the notnull project
    (DefaultValidatorServiceRegistry, ValidatorServiceRegistry,
    validatorClass), `TODO: document` / `TODO : comment !` placeholders,
    empty javadoc on ValidatorService. validatorClass: make it a record
    (public mutable fields, hand-written equals/hashCode that ignore
    isRecord). Lower-case type names (notBlank, notBlankProcessor, validatorClass) go
    against Java conventions; renaming the annotation is an API change, so
    decide deliberately.

- [x] ~~**T-015 Remove dead code from DefaultValidatorServiceRegistry**~~ (2026-12-29) - cleanup
  - verify: repo: ! grep -q 'registerAll' src/main/java/eu/pm/validation/DefaultValidatorServiceRegistry.java
  - verify: repo: ! grep -q 'KNOWN_VALIDATORS' src/main/java/eu/pm/validation/DefaultValidatorServiceRegistry.java
  - area: cleanup
  - added: 2026-12-25 by claude
  - notes: registerAll() is never called and is wrong anyway
    (validatorService.getClass() is Class.class); its body is commented out.
    KNOWN_VALIDATORS (double-brace initialised anonymous subclass) is only
    used there. Remove both, plus raw ServiceLoader/ValidatorService types
    and the unchecked cast once T-007/T-008 are done.

- [x] ~~**T-014 Modernise the compiler setup**~~ (2026-12-29) - build
  - verify: repo: grep -q 'maven.compiler.release.25./maven.compiler.release' pom.xml
  - verify: repo: ! grep -q 'maven.compiler.source' pom.xml
  - area: build
  - added: 2026-12-25 by claude
  - notes: Use maven.compiler.release instead of source/target (it also
    checks the JDK API level). Consider -Xlint:all and -Werror on this
    project. The processor generates sources only in the last round, so javac
    warns "File for type ... created in the last round will not be subject to
    annotation processing"; harmless, but generating in the first round that
    sees the elements would remove it.

- [x] ~~**T-013 Stop leaking build-only dependencies to consumers**~~ (2026-12-29) - build
  - verify: repo: ! grep -q 'artifactId.commons-io./artifactId' pom.xml
  - verify: repo: ! grep -q 'artifactId.ST4./artifactId' pom.xml
  - verify: repo: grep -q 'relocation' pom.xml
  - area: build
  - added: 2026-12-25 by claude
  - notes: commons-io (compile scope by default) is unused in notBlank and
    ends up on every consumer's runtime classpath; remove it. ST4 is only
    needed by the processor at compile time, but the generated code needs
    this jar at runtime, so the jar stays a compile dependency: mark ST4
    <optional>true</optional> (consumers get it through
    annotationProcessorPaths' transitive resolution), or shade and relocate
    it. If you shade instead, change this check.

- [x] ~~**T-012 Load the StringTemplate from the processor's own class loader**~~ (2026-12-29) - processor
  - verify: repo: ! grep -rq 'STRawGroupDir' src/main/java
  - area: processor
  - added: 2026-12-25 by claude
  - notes: Not confirmed. STRawGroupDir("templates") resolves the directory
    through the thread context class loader; inside javac that may not be
    the class loader the processor was loaded from (notably with
    --processor-path / annotationProcessorPaths, see T-001), so the template
    may not be found. Load it explicitly:
    getClass().getResource("/templates/notBlankValidator.st") and
    new ST(text, '{', '}'), or pass a URL to STRawGroupDir. Confirm with a
    consumer build that uses annotationProcessorPaths.

- [x] ~~**T-011 Don't keep stale entries in the generated services file**~~ (2026-12-29) - processor
  - verify: repo: grep -rq 'staleServiceEntry' ../commons/validation-processor/src/test/java
  - blocked-by: T-003 - verified by a processor test
  - area: processor
  - added: 2026-12-25 by claude
  - notes: getPreviousServices() merges the existing
    META-INF/services/eu.pm.validation.ValidatorService from CLASS_OUTPUT into
    the new one (for incremental builds). After a class is renamed or deleted
    without `mvn clean`, the old line stays and ServiceLoader throws
    ServiceConfigurationError at runtime. Keep only previous entries whose
    class still exists (Elements.getTypeElement(name) != null). Test name:
    staleServiceEntry.

- [x] ~~**T-010 Keep field order deterministic (LinkedHashSet)**~~ (2026-12-29) - processor
  - verify: repo: ! grep -rq 'new HashSet..()' src/main/java
  - area: processor
  - added: 2026-12-25 by claude
  - notes: arguments values are HashSet, so the generated checks (and the
    order of returned error messages) follow hash order, not declaration
    order. Use LinkedHashSet (or a List, since a parameter can't repeat).
    newClasses is also a HashSet: generation order varies; LinkedHashSet there
    too for reproducible output.

- [x] ~~**T-009 Honour the annotation's message() attribute**~~ (2026-12-29) - processor
  - verify: repo: grep -rq 'customMessage' src/test/java
  - blocked-by: T-003 - verified by a processor test
  - area: processor
  - added: 2026-12-25 by claude
  - notes: notBlank.message() is declared but never read; notBlankValidator
    always returns "<name> must not be blank". Read the value in the
    processor (element.getAnnotation(notBlank.class).message()), pass it to
    the template per field, and have the validator take it as a parameter.
    Test name: customMessage.

- [x] ~~**T-008 Match a ValidatorService to its type with an explicit method, not a type-name string**~~ (2026-12-29) - runtime
  - verify: repo: grep -q 'type()' ../commons/validation-api/src/main/java/eu/pm/validation/ValidatorService.java
  - area: runtime
  - added: 2026-12-25 by claude
  - notes: isSupported() scans getGenericInterfaces() and checks
    getTypeName().contains("<" + type.getName() + ">"). Fragile (breaks if
    the generated class ever extends a base class or implements another
    generic interface). Add `Class<T> type()` to ValidatorService and emit it
    from the template; the registry keys on that.

- [x] ~~**T-007 Load validator services once, thread-safely, without self-registration**~~ (2026-12-29) - runtime
  - verify: repo: test ! -f src/main/java/eu/pm/validation/DefaultValidatorServiceRegistry.java
  - area: runtime
  - added: 2026-12-25 by claude
  - notes: Every getValidatorService call runs ServiceLoader.load(ValidatorService)
    and instantiates every generated service; each constructor then calls
    ValidatorService.register(), which does ServiceLoader.load(Registry), creates
    a fresh DefaultValidatorServiceRegistry and writes into a static,
    non-thread-safe LinkedHashMap. Load once (lazy holder or computeIfAbsent)
    into a ConcurrentHashMap<Class<?>, ValidatorService<?>>, drop the
    register() call from the template and the default method from
    ValidatorService. Coordinate with T-008 (type matching) and T-019
    (shared classes with notnull).

- [x] ~~**T-006 getValidatorService must not return null for types without @notBlank**~~ (2026-12-29) - runtime
  - verify: repo: grep -rq 'typeWithoutValidatorsGetsNoOp' ../commons/validation-api/src/test/java
  - area: runtime
  - added: 2026-12-25 by claude
  - notes: DefaultValidatorServiceRegistry.java:47. The README example
    (`.getValidatorService(Person.class).validate(person)`) NPEs when Person
    has no generated validator. Return a no-op ValidatorService (validate ->
    List.of()) or change the API to Optional<ValidatorService<T>>; update
    the README example to match.

- [x] ~~**T-005 Generate compilable code for nested types, plain classes and the default package**~~ (2026-12-29) - processor
  - verify: repo: grep -rq 'nestedRecord' ../commons/validation-processor/src/test/java
  - verify: repo: grep -rq 'plainClassWithPrivateFields' ../commons/validation-processor/src/test/java
  - verify: repo: grep -rq 'defaultPackage' ../commons/validation-processor/src/test/java
  - blocked-by: T-003 - verified by processor tests
  - area: processor
  - added: 2026-12-25 by claude
  - notes: (a) Nested record Outer.Inner: generated InnerValidatorService
    references `Inner`, which `import {package}.*` doesn't bring in scope;
    use the canonical name (Outer.Inner) in the template and a unique
    generated name (Outer_InnerValidatorService). (b) Plain class: the
    template reads `object.field` directly; private fields don't compile.
    Use the record accessor for records; for classes either a getter, or
    reject with a compile error that names the element. (c) A @notBlank on
    a non-constructor method parameter is collected as if it were a field;
    reject it (isConstructor() exists but is unused, and its name is wrong:
    it returns a Name, not a boolean). (d) Default package: the template
    emits `package ;` - skip the package line when empty.

- [x] ~~**T-004 Key collected fields by qualified class name, not simple name**~~ (2026-12-29) - processor
  - verify: repo: grep -rq 'sameSimpleNameInTwoPackages' ../commons/validation-processor/src/test/java
  - blocked-by: T-003 - verified by a processor test
  - area: processor
  - added: 2026-12-25 by claude
  - notes: notBlankProcessor.java:87-94 keys `arguments` by getSimpleName().
    a.Person and b.Person get their field sets merged, and each generated
    validator then calls accessors the other class doesn't have, so the
    consumer's build fails. Key by TypeElement (or its qualified name), and
    move the field list into validatorClass (already a TODO in the class
    javadoc). Test name: sameSimpleNameInTwoPackages.

- [x] ~~**T-002 Processor errors crash with NoSuchElementException instead of being reported**~~ (2026-12-29) - processor
  - verify: repo: ! grep -rq 'getRootElements().stream().findFirst().get()' src/main/java
  - area: processor
  - added: 2026-12-25 by claude
  - notes: notBlankProcessor.java:118, :159, :203. Files are written only when
    env.processingOver() is true; in that final round getRootElements() is
    empty, so .findFirst().get() throws and any IOException (e.g. Filer
    "Attempt to recreate a file") becomes an opaque processor crash. Use
    messager.printMessage(Kind.ERROR, msg) without an element, or keep the
    originating Element from the round where it was collected.

- [x] ~~**T-001 Register the annotation processor so consumers actually run it**~~ (2026-12-29) - build, blocker
  - verify: repo: test -f src/main/resources/META-INF/services/javax.annotation.processing.Processor
  - verify: repo: grep -qx 'eu.pm.validation.notblank.notBlankProcessor' src/main/resources/META-INF/services/javax.annotation.processing.Processor
  - verify: repo: grep -q '.proc.none./proc.' pom.xml
  - verify: repo: grep -q 'annotationProcessorPaths' README.md
  - area: build
  - added: 2026-12-25 by claude
  - notes: There is no META-INF/services/javax.annotation.processing.Processor,
    so javac never discovers notBlankProcessor; adding the dependency as the
    README says does nothing. Also, since JDK 23 javac no longer runs processors
    found on the class path by default (only with -processor, --processor-path
    or -proc:full). Steps: (1) add the services file naming
    eu.pm.validation.notBlankProcessor; (2) set <proc>none</proc> on this
    project's own maven-compiler-plugin, otherwise javac finds the services
    file in target/classes and fails with "Bad service configuration file"
    because the processor class isn't compiled yet; (3) document in README the
    consumer setup: dependency (compile scope, the generated code needs
    ValidatorService/notBlankValidator at runtime) plus
    maven-compiler-plugin <annotationProcessorPaths> with the same coordinates
    (or -proc:full).

- [x] ~~**T-003 Add processor tests (compile-testing) and a test source tree**~~ (2026-12-29) - tests
  - verify: repo: test -d src/test/java
  - verify: repo: grep -q 'compile-testing' pom.xml
  - area: tests
  - added: 2026-12-25 by claude
  - notes: There are no tests at all. Add com.google.testing.compile:compile-testing
    (or a plain javax.tools.JavaCompiler harness) and test: a record with
    @notBlank fields generates <Name>ValidatorService and the SPI file; a
    non-CharSequence parameter is a compile error; runtime validate() returns
    the expected messages for null, "", "  " and "x". Later tasks (T-004,
    T-005, T-009, T-011) are verified by named tests in this tree.
    Replace junit-jupiter-engine + junit-jupiter-api 5.9.1 with a current
    junit-jupiter (or the junit-bom) and pin maven-surefire-plugin.

- [x] ~~**T-020 Move notBlank onto validation-commons (second, after notnull)**~~ (2026-12-29) - design
  - verify: repo: grep -q 'artifactId.validation-api./artifactId' pom.xml
  - verify: repo: grep -rq 'extends ConstraintProcessor' src/main/java
  - verify: repo: test -f src/main/java/eu/pm/validation/notblank/notBlank.java
  - verify: repo: test -f src/main/resources/META-INF/services/eu.pm.validation.ValidatorProvider
  - verify: repo: test ! -f src/main/java/eu/pm/validation/ValidatorService.java
  - verify: repo: test ! -f src/main/java/eu/pm/validation/Validator.java
  - verify: repo: test ! -f src/main/java/eu/pm/validation/ValidatorServiceRegistry.java
  - verify: repo: test ! -f src/main/java/eu/pm/validation/DefaultValidatorServiceRegistry.java
  - verify: repo: test ! -f src/main/java/eu/pm/validation/validatorClass.java
  - area: design
  - added: 2026-12-25 by claude
  - notes: Design (decided 2026-12-27): validators stay separate artifacts
    users add by hand; ../commons (eu.pm.validation:validation-commons)
    holds validation-api (runtime: ValidatorService with type(),
    ValidatorProvider SPI, the one aggregating registry) and
    validation-processor (the shared processor base, extracted from
    notnull). See ../commons/TASKS.md. notnull moves first (its T-016,
    T-025, T-026, T-024); do this after it, copying its result. Steps:
    depend on validation-api; delete the "common" classes and the registry
    services file; move notBlank, notBlankValidator, notBlankProcessor to
    eu.pm.validation.notblank; rebuild notBlankProcessor on
    ConstraintProcessor (constraint NotBlank, keep the CharSequence-only
    check as its type check, service interface NotBlankValidatorService,
    generated PersonNotBlankValidator); add NotBlankProvider and the static
    META-INF/services/eu.pm.validation.ValidatorProvider; shade
    validation-processor + ST4 (commons T-004). Doing this fixes, through
    the shared base, T-002, T-004, T-005, T-006, T-007, T-008, T-009,
    T-010, T-011, T-012 and T-015 here: close each with its check (most
    checks are test names, so port notnull's tests as notBlank tests).
    T-001 (processor registration) still applies to this jar.
  - started: 2026-12-29 by claude

## Runners
