package com.autodto.generator;

import java.util.StringJoiner;

import com.autodto.model.DtoDefinition;
import com.autodto.model.FieldDefinition;

/**
 * Generates Java DTO source code from a {@link DtoDefinition}.
 */
public class DtoGenerator {

	public String generate(DtoDefinition definition) {
		return switch (definition.type()) {
		case POJO -> generatePojo(definition);
		case RECORD -> generateRecord(definition);
		case PROJECTION -> generateProjection(definition);
		};
	}

	private String generatePojo(DtoDefinition definition) {
		StringBuilder out = new StringBuilder();
		appendHeader(out, definition);

		out.append("public class ").append(definition.dtoClassName()).append(" {\n\n");

		for (FieldDefinition field : definition.fields()) {
			out.append("\tprivate ").append(field.typeName()).append(' ').append(field.name()).append(";\n");
		}
		if (!definition.fields().isEmpty()) {
			out.append('\n');
		}

		out.append("\tpublic ").append(definition.dtoClassName()).append("() {\n");
		out.append("\t}\n");

		if (!definition.fields().isEmpty()) {
			out.append('\n');
			out.append("\tpublic ").append(definition.dtoClassName()).append('(');
			StringJoiner params = new StringJoiner(", ");
			for (FieldDefinition field : definition.fields()) {
				params.add(field.typeName() + " " + field.name());
			}
			out.append(params).append(") {\n");
			for (FieldDefinition field : definition.fields()) {
				out.append("\t\tthis.").append(field.name()).append(" = ").append(field.name()).append(";\n");
			}
			out.append("\t}\n");
		}

		for (FieldDefinition field : definition.fields()) {
			out.append('\n');
			out.append("\tpublic ").append(field.typeName()).append(' ').append(accessorName(field)).append("() {\n");
			out.append("\t\treturn ").append(field.name()).append(";\n");
			out.append("\t}\n");
			out.append('\n');
			out.append("\tpublic void ").append(mutatorName(field)).append('(').append(field.typeName()).append(' ')
					.append(field.name()).append(") {\n");
			out.append("\t\tthis.").append(field.name()).append(" = ").append(field.name()).append(";\n");
			out.append("\t}\n");
		}

		out.append("}\n");
		return out.toString();
	}

	private String generateRecord(DtoDefinition definition) {
		StringBuilder out = new StringBuilder();
		appendHeader(out, definition);

		out.append("public record ").append(definition.dtoClassName()).append('(');
		StringJoiner components = new StringJoiner(", ");
		for (FieldDefinition field : definition.fields()) {
			components.add(field.typeName() + " " + field.name());
		}
		out.append(components).append(") {\n");
		out.append("}\n");
		return out.toString();
	}

	private String generateProjection(DtoDefinition definition) {
		// A projection is generated as an immutable read-only DTO.
		StringBuilder out = new StringBuilder();
		appendHeader(out, definition);

		out.append("public final class ").append(definition.dtoClassName()).append(" {\n\n");

		for (FieldDefinition field : definition.fields()) {
			out.append("\tprivate final ").append(field.typeName()).append(' ').append(field.name()).append(";\n");
		}
		if (!definition.fields().isEmpty()) {
			out.append('\n');
		}

		out.append("\tpublic ").append(definition.dtoClassName()).append('(');
		StringJoiner params = new StringJoiner(", ");
		for (FieldDefinition field : definition.fields()) {
			params.add(field.typeName() + " " + field.name());
		}
		out.append(params).append(") {\n");
		for (FieldDefinition field : definition.fields()) {
			out.append("\t\tthis.").append(field.name()).append(" = ").append(field.name()).append(";\n");
		}
		out.append("\t}\n");

		for (FieldDefinition field : definition.fields()) {
			out.append('\n');
			out.append("\tpublic ").append(field.typeName()).append(' ').append(accessorName(field)).append("() {\n");
			out.append("\t\treturn ").append(field.name()).append(";\n");
			out.append("\t}\n");
		}

		out.append("}\n");
		return out.toString();
	}

	private void appendHeader(StringBuilder out, DtoDefinition definition) {
		if (definition.packageName() != null && !definition.packageName().isBlank()) {
			out.append("package ").append(definition.packageName()).append(";\n\n");
		}
	}

	private String accessorName(FieldDefinition field) {
		if ("boolean".equals(field.typeName())) {
			return "is" + capitalize(field.name());
		}
		return "get" + capitalize(field.name());
	}

	private String mutatorName(FieldDefinition field) {
		return "set" + capitalize(field.name());
	}

	private String capitalize(String name) {
		if (name.isEmpty()) {
			return name;
		}
		return Character.toUpperCase(name.charAt(0)) + name.substring(1);
	}
}
