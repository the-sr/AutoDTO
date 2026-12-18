package com.autodto.config;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import com.autodto.model.DtoDefinition;

/**
 * Resolves where a generated DTO should be written and which package it belongs to.
 */
public class DtoOutputResolver {

	private final Path projectRoot;
	private final AutoDtoConfig config;

	public DtoOutputResolver(Path projectRoot, AutoDtoConfig config) {
		this.projectRoot = Objects.requireNonNull(projectRoot, "projectRoot must not be null");
		this.config = Objects.requireNonNull(config, "config must not be null");
	}

	public DtoOutput resolve(String sourcePackageName, String sourceClassName) {
		Objects.requireNonNull(sourcePackageName, "sourcePackageName must not be null");
		Objects.requireNonNull(sourceClassName, "sourceClassName must not be null");
		if (sourceClassName.isBlank()) {
			throw new IllegalArgumentException("sourceClassName must not be blank");
		}

		String targetPackage = resolveTargetPackage(sourcePackageName);
		String dtoClassName = sourceClassName + "DTO";

		Path outputDirectory = projectRoot.resolve(config.outputDirectory()).normalize();
		Path packageDirectory = targetPackage.isEmpty() ? outputDirectory
				: outputDirectory.resolve(targetPackage.replace('.', '/')).normalize();
		Path outputFile = packageDirectory.resolve(dtoClassName + ".java").normalize();

		return new DtoOutput(targetPackage, dtoClassName, outputFile);
	}

	public DtoOutput resolve(DtoDefinition definition) {
		Objects.requireNonNull(definition, "definition must not be null");
		return resolve(definition.packageName(), definition.sourceClassName());
	}

	public String resolveTargetPackage(String sourcePackageName) {
		List<String> segments = splitPackage(sourcePackageName);
		String sourceSegment = config.sourcePackageSegment();
		String targetSegment = config.targetPackageSegment();

		int index = segments.lastIndexOf(sourceSegment);
		List<String> targetSegments;
		if (index >= 0) {
			targetSegments = new ArrayList<>(segments);
			targetSegments.set(index, targetSegment);
		} else if (segments.isEmpty()) {
			targetSegments = new ArrayList<>(List.of(targetSegment));
		} else {
			targetSegments = new ArrayList<>(segments);
			targetSegments.add(targetSegment);
		}

		return String.join(".", targetSegments);
	}

	private List<String> splitPackage(String packageName) {
		if (packageName.isBlank()) {
			return new ArrayList<>();
		}
		return new ArrayList<>(Arrays.stream(packageName.split("\\."))
				.filter(segment -> !segment.isBlank())
				.toList());
	}
}
