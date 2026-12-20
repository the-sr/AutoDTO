package com.autodto.definition;

import java.util.Objects;

/**
 * Describes a field to include in a generated DTO.
 */
public record FieldDefinition(String name, String typeName) {

	public FieldDefinition {
		Objects.requireNonNull(name, "name must not be null");
		Objects.requireNonNull(typeName, "typeName must not be null");
		if (name.isBlank()) {
			throw new IllegalArgumentException("name must not be blank");
		}
		if (typeName.isBlank()) {
			throw new IllegalArgumentException("typeName must not be blank");
		}
	}
}
