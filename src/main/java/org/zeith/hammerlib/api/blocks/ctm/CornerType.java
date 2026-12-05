package org.zeith.hammerlib.api.blocks.ctm;

public enum CornerType
{
	NONE,
	INNER,
	OUTER,
	LINE_HORIZONTAL,
	LINE_VERTICAL,
	;
	
	public CornerType apply(boolean a, boolean b)
	{
		if(b) return LINE_VERTICAL;
		if(a) return LINE_HORIZONTAL;
		return this;
	}
}
