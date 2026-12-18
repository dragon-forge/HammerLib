package org.zeith.hammerlib.client.render.world;

import net.minecraft.client.renderer.*;

public interface IVirtualStateHandler
{
	void setup(RenderType type, ShaderInstance instance);
	
	void teardown(RenderType type, ShaderInstance instance);
}