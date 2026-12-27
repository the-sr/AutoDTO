package com.autodto.config;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import com.autodto.definition.DtoDefinition;

/**
 * Resolves where a generated DTO should be written.
 *
 * <p>Default rule (simple): take the source file's directory, move one step back,
 * create/use a {@code dto} directory there, and store the DTO in it.
 * <ul>
 *   <li>{@code .../model/Abac.java} (package com.foo.model) → {@code .../dto/AbacDTO.java} (com.foo.dto)</li>
 *   <li>{@code .../com/entity/Abc.java} (package com.entity) → {@code .../com/dto/AbcDTO.java} (com.dto)</li>
 *   <li>{@code .../abc.java} (default package) → {@code .../dto/abcDTO.java} (dto)</li>
 * </ul>
 *
 * <p>If {@code autodto.package} is configured in the consumer project's config, that package is used instead.
 */
public class DtoOutputResolver {

	private static final String DTO_SEGMENT = "dto";

	private final AutoDtoConfig config;

	public DtoOutputResolver(AutoDtoConfig config) {
		this.config = Objects.requireNonNull(config, "config must not be null");
	}

	public DtoOutput resolve(Path sourceFile, String sourcePackageName, String sourceClassName, String dtoName) {
		Objects.requireNonNull(sourceFile, "sourceFile must not be null");
		Objects.requireNonNull(sourcePackageName, "sourcePackageName must not be null");
		Objects.requireNonNull(sourceClassName, "sourceClassName must not be null");
		if (sourceClassName.isBlank()) {
			throw new IllegalArgumentException("sourceClassName must not be blank");
		}

		Path normalizedSource = sourceFile.toAbsolutePath().normalize();
		Path sourceDir = normalizedSource.getParent();
		if (sourceDir == null) {
			sourceDir = normalizedSource;
		}

		String className = (dtoName == null || dtoName.isBlank()) ? sourceClassName + "DTO" : dtoName.trim();
		String targetPackage;
		Path outputFile;

		if (config.hasTargetPackage()) {
			targetPackage = config.targetPackage();
			Path sourceRoot = inferSourceRoot(normalizedSource, sourcePackageName);
			Path packageDirectory = targetPackage.isEmpty() ? sourceRoot
					: sourceRoot.resolve(targetPackage.replace('.', '/')).normalize();
			outputFile = packageDirectory.resolve(className + ".java").normalize();
		} else {
			List<String> sourceSegments = splitPackage(sourcePackageName);
			if (sourceSegments.isEmpty()) {
				// Default package: create dto folder next to the source file.
				targetPackage = DTO_SEGMENT;
				outputFile = sourceDir.resolve(DTO_SEGMENT).resolve(className + ".java").normalize();
			} else {
				// Packaged source: move one step back from the source file's folder and create dto there.
				List<String> parentSegments = new ArrayList<>(sourceSegments.subList(0, sourceSegments.size() - 1));
				targetPackage = parentSegments.isEmpty() ? DTO_SEGMENT : String.join(".", parentSegments) + "." + DTO_SEGMENT;
				Path parentDir = sourceDir.getParent();
				if (parentDir == null) {
					parentDir = sourceDir;
				}
				outputFile = parentDir.resolve(DTO_SEGMENT).resolve(className + ".java").normalize();
			}
		}

		return new DtoOutput(targetPackage, className, outputFile);
	}

	public DtoOutput resolve(Path sourceFile, String sourcePackageName, String sourceClassName) {
		return resolve(sourceFile, sourcePackageName, sourceClassName, "");
	}

	public DtoOutput resolve(Path sourceFile, DtoDefinition definition) {
		Objects.requireNonNull(definition, "definition must not be null");
		return resolve(sourceFile, definition.packageName(), definition.sourceClassName(), definition.dtoClassName());
	}

	public String resolveTargetPackage(String sourcePackageName) {
		if (config.hasTargetPackage()) {
			return config.targetPackage();
		}
		List<String> sourceSegments = splitPackage(sourcePackageName);
		if (sourceSegments.isEmpty()) {
			return DTO_SEGMENT;
		}
		List<String> parentSegments = new ArrayList<>(sourceSegments.subList(0, sourceSegments.size() - 1));
		return parentSegments.isEmpty() ? DTO_SEGMENT : String.join(".", parentSegments) + "." + DTO_SEGMENT;
	}

	static Path inferSourceRoot(Path sourceFile, String sourcePackageName) {
		Path normalized = sourceFile.toAbsolutePath().normalize();
		Path parent = normalized.getParent();
		if (parent == null) {
			parent = normalized;
		}

		List<String> segments = splitPackage(sourcePackageName);
		if (segments.isEmpty()) {
			return parent;
		}

		Path root = parent;
		for (int i = segments.size() - 1; i >= 0; i--) {
			Path fileName = root.getFileName();
			if (fileName != null && fileName.toString().equals(segments.get(i))) {
				Path next = root.getParent();
				root = (next == null) ? root : next;
			} else {
				return parent;
			}
		}
		return root;
	}

	private static List<String> splitPackage(String packageName) {
		if (packageName == null || packageName.isBlank()) {
			return new ArrayList<>();
		}
		return new ArrayList<>(Arrays.stream(packageName.split("\\."))
				.filter(segment -> !segment.isBlank())
				.toList());
	}
}
