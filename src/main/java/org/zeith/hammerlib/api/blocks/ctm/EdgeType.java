package org.zeith.hammerlib.api.blocks.ctm;

public enum EdgeType
{
	NONE,
	FULL,
	SHORT,
	;
	
	public static EdgeType full(boolean f)
	{
		return f ? FULL : SHORT;
	}
}
