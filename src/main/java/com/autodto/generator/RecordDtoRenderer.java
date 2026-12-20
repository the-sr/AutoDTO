package com.autodto.generator;

import java.util.StringJoiner;

import com.autodto.definition.DtoDefinition;
import com.autodto.definition.FieldDefinition;

class RecordDtoRenderer extends AbstractDtoRenderer {

	@Override
	public String render(DtoDefinition definition) {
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
}
