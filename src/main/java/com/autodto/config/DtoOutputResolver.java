package com.autodto.config;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.autodto.definition.DtoDefinition;

/**
 * Resolves the package and file path for a generated DTO.
 *
 * <p>Default rule:
 * <ul>
 *   <li>{@code com.foo.model.Abac} → {@code com.foo.dto.AbcDTO}</li>
 *   <li>{@code com.foo.Abc} → {@code com.foo.dto.AbcDTO}</li>
 * </ul>
 * A configured {@code autodto.package} overrides the target package entirely.
 */
public class DtoOutputResolver {

	public static final String DEFAULT_SOURCE_ROOT = "src/main/java";
	private static final String DTO_SEGMENT = "dto";
	private static final List<String> SOURCE_SEGMENTS = List.of("model", "entity");

	private final Path projectRoot;
	private final AutoDtoConfig config;

	public DtoOutputResolver(Path projectRoot, AutoDtoConfig config) {
		this.projectRoot = Objects.requireNonNull(projectRoot, "projectRoot must not be null");
		this.config = Objects.requireNonNull(config, "config must not be null");
	}

	public DtoOutput resolve(String sourcePackageName, String sourceClassName, String dtoName) {
		Objects.requireNonNull(sourcePackageName, "sourcePackageName must not be null");
		Objects.requireNonNull(sourceClassName, "sourceClassName must not be null");
		if (sourceClassName.isBlank()) {
			throw new IllegalArgumentException("sourceClassName must not be blank");
		}

		String targetPackage = resolveTargetPackage(sourcePackageName);
		String className = (dtoName == null || dtoName.isBlank()) ? sourceClassName + "DTO" : dtoName.trim();

		Path sourceRoot = projectRoot.resolve(DEFAULT_SOURCE_ROOT).normalize();
		Path packageDirectory = targetPackage.isEmpty() ? sourceRoot
				: sourceRoot.resolve(targetPackage.replace('.', '/')).normalize();
		Path outputFile = packageDirectory.resolve(className + ".java").normalize();

		return new DtoOutput(targetPackage, className, outputFile);
	}

	public DtoOutput resolve(String sourcePackageName, String sourceClassName) {
		return resolve(sourcePackageName, sourceClassName, "");
	}

	public DtoOutput resolve(DtoDefinition definition) {
		Objects.requireNonNull(definition, "definition must not be null");
		return resolve(definition.packageName(), definition.sourceClassName(), definition.dtoClassName());
	}

	public String resolveTargetPackage(String sourcePackageName) {
		if (config.hasTargetPackage()) {
			return config.targetPackage();
		}

		List<String> segments = splitPackage(sourcePackageName);
		for (int i = segments.size() - 1; i >= 0; i--) {
			if (SOURCE_SEGMENTS.contains(segments.get(i).toLowerCase(Locale.ROOT))) {
				List<String> target = new ArrayList<>(segments);
				target.set(i, DTO_SEGMENT);
				return String.join(".", target);
			}
		}

		segments.add(DTO_SEGMENT);
		return String.join(".", segments);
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
