package com.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader — Utility class that loads config.properties once
 * using a static block. All test classes access config values
 * through this single shared instance (no repeated file reads).
 *
 * Usage:
 *   String url    = ConfigReader.get("base.url");
 *   String user   = ConfigReader.get("standard.user");
 *   int    wait   = ConfigReader.getInt("explicit.wait");
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();

    // ─────────────────────────────────────────────────────────────
    // Static block: runs ONCE when the class is first loaded.
    // Loads src/test/resources/config.properties into memory.
    // ─────────────────────────────────────────────────────────────
    static {
        String configPath = "src/test/resources/config.properties";
        try (FileInputStream fis = new FileInputStream(configPath)) {
            properties.load(fis);
            log.info("config.properties loaded successfully from: {}", configPath);
        } catch (IOException e) {
            log.error("FAILED to load config.properties from: {}", configPath);
            throw new RuntimeException("Could not load config.properties. " +
                    "Ensure the file exists at: " + configPath, e);
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Private constructor — prevents instantiation.
    // This is a pure static utility class.
    // ─────────────────────────────────────────────────────────────
    private ConfigReader() {
        throw new UnsupportedOperationException(
                "ConfigReader is a static utility class and cannot be instantiated.");
    }

    /**
     * Returns the String value for the given property key.
     *
     * @param key  property key from config.properties
     * @return     trimmed String value
     * @throws RuntimeException if key is missing or blank
     */
    public static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            log.error("Property '{}' not found or empty in config.properties", key);
            throw new RuntimeException("Missing property in config.properties: " + key);
        }
        log.debug("Config read → {} = {}", key, value.trim());
        return value.trim();
    }

    /**
     * Returns the int value for the given property key.
     * Useful for timeouts: ConfigReader.getInt("explicit.wait")
     *
     * @param key  property key from config.properties
     * @return     parsed int value
     * @throws RuntimeException if key is missing or not a valid integer
     */
    public static int getInt(String key) {
        String value = get(key); // reuses null/blank check above
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.error("Property '{}' = '{}' is not a valid integer", key, value);
            throw new RuntimeException(
                    "Property '" + key + "' must be an integer. Found: " + value, e);
        }
    }

    /**
     * Returns the boolean value for the given property key.
     * Accepts "true" / "false" (case-insensitive).
     *
     * @param key  property key from config.properties
     * @return     parsed boolean value
     */
    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
