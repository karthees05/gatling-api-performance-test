package com.karthee.performance.config;

import java.time.Duration;

public final class TestConfiguration {

  private final EnvironmentConfig environment;
  private final LoadProfile loadProfile;
  private final int users;
  private final Duration duration;

  private TestConfiguration(
      EnvironmentConfig environment, LoadProfile loadProfile, int users, Duration duration) {
    this.environment = environment;
    this.loadProfile = loadProfile;
    this.users = users;
    this.duration = duration;
  }

  public static TestConfiguration load() {
    EnvironmentConfig environment = EnvironmentConfig.load();
    LoadProfile loadProfile = LoadProfile.from(System.getProperty("loadProfile", "fixed"));
    int users = positiveInt("users", 10);
    int durationSeconds = positiveInt("durationSeconds", 60);

    return new TestConfiguration(environment, loadProfile, users, Duration.ofSeconds(durationSeconds));
  }

  public EnvironmentConfig environment() {
    return environment;
  }

  public LoadProfile loadProfile() {
    return loadProfile;
  }

  public int users() {
    return users;
  }

  public Duration duration() {
    return duration;
  }

  private static int positiveInt(String propertyName, int defaultValue) {
    String rawValue = System.getProperty(propertyName);
    if (rawValue == null || rawValue.isBlank()) {
      return defaultValue;
    }

    int value;
    try {
      value = Integer.parseInt(rawValue.trim());
    } catch (NumberFormatException exception) {
      throw new IllegalArgumentException(propertyName + " must be a whole number.", exception);
    }

    if (value <= 0) {
      throw new IllegalArgumentException(propertyName + " must be greater than zero.");
    }
    return value;
  }
}
