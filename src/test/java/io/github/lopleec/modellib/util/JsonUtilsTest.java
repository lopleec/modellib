package io.github.lopleec.modellib.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class JsonUtilsTest {

    @Test
    void escapesControlCharactersAndQuotes() {
        String raw = "\"line1\nline2\t\\\b\r\f";
        String escaped = JsonUtils.escapeJson(raw);

        assertEquals("\\\"line1\\nline2\\t\\\\\\b\\r\\f", escaped);
    }
}
