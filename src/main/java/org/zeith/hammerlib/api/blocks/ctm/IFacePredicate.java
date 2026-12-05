package org.zeith.hammerlib.api.blocks.ctm;

import net.minecraft.core.*;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public interface IFacePredicate
{
	ModelProperty<IFacePredicate> CTM_FACE_PREDICATE = new ModelProperty<>();
	IFacePredicate DEFAULT_CONNECTION_FORMER = IFacePredicate::formConnection;
	
	boolean isConnected(BlockAndTintGetter world, BlockPos origin, BlockState baseState, BlockPos pos, Direction face);
	
	static boolean formConnection(BlockAndTintGetter world, BlockPos origin, BlockState baseState, BlockPos pos, Direction face)
	{
		return world
				.getBlockState(pos)
				.getAppearance(world, pos, face, baseState, origin)
				.getBlock() == baseState.getBlock();
	}
}