package com.autodto.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutoDtoConfigTest {

	@TempDir
	Path tempDir;

	@Test
	void defaultsWhenNoConfigExists() {
		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("", config.targetPackage());
		assertFalse(config.hasTargetPackage());
	}

	@Test
	void readsPackageFromApplicationProperties() throws Exception {
		Files.writeString(tempDir.resolve("application.properties"), "autodto.package=com.app.dto\n");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("com.app.dto", config.targetPackage());
		assertTrue(config.hasTargetPackage());
	}

	@Test
	void readsPackageFromApplicationYaml() throws Exception {
		Files.writeString(tempDir.resolve("application.yml"), """
				spring:
				  application:
				    name: demo
				autodto:
				  package: com.app.dto
				""");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("com.app.dto", config.targetPackage());
	}

	@Test
	void readsFlatPackageFromApplicationYaml() throws Exception {
		Files.writeString(tempDir.resolve("application.yaml"), "autodto.package: com.flat.dto\n");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("com.flat.dto", config.targetPackage());
	}

	@Test
	void blankValueFallsBackToDefault() throws Exception {
		Files.writeString(tempDir.resolve("application.properties"), "autodto.package=\n");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertFalse(config.hasTargetPackage());
	}

	@Test
	void parsesQuotedYamlValue() {
		String value = AutoDtoConfig.readFromYamlLines(List.of("autodto:", "  package: \"com.quoted.dto\""));

		assertEquals("com.quoted.dto", value);
	}
}
