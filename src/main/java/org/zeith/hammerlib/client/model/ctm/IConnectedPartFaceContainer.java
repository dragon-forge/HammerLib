package org.zeith.hammerlib.client.model.ctm;

import net.minecraft.client.renderer.block.model.BlockElementFace;
import org.jetbrains.annotations.Range;

public interface IConnectedPartFaceContainer
{
	float EPS = 1e-6F;
	
	BlockElementFace getByIndex(@Range(from = 0, to = 3) int index)
			throws ArrayIndexOutOfBoundsException;
	
	static float area(float[] minMaxXY)
	{
		float width = minMaxXY[2] - minMaxXY[0];
		float height = minMaxXY[3] - minMaxXY[1];
		return Math.abs(width * height);
	}
}