package com.jarvis.app;

/** Exact name matching only; no guessed sites or executable intents from AI input. */
public final class AppOpeningPolicy {
  public static String normalize(String value) {
    return value == null ? "" : value.toLowerCase(java.util.Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
  }
  public static boolean matches(String name, String label) {
    String value = normalize(name);
    return !value.isEmpty() && value.equals(normalize(label));
  }
}