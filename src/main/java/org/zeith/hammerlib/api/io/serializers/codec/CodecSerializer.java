package org.zeith.hammerlib.api.io.serializers.codec;

import java.lang.annotation.*;

/**
 * Points to a field whose type is a {@link ICodecSerializer}.
 * This is used to register a custom codec NBT serializers in an inline way.
 */
@Target(ElementType.FIELD)
public @interface CodecSerializer
{
	/**
	 * If supplied, the annotated field must be of {@link com.mojang.serialization.Codec} type instead, and the default value is null.
	 */
	Class<?> value() default void.class;
}