package com.autodto.config;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.autodto.definition.DtoDefinition;

/**
 * Resolves the package and file path for a generated DTO based on the source file location.
 *
 * <p>Default rules:
 * <ul>
 *   <li>{@code .../model/Abac.java} → {@code .../dto/AbacDTO.java}</li>
 *   <li>{@code .../Abc.java} → {@code .../dto/AbcDTO.java}</li>
 * </ul>
 * A configured {@code autodto.package} overrides the target package, while the output is
 * still written under the inferred source root of the source file.
 */
public class DtoOutputResolver {

	private static final String DTO_SEGMENT = "dto";
	private static final List<String> SOURCE_SEGMENTS = List.of("model", "entity", "domain");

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
		Path parent = normalizedSource.getParent() == null ? normalizedSource : normalizedSource.getParent();
		List<String> sourceSegments = splitPackage(sourcePackageName);
		boolean packageHasSourceSegment = hasSourceSegment(sourceSegments);

		String targetPackage = resolveTargetPackage(sourceSegments);
		Path sourceRoot = inferSourceRoot(normalizedSource, sourcePackageName);

		// Handle loose/default-package files placed inside a source-named folder like ".../model/Abc.java".
		if (!config.hasTargetPackage() && !packageHasSourceSegment && isSourceSegmentName(parent.getFileName())) {
			sourceRoot = parent.getParent() == null ? parent : parent.getParent();
			targetPackage = DTO_SEGMENT;
		}

		String className = (dtoName == null || dtoName.isBlank()) ? sourceClassName + "DTO" : dtoName.trim();
		Path packageDirectory = targetPackage.isEmpty() ? sourceRoot
				: sourceRoot.resolve(targetPackage.replace('.', '/')).normalize();
		Path outputFile = packageDirectory.resolve(className + ".java").normalize();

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
		return resolveTargetPackage(splitPackage(sourcePackageName));
	}

	private String resolveTargetPackage(List<String> segments) {
		if (config.hasTargetPackage()) {
			return config.targetPackage();
		}

		for (int i = segments.size() - 1; i >= 0; i--) {
			if (isSourceSegmentName(segments.get(i))) {
				List<String> target = new ArrayList<>(segments);
				target.set(i, DTO_SEGMENT);
				return String.join(".", target);
			}
		}

		List<String> target = new ArrayList<>(segments);
		target.add(DTO_SEGMENT);
		return String.join(".", target);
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

	private static boolean hasSourceSegment(List<String> segments) {
		for (String segment : segments) {
			if (isSourceSegmentName(segment)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isSourceSegmentName(String value) {
		return value != null && SOURCE_SEGMENTS.contains(value.toLowerCase(Locale.ROOT));
	}

	private static boolean isSourceSegmentName(Path name) {
		return name != null && isSourceSegmentName(name.toString());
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
