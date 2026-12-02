package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";
  private static final Pattern ENV_PATTERN = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_]*)}");

  private final Properties properties;
  private final UnaryOperator<String> envLookup;

  public AppProperties() {
    this(AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE), System::getenv);
  }

  AppProperties(final InputStream stream) {
    this(stream, System::getenv);
  }

  AppProperties(final InputStream stream, final UnaryOperator<String> envLookup) {
    this.properties = doLoad(stream);
    this.envLookup = Objects.requireNonNull(envLookup);
  }

  private static Properties doLoad(final InputStream stream) {
    Objects.requireNonNull(stream, "File not found in classpath: " + PROPERTIES_FILE);
    final Properties props = new Properties();
    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    return props;
  }

  public String get(final String key) {
    final String value = properties.getProperty(key);
    Objects.requireNonNull(value, "Property not found in " + PROPERTIES_FILE + ": " + key);
    return resolveEnvPlaceholders(value);
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }

  private String resolveEnvPlaceholders(final String value) {
    final Matcher matcher = ENV_PATTERN.matcher(value);
    if (!matcher.find()) {
      return value;
    }
    final StringBuilder resolved = new StringBuilder();
    matcher.reset();
    while (matcher.find()) {
      final String envValue = envLookup.apply(matcher.group(1));
      final String replacement = envValue != null ? envValue : matcher.group(0);
      matcher.appendReplacement(resolved, Matcher.quoteReplacement(replacement));
    }
    matcher.appendTail(resolved);
    return resolved.toString();
  }
}
