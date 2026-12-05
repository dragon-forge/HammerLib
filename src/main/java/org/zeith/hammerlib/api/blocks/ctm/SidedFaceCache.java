package org.zeith.hammerlib.api.blocks.ctm;

import com.google.common.base.MoreObjects;
import net.minecraft.core.*;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import static org.zeith.hammerlib.api.blocks.ctm.IFacePredicate.DEFAULT_CONNECTION_FORMER;

public class SidedFaceCache
{
	protected final BlockAndTintGetter world;
	protected final BlockPos pos;
	protected final BlockState baseState;
	protected final Direction face;
	protected final IFacePredicate filter;
	private final byte[] connectionCache = new byte[27];
	
	public SidedFaceCache(BlockAndTintGetter world, BlockPos pos, BlockState baseState, Direction face, IFacePredicate filter)
	{
		this.world = world;
		this.pos = pos;
		this.baseState = baseState;
		this.face = face;
		this.filter = MoreObjects.firstNonNull(filter, DEFAULT_CONNECTION_FORMER);
	}
	
	protected boolean isBlocked(BlockPos rel)
	{
		final int id = (rel.getX() + 1) + (rel.getY() + 1) * 3 + (rel.getZ() + 1) * 9;
		
		byte v = connectionCache[id];
		if(v == 0)
		{
			v = (byte) (world == null || !filter.isConnected(world, this.pos, baseState, this.pos.offset(rel), face) ? 1 : 2);
			connectionCache[id] = v;
		}
		
		return v == 1;
	}
}
