package com.sdet.framework.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader - Loads and provides access to config.properties.
 *
 * Singleton pattern: properties file loaded once, reused across all tests.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;
    private static final String CONFIG_PATH = "config/config.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        properties = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            properties.load(fis);
            log.info("Config loaded from: {}", CONFIG_PATH);
        } catch (IOException e) {
            log.error("Failed to load config file: {}", CONFIG_PATH, e);
            throw new RuntimeException("Config file not found: " + CONFIG_PATH, e);
        }
    }

    public static String getProperty(String key) {
    // System property (-D flag) overrides config file
    String sysProp = System.getProperty(key);
    if (sysProp != null) return sysProp.trim();
    String value = properties.getProperty(key);
    if (value == null) {
        throw new RuntimeException("Property not found: '" + key + "' in " + CONFIG_PATH);
    }
    return value.trim();
}

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }
}
