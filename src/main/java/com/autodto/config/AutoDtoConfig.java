package com.autodto.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

/**
 * Minimal AutoDTO configuration.
 *
 * <p>Only one optional property is supported: {@code autodto.package}. It can
 * be placed in either {@code autodto.properties} or {@code application.properties}
 * in the project root. When absent, DTO packages are derived from source paths.
 */
public record AutoDtoConfig(String targetPackage) {

	public static final String AUTO_DTO_PROPERTIES = "autodto.properties";
	public static final String APPLICATION_PROPERTIES = "application.properties";
	public static final String PACKAGE_KEY = "autodto.package";

	public AutoDtoConfig {
		Objects.requireNonNull(targetPackage, "targetPackage must not be null");
		targetPackage = targetPackage.trim();
	}

	public static AutoDtoConfig defaults() {
		return new AutoDtoConfig("");
	}

	public static AutoDtoConfig load(Path projectRoot) {
		Objects.requireNonNull(projectRoot, "projectRoot must not be null");

		String value = readProperty(projectRoot.resolve(AUTO_DTO_PROPERTIES));
		if (value == null) {
			value = readProperty(projectRoot.resolve(APPLICATION_PROPERTIES));
		}
		return new AutoDtoConfig(value == null ? "" : value);
	}

	public boolean hasTargetPackage() {
		return !targetPackage.isEmpty();
	}

	private static String readProperty(Path propertiesFile) {
		if (!Files.isRegularFile(propertiesFile)) {
			return null;
		}

		Properties properties = new Properties();
		try (InputStream in = Files.newInputStream(propertiesFile)) {
			properties.load(in);
		} catch (IOException e) {
			throw new IllegalStateException("Failed to read AutoDTO config: " + propertiesFile, e);
		}

		String value = properties.getProperty(PACKAGE_KEY);
		return (value == null || value.isBlank()) ? null : value.trim();
	}
}
