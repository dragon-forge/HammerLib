package org.zeith.hammerlib.api.lighting.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.lighting.ColoredLight;

public interface IGlowingBlock
{
	/**
	 * Fallback method for when the colored light engine uses xyz coords instead of BlockPos (for memory efficiency)
	 */
	default @Nullable ColoredLight produceColoredLight(Level level, int x, int y, int z, BlockState state, float partialTicks)
	{
		return produceColoredLight(level, new BlockPos(x, y, z), state, partialTicks);
	}
	
	@Nullable
	ColoredLight produceColoredLight(Level level, BlockPos pos, BlockState state, float partialTicks);
}