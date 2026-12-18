package com.autodto.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

/**
 * Runtime configuration for AutoDTO.
 *
 * <p>Defaults are chosen so that a class like {@code com.entity.Abc} generates
 * {@code src/main/java/com/dto/AbcDTO.java}. Users can override these values
 * with an {@code autodto.properties} file in the project root.
 */
public record AutoDtoConfig(String outputDirectory, String sourcePackageSegment, String targetPackageSegment) {

	public static final String DEFAULT_PROPERTIES_FILE = "autodto.properties";
	public static final String OUTPUT_DIRECTORY_KEY = "autodto.output.dir";
	public static final String SOURCE_PACKAGE_SEGMENT_KEY = "autodto.source.package.segment";
	public static final String TARGET_PACKAGE_SEGMENT_KEY = "autodto.target.package.segment";

	public static final String DEFAULT_OUTPUT_DIRECTORY = "src/main/java";
	public static final String DEFAULT_SOURCE_PACKAGE_SEGMENT = "entity";
	public static final String DEFAULT_TARGET_PACKAGE_SEGMENT = "dto";

	public AutoDtoConfig {
		Objects.requireNonNull(outputDirectory, "outputDirectory must not be null");
		Objects.requireNonNull(sourcePackageSegment, "sourcePackageSegment must not be null");
		Objects.requireNonNull(targetPackageSegment, "targetPackageSegment must not be null");
		if (outputDirectory.isBlank()) {
			throw new IllegalArgumentException("outputDirectory must not be blank");
		}
		if (sourcePackageSegment.isBlank()) {
			throw new IllegalArgumentException("sourcePackageSegment must not be blank");
		}
		if (targetPackageSegment.isBlank()) {
			throw new IllegalArgumentException("targetPackageSegment must not be blank");
		}
	}

	public static AutoDtoConfig defaults() {
		return new AutoDtoConfig(DEFAULT_OUTPUT_DIRECTORY, DEFAULT_SOURCE_PACKAGE_SEGMENT, DEFAULT_TARGET_PACKAGE_SEGMENT);
	}

	public static AutoDtoConfig load(Path projectRoot) {
		Objects.requireNonNull(projectRoot, "projectRoot must not be null");
		return loadFromFile(projectRoot.resolve(DEFAULT_PROPERTIES_FILE));
	}

	public static AutoDtoConfig loadFromFile(Path propertiesFile) {
		Objects.requireNonNull(propertiesFile, "propertiesFile must not be null");
		if (!Files.isRegularFile(propertiesFile)) {
			return defaults();
		}

		Properties properties = new Properties();
		try (InputStream in = Files.newInputStream(propertiesFile)) {
			properties.load(in);
		} catch (IOException e) {
			throw new IllegalStateException("Failed to read AutoDTO configuration: " + propertiesFile, e);
		}

		String outputDirectory = valueOrDefault(properties, OUTPUT_DIRECTORY_KEY, DEFAULT_OUTPUT_DIRECTORY);
		String sourcePackageSegment = valueOrDefault(properties, SOURCE_PACKAGE_SEGMENT_KEY, DEFAULT_SOURCE_PACKAGE_SEGMENT);
		String targetPackageSegment = valueOrDefault(properties, TARGET_PACKAGE_SEGMENT_KEY, DEFAULT_TARGET_PACKAGE_SEGMENT);
		return new AutoDtoConfig(outputDirectory, sourcePackageSegment, targetPackageSegment);
	}

	private static String valueOrDefault(Properties properties, String key, String defaultValue) {
		String value = properties.getProperty(key);
		if (value == null || value.isBlank()) {
			return defaultValue;
		}
		return value.trim();
	}
}
