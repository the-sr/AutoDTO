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
	void writesDtoToModelToDtoLocationByDefault() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(tempDir, AutoDtoConfig.defaults()));
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.POJO,
				List.of(new FieldDefinition("id", "Long")));

		Path written = writer.write(definition);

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
	void writesDtoBesideSourceWhenSourceHasNoModelSegment() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(tempDir, AutoDtoConfig.defaults()));
		DtoDefinition definition = new DtoDefinition("com.foo", "Abc", DtoType.RECORD,
				List.of(new FieldDefinition("id", "Long")));

		Path written = writer.write(definition);

		Path expectedPath = tempDir.resolve("src/main/java/com/foo/dto/AbcDTO.java");
		assertEquals(expectedPath, written);
		assertEquals("""
				package com.foo.dto;

				public record AbcDTO(Long id) {
				}
				""", Files.readString(expectedPath));
	}

	@Test
	void usesConfiguredTargetPackage() throws Exception {
		AutoDtoConfig config = new AutoDtoConfig("com.custom.dto");
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(tempDir, config));
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.RECORD,
				List.of(new FieldDefinition("id", "Long")));

		Path written = writer.write(definition);

		Path expectedPath = tempDir.resolve("src/main/java/com/custom/dto/AbacDTO.java");
		assertEquals(expectedPath, written);
		assertEquals("""
				package com.custom.dto;

				public record AbacDTO(Long id) {
				}
				""", Files.readString(expectedPath));
	}

	@Test
	void usesCustomDtoName() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(tempDir, AutoDtoConfig.defaults()));
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.RECORD, List.of(), "AbacCustom");

		Path written = writer.write(definition);

		Path expectedPath = tempDir.resolve("src/main/java/com/foo/dto/AbacCustom.java");
		assertEquals(expectedPath, written);
		assertEquals("""
				package com.foo.dto;

				public record AbacCustom() {
				}
				""", Files.readString(expectedPath));
	}

	@Test
	void overwritesExistingFileWhenContentChanges() throws Exception {
		DtoFileWriter writer = new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(tempDir, AutoDtoConfig.defaults()));
		Path output = tempDir.resolve("src/main/java/com/foo/dto/AbacDTO.java");
		Files.createDirectories(output.getParent());
		Files.writeString(output, "old content");

		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.RECORD, List.of());
		writer.write(definition);

		assertEquals("""
				package com.foo.dto;

				public record AbacDTO() {
				}
				""", Files.readString(output));
	}
}
