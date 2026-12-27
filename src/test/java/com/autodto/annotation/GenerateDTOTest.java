package com.autodto.annotation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

class GenerateDTOTest {

	@Test
	void hasTypeTarget() {
		Target target = GenerateDTO.class.getAnnotation(Target.class);

		assertNotNull(target, "@GenerateDTO must declare @Target");
		assertArrayEquals(new ElementType[] { ElementType.TYPE }, target.value());
	}

	@Test
	void hasSourceRetention() {
		Retention retention = GenerateDTO.class.getAnnotation(Retention.class);

		assertNotNull(retention, "@GenerateDTO must declare @Retention");
		assertEquals(RetentionPolicy.SOURCE, retention.value());
	}

	@Test
	void isDocumented() {
		assertTrue(GenerateDTO.class.isAnnotationPresent(Documented.class));
	}

	@Test
	void declaresExcludeParameterWithEmptyDefault() throws Exception {
		Method exclude = GenerateDTO.class.getDeclaredMethod("exclude");

		assertEquals(String[].class, exclude.getReturnType());
		assertArrayEquals(new String[0], (String[]) exclude.getDefaultValue());
	}

	@Test
	void declaresTypeParameterWithPojoDefault() throws Exception {
		Method type = GenerateDTO.class.getDeclaredMethod("type");

		assertEquals(DtoType.class, type.getReturnType());
		assertEquals(DtoType.POJO, type.getDefaultValue());
	}

	@Test
	void supportsExpectedDtoTypes() {
		assertArrayEquals(new DtoType[] { DtoType.POJO, DtoType.RECORD, DtoType.PROJECTION }, DtoType.values());
	}

	@Test
	void declaresNameParameterWithEmptyDefault() throws Exception {
		Method name = GenerateDTO.class.getDeclaredMethod("name");

		assertEquals(String.class, name.getReturnType());
		assertEquals("", name.getDefaultValue());
	}
}
