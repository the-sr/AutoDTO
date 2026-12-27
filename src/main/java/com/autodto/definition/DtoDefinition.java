package com.autodto.definition;

import java.util.List;
import java.util.Objects;

import com.autodto.annotation.DtoType;

/**
 * Describes a DTO to generate.
 */
public record DtoDefinition(String packageName, String sourceClassName, DtoType type, List<FieldDefinition> fields,
		String dtoName) {

	public DtoDefinition {
		Objects.requireNonNull(packageName, "packageName must not be null");
		Objects.requireNonNull(sourceClassName, "sourceClassName must not be null");
		Objects.requireNonNull(type, "type must not be null");
		Objects.requireNonNull(fields, "fields must not be null");
		if (sourceClassName.isBlank()) {
			throw new IllegalArgumentException("sourceClassName must not be blank");
		}
		fields = List.copyOf(fields);
		dtoName = (dtoName == null || dtoName.isBlank()) ? sourceClassName + "DTO" : dtoName.trim();
	}

	public DtoDefinition(String packageName, String sourceClassName, DtoType type, List<FieldDefinition> fields) {
		this(packageName, sourceClassName, type, fields, "");
	}

	public String dtoClassName() {
		return dtoName;
	}
}
