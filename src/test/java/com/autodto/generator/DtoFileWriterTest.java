package com.autodto.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.autodto.annotation.DtoType;
import com.autodto.config.AutoDtoConfig;
import com.autodto.config.DtoOutputResolver;
import com.autodto.definition.DtoDefinition;
import com.autodto.definition.FieldDefinition;

class DtoFileWriterTest {

	@TempDir
	Path tempDir;

	@Test
	void writesDtoByReplacingModelFolder() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(AutoDtoConfig.defaults()));
		Path sourceFile = tempDir.resolve("src/main/java/com/foo/model/Abac.java");
		Files.createDirectories(sourceFile.getParent());
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.POJO,
				List.of(new FieldDefinition("id", "Long")));

		Path written = writer.write(sourceFile, definition);

		Path expectedPath = tempDir.resolve("src/main/java/com/foo/dto/AbacDTO.java");
		assertEquals(expectedPath, written);
		assertTrue(Files.exists(expectedPath));
		assertEquals("""
				package com.foo.dto;

				public class AbacDTO {

					private Long id;

					public AbacDTO() {
					}

					public AbacDTO(Long id) {
						this.id = id;
					}

					public Long getId() {
						return id;
					}

					public void setId(Long id) {
						this.id = id;
					}
				}
				""", Files.readString(expectedPath));
	}

	@Test
	void writesDtoInSiblingDtoFolderForLooseFile() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(AutoDtoConfig.defaults()));
		Path sourceFile = tempDir.resolve("abc.java");
		Files.writeString(sourceFile, "class abc {}");
		DtoDefinition definition = new DtoDefinition("", "abc", DtoType.RECORD, List.of(new FieldDefinition("id", "Long")));

		Path written = writer.write(sourceFile, definition);

		Path expectedPath = tempDir.resolve("dto/abcDTO.java");
		assertEquals(expectedPath, written);
		assertEquals("""
				package dto;

				public record abcDTO(Long id) {
				}
				""", Files.readString(expectedPath));
	}

	@Test
	void usesConfiguredTargetPackageUnderInferredSourceRoot() throws Exception {
		AutoDtoConfig config = new AutoDtoConfig("com.custom.dto");
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(config));
		Path sourceFile = tempDir.resolve("src/main/java/com/foo/model/Abac.java");
		Files.createDirectories(sourceFile.getParent());
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.RECORD,
				List.of(new FieldDefinition("id", "Long")));

		Path written = writer.write(sourceFile, definition);

		Path expectedPath = tempDir.resolve("src/main/java/com/custom/dto/AbacDTO.java");
		assertEquals(expectedPath, written);
	}

	@Test
	void usesCustomDtoName() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(AutoDtoConfig.defaults()));
		Path sourceFile = tempDir.resolve("src/main/java/com/foo/model/Abac.java");
		Files.createDirectories(sourceFile.getParent());
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.RECORD, List.of(), "AbacCustom");

		Path written = writer.write(sourceFile, definition);

		assertEquals(tempDir.resolve("src/main/java/com/foo/dto/AbacCustom.java"), written);
	}

	@Test
	void overwritesExistingFileWhenContentChanges() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(AutoDtoConfig.defaults()));
		Path sourceFile = tempDir.resolve("src/main/java/com/foo/model/Abac.java");
		Files.createDirectories(sourceFile.getParent());
		Path output = tempDir.resolve("src/main/java/com/foo/dto/AbacDTO.java");
		Files.createDirectories(output.getParent());
		Files.writeString(output, "old content");

		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.RECORD, List.of());
		writer.write(sourceFile, definition);

		assertEquals("""
				package com.foo.dto;

				public record AbacDTO() {
				}
				""", Files.readString(output));
	}
}
