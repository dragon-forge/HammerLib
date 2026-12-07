package org.zeith.hammerlib.api.lighting.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.lighting.ColoredLight;

public interface IGlowingBlock
{
	float STATIC_LIGHT_PARTIAL_TICK = -1F;
	
	/**
	 * Fallback method for when the colored light engine uses xyz coords instead of BlockPos (for memory efficiency).
	 * Offers a colored light to the active lighting engine.
	 *
	 * @param partialTicks
	 * 		[0;1] or {@link #STATIC_LIGHT_PARTIAL_TICK} if the light is not supposed to be animated. (for static light gathering)
	 *
	 * @return a {@link ColoredLight} instance positioned at this {@link BlockPos}, or null if no light is produced.
	 */
	default @Nullable ColoredLight produceColoredLight(Level level, int x, int y, int z, BlockState state, float partialTicks)
	{
		return produceColoredLight(level, new BlockPos(x, y, z), state, partialTicks);
	}
	
	/**
	 * Offers a colored light to the active lighting engine.
	 *
	 * @param partialTicks
	 * 		[0;1] or {@link #STATIC_LIGHT_PARTIAL_TICK} if the light is not supposed to be animated. (for static light gathering)
	 *
	 * @return a {@link ColoredLight} instance positioned at this {@link BlockPos}, or null if no light is produced.
	 */
	@Nullable
	ColoredLight produceColoredLight(Level level, BlockPos pos, BlockState state, float partialTicks);
}