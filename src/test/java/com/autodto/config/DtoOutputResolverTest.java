package com.autodto.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.autodto.annotation.DtoType;
import com.autodto.model.DtoDefinition;

class DtoOutputResolverTest {

	@Test
	void mapsEntityPackageToDtoPackageByDefault() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("com.entity", "Abc");

		assertEquals("com.dto", output.targetPackageName());
		assertEquals("AbcDTO", output.dtoClassName());
		assertEquals(Path.of("/project/src/main/java/com/dto/AbcDTO.java").normalize(), output.outputFile());
	}

	@Test
	void replacesOnlyConfiguredSourceSegmentInNestedPackage() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("com.myapp.entity.user", "User");

		assertEquals("com.myapp.dto.user", output.targetPackageName());
		assertEquals(Path.of("/project/src/main/java/com/myapp/dto/user/UserDTO.java").normalize(), output.outputFile());
	}

	@Test
	void appendsTargetSegmentWhenSourceSegmentIsMissing() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());

		DtoOutput output = resolver.resolve("com.myapp.user", "User");

		assertEquals("com.myapp.user.dto", output.targetPackageName());
	}

	@Test
	void usesConfiguredOutputDirectoryAndSegments() {
		AutoDtoConfig config = new AutoDtoConfig("generated/src/java", "model", "transport");
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), config);

		DtoOutput output = resolver.resolve("com.app.model", "Invoice");

		assertEquals("com.app.transport", output.targetPackageName());
		assertEquals(Path.of("/project/generated/src/java/com/app/transport/InvoiceDTO.java").normalize(),
				output.outputFile());
	}

	@Test
	void resolvesFromDtoDefinition() {
		DtoOutputResolver resolver = new DtoOutputResolver(Path.of("/project"), AutoDtoConfig.defaults());
		DtoDefinition definition = new DtoDefinition("com.entity", "Abc", DtoType.POJO, java.util.List.of());

		DtoOutput output = resolver.resolve(definition);

		assertEquals("com.dto", output.targetPackageName());
		assertEquals(Path.of("/project/src/main/java/com/dto/AbcDTO.java").normalize(), output.outputFile());
	}
}
