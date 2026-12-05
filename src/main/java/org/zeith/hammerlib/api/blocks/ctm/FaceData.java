package org.zeith.hammerlib.api.blocks.ctm;

import java.util.Objects;

public final class FaceData
{
	public final EdgeType[] edges = new EdgeType[4];
	public final CornerType[] corners = new CornerType[4];
	
	public FaceData(
			EdgeType edge0,
			EdgeType edge1,
			EdgeType edge2,
			EdgeType edge3,
			CornerType corner0,
			CornerType corner1,
			CornerType corner2,
			CornerType corner3
	)
	{
		this.edges[0] = edge0;
		this.edges[1] = edge1;
		this.edges[2] = edge2;
		this.edges[3] = edge3;
		this.corners[0] = corner0;
		this.corners[1] = corner1;
		this.corners[2] = corner2;
		this.corners[3] = corner3;
	}
	
	public static FaceData standalone()
	{
		return new FaceData(
				EdgeType.SHORT, EdgeType.SHORT, EdgeType.SHORT, EdgeType.SHORT,
				CornerType.INNER, CornerType.INNER, CornerType.INNER, CornerType.INNER
		);
	}
	
	@Override
	public boolean equals(Object obj)
	{
		if(obj == this) return true;
		if(obj == null || obj.getClass() != this.getClass()) return false;
		var that = (FaceData) obj;
		return this.edges[0] == that.edges[0] &&
				this.edges[1] == that.edges[1] &&
				this.edges[2] == that.edges[2] &&
				this.edges[3] == that.edges[3] &&
				this.corners[0] == that.corners[0] &&
				this.corners[1] == that.corners[1] &&
				this.corners[2] == that.corners[2] &&
				this.corners[3] == that.corners[3];
	}
	
	@Override
	public int hashCode()
	{
		return Objects.hash(
				edges[0],
				edges[1],
				edges[2],
				edges[3],
				corners[0],
				corners[1],
				corners[2],
				corners[3]
		);
	}
	
	@Override
	public String toString()
	{
		return "FaceData[" +
				"edge0=" + edges[0] + ", " +
				"edge1=" + edges[1] + ", " +
				"edge2=" + edges[2] + ", " +
				"edge3=" + edges[3] + ", " +
				"corner0=" + corners[0] + ", " +
				"corner1=" + corners[1] + ", " +
				"corner2=" + corners[2] + ", " +
				"corner3=" + corners[3] + ']';
	}
}
