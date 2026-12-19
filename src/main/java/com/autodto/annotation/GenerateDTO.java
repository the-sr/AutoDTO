package com.autodto.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class for automatic DTO generation by AutoDTO.
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.SOURCE)
public @interface GenerateDTO {

	/**
	 * Names of source fields to exclude from the generated DTO.
	 */
	String[] exclude() default {};

	/**
	 * The shape of DTO to generate.
	 */
	DtoType type() default DtoType.POJO;

	/**
	 * Optional DTO class/file name. Defaults to {@code <SourceClassName>DTO}.
	 * Useful when a file with the default name already exists.
	 */
	String name() default "";
}
