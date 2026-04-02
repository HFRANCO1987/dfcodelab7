package br.com.dfcodelab.help;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class HelpLoader {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String[] HELP_FILES = {
            "/help/math.json", "/help/string.json", "/help/conversion.json",
            "/help/operators.json", "/help/structures.json", "/help/types.json"
    };

    public static HelpRegistry load() {
        HelpRegistry registry = HelpRegistry.createDefault();

        for (String file : HELP_FILES) {
            try (InputStream is = HelpLoader.class.getResourceAsStream(file)) {
                if (is != null) {
                    List<HelpEntry> entries = mapper.readValue(is, new TypeReference<>() {});
                    entries.forEach(registry::register);
                }
            } catch (IOException e) {
                // skip invalid files
            }
        }

        return registry;
    }
}
