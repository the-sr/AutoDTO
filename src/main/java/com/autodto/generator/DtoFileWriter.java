package com.autodto.generator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import com.autodto.config.AutoDtoConfig;
import com.autodto.config.DtoOutput;
import com.autodto.config.DtoOutputResolver;
import com.autodto.definition.DtoDefinition;

/**
 * Writes generated DTO source files to the configured project location.
 */
public class DtoFileWriter {

	private final DtoGenerator generator;
	private final DtoOutputResolver resolver;

	public DtoFileWriter(DtoGenerator generator, DtoOutputResolver resolver) {
		this.generator = Objects.requireNonNull(generator, "generator must not be null");
		this.resolver = Objects.requireNonNull(resolver, "resolver must not be null");
	}

	public static DtoFileWriter forProject(Path projectRoot) {
		Objects.requireNonNull(projectRoot, "projectRoot must not be null");
		AutoDtoConfig config = AutoDtoConfig.load(projectRoot);
		return new DtoFileWriter(new DtoGenerator(), new DtoOutputResolver(projectRoot, config));
	}

	public Path write(DtoDefinition definition) throws IOException {
		Objects.requireNonNull(definition, "definition must not be null");

		DtoOutput output = resolver.resolve(definition);
		DtoDefinition resolvedDefinition = new DtoDefinition(output.targetPackageName(), definition.sourceClassName(),
				definition.type(), definition.fields(), definition.dtoClassName());
		String source = generator.generate(resolvedDefinition);

		Path outputFile = output.outputFile();
		Path parent = outputFile.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}

		if (Files.exists(outputFile)) {
			String existing = Files.readString(outputFile, StandardCharsets.UTF_8);
			if (existing.equals(source)) {
				return outputFile;
			}
		}

		Files.writeString(outputFile, source, StandardCharsets.UTF_8);
		return outputFile;
	}
}
