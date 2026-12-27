package com.autodto.generator;

import com.autodto.definition.DtoDefinition;

/**
 * Renders a DTO definition into Java source code.
 */
public interface DtoRenderer {

	String render(DtoDefinition definition);
}
