package org.zeith.hammerlib.client.model.ctm;

import com.google.common.collect.Iterators;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import org.jetbrains.annotations.*;

import java.util.Iterator;

public class CornerData
		implements Iterable<BlockElementFace>, IConnectedPartFaceContainer
{
	public BlockElementFace tl;
	public BlockElementFace tr;
	public BlockElementFace bl;
	public BlockElementFace br;
	
	public void validate(String prefix)
	{
		if(tl == null) throw new JsonParseException(prefix + ".tl must be part face UV.");
		if(tr == null) throw new JsonParseException(prefix + ".tr must be part face UV.");
		if(bl == null) throw new JsonParseException(prefix + ".bl must be part face UV.");
		if(br == null) throw new JsonParseException(prefix + ".br must be part face UV.");
	}
	
	public boolean isZeroArea(@Range(from = 0, to = 3) int index)
	{
		return IConnectedPartFaceContainer.area(getByIndex(index).uv().uvs) <= EPS;
	}
	
	@Override
	public BlockElementFace getByIndex(@Range(from = 0, to = 3) int index)
			throws ArrayIndexOutOfBoundsException
	{
		return switch(index)
		{
			case 0 -> tl;
			case 1 -> tr;
			case 2 -> br;
			case 3 -> bl;
			default -> throw new ArrayIndexOutOfBoundsException(index);
		};
	}
	
	@Override
	public @NotNull Iterator<BlockElementFace> iterator()
	{
		return Iterators.forArray(tl, tr, bl, br);
	}
}
