package com.karthee.performance.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class EnvironmentConfig {

  private static final String ENVIRONMENTS_RESOURCE = "environments.properties";
  private static final Properties ENVIRONMENT_PROPERTIES = loadProperties();

  private final String environmentName;
  private final String baseUrl;

  private EnvironmentConfig(String environmentName, String baseUrl) {
    this.environmentName = environmentName;
    this.baseUrl = baseUrl;
  }

  public static EnvironmentConfig load() {
    String environmentName = System.getProperty("env", "dev").trim().toLowerCase();
    String baseUrlOverride = System.getProperty("baseUrl");
    String baseUrl =
        baseUrlOverride != null && !baseUrlOverride.isBlank()
            ? baseUrlOverride.trim()
            : ENVIRONMENT_PROPERTIES.getProperty(environmentName + ".baseUrl");

    if (baseUrl == null || baseUrl.isBlank()) {
      throw new IllegalArgumentException(
          "No baseUrl configured for environment '" + environmentName + "'.");
    }

    return new EnvironmentConfig(environmentName, baseUrl.trim());
  }

  public String environmentName() {
    return environmentName;
  }

  public String baseUrl() {
    return baseUrl;
  }

  private static Properties loadProperties() {
    Properties properties = new Properties();
    try (InputStream inputStream =
        EnvironmentConfig.class.getClassLoader().getResourceAsStream(ENVIRONMENTS_RESOURCE)) {
      if (inputStream == null) {
        throw new IllegalStateException("Missing resource: " + ENVIRONMENTS_RESOURCE);
      }
      properties.load(inputStream);
      return properties;
    } catch (IOException exception) {
      throw new IllegalStateException("Failed to load " + ENVIRONMENTS_RESOURCE, exception);
    }
  }
}
