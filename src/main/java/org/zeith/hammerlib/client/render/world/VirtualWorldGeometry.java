package org.zeith.hammerlib.client.render.world;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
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
	protected long populatedAt = System.nanoTime();
	
	public Duration sinceLastUse()
	{
		return Duration.ofNanos(System.nanoTime() - lastUsed);
	}
	
	public Duration sincePopulated()
	{
		return Duration.ofNanos(System.nanoTime() - populatedAt);
	}
	
	public void setPopulated()
	{
		populatedAt = System.nanoTime();
	}
	
	public void markUsed()
	{
		lastUsed = System.nanoTime();
	}
	
	public void render(Matrix4f modelView, Matrix4f projection)
	{
		markUsed();
		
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
	
	public void render(Matrix4f modelView, Matrix4f projection, IVirtualStateHandler handler)
	{
		markUsed();
		
		for(int pass = 0; pass < 2; ++pass)
		{
			boolean translucentPass = pass == 1;
			
			for(var entry : buffers.entrySet())
			{
				var type = entry.getKey();
				if(VirtualWorldRenderer.isTranslucent(type) != translucentPass) continue;
				
				type.setupRenderState();
				var sdr = RenderSystem.getShader();
				try
				{
					var buffer = entry.getValue();
					buffer.bind();
					
					sdr.setDefaultUniforms(VertexFormat.Mode.QUADS, modelView, projection, Minecraft.getInstance().getWindow());
					handler.setup(type, sdr);
					sdr.apply();
					
					buffer.draw();
				} finally
				{
					handler.teardown(type, sdr);
					sdr.clear();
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