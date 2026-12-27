package com.autodto.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

/**
 * Reads AutoDTO configuration from the consumer project's root config files.
 *
 * <p>Supported key: {@code autodto.package}. If set, generated DTOs use that
 * package. If missing, package is derived from the source class location.
 */
public record AutoDtoConfig(String targetPackage) {

	public static final String PACKAGE_KEY = "autodto.package";

	private static final List<String> CONFIG_FILES = List.of(
			"application.properties",
			"application.yml",
			"application.yaml");

	public AutoDtoConfig {
		Objects.requireNonNull(targetPackage, "targetPackage must not be null");
		targetPackage = targetPackage.trim();
	}

	public static AutoDtoConfig defaults() {
		return new AutoDtoConfig("");
	}

	public static AutoDtoConfig load(Path projectRoot) {
		Objects.requireNonNull(projectRoot, "projectRoot must not be null");

		for (String fileName : CONFIG_FILES) {
			String value = readPackage(projectRoot.resolve(fileName));
			if (value != null && !value.isBlank()) {
				return new AutoDtoConfig(value.trim());
			}
		}
		return defaults();
	}

	public boolean hasTargetPackage() {
		return !targetPackage.isEmpty();
	}

	private static String readPackage(Path file) {
		if (!Files.isRegularFile(file)) {
			return null;
		}
		String name = file.getFileName().toString().toLowerCase();
		try {
			if (name.endsWith(".properties")) {
				return readFromProperties(file);
			}
			if (name.endsWith(".yml") || name.endsWith(".yaml")) {
				return readFromYaml(file);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Failed to read AutoDTO config: " + file, e);
		}
		return null;
	}

	private static String readFromProperties(Path file) throws IOException {
		Properties properties = new Properties();
		try (InputStream in = Files.newInputStream(file)) {
			properties.load(in);
		}
		String value = properties.getProperty(PACKAGE_KEY);
		return (value == null || value.isBlank()) ? null : value.trim();
	}

	static String readFromYaml(Path file) throws IOException {
		List<String> lines = Files.readAllLines(file);
		return readFromYamlLines(lines);
	}

	static String readFromYamlLines(List<String> lines) {
		// Supports:
		// 1) autodto.package: com.example.dto
		// 2) autodto:\n  package: com.example.dto
		String nestedValue = null;
		boolean inAutodtoBlock = false;
		int autodtoIndent = -1;

		for (String rawLine : lines) {
			String line = stripYamlComment(rawLine);
			if (line.isBlank()) {
				continue;
			}
			int indent = indentation(line);
			String trimmed = line.trim();

			if (trimmed.startsWith("autodto.package:")) {
				String value = trimmed.substring("autodto.package:".length()).trim();
				return cleanYamlValue(value);
			}

			if (trimmed.equals("autodto:")) {
				inAutodtoBlock = true;
				autodtoIndent = indent;
				continue;
			}

			if (inAutodtoBlock) {
				if (indent <= autodtoIndent && !trimmed.startsWith("-")) {
					inAutodtoBlock = false;
					autodtoIndent = -1;
				} else if (trimmed.startsWith("package:")) {
					String value = trimmed.substring("package:".length()).trim();
					nestedValue = cleanYamlValue(value);
					// keep scanning in case a flat key appears later? flat key handled above
				}
			}
		}
		return nestedValue;
	}

	private static String cleanYamlValue(String value) {
		if (value == null) {
			return null;
		}
		String v = value.trim();
		if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'"))) {
			v = v.substring(1, v.length() - 1).trim();
		}
		return v.isEmpty() ? null : v;
	}

	private static String stripYamlComment(String line) {
		boolean inSingle = false;
		boolean inDouble = false;
		for (int i = 0; i < line.length(); i++) {
			char c = line.charAt(i);
			if (c == '\'' && !inDouble) {
				inSingle = !inSingle;
			} else if (c == '"' && !inSingle) {
				inDouble = !inDouble;
			} else if (c == '#' && !inSingle && !inDouble) {
				return line.substring(0, i);
			}
		}
		return line;
	}

	private static int indentation(String line) {
		int count = 0;
		for (int i = 0; i < line.length(); i++) {
			if (line.charAt(i) == ' ') {
				count++;
			} else if (line.charAt(i) == '\t') {
				count += 2;
			} else {
				break;
			}
		}
		return count;
	}
}
