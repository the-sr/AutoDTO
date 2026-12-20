package com.autodto.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.autodto.annotation.DtoType;
import com.autodto.definition.DtoDefinition;
import com.autodto.definition.FieldDefinition;

class DtoGeneratorTest {

	private final DtoGenerator generator = new DtoGenerator();

	@Test
	void generatesPojoDto() {
		DtoDefinition definition = new DtoDefinition("com.example.demo", "User", DtoType.POJO,
				List.of(new FieldDefinition("id", "Long"), new FieldDefinition("name", "String"),
						new FieldDefinition("active", "boolean")));

		String source = generator.generate(definition);

		String expected = """
				package com.example.demo;

				public class UserDTO {

					private Long id;
					private String name;
					private boolean active;

					public UserDTO() {
					}

					public UserDTO(Long id, String name, boolean active) {
						this.id = id;
						this.name = name;
						this.active = active;
					}

					public Long getId() {
						return id;
					}

					public void setId(Long id) {
						this.id = id;
					}

					public String getName() {
						return name;
					}

					public void setName(String name) {
						this.name = name;
					}

					public boolean isActive() {
						return active;
					}

					public void setActive(boolean active) {
						this.active = active;
					}
				}
				""";

		assertEquals(expected, source);
	}

	@Test
	void generatesRecordDto() {
		DtoDefinition definition = new DtoDefinition("com.example.demo", "User", DtoType.RECORD,
				List.of(new FieldDefinition("id", "Long"), new FieldDefinition("name", "String")));

		String source = generator.generate(definition);

		String expected = """
				package com.example.demo;

				public record UserDTO(Long id, String name) {
				}
				""";

		assertEquals(expected, source);
	}

	@Test
	void generatesProjectionDtoAsImmutableClass() {
		DtoDefinition definition = new DtoDefinition("com.example.demo", "User", DtoType.PROJECTION,
				List.of(new FieldDefinition("id", "Long"), new FieldDefinition("name", "String")));

		String source = generator.generate(definition);

		String expected = """
				package com.example.demo;

				public final class UserDTO {

					private final Long id;
					private final String name;

					public UserDTO(Long id, String name) {
						this.id = id;
						this.name = name;
					}

					public Long getId() {
						return id;
					}

					public String getName() {
						return name;
					}
				}
				""";

		assertEquals(expected, source);
	}

	@Test
	void omitsPackageLineForDefaultPackage() {
		DtoDefinition definition = new DtoDefinition("", "User", DtoType.RECORD, List.of());

		String source = generator.generate(definition);

		String expected = """
				public record UserDTO() {
				}
				""";

		assertEquals(expected, source);
	}
}
