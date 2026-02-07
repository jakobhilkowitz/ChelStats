import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class JsonUtil {
    private JsonUtil() {}

    /**
     * Parses a JSON file into Java objects (Map/List primitives) using the built-in JS engine.
     *
     * @return either a List<?> (if the JSON root is an array) or a Map<?,?> (if the root is an object)
     */
    public static Object parseJsonFile(Path path) throws IOException, ScriptException {
        String json = Files.readString(path, StandardCharsets.UTF_8);
        return parseJsonString(json);
    }

    /**
     * Parses a JSON string into Java objects (Map/List primitives) using the built-in JS engine.
     *
     * @return either a List<?> or a Map<?,?>
     */
    public static Object parseJsonString(String json) throws ScriptException {
        ScriptEngine engine = new ScriptEngineManager().getEngineByName("JavaScript");
        if (engine == null) {
            throw new IllegalStateException(
                    "No JavaScript engine found in this JDK. " +
                            "If you're on Java 15+ this can happen (Nashorn removed). " +
                            "Use the fallback option (Gson jar) or a custom parser."
            );
        }

        // Java.asJSONCompatible returns: Map<String,Object>, List<Object>, String, Number, Boolean, null
        String script = "Java.asJSONCompatible(" + json + ")";
        return engine.eval(script);
    }

    // Helpers for safe casting (optional but nice)
    @SuppressWarnings("unchecked")
    public static Map<String, Object> asMap(Object o) { return (Map<String, Object>) o; }

    @SuppressWarnings("unchecked")
    public static List<Object> asList(Object o) { return (List<Object>) o; }
}
