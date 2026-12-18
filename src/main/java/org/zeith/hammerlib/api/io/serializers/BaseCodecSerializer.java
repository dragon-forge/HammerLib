package org.zeith.hammerlib.api.io.serializers;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class BaseCodecSerializer<T>
		implements INBTSerializer<T>
{
	protected final Codec<T> codec;
	protected final Supplier<T> defaultValue;
	
	public BaseCodecSerializer(Codec<T> codec, Supplier<T> defaultValue)
	{
		this.codec = codec;
		this.defaultValue = defaultValue;
	}
	
	@Override
	public void serialize(HolderLookup.Provider provider, String key, @NotNull T value, CompoundTag nbt)
	{
		codec.encodeStart(RegistryOps.create(NbtOps.INSTANCE, provider), value)
				.result()
				.ifPresent(tag -> nbt.put(key, tag));
	}
	
	@Override
	public T deserialize(HolderLookup.Provider provider, String key, CompoundTag nbt)
	{
		var tag = nbt.get(key);
		if(tag != null)
			return codec.decode(RegistryOps.create(NbtOps.INSTANCE, provider), tag)
					.result()
					.map(Pair::getFirst)
					.orElseGet(defaultValue);
		return defaultValue.get();
	}
}