package org.zeith.hammerlib.client.render.world;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.zeith.hammerlib.util.world.IVirtualWorldState;

import java.time.Duration;
import java.util.*;

public class VirtualWorldGeometry
		implements IVirtualWorldState
{
	public final Map<RenderType, VertexBuffer> buffers = new LinkedHashMap<>();
	
	protected boolean disposed;
	protected long lastUsed = System.nanoTime();
	
	public Duration sinceLastUse()
	{
		return Duration.ofNanos(System.nanoTime() - lastUsed);
	}
	
	public void render(Matrix4f modelView, Matrix4f projection)
	{
		lastUsed = System.nanoTime();
		
		for(int pass = 0; pass < 2; ++pass)
		{
			boolean translucentPass = pass == 1;
			
			for(var entry : buffers.entrySet())
			{
				var type = entry.getKey();
				if(VirtualWorldRenderer.isTranslucent(type) != translucentPass) continue;
				
				try
				{
					type.setupRenderState();
					
					var buffer = entry.getValue();
					buffer.bind();
					buffer.drawWithShader(modelView, projection, RenderSystem.getShader());
				} finally
				{
					type.clearRenderState();
				}
			}
		}
		
		VertexBuffer.unbind();
	}
	
	@Override
	public boolean isDisposed()
	{
		return disposed;
	}
	
	@Override
	public void dispose()
	{
		if(disposed) return;
		disposed = true;
		for(var buffer : buffers.values())
			buffer.close();
		buffers.clear();
	}
}