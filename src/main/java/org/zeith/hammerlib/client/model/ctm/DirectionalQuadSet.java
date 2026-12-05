package org.zeith.hammerlib.client.model.ctm;

public class DirectionalQuadSet
{
	protected SeededQuad base;
	protected final SeededQuad[] edgesFull = new SeededQuad[6];
	protected final SeededQuad[] edgesShort = new SeededQuad[6];
	protected final SeededQuad[] innerCorners = new SeededQuad[6];
	protected final SeededQuad[] cornerHorizLines = new SeededQuad[6];
	protected final SeededQuad[] outerCorners = new SeededQuad[6];
	protected final SeededQuad[] cornerVertLines = new SeededQuad[6];
}
