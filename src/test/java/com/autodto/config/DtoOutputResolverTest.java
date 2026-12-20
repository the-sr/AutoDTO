package com.autodto.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.autodto.annotation.DtoType;
import com.autodto.definition.DtoDefinition;

class DtoOutputResolverTest {

	@Test
	void replacesModelSegmentWithDto() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("com.foo.model", "Abac");

		assertEquals("com.foo.dto", output.targetPackageName());
		assertEquals("AbacDTO", output.dtoClassName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/AbacDTO.java").normalize(), output.outputFile());
	}

	@Test
	void replacesNestedModelSegment() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("com.foo.model.user", "Abac");

		assertEquals("com.foo.dto.user", output.targetPackageName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/user/AbacDTO.java").normalize(), output.outputFile());
	}

	@Test
	void appendsDtoWhenNoModelSegmentExists() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("com.foo", "Abc");

		assertEquals("com.foo.dto", output.targetPackageName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/AbcDTO.java").normalize(), output.outputFile());
	}

	@Test
	void handlesDefaultPackage() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("", "Abc");

		assertEquals("dto", output.targetPackageName());
		assertEquals(Path.of("/project/src/main/java/dto/AbcDTO.java").normalize(), output.outputFile());
	}

	@Test
	void configuredPackageOverridesDerivedPackage() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), new AutoDtoConfig("com.custom.dto"));

		DtoOutput output = resolver.resolve("com.foo.model", "Abac");

		assertEquals("com.custom.dto", output.targetPackageName());
		assertEquals(Path.of("/project/src/main/java/com/custom/dto/AbacDTO.java").normalize(), output.outputFile());
	}

	@Test
	void usesCustomDtoName() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("com.foo.model", "Abac", "AbacCustomDTO");

		assertEquals("AbacCustomDTO", output.dtoClassName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/AbacCustomDTO.java").normalize(), output.outputFile());
	}

	@Test
	void resolvesFromDtoDefinition() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());
		DtoDefinition definition = new DtoDefinition("com.foo.model", "Abac", DtoType.POJO, java.util.List.of(),
				"AbacCustomDTO");

		DtoOutput output = resolver.resolve(definition);

		assertEquals("com.foo.dto", output.targetPackageName());
		assertEquals("AbacCustomDTO", output.dtoClassName());
		assertEquals(Path.of("/project/src/main/java/com/foo/dto/AbacCustomDTO.java").normalize(), output.outputFile());
	}
}
