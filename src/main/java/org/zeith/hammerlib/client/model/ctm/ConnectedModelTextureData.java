package org.zeith.hammerlib.client.model.ctm;

import com.google.gson.JsonParseException;
import org.joml.Vector3d;

public class ConnectedModelTextureData
{
	public ConnectedModelUvs uv;
	
	public Vector3d min, max;
	
	public boolean isValid()
	{
		return uv != null;
	}
	
	public ConnectedModelTextureData fix()
			throws JsonParseException
	{
		if(uv == null)
			throw new JsonParseException("Missing uv object");
		
		uv.fix();
		
		if(min == null || max == null)
		{
			min = new Vector3d(0, 0, 0);
			max = new Vector3d(16, 16, 16);
		}
		
		return this;
	}
}
