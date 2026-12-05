package org.zeith.hammerlib.client.model.ctm;

import com.google.common.collect.Iterators;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import org.jetbrains.annotations.*;

import java.util.Iterator;

public class EdgeData
		implements Iterable<BlockElementFace>, IConnectedPartFaceContainer
{
	public BlockElementFace t;
	public BlockElementFace r;
	public BlockElementFace b;
	public BlockElementFace l;
	
	public void validate(String prefix)
			throws JsonParseException
	{
		if(t == null) throw new JsonParseException(prefix + ".t must be part face UV.");
		if(r == null) throw new JsonParseException(prefix + ".r must be part face UV.");
		if(b == null) throw new JsonParseException(prefix + ".b must be part face UV.");
		if(l == null) throw new JsonParseException(prefix + ".l must be part face UV.");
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
			case 0 -> t;
			case 1 -> r;
			case 2 -> b;
			case 3 -> l;
			default -> throw new ArrayIndexOutOfBoundsException(index);
		};
	}
	
	@Override
	public @NotNull Iterator<BlockElementFace> iterator()
	{
		return Iterators.forArray(t, r, b, l);
	}
}
