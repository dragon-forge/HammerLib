package org.zeith.hammerlib.util.mcf;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The NormalizedTickerDyn class is responsible for normalizing the tick rate of a certain function.
 * It ensures that the function is only called once per game tick and keeps track of the number of suppressed ticks.
 * Please use it whenever you {@link net.minecraft.world.level.block.entity.BlockEntity} does heavy computations,
 * so that mods that do increase {@link net.minecraft.world.level.block.entity.BlockEntity} tick rate won't cause too much pain for sever owners.
 * We care about them.
 *
 * @author Zeith
 */
public class NormalizedBlockTicker<T extends BlockEntity>
		implements BlockEntityTicker<T>
{
	/**
	 * The current game time
	 */
	protected long gameTime;
	
	/**
	 * The number of suppressed ticks.
	 */
	protected int ticks;
	
	/**
	 * The tick function to be normalized.
	 */
	protected final NormalizedBlockEntityTicker<T> tick;
	
	/**
	 * Constructs a new instance of the NormalizedTicker class.
	 *
	 * @param tick
	 * 		The tick function to be normalized.
	 */
	protected NormalizedBlockTicker(NormalizedBlockEntityTicker<T> tick)
	{
		this.tick = tick;
	}
	
	/**
	 * Ticks the normalized function. Call this from your non-normalized function.
	 *
	 * @param level
	 * 		The current game level.
	 */
	@Override
	public void tick(Level level, BlockPos pos, BlockState state, T tile)
	{
		if(level == null) return;
		
		++ticks; // Ensure at least one tick is performed
		
		var gt = level.getGameTime();
		if(gt != gameTime)
		{
			gameTime = gt;
			tick.tick(ticks, level, pos, state, tile);
			ticks = 0; // reset suppressed tick count
		}
	}
	
	/**
	 * Creates a new instance of the NormalizedTicker class.
	 *
	 * @param tick
	 * 		The tick function to be normalized.
	 *
	 * @return A new instance of the NormalizedTicker class.
	 */
	public static <T extends BlockEntity> NormalizedBlockTicker<T> wrap(NormalizedBlockEntityTicker<T> tick)
	{
		return new NormalizedBlockTicker<>(tick);
	}
	
	/**
	 * Creates a new instance of the NormalizedTicker class.
	 *
	 * @param tick
	 * 		The tick function to be normalized.
	 *
	 * @return A new instance of the NormalizedTicker class.
	 */
	public static <T extends BlockEntity> NormalizedBlockTicker<T> wrap(BlockEntityTicker<T> tick)
	{
		return wrap(NormalizedBlockEntityTicker.wrap(tick));
	}
	
	@FunctionalInterface
	public interface NormalizedBlockEntityTicker<T extends BlockEntity>
	{
		void tick(int ticks, Level level, BlockPos pos, BlockState state, T tile);
		
		static <T extends BlockEntity> NormalizedBlockEntityTicker<T> wrap(BlockEntityTicker<T> toNormalize)
		{
			return (ticks, level, pos, state, tile) ->  toNormalize.tick(level, pos, state, tile);
		}
	}
}