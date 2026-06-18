package io.github.lopleec.modellib.util;

import java.util.List;
import java.util.Locale;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3f;

public final class ConfigUtils {

    private ConfigUtils() {
    }

    public static <E extends Enum<E>> E enumValue(Class<E> type, String rawValue, E fallback) {
        if (rawValue == null || rawValue.isBlank()) {
            return fallback;
        }

        try {
            return Enum.valueOf(type, rawValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }

    public static Vector3f vector3f(ConfigurationSection section, String path, Vector3f fallback) {
        List<?> values = section.getList(path);
        if (values == null || values.size() != 3) {
            return new Vector3f(fallback);
        }

        return new Vector3f(
                toFloat(values.get(0), fallback.x),
                toFloat(values.get(1), fallback.y),
                toFloat(values.get(2), fallback.z)
        );
    }

    public static float toFloat(Object value, float fallback) {
        if (value instanceof Number number) {
            return number.floatValue();
        }

        if (value instanceof String stringValue) {
            try {
                return Float.parseFloat(stringValue);
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }

        return fallback;
    }

    public static double toDouble(String value) {
        return Double.parseDouble(value);
    }

    public static float toFloat(String value) {
        return Float.parseFloat(value);
    }
}
