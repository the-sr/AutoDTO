package com.autodto.annotation;

/**
 * Supported DTO generation shapes.
 */
public enum DtoType {
	/**
	 * A standard Java class with private fields, constructors, and accessors.
	 */
	POJO,

	/**
	 * A Java record.
	 */
	RECORD,

	/**
	 * A projection-style DTO containing only the selected fields.
	 */
	PROJECTION
}
