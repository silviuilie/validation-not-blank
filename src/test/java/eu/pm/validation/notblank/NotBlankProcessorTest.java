package eu.pm.validation.notblank;

import com.google.testing.compile.Compilation;
import com.google.testing.compile.JavaFileObjects;
import eu.pm.validation.DefaultValidatorServiceRegistry;
import eu.pm.validation.ValidatorProvider;
import eu.pm.validation.ValidatorService;
import eu.pm.validation.ValidatorServiceRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static com.google.testing.compile.Compiler.javac;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * notBlank-specific behaviour of {@link notBlankProcessor}: the blank check, its
 * message, the CharSequence rule, and loading the generated validators through
 * {@link NotBlankProvider} and the registry. The generic processor behaviour
 * (nested types, visibility, accessors, incremental builds, ...) is tested in
 * validation-commons' ConstraintProcessorTest.
 */
class NotBlankProcessorTest {

    private static final String SERVICES_FILE = "META-INF/services/" + NotBlankValidatorService.class.getName();

    private static final JavaFileObject PERSON = JavaFileObjects.forSourceString("demo.Person", """
            package demo;

            import eu.pm.validation.notblank.notBlank;

            public record Person(@notBlank String firstName, String lastName, @notBlank String address) {}
            """);

    @Test
    void recordGeneratesValidatorAndServiceFile() throws Exception {
        Compilation compilation = compile(PERSON);

        assertThat(compilation).succeeded();
        assertThat(compilation).generatedSourceFile("demo.PersonNotBlankValidator");
        assertEquals(List.of("demo.PersonNotBlankValidator"), serviceFileLines(compilation));

        ClassLoader classes = classLoader(compilation);
        ValidatorService<Object> validator = validator(classes, "demo.PersonNotBlankValidator");
        assertInstanceOf(NotBlankValidatorService.class, validator);
        assertEquals(classes.loadClass("demo.Person"), validator.type());
    }

    @Test
    void validateReportsOnlyBlankAnnotatedFields() throws Exception {
        Compilation compilation = compile(PERSON);
        assertThat(compilation).succeeded();
        ClassLoader classes = classLoader(compilation);

        ValidatorService<Object> validator = validator(classes, "demo.PersonNotBlankValidator");

        for (String blank : new String[]{null, "", "  ", "\t\n"}) {
            assertEquals(
                    List.of("firstName must not be blank", "address must not be blank"),
                    validator.validate(newRecord(classes, "demo.Person", blank, blank, blank)),
                    "both @notBlank fields are blank; lastName is not annotated");
        }
        assertEquals(
                List.of("firstName must not be blank"),
                validator.validate(newRecord(classes, "demo.Person", " ", null, "street")));
        assertEquals(
                List.of(),
                validator.validate(newRecord(classes, "demo.Person", "x", null, " street ")));
    }

    /** T-009: message() is used, also when it needs escaping in the generated source. */
    @Test
    void customMessage() throws Exception {
        Compilation compilation = compile(JavaFileObjects.forSourceString("demo.Order", """
                package demo;
                import eu.pm.validation.notblank.notBlank;
                public record Order(@notBlank(message = "is required for \\"shipping\\"") String address,
                                    @notBlank String id) {}
                """));

        assertThat(compilation).succeeded();
        ClassLoader classes = classLoader(compilation);
        assertEquals(List.of("address is required for \"shipping\"", "id must not be blank"),
                validator(classes, "demo.OrderNotBlankValidator").validate(newRecord(classes, "demo.Order", null, null)));
    }

    /** Any CharSequence is accepted, not only String. */
    @Test
    void charSequenceTypes() throws Exception {
        Compilation compilation = compile(JavaFileObjects.forSourceString("demo.Note", """
                package demo;
                import eu.pm.validation.notblank.notBlank;
                public record Note(@notBlank CharSequence title, @notBlank StringBuilder body) {}
                """));

        assertThat(compilation).succeeded();
        ClassLoader classes = classLoader(compilation);
        assertEquals(List.of("body must not be blank"),
                validator(classes, "demo.NoteNotBlankValidator")
                        .validate(newRecord(classes, "demo.Note", "title", new StringBuilder(" "))));
    }

    /** Anything that isn't text is a compile error, primitives included. */
    @Test
    void nonCharSequenceIsAnError() {
        Compilation compilation = compile(JavaFileObjects.forSourceString("demo.Item", """
                package demo;
                import eu.pm.validation.notblank.notBlank;
                public record Item(@notBlank int count, @notBlank Object thing, @notBlank String name) {}
                """));

        assertThat(compilation).failed();
        assertThat(compilation).hadErrorCount(2);
        assertThat(compilation).hadErrorContaining("@notBlank supports only CharSequence (e.g. String), not int");
        assertThat(compilation).hadErrorContaining("@notBlank supports only CharSequence (e.g. String), not java.lang.Object");
    }

    @Test
    void noAnnotationsNoServiceFile() {
        Compilation compilation = compile(JavaFileObjects.forSourceString("demo.Plain", """
                package demo;
                public record Plain(String name) {}
                """));

        assertThat(compilation).succeeded();
        assertFalse(compilation.generatedFile(StandardLocation.CLASS_OUTPUT, SERVICES_FILE).isPresent());
    }

    /**
     * What a user does: compile with the processor into a classes directory, then
     * ask the registry. NotBlankProvider is found through
     * META-INF/services/eu.pm.validation.ValidatorProvider and loads the
     * generated validators from the user's services file.
     */
    @Test
    void registryFindsGeneratedValidatorsThroughProvider(@TempDir Path dir) throws Exception {
        Path classes = Files.createDirectories(dir.resolve("classes"));
        Path person = dir.resolve("src/demo/Person.java");
        Files.createDirectories(person.getParent());
        Files.writeString(person, """
                package demo;
                import eu.pm.validation.notblank.notBlank;
                public record Person(@notBlank String firstName, String lastName) {}
                """);
        javacInto(classes, person);

        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        try (URLClassLoader user = new URLClassLoader(new URL[]{classes.toUri().toURL()}, getClass().getClassLoader())) {
            thread.setContextClassLoader(user);   // what ServiceLoader.load(Class) uses

            List<ValidatorProvider> providers = ServiceLoader.load(ValidatorProvider.class).stream()
                    .map(ServiceLoader.Provider::get).toList();
            assertTrue(providers.stream().anyMatch(p -> p instanceof NotBlankProvider), providers.toString());

            ValidatorServiceRegistry registry = new DefaultValidatorServiceRegistry(providers);
            Class<?> type = user.loadClass("demo.Person");
            @SuppressWarnings("unchecked")
            ValidatorService<Object> service = (ValidatorService<Object>) registry.getValidatorService(type);

            assertEquals(List.of("firstName must not be blank"), service.validate(newRecord(user, "demo.Person", null, null)));
            assertEquals(List.of(), registry.getValidatorService(String.class).validate("not validated"));
        } finally {
            thread.setContextClassLoader(previous);
        }
    }

    // --- helpers ---

    private static Compilation compile(JavaFileObject... sources) {
        return javac().withProcessors(new notBlankProcessor()).compile(sources);
    }

    /** Compiles {@code sources} with the processor into {@code classes}, as a build tool would. */
    private static void javacInto(Path classes, Path... sources) throws IOException {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager files = javac.getStandardFileManager(diagnostics, null, null)) {
            Path generated = Files.createDirectories(classes.resolveSibling("generated"));
            JavaCompiler.CompilationTask task = javac.getTask(null, files, diagnostics,
                    List.of("-d", classes.toString(), "-s", generated.toString(),
                            "-classpath", classes + File.pathSeparator + System.getProperty("java.class.path")),
                    null, files.getJavaFileObjects(sources));
            task.setProcessors(List.of(new notBlankProcessor()));
            assertTrue(task.call(), diagnostics.getDiagnostics().toString());
        }
    }

    private static List<String> serviceFileLines(Compilation compilation) throws IOException {
        JavaFileObject file = compilation.generatedFile(StandardLocation.CLASS_OUTPUT, SERVICES_FILE).orElseThrow();
        return file.getCharContent(true).toString().lines().map(String::trim).filter(l -> !l.isEmpty()).toList();
    }

    @SuppressWarnings("unchecked")
    private static ValidatorService<Object> validator(ClassLoader classes, String name) throws Exception {
        return (ValidatorService<Object>) classes.loadClass(name).getDeclaredConstructor().newInstance();
    }

    private static Object newRecord(ClassLoader classes, String name, Object... components) throws Exception {
        Class<?> type = classes.loadClass(name);
        Class<?>[] componentTypes = java.util.Arrays.stream(type.getRecordComponents())
                .map(java.lang.reflect.RecordComponent::getType)
                .toArray(Class<?>[]::new);
        return type.getDeclaredConstructor(componentTypes).newInstance(components);
    }

    /** Loads the classes the compilation produced; everything else comes from the test class path. */
    private static ClassLoader classLoader(Compilation compilation) {
        Map<String, byte[]> classes = new HashMap<>();
        for (JavaFileObject file : compilation.generatedFiles()) {
            if (file.getKind() != JavaFileObject.Kind.CLASS) {
                continue;
            }
            String path = file.toUri().getPath();
            String binaryName = path
                    .substring(path.indexOf("CLASS_OUTPUT/") + "CLASS_OUTPUT/".length(), path.length() - ".class".length())
                    .replace('/', '.');
            try (InputStream in = file.openInputStream()) {
                classes.put(binaryName, in.readAllBytes());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return new ClassLoader(NotBlankProcessorTest.class.getClassLoader()) {
            @Override
            protected Class<?> findClass(String name) throws ClassNotFoundException {
                byte[] bytes = classes.get(name);
                if (bytes == null) {
                    throw new ClassNotFoundException(name);
                }
                return defineClass(name, bytes, 0, bytes.length);
            }
        };
    }
}
