package com.autodto.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.autodto.annotation.DtoType;
import com.autodto.definition.DtoDefinition;

class DtoOutputResolverTest {

	@Test
	void replacesModelFolderWithDtoFolder() {
		DtoOutputResolver resolver = new DtoOutputResolver(AutoDtoConfig.defaults());
		Path source = Path.of("/project/src/main/java/com/foo/model/Abac.java");

		DtoOutput output = resolver.resolve(source, "com.foo.model", "Abac");

		assertEquals("com.foo.dto", output.targetPackageName());
		assertEquals("AbacDTO", output.dtoClassName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/AbacDTO.java").normalize(), output.outputFile());
	}

	@Test
	void putsDtoInSiblingDtoFolderWhenNoModelSegment() {
		DtoOutputResolver resolver = new DtoOutputResolver(AutoDtoConfig.defaults());
		Path source = Path.of("/project/some-folder/Abc.java");

		DtoOutput output = resolver.resolve(source, "", "Abc");

		assertEquals("dto", output.targetPackageName());
		assertEquals(Path.of("/project/some-folder/dto/AbcDTO.java").normalize(), output.outputFile());
	}

	@Test
	void keepsMavenLayoutAndReplacesModelSegment() {
		DtoOutputResolver resolver = new DtoOutputResolver(AutoDtoConfig.defaults());
		Path source = Path.of("/project/src/main/java/com/foo/model/Abac.java");

		DtoOutput output = resolver.resolve(source, "com.foo.model", "Abac", "AbacCustomDTO");

		assertEquals("com.foo.dto", output.targetPackageName());
		assertEquals("AbacCustomDTO", output.dtoClassName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/AbacCustomDTO.java").normalize(), output.outputFile());
	}

	@Test
	void usesConfiguredPackageUnderInferredSourceRoot() {
		DtoOutputResolver resolver = new DtoOutputResolver(new AutoDtoConfig("com.custom.dto"));
		Path source = Path.of("/project/src/main/java/com/foo/model/Abac.java");

		DtoOutput output = resolver.resolve(source, "com.foo.model", "Abac");

		assertEquals("com.custom.dto", output.targetPackageName());
		assertEquals(Path.of("/project/src/main/java/com/custom/dto/AbacDTO.java").normalize(), output.outputFile());
	}

	@Test
	void resolvesFromDtoDefinition() {
		DtoOutputResolver resolver = new DtoOutputResolver(AutoDtoConfig.defaults());
		Path source = Path.of("/project/src/main/java/com/foo/model/Abac.java");
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.POJO, java.util.List.of(),
				"AbacCustomDTO");

		DtoOutput output = resolver.resolve(source, definition);

		assertEquals("com.foo.dto", output.targetPackageName());
		assertEquals("AbacCustomDTO", output.dtoClassName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/AbacCustomDTO.java").normalize(), output.outputFile());
	}

	@Test
	void handlesLooseFolderNextToJarScenario() {
		DtoOutputResolver resolver = new DtoOutputResolver(AutoDtoConfig.defaults());
		Path source = Path.of("/tmp/demo/abc.java");

		DtoOutput output = resolver.resolve(source, "", "abc");

		assertEquals("dto", output.targetPackageName());
		assertEquals(Path.of("/tmp/demo/dto/abcDTO.java").normalize(), output.outputFile());
	}
}
