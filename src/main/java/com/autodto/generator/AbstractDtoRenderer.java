package com.autodto.generator;

import com.autodto.definition.DtoDefinition;
import com.autodto.definition.FieldDefinition;

abstract class AbstractDtoRenderer implements DtoRenderer {

	protected void appendHeader(StringBuilder out, DtoDefinition definition) {
		if (definition.packageName() != null && !definition.packageName().isBlank()) {
			out.append("package ").append(definition.packageName()).append(";\n\n");
		}
	}

	protected String accessorName(FieldDefinition field) {
		if ("boolean".equals(field.typeName())) {
			return "is" + capitalize(field.name());
		}
		return "get" + capitalize(field.name());
	}

	protected String mutatorName(FieldDefinition field) {
		return "set" + capitalize(field.name());
	}

	protected String capitalize(String name) {
		if (name.isEmpty()) {
			return name;
		}
		return Character.toUpperCase(name.charAt(0)) + name.substring(1);
	}
}
