package org.zeith.hammerlib.util.world;

import it.unimi.dsi.fastutil.objects.*;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.zeith.hammerlib.api.forge.StreamCodecs;

import java.util.*;

@Slf4j
public class BlockPalette
		implements INBTSerializable<ListTag>
{
	protected static final BlockState AIR = Blocks.AIR.defaultBlockState();
	protected final Object2IntMap<BlockState> stateMap = new Object2IntOpenHashMap<>();
	protected final List<BlockState> byIndex = new ArrayList<>();
	
	{
		stateMap.defaultReturnValue(-1);
	}
	
	public static final StreamCodec<RegistryFriendlyByteBuf, BlockPalette> STREAM_CODEC = StreamCodec.of((buf, val) ->
			{
				buf.writeVarInt(val.byIndex.size());
				for(var state : val.byIndex)
					StreamCodecs.BLOCK_STATE.encode(buf, state);
			}, (buf) ->
			{
				BlockPalette val = new BlockPalette();
				int entries = buf.readVarInt();
				for(int i = 0; i < entries; i++)
				{
					BlockState state = StreamCodecs.BLOCK_STATE.decode(buf);
					val.byIndex.add(state);
					val.stateMap.put(state, i);
				}
				return val;
			}
	);
	
	public void clear()
	{
		stateMap.clear();
		byIndex.clear();
	}
	
	public int registered(BlockState state)
	{
		return stateMap.getInt(state);
	}
	
	public int map(BlockState state)
	{
		return stateMap.computeIfAbsent(state, (BlockState s) ->
				{
					int sz = byIndex.size();
					byIndex.add(s);
					return sz;
				}
		);
	}
	
	public BlockState unmap(int id)
	{
		return id < 0 || id >= byIndex.size() ? AIR : byIndex.get(id);
	}
	
	@Override
	public ListTag serializeNBT(HolderLookup.Provider lookup)
	{
		ListTag lst = new ListTag();
		for(var state : byIndex)
			lst.add(NbtUtils.writeBlockState(state));
		return lst;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider lookup, ListTag nbt)
	{
		clear();
		var blockAccess = lookup.lookupOrThrow(Registries.BLOCK);
		for(var tag : nbt)
		{
			if(!(tag instanceof CompoundTag ct))
			{
				map(Blocks.AIR.defaultBlockState());
				continue;
			}
			
			map(NbtUtils.readBlockState(blockAccess, ct));
		}
	}
}