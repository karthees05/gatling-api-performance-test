package com.karthee.performance.config;

public enum LoadProfile {
  FIXED("fixed"),
  RAMP_UP("ramp-up"),
  SPIKE("spike"),
  PEAK("peak");

  private final String value;

  LoadProfile(String value) {
    this.value = value;
  }

  public static LoadProfile from(String rawValue) {
    String normalized =
        rawValue == null
            ? FIXED.value
            : rawValue.trim().toLowerCase().replace('_', '-').replace(' ', '-');
    for (LoadProfile profile : values()) {
      if (profile.value.equals(normalized)) {
        return profile;
      }
    }

    throw new IllegalArgumentException(
        "Unsupported loadProfile '"
            + rawValue
            + "'. Supported values: fixed, ramp-up, spike, peak.");
  }
}
