package org.zeith.hammerlib.util.world;

import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.*;
import org.zeith.hammerlib.client.render.world.VirtualWorldGeometry;
import org.zeith.hammerlib.event.listeners.TagsUpdateListener;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class VirtualWorld
		implements LevelReader, Iterable<BlockPos>
{
	private static final float[] FACE_BRIGHTNESS = {0.5F, 1.0F, 0.8F, 0.8F, 0.6F, 0.6F};
	
	public Long2ObjectMap<BlockEntity> tiles = new Long2ObjectOpenHashMap<>();
	public Long2ObjectMap<BlockState> states = new Long2ObjectOpenHashMap<>();
	
	public CompletableFuture<VirtualWorldGeometry> renderState;
	
	protected int minX, minY, minZ, maxX, maxY, maxZ;
	
	public int skyLight = 15, blockLight = 15;
	
	public boolean isEmpty()
	{
		return states.isEmpty();
	}
	
	public void resetRenderState()
	{
		if(renderState != null)
			renderState.thenAccept(IVirtualWorldState::dispose);
		renderState = null;
	}
	
	public void clear()
	{
		minX = minY = minZ = maxX = maxY = maxZ = 0;
		tiles.clear();
		states.clear();
		resetRenderState();
	}
	
	public void setDefaultSkyLight(@Range(from = 0, to = 15) int value)
	{
		this.skyLight = value;
	}
	
	public void setDefaultBlockLight(@Range(from = 0, to = 15) int value)
	{
		this.blockLight = value;
	}
	
	public void setDefaultLight(@Range(from = 0, to = 15) int value)
	{
		setDefaultSkyLight(value);
		setDefaultBlockLight(value);
	}
	
	public void setBlock(BlockPos pos, BlockState state)
	{
		var l = pos.asLong();
		if(states.isEmpty())
		{
			minX = maxX = pos.getX();
			minY = maxY = pos.getY();
			maxZ = minZ = pos.getZ();
		} else
		{
			minX = Math.min(pos.getX(), minX);
			minY = Math.min(pos.getY(), minY);
			minZ = Math.min(pos.getZ(), minZ);
			maxX = Math.max(pos.getX(), maxX);
			maxY = Math.max(pos.getY(), maxY);
			maxZ = Math.max(pos.getZ(), maxZ);
		}
		
		var hasChanged = !Objects.equals(this.states.put(l, state), state);
		
		updateTile:
		if(state.getBlock() instanceof EntityBlock eb)
		{
			var prevTile = tiles.get(l);
			if(prevTile != null && prevTile.isValidBlockState(state)) break updateTile;
			if(prevTile != null) prevTile.setRemoved();
			tiles.put(l, eb.newBlockEntity(pos, state));
		}
		
		if(hasChanged)
			resetRenderState();
	}
	
	public AABB getWorldBoundary()
	{
		return states.isEmpty() ? AABB.INFINITE : new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
	}
	
	@Override
	public @Nullable BlockEntity getBlockEntity(BlockPos pPos)
	{
		return tiles.get(pPos.asLong());
	}
	
	@Override
	public BlockState getBlockState(BlockPos pos)
	{
		return states.getOrDefault(pos.asLong(), Blocks.AIR.defaultBlockState());
	}
	
	@Override
	public FluidState getFluidState(BlockPos pPos)
	{
		return getBlockState(pPos).getFluidState();
	}
	
	@Override
	public int getHeight()
	{
		return 64;
	}
	
	@Override
	public int getHeight(Heightmap.Types pHeightmapType, int pX, int pZ)
	{
		return 64;
	}
	
	@Override
	public int getMinBuildHeight()
	{
		return -64;
	}
	
	@Override
	public RegistryAccess registryAccess()
	{
		return TagsUpdateListener.getRegistryAccess();
	}
	
	@Override
	public FeatureFlagSet enabledFeatures()
	{
		return FeatureFlagSet.of();
	}
	
	@Override
	public @NotNull Iterator<BlockPos> iterator()
	{
		var longIter = states.keySet().iterator();
		return new Iterator<>()
		{
			long lastElement;
			
			@Override
			public boolean hasNext()
			{
				return longIter.hasNext();
			}
			
			@Override
			public BlockPos next()
			{
				return BlockPos.of(lastElement = longIter.nextLong());
			}
			
			@Override
			public void remove()
			{
				longIter.remove();
				tiles.remove(lastElement);
			}
		};
	}
	
	@Override
	public float getShade(Direction pDirection, boolean pShade)
	{
		return pShade ? FACE_BRIGHTNESS[pDirection.get3DDataValue()] : 1.0F;
	}
	
	@Override
	public LevelLightEngine getLightEngine()
	{
		return null;
	}
	
	@Override
	public @Nullable ChunkAccess getChunk(int pX, int pZ, ChunkStatus pChunkStatus, boolean pRequireChunk)
	{
		return null;
	}
	
	@Override
	public boolean hasChunk(int pChunkX, int pChunkZ)
	{
		return false;
	}
	
	@Override
	public int getSkyDarken()
	{
		return 0;
	}
	
	@Override
	public BiomeManager getBiomeManager()
	{
		return null;
	}
	
	@Override
	public int getBlockTint(BlockPos pBlockPos, ColorResolver pColorResolver)
	{
		var biome = registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME).get(Biomes.PLAINS);
		return biome != null ? pColorResolver.getColor(biome, pBlockPos.getX(), pBlockPos.getZ()) : 0xFFFFFF;
	}
	
	@Override
	public Holder<Biome> getUncachedNoiseBiome(int pX, int pY, int pZ)
	{
		return null;
	}
	
	@Override
	public boolean isClientSide()
	{
		return true;
	}
	
	@Override
	public int getSeaLevel()
	{
		return 0;
	}
	
	@Override
	public DimensionType dimensionType()
	{
		return new DimensionType(
				OptionalLong.empty(),
				true,
				false,
				false,
				true,
				1.0,
				true,
				false,
				-64,
				384,
				384,
				BlockTags.INFINIBURN_OVERWORLD,
				BuiltinDimensionTypes.OVERWORLD_EFFECTS,
				0.0F,
				new DimensionType.MonsterSettings(false, true, UniformInt.of(0, 7), 0)
		);
	}
	
	@Override
	public int getBrightness(LightLayer type, BlockPos pos)
	{
		return type == LightLayer.SKY ? skyLight : blockLight;
	}
	
	@Override
	public int getRawBrightness(BlockPos pos, int amount)
	{
		return Mth.clamp(Math.max(skyLight, blockLight), 0, 15);
	}
	
	WorldBorder border = new WorldBorder();
	
	@Override
	public WorldBorder getWorldBorder()
	{
		return border;
	}
	
	@Override
	public List<VoxelShape> getEntityCollisions(@Nullable Entity pEntity, AABB pCollisionBox)
	{
		return List.of();
	}
}