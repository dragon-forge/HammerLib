package org.zeith.hammerlib.util.world;

import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Range;
import org.zeith.hammerlib.api.io.ICompoundSerializable;

public class WorldSnapshot
		extends VirtualWorld
		implements ICompoundSerializable
{
	public final Long2ByteMap blockLights;
	public final Long2ByteMap skyLights;
	public final Long2ObjectMap<Holder<Biome>> biomes;
	
	private static final StreamCodec<RegistryFriendlyByteBuf, HolderPalette<Biome>> BIOME_STREAM_CODEC = HolderPalette.streamCodec(Registries.BIOME);
	
	public static final StreamCodec<RegistryFriendlyByteBuf, WorldSnapshot> STREAM_CODEC = StreamCodec.of((buf, snapshot) ->
			{
				buf.writeVarInt(snapshot.states.size());
				buf.writeVarInt(snapshot.blockLight);
				buf.writeVarInt(snapshot.skyLight);
				
				BlockPalette blocks = new BlockPalette();
				HolderPalette<Biome> biomes = new HolderPalette<>(Registries.BIOME, buf.registryAccess().holderOrThrow(Biomes.PLAINS));
				
				for(var pos : snapshot)
				{
					long l = pos.asLong();
					buf.writeLong(l);
					buf.writeVarInt(blocks.map(snapshot.getBlockState(pos)));
					buf.writeVarInt(biomes.map(snapshot.getBiome(pos)));
					buf.writeByte(snapshot.blockLights.getOrDefault(l, (byte) snapshot.blockLight));
					buf.writeByte(snapshot.skyLights.getOrDefault(l, (byte) snapshot.skyLight));
					
					var be = snapshot.getBlockEntity(pos);
					buf.writeBoolean(be != null);
					if(be != null) buf.writeNbt(be.saveWithoutMetadata(buf.registryAccess()));
				}
				
				BlockPalette.STREAM_CODEC.encode(buf, blocks);
				BIOME_STREAM_CODEC.encode(buf, biomes);
			}, buf ->
			{
				int blockCount = buf.readVarInt();
				
				// Pre-allocate all blocks to avoid resizing
				WorldSnapshot snapshot = new WorldSnapshot(blockCount);
				Long2IntMap blockMap = new Long2IntOpenHashMap(blockCount);
				Long2IntMap biomeMap = new Long2IntOpenHashMap(blockCount);
				Long2ObjectMap<CompoundTag> tileMap = new Long2ObjectOpenHashMap<>();
				
				snapshot.setDefaultBlockLight(buf.readVarInt());
				snapshot.setDefaultSkyLight(buf.readVarInt());
				
				for(int i = 0; i < blockCount; i++)
				{
					long l = buf.readLong();
					
					blockMap.put(l, buf.readVarInt());
					biomeMap.put(l, buf.readVarInt());
					snapshot.blockLights.put(l, buf.readByte());
					snapshot.skyLights.put(l, buf.readByte());
					
					if(buf.readBoolean())
						tileMap.put(l, buf.readNbt());
				}
				
				BlockPalette blocks = BlockPalette.STREAM_CODEC.decode(buf);
				HolderPalette<Biome> biomes = BIOME_STREAM_CODEC.decode(buf);
				
				for(Long2IntMap.Entry e : blockMap.long2IntEntrySet())
				{
					long l = e.getLongKey();
					BlockPos pos = BlockPos.of(l);
					
					snapshot.setBlock(pos, blocks.unmap(e.getIntValue()));
					snapshot.biomes.put(l, biomes.unmap(biomeMap.get(l)));
					var tileNbt = tileMap.get(l);
					if(tileNbt != null)
					{
						var te = snapshot.getBlockEntity(pos);
						if(te != null) te.loadWithComponents(tileNbt, buf.registryAccess());
					}
				}
				
				return snapshot;
			}
	);
	
	
	public WorldSnapshot(int expectedSize)
	{
		this.blockLights = new Long2ByteOpenHashMap(expectedSize);
		this.skyLights = new Long2ByteOpenHashMap(expectedSize);
		this.biomes = new Long2ObjectOpenHashMap<>(expectedSize);
		skyLights.defaultReturnValue((byte) this.skyLight);
		blockLights.defaultReturnValue((byte) this.blockLight);
	}
	
	public WorldSnapshot()
	{
		blockLights = new Long2ByteOpenHashMap();
		skyLights = new Long2ByteOpenHashMap();
		biomes = new Long2ObjectOpenHashMap<>();
		skyLights.defaultReturnValue((byte) this.skyLight);
		blockLights.defaultReturnValue((byte) this.blockLight);
	}
	
	public void setFrom(WorldSnapshot source)
	{
		clear();
		setDefaultBlockLight(source.blockLight);
		setDefaultSkyLight(source.skyLight);
		
		RegistryAccess registries = source.registryAccess();
		for(var pos : source)
		{
			long serial = pos.asLong();
			setBlock(pos, source.getBlockState(pos));
			
			blockLights.put(serial, source.blockLights.getOrDefault(serial, (byte) source.blockLight));
			skyLights.put(serial, source.skyLights.getOrDefault(serial, (byte) source.skyLight));
			biomes.put(serial, source.getBiome(pos));
			
			var srcTe = source.getBlockEntity(pos);
			if(srcTe != null)
				copyTile(srcTe, tiles.get(serial), registries);
		}
	}
	
	@Override
	public void clear()
	{
		blockLights.clear();
		skyLights.clear();
		super.clear();
	}
	
	@Override
	public void setDefaultSkyLight(@Range(from = 0, to = 15) int value)
	{
		super.setDefaultSkyLight(value);
		this.skyLights.defaultReturnValue((byte) value);
	}
	
	@Override
	public void setDefaultBlockLight(@Range(from = 0, to = 15) int value)
	{
		super.setDefaultBlockLight(value);
		this.blockLights.defaultReturnValue((byte) value);
	}
	
	public void capture(LevelReader src, BlockPos pos)
	{
		RegistryAccess registries = src.registryAccess();
		setBlock(pos, src.getBlockState(pos));
		long serial = pos.asLong();
		var te = src.getBlockEntity(pos);
		if(te != null)
		{
			var copy = tiles.get(serial);
			copyTile(te, copy, registries);
		}
		blockLights.put(serial, (byte) src.getBrightness(LightLayer.BLOCK, pos));
		skyLights.put(serial, (byte) src.getBrightness(LightLayer.SKY, pos));
		biomes.put(serial, src.getBiome(pos));
	}
	
	@Override
	public Holder<Biome> getUncachedNoiseBiome(int pX, int pY, int pZ)
	{
		var h = biomes.get(BlockPos.asLong(pX, pY, pZ));
		if(h != null) return h;
		return super.getUncachedNoiseBiome(pX, pY, pZ);
	}
	
	@Override
	public Holder<Biome> getBiome(BlockPos pPos)
	{
		var h = biomes.get(pPos.asLong());
		if(h != null) return h;
		return super.getUncachedNoiseBiome(pPos.getX(), pPos.getY(), pPos.getZ());
	}
	
	protected void copyTile(BlockEntity src, BlockEntity dst, RegistryAccess registries)
	{
		if(src == null || dst == null) return;
		dst.loadCustomOnly(src.saveCustomOnly(registries), registries);
	}
	
	@Override
	public int getRawBrightness(BlockPos pos, int pAmount)
	{
		long l = pos.asLong();
		int i = this.skyLights.getOrDefault(l, (byte) 0) - pAmount;
		int j = this.blockLights.getOrDefault(l, (byte) 0);
		return Math.max(j, i);
	}
	
	@Override
	public int getBrightness(LightLayer type, BlockPos pos)
	{
		return type == LightLayer.SKY ? this.skyLights.get(pos.asLong()) : this.blockLights.get(pos.asLong());
	}
	
	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider)
	{
		var nbt = new CompoundTag();
		BlockPalette palette = new BlockPalette();
		HolderPalette<Biome> biomes = new HolderPalette<>(Registries.BIOME, provider.holderOrThrow(Biomes.PLAINS));
		
		var blocksTag = new ListTag();
		
		for(var pos : this)
		{
			var l = pos.asLong();
			var blk = new CompoundTag();
			
			blk.putLong("P", l);
			blk.putInt("I", palette.map(getBlockState(pos)));
			blk.putInt("O", biomes.map(getBiome(pos)));
			blk.putByte("B", blockLights.get(l));
			blk.putByte("S", skyLights.get(l));
			
			var te = getBlockEntity(pos);
			if(te != null) blk.put("T", te.saveWithoutMetadata(provider));
			
			blocksTag.add(blk);
		}
		
		nbt.put("Blocks", blocksTag);
		nbt.put("Palette", palette.serializeNBT(provider));
		nbt.put("Biomes", biomes.serializeNBT(provider));
		
		return nbt;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt)
	{
		BlockPalette palette = new BlockPalette();
		HolderPalette<Biome> biomeMap = new HolderPalette<>(Registries.BIOME, provider.holderOrThrow(Biomes.PLAINS));
		palette.deserializeNBT(provider, nbt.getList("Palette", Tag.TAG_COMPOUND));
		biomeMap.deserializeNBT(provider, nbt.getList("Biomes", Tag.TAG_STRING));
		
		var blocksTag = nbt.getList("Blocks", Tag.TAG_COMPOUND);
		for(int i = 0, len = blocksTag.size(); i < len; i++)
		{
			var blk = blocksTag.getCompound(i);
			long l = blk.getLong("P");
			var pos = BlockPos.of(l);
			
			setBlock(pos, palette.unmap(blk.getInt("I")));
			blockLights.put(l, blk.getByte("B"));
			skyLights.put(l, blk.getByte("S"));
			biomes.put(l, biomeMap.unmap(blk.getInt("O")));
			
			var te = getBlockEntity(pos);
			if(te != null && blk.contains("T", Tag.TAG_COMPOUND)) te.loadWithComponents(blk.getCompound("T"), provider);
		}
	}
}