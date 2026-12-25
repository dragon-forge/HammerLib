package org.zeith.hammerlib.util.world;

import it.unimi.dsi.fastutil.objects.*;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;

@Slf4j
public class HolderPalette<T>
		implements INBTSerializable<ListTag>
{
	protected final Object2IntMap<Holder<T>> stateMap = new Object2IntOpenHashMap<>();
	protected final List<Holder<T>> byIndex = new ArrayList<>();
	
	protected final ResourceKey<? extends Registry<T>> registry;
	protected final @NotNull Holder<T> fallback;
	
	public static <T> StreamCodec<RegistryFriendlyByteBuf, HolderPalette<T>> streamCodec(ResourceKey<? extends Registry<T>> registry)
	{
		return StreamCodec.of((buf, palette) ->
				{
					buf.writeResourceKey(palette.fallback.getKey());
					buf.writeVarInt(palette.byIndex.size());
					for(var entry : palette.byIndex)
						buf.writeResourceKey(entry.getKey());
				}, (buf) ->
				{
					Registry<T> reg = buf.registryAccess().registryOrThrow(registry);
					HolderPalette<T> val = new HolderPalette<>(registry, reg.getHolderOrThrow(buf.readResourceKey(registry)));
					int entries = buf.readVarInt();
					for(int i = 0; i < entries; i++)
					{
						var state = reg.getHolderOrThrow(buf.readResourceKey(registry));
						val.byIndex.add(state);
						val.stateMap.put(state, i);
					}
					return val;
				}
		);
	}
	
	public HolderPalette(ResourceKey<? extends Registry<T>> registry, @NotNull Holder<T> fallback)
	{
		this.registry = registry;
		this.fallback = fallback;
		this.stateMap.defaultReturnValue(-1);
	}
	
	public void clear()
	{
		stateMap.clear();
		byIndex.clear();
	}
	
	public int registered(Holder<T> state)
	{
		return stateMap.getInt(state);
	}
	
	public int map(Holder<T> state)
	{
		return stateMap.computeIfAbsent(state, (Holder<T> s) ->
				{
					int sz = byIndex.size();
					byIndex.add(s);
					return sz;
				}
		);
	}
	
	public Holder<T> unmap(int id)
	{
		return id < 0 || id >= byIndex.size() ? fallback : byIndex.get(id);
	}
	
	@Override
	public ListTag serializeNBT(HolderLookup.Provider lookup)
	{
		ListTag lst = new ListTag();
		for(var state : byIndex)
			lst.add(StringTag.valueOf(state.getKey().location().toString()));
		return lst;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider lookup, ListTag nbt)
	{
		clear();
		var blockAccess = lookup.lookupOrThrow(registry);
		for(var tag : nbt)
		{
			if(!(tag instanceof StringTag st))
			{
				map(fallback);
				continue;
			}
			var rl = Resources.locationOrNull(st.getAsString());
			if(rl == null) continue;
			map(blockAccess.get(ResourceKey.create(registry, rl)).map(r -> (Holder<T>) r).orElse(fallback));
		}
	}
}