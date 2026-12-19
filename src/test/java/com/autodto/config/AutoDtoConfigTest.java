package com.autodto.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutoDtoConfigTest {

	@TempDir
	Path tempDir;

	@Test
	void defaultsWhenNoPropertiesFileExists() {
		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("", config.targetPackage());
		assertFalse(config.hasTargetPackage());
	}

	@Test
	void readsAutodtoPackageFromAutodtoProperties() throws Exception {
		Files.writeString(tempDir.resolve("autodto.properties"), "autodto.package = com.example.custom.dto\n");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("com.example.custom.dto", config.targetPackage());
		assertTrue(config.hasTargetPackage());
	}

	@Test
	void readsAutodtoPackageFromApplicationProperties() throws Exception {
		Files.writeString(tempDir.resolve("application.properties"), "autodto.package=com.app.dto\n");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("com.app.dto", config.targetPackage());
	}

	@Test
	void blankValueFallsBackToDerivedPackage() throws Exception {
		Files.writeString(tempDir.resolve("autodto.properties"), "autodto.package=\n");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertFalse(config.hasTargetPackage());
	}
}
