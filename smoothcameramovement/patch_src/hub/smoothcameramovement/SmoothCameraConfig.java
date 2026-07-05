package hub.smoothcameramovement;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class SmoothCameraConfig {
    private static final Path CONFIG_PATH = Path.of("config", "smoothcameramovement.properties");

    private static boolean enabled = true;
    private static double smoothingFactor = 0.08D;
    private static boolean disableInThirdPerson = false;
    private static double baseSensitivity = 0.2D;
    private static boolean resetMouseAfterGui;

    static {
        load();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggleEnabled() {
        setEnabled(!enabled);
    }

    public static void setEnabled(boolean state) {
        enabled = state;
        save();
    }

    public static double getSmoothingFactor() {
        return smoothingFactor;
    }

    public static void setSmoothingFactor(double factor) {
        smoothingFactor = clamp(factor, 0.01D, 0.15D);
        save();
    }

    public static boolean isDisableInThirdPerson() {
        return disableInThirdPerson;
    }

    public static void setDisableInThirdPerson(boolean state) {
        disableInThirdPerson = state;
        save();
    }

    public static void toggleDisableInThirdPerson() {
        setDisableInThirdPerson(!disableInThirdPerson);
    }

    public static double getBaseSensitivity() {
        return baseSensitivity;
    }

    public static void setBaseSensitivity(double sensitivity) {
        baseSensitivity = clamp(sensitivity, 0.1D, 1.0D);
        save();
    }

    public static void markGuiOpen() {
        resetMouseAfterGui = true;
    }

    public static boolean consumeMouseResetAfterGui() {
        boolean reset = resetMouseAfterGui;
        resetMouseAfterGui = false;
        return reset;
    }

    private static void load() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
            enabled = parseBoolean(properties.getProperty("enabled"), enabled);
            smoothingFactor = clamp(parseDouble(properties.getProperty("smoothingFactor"), smoothingFactor), 0.01D, 0.15D);
            disableInThirdPerson = parseBoolean(properties.getProperty("disableInThirdPerson"), disableInThirdPerson);
            baseSensitivity = clamp(parseDouble(properties.getProperty("baseSensitivity"), baseSensitivity), 0.1D, 1.0D);
        } catch (IOException ignored) {
            save();
        }
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("smoothingFactor", Double.toString(smoothingFactor));
        properties.setProperty("disableInThirdPerson", Boolean.toString(disableInThirdPerson));
        properties.setProperty("baseSensitivity", Double.toString(baseSensitivity));

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream output = Files.newOutputStream(CONFIG_PATH)) {
                properties.store(output, "Smooth Camera Movement");
            }
        } catch (IOException ignored) {
        }
    }

    private static boolean parseBoolean(String value, boolean fallback) {
        if (value == null) {
            return fallback;
        }
        return Boolean.parseBoolean(value);
    }

    private static double parseDouble(String value, double fallback) {
        if (value == null) {
            return fallback;
        }

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
