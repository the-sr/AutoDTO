package com.autodto.config;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Resolved output location for a generated DTO.
 */
public record DtoOutput(String targetPackageName, String dtoClassName, Path outputFile) {

	public DtoOutput {
		Objects.requireNonNull(targetPackageName, "targetPackageName must not be null");
		Objects.requireNonNull(dtoClassName, "dtoClassName must not be null");
		Objects.requireNonNull(outputFile, "outputFile must not be null");
		if (dtoClassName.isBlank()) {
			throw new IllegalArgumentException("dtoClassName must not be blank");
		}
	}
}
