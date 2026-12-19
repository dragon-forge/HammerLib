package org.zeith.hammerlib.api.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.*;
import org.zeith.api.level.IBlockEntityLevel;
import org.zeith.hammerlib.api.tiles.ISidedTickableTile;
import org.zeith.hammerlib.core.adapter.BlockEntityAdapter;
import org.zeith.hammerlib.mixins.BlockEntityAccessor;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.mcf.NormalizedBlockTicker;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A class that provides utility methods for working with {@link BlockEntity} and {@link BlockEntityType}.
 */
public class BlockAPI
{
	/**
	 * Perform N ticks for a given block if it has a {@link BlockEntity}.
	 *
	 * @param level
	 * 		The level where to tick the {@link BlockEntity}
	 * @param pos
	 * 		The position in the world where {@link BlockEntity} is located
	 * @param ticks
	 * 		The amount of ticks to run for the {@link BlockEntity} ticker.
	 *
	 * @return True if the chunk is loaded, a {@link BlockEntityTicker} is present and at least one tick is performed.
	 */
	public static boolean tick(@NotNull Level level, @NotNull BlockPos pos, int ticks)
	{
		var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
		if(chunk == null) return false;
		
		TickingBlockEntity ticker = getTickerIn(chunk, pos);
		if(ticker != null && !ticker.isRemoved())
		{
			for(int j = 0; j < ticks; j++)
				ticker.tick();
			return ticks > 0;
		}
		
		return false;
	}
	
	/**
	 * Get a {@link TickingBlockEntity} wrapper of {@link BlockEntityTicker} to pass ticking calls to.
	 *
	 * @param chunk
	 * 		The {@link LevelChunk} which contains the {@link BlockPos} and maybe the ticker.
	 * @param pos
	 * 		The position of a ticker within the given chunk, in world-space (absolute) coordinates.
	 */
	public static @Nullable TickingBlockEntity getTickerIn(@NotNull LevelChunk chunk, @NotNull BlockPos pos)
	{
		return chunk.tickersInLevel.get(pos);
	}
	
	/**
	 * Returns a {@link BlockEntityTicker} that ticks all {@link TileSyncableTickable} instances.
	 *
	 * @param <T>
	 * 		The type of {@link BlockEntity} that the ticker is for.
	 *
	 * @return A {@link BlockEntityTicker} that ticks {@link TileSyncableTickable} instances.
	 */
	public static <T extends BlockEntity> BlockEntityTicker<T> ticker()
	{
		return (level, pos, state, entity) ->
		{
			if(entity instanceof TileSyncableTickable t)
				t.tick(level, pos, state, entity);
		};
	}
	
	/**
	 * Returns a {@link BlockEntityTicker} that ticks all {@link ISidedTickableTile} instances using sided tickers to get rid of an extra side check.
	 *
	 * @param <T>
	 * 		The type of {@link BlockEntity} that the ticker is for.
	 *
	 * @return A {@link BlockEntityTicker} that ticks {@link TileSyncableTickable} instances.
	 */
	public static <T extends BlockEntity> BlockEntityTicker<T> ticker(Level level)
	{
		return level.isClientSide ? (pLevel, pos, state, entity) ->
		{
			if(entity instanceof ISidedTickableTile t)
				t.clientTick(pLevel, pos, state, entity);
		} : (pLevel, pos, state, entity) ->
			   {
				   if(entity instanceof ISidedTickableTile t)
					   t.serverTick(pLevel, pos, state, entity);
			   };
	}
	
	/**
	 * Returns a {@link BlockEntityTicker} that ticks all {@link ISidedTickableTile} instances using sided tickers to get rid of an extra side check.
	 * <p>
	 * The 'normalized' part means that this ticker will not fire more than once for any given server tick, even if other mods will try to call it several times.
	 *
	 * @param <T>
	 * 		The type of {@link BlockEntity} that the ticker is for.
	 *
	 * @return A {@link BlockEntityTicker} that ticks {@link TileSyncableTickable} instances.
	 */
	public static <T extends BlockEntity> BlockEntityTicker<T> normalizedTicker(Level level)
	{
		return NormalizedBlockTicker.wrap(ticker(level));
	}
	
	/**
	 * Creates a new {@link BlockEntityType} with the given generator and blocks.
	 * Used in conjunction with @{@link org.zeith.hammerlib.annotations.SimplyRegister} and @{@link org.zeith.hammerlib.annotations.RegistryName}
	 *
	 * @param <T>
	 * 		The type of {@link BlockEntity} that the type is for.
	 * @param generator
	 * 		The {@link BlockEntityType.BlockEntitySupplier} used to generate new instances of the {@link BlockEntity}.
	 * @param blocks
	 * 		The {@link Block}s that the {@link BlockEntityType} is associated with.
	 *
	 * @return A new {@link BlockEntityType} with the given generator and blocks.
	 */
	public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BlockEntityType.BlockEntitySupplier<T> generator, Block... blocks)
	{
		return BlockEntityType.Builder.of(generator, blocks).build(null);
	}
	
	/**
	 * Creates a new {@link BlockEntityType} with the given generator and blocks.
	 * Used in conjuction with @{@link org.zeith.hammerlib.annotations.SimplyRegister} and @{@link org.zeith.hammerlib.annotations.RegistryName}
	 *
	 * @param <T>
	 * 		The type of {@link BlockEntity} that the type is for.
	 * @param generator
	 * 		The {@link DynamicBlockEntitySupplier} used to generate new instances of the {@link BlockEntity}.
	 * @param blocks
	 * 		The {@link Block}s that the {@link BlockEntityType} is associated with.
	 *
	 * @return A new {@link BlockEntityType} with the given generator and blocks.
	 */
	public static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(DynamicBlockEntitySupplier<T> generator, Block... blocks)
	{
		AtomicReference<BlockEntityType<T>> typeRef = new AtomicReference<>();
		typeRef.set(BlockEntityType.Builder.of((pos, state) -> generator.create(typeRef.get(), pos, state), blocks).build(null));
		return typeRef.get();
	}
	
	/**
	 * Returns a {@link List} of all loaded {@link BlockEntity} instances on the given {@link Level}.
	 *
	 * @param level
	 * 		The {@link Level} to get the {@link BlockEntity} instances from.
	 *
	 * @return A {@link List} of all loaded {@link BlockEntity} instances on the given {@link Level}.
	 */
	public static List<BlockEntity> getAllLoadedBlockEntities(Level level)
	{
		return IBlockEntityLevel.getLoadedBlockEntities(level);
	}
	
	/**
	 * Useful for cases when you want to extend a {@link BlockEntity} that has a fixed {@link BlockEntityType} as its parameter.
	 * Call inside a {@link BlockEntity} constructor(s) to ensure proper functionality.
	 *
	 * @param <T>
	 * 		The type of {@link BlockEntity} that the type is for.
	 * @param be
	 * 		The {@link BlockEntity} for which you want to spoof the {@link BlockEntityType}.
	 * @param type
	 * 		The {@link BlockEntityType} to spoof the {@link BlockEntity} as.
	 */
	public static <T extends BlockEntity> void spoofBlockEntityType(T be, BlockEntityType<T> type)
	{
		((BlockEntityAccessor) be).setType_HammerLib(type);
	}
	
	/**
	 * Adds a list of blocks to the internal set of valid blocks for a given BlockEntityType.
	 *
	 * @deprecated use {@link net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent} when possible.
	 */
	public static synchronized void addBlocksToEntityType(BlockEntityType<?> type, Block... blocks)
	{
		BlockEntityAdapter.addBlocksToEntityType(type, blocks);
	}
	
	/**
	 * Sends a block update to the specified position in the given level. This method
	 * is used to trigger a visual update of a block and its surroundings in the client.
	 * It updates the block's model data, block state, and neighboring blocks.
	 *
	 * @param level
	 * 		The level in which the block update should occur.
	 * @param pos
	 * 		The position of the block that needs to be updated.
	 */
	public static void sendBlockUpdate(Level level, BlockPos pos)
	{
		if(level == null || pos == null) return;
		Optional.ofNullable(level.getBlockEntity(pos)).ifPresent(BlockEntity::requestModelDataUpdate);
		var state = level.getBlockState(pos);
		level.sendBlockUpdated(pos, state, state, 3);
		level.blockUpdated(pos, state.getBlock());
		level.setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(state, level, pos));
	}
	
	@FunctionalInterface
	public interface DynamicBlockEntitySupplier<T extends BlockEntity>
	{
		T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
	}
}