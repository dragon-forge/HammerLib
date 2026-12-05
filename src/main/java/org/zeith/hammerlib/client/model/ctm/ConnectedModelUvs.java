package org.zeith.hammerlib.client.model.ctm;

import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.BlockElementFace;

public class ConnectedModelUvs
{
	public int size;
	
	public BlockElementFace base;
	public EdgeData full_edges;
	public EdgeData short_edges;
	public CornerData inner;
	public CornerData outer;
	public CornerData horiz_corners;
	public CornerData vert_corners;
	
	public void fix()
			throws JsonParseException
	{
		fixUV(base);
		
		full_edges.validate("uv.full_edges");
		short_edges.validate("uv.short_edges");
		inner.validate("uv.inner");
		outer.validate("uv.outer");
		horiz_corners.validate("uv.horiz_corners");
		vert_corners.validate("uv.vert_corners");
		
		for(var f : full_edges) fixUV(f);
		for(var f : short_edges) fixUV(f);
		for(var f : inner) fixUV(f);
		for(var f : horiz_corners) fixUV(f);
		for(var f : outer) fixUV(f);
		for(var f : vert_corners) fixUV(f);
	}
	
	protected void fixUV(BlockElementFace face)
	{
		var uv = face.uv();
		if(uv == null || uv.uvs == null) return;
		float[] uvs = uv.uvs;
		
		// Convert width/height to max X/Y cords.
		uvs[2] += uvs[0];
		uvs[3] += uvs[1];
		
		uvs[0] = uvs[0] / size * 16F;
		uvs[1] = uvs[1] / size * 16F;
		uvs[2] = uvs[2] / size * 16F;
		uvs[3] = uvs[3] / size * 16F;
	}
}
