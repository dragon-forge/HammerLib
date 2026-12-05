package org.zeith.hammerlib.api.blocks.ctm;

import net.minecraft.core.*;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class ConnectedBlockState
{
	private static final Direction[] VALUES = Direction.values();
	static final BlockPos ORIGIN = BlockPos.ZERO;
	
	public static final ModelProperty<ConnectedBlockState> BLOCK_CONNECTIONS = new ModelProperty<>();
	
	public final FaceData[] faces = new FaceData[6];
	private final SidedFaceCache[] faceCache = new SidedFaceCache[6];
	
	public ConnectedBlockState(BlockAndTintGetter world, BlockPos pos, BlockState baseState, IFacePredicate formConnection)
	{
		for(var dir : VALUES)
			faceCache[dir.ordinal()] = new SidedFaceCache(world, pos, baseState, dir, formConnection);
	}
	
	public FaceData getFace(Direction face)
	{
		int i = face.ordinal();
		var f = faces[i];
		if(f != null) return f;
		faces[i] = f = gatherFace(face);
		return f;
	}
	
	public static ConnectedBlockState gather(BlockAndTintGetter world, BlockPos pos, BlockState baseState, IFacePredicate formConnection)
	{
		return new ConnectedBlockState(world, pos.immutable(), baseState, formConnection);
	}
	
	Direction currentSide = Direction.UP;
	
	protected boolean isBlocked(BlockPos rel)
	{
		return faceCache[currentSide.ordinal()].isBlocked(rel);
	}
	
	public FaceData gatherFace(Direction side)
	{
		currentSide = side;
		
		var edgeUp = EdgeType.NONE;
		var edgeRight = EdgeType.NONE;
		var edgeBottom = EdgeType.NONE;
		var edgeLeft = EdgeType.NONE;
		var cornerTL = CornerType.NONE;
		var cornerTR = CornerType.NONE;
		var cornerBR = CornerType.NONE;
		var cornerBL = CornerType.NONE;
		
		var posUp = ORIGIN.above();
		var posDown = ORIGIN.below();
		var posEast = ORIGIN.east();
		var posWest = ORIGIN.west();
		
		if(side.getAxis() == Direction.Axis.X)
		{
			Direction northf = side == Direction.EAST ? Direction.NORTH : Direction.SOUTH, southf = northf.getOpposite();
			
			boolean south = isBlocked(ORIGIN.relative(southf)) || !isBlocked(ORIGIN.relative(southf).relative(side)),
					north = isBlocked(ORIGIN.relative(northf)) || !isBlocked(ORIGIN.relative(northf).relative(side)),
					up = isBlocked(posUp) || !isBlocked(posUp.relative(side)),
					down = isBlocked(posDown) || !isBlocked(posDown.relative(side));
			
			if(up) edgeUp = EdgeType.full(!south && !north);
			if(down) edgeBottom = EdgeType.full(!south && !north);
			if(south) edgeLeft = EdgeType.full(!up && !down);
			if(north) edgeRight = EdgeType.full(!up && !down);
			
			cornerTL = getCorner(up, south, isBlocked(posUp.relative(southf)) || !isBlocked(posUp.relative(southf).relative(side)));
			cornerTR = getCorner(up, north, isBlocked(posUp.relative(northf)) || !isBlocked(posUp.relative(northf).relative(side)));
			cornerBL = getCorner(down, south, isBlocked(posDown.relative(southf)) || !isBlocked(posDown.relative(southf).relative(side)));
			cornerBR = getCorner(down, north, isBlocked(posDown.relative(northf)) || !isBlocked(posDown.relative(northf).relative(side)));
		}
		
		if(side.getAxis() == Direction.Axis.Y)
		{
			Direction northf = side == Direction.UP ? Direction.NORTH : Direction.SOUTH, southf = northf.getOpposite();
			
			boolean west = isBlocked(posWest) || !isBlocked(posWest.relative(side)),
					east = isBlocked(posEast) || !isBlocked(posEast.relative(side)),
					north = isBlocked(ORIGIN.relative(northf)) || !isBlocked(ORIGIN.relative(northf).relative(side)),
					south = isBlocked(ORIGIN.relative(southf)) || !isBlocked(ORIGIN.relative(southf).relative(side));
			
			if(north) edgeUp = EdgeType.full(!west && !east);
			if(south) edgeBottom = EdgeType.full(!west && !east);
			if(west) edgeLeft = EdgeType.full(!south && !north);
			if(east) edgeRight = EdgeType.full(!south && !north);
			
			cornerTL = getCorner(north, west, isBlocked(posWest.relative(northf)) || !isBlocked(posWest.relative(northf).relative(side)));
			cornerTR = getCorner(north, east, isBlocked(posEast.relative(northf)) || !isBlocked(posEast.relative(northf).relative(side)));
			cornerBR = getCorner(south, east, isBlocked(posEast.relative(southf)) || !isBlocked(posEast.relative(southf).relative(side)));
			cornerBL = getCorner(south, west, isBlocked(posWest.relative(southf)) || !isBlocked(posWest.relative(southf).relative(side)));
		}
		
		if(side.getAxis() == Direction.Axis.Z)
		{
			Direction westf = side == Direction.SOUTH ? Direction.WEST : Direction.EAST, eastf = westf.getOpposite();
			
			boolean west = isBlocked(ORIGIN.relative(westf)) || !isBlocked(ORIGIN.relative(westf).relative(side)),
					east = isBlocked(ORIGIN.relative(eastf)) || !isBlocked(ORIGIN.relative(eastf).relative(side)),
					up = isBlocked(posUp) || !isBlocked(posUp.relative(side)),
					down = isBlocked(posDown) || !isBlocked(posDown.relative(side));
			
			if(up) edgeUp = EdgeType.full(!east && !west);
			if(down) edgeBottom = EdgeType.full(!east && !west);
			if(west) edgeLeft = EdgeType.full(!up && !down);
			if(east) edgeRight = EdgeType.full(!up && !down);
			
			cornerTL = getCorner(up, west, isBlocked(posUp.relative(westf)) || !isBlocked(posUp.relative(westf).relative(side)));
			cornerTR = getCorner(up, east, isBlocked(posUp.relative(eastf)) || !isBlocked(posUp.relative(eastf).relative(side)));
			cornerBL = getCorner(down, west, isBlocked(posDown.relative(westf)) || !isBlocked(posDown.relative(westf).relative(side)));
			cornerBR = getCorner(down, east, isBlocked(posDown.relative(eastf)) || !isBlocked(posDown.relative(eastf).relative(side)));
		}
		
		// Reduce quad count and overlaying textures
		if(edgeUp == EdgeType.FULL) cornerTL = cornerTR = CornerType.NONE;
		if(edgeBottom == EdgeType.FULL) cornerBL = cornerBR = CornerType.NONE;
		if(edgeLeft == EdgeType.FULL) cornerTL = cornerBL = CornerType.NONE;
		if(edgeRight == EdgeType.FULL) cornerTR = cornerBR = CornerType.NONE;
		
		return new FaceData(
				edgeUp, edgeRight, edgeBottom, edgeLeft,
				cornerTL, cornerTR, cornerBR, cornerBL
		);
	}
	
	private static CornerType getCorner(boolean a, boolean b, boolean noDiag)
	{
		if(a) return b ? CornerType.INNER : CornerType.LINE_HORIZONTAL;
		if(b) return CornerType.LINE_VERTICAL;
		return noDiag ? CornerType.OUTER : CornerType.NONE;
	}
}