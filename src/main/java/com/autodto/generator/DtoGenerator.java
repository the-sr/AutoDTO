package com.autodto.generator;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import com.autodto.annotation.DtoType;
import com.autodto.definition.DtoDefinition;

/**
 * Generates Java DTO source code by delegating to a type-specific renderer.
 */
public class DtoGenerator {

	private final Map<DtoType, DtoRenderer> renderers;

	public DtoGenerator() {
		this(defaultRenderers());
	}

	DtoGenerator(Map<DtoType, DtoRenderer> renderers) {
		this.renderers = new EnumMap<>(Objects.requireNonNull(renderers, "renderers must not be null"));
	}

	public String generate(DtoDefinition definition) {
		Objects.requireNonNull(definition, "definition must not be null");
		DtoRenderer renderer = renderers.get(definition.type());
		if (renderer == null) {
			throw new IllegalArgumentException("No renderer registered for DTO type: " + definition.type());
		}
		return renderer.render(definition);
	}

	private static Map<DtoType, DtoRenderer> defaultRenderers() {
		Map<DtoType, DtoRenderer> renderers = new EnumMap<>(DtoType.class);
		renderers.put(DtoType.POJO, new PojoDtoRenderer());
		renderers.put(DtoType.RECORD, new RecordDtoRenderer());
		renderers.put(DtoType.PROJECTION, new ProjectionDtoRenderer());
		return renderers;
	}
}
