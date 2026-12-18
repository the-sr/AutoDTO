package com.autodto.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutoDtoConfigTest {

	@TempDir
	Path tempDir;

	@Test
	void loadsDefaultsWhenPropertiesFileIsMissing() {
		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("src/main/java", config.outputDirectory());
		assertEquals("entity", config.sourcePackageSegment());
		assertEquals("dto", config.targetPackageSegment());
	}

	@Test
	void loadsValuesFromPropertiesFile() throws Exception {
		Files.writeString(tempDir.resolve("autodto.properties"), """
				autodto.output.dir=generated/src/main/java
				autodto.source.package.segment=model
				autodto.target.package.segment=transport
				""");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("generated/src/main/java", config.outputDirectory());
		assertEquals("model", config.sourcePackageSegment());
		assertEquals("transport", config.targetPackageSegment());
	}

	@Test
	void fallsBackToDefaultsForBlankValues() throws Exception {
		Files.writeString(tempDir.resolve("autodto.properties"), """
				autodto.output.dir=
				autodto.source.package.segment=   
				autodto.target.package.segment=dto
				""");

		AutoDtoConfig config = AutoDtoConfig.load(tempDir);

		assertEquals("src/main/java", config.outputDirectory());
		assertEquals("entity", config.sourcePackageSegment());
		assertEquals("dto", config.targetPackageSegment());
	}
}
