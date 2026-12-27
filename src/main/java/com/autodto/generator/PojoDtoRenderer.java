package com.autodto.generator;

import java.util.StringJoiner;

import com.autodto.definition.DtoDefinition;
import com.autodto.definition.FieldDefinition;

class PojoDtoRenderer extends AbstractDtoRenderer {

	@Override
	public String render(DtoDefinition definition) {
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
}
