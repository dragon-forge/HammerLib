package org.zeith.hammerlib.util.world;

import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Range;
import org.zeith.hammerlib.api.io.ICompoundSerializable;

public class WorldSnapshot
		extends VirtualWorld
		implements ICompoundSerializable
{
	public final Long2ByteMap blockLights = new Long2ByteOpenHashMap();
	public final Long2ByteMap skyLights = new Long2ByteOpenHashMap();
	public final Long2ObjectMap<Holder<Biome>> biomes = new Long2ObjectOpenHashMap<>();
	
	public WorldSnapshot()
	{
		skyLights.defaultReturnValue((byte) this.skyLight);
		blockLights.defaultReturnValue((byte) this.blockLight);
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