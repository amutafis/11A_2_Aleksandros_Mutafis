package bg.tues.paytues.web;

import com.samskivert.mustache.Mustache;
import com.samskivert.mustache.Template;
import io.javalin.http.Context;
import io.javalin.rendering.FileRenderer;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Свързва библиотеката JMustache с Javalin. Специалните HTML символи се екранират автоматично. */
class MustacheRenderer implements FileRenderer {

    private static final String TEMPLATE_FOLDER = "/templates/";
    private static final String TEMPLATE_EXTENSION = ".mustache";

    private final Mustache.Compiler compiler = Mustache.compiler()
            .withLoader(MustacheRenderer::open)
            .nullValue("");
    private final Map<String, Template> compiledTemplates = new ConcurrentHashMap<>();

    @Override
    public String render(String name, Map<String, ?> model, Context ctx) {
        return compiledTemplates.computeIfAbsent(name, compiler::loadTemplate).execute(model);
    }

    private static Reader open(String name) {
        InputStream stream = MustacheRenderer.class.getResourceAsStream(TEMPLATE_FOLDER + name + TEMPLATE_EXTENSION);
        if (stream == null) {
            throw new IllegalArgumentException("Няма шаблон с име " + name);
        }
        return new InputStreamReader(stream, StandardCharsets.UTF_8);
    }
}
