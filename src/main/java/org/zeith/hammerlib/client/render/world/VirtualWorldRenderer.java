package org.zeith.hammerlib.client.render.world;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.zeith.hammerlib.util.world.VirtualWorld;

import java.util.*;

import static net.neoforged.neoforge.client.model.data.ModelData.EMPTY;

public class VirtualWorldRenderer
{
	public static final int COMPILED_RENDER_MIN_BLOCKS = 256;
	
	private final Map<RenderType, List<Map.Entry<BlockPos, ModelData>>> renderBuckets = new LinkedHashMap<>();
	private final Map<RenderType, List<BlockPos>> fluidRenderBuckets = new LinkedHashMap<>();
	
	public static VirtualWorldGeometry compile(VirtualWorld world, VertexSorting vertexSorting)
	{
		// Hasn't changed, reuse from cache
		if(world.renderState instanceof VirtualWorldGeometry state && !state.disposed) return state;
		
		Map<RenderType, BufferBuilder> builders = new LinkedHashMap<>();
		PoseStack pose = new PoseStack();
		
		MultiBufferSource buffers = type -> builders.computeIfAbsent(type, t -> new BufferBuilder(new ByteBufferBuilder(t.bufferSize()), VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK));
		
		ModelBlockRenderer.enableCaching();
		try
		{
			VirtualWorldRenderer renderer = new VirtualWorldRenderer();
			renderer.collectRenderBuckets(world);
			renderer.render(world, buffers, pose);
			
			var geometry = new VirtualWorldGeometry();
			for(var entry : builders.entrySet())
			{
				MeshData mesh = entry.getValue().build();
				if(mesh == null) continue;
				
				if(entry.getKey() == RenderType.translucent())
					mesh.sortQuads(new ByteBufferBuilder(1024), vertexSorting);
				
				var buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
				buffer.bind();
				buffer.upload(mesh);
				VertexBuffer.unbind();
				
				geometry.buffers.put(entry.getKey(), buffer);
			}
			
			world.renderState = geometry;
			return geometry;
		} finally
		{
			ModelBlockRenderer.clearCache();
		}
	}
	
	public void collectRenderBuckets(VirtualWorld world)
	{
		renderBuckets.clear();
		fluidRenderBuckets.clear();
		
		var blockRenderer = Minecraft.getInstance().getBlockRenderer();
		var shaper = blockRenderer.getBlockModelShaper();
		
		RandomSource random = RandomSource.create();
		
		for(BlockPos pos : world)
		{
			BlockState state = world.getBlockState(pos);
			if(state.is(Blocks.AIR)) continue;
			
			var model = shaper.getBlockModel(state);
			var rd = model.getModelData(world, pos, state, EMPTY);
			var tup = Map.entry(pos, rd);
			random.setSeed(state.getSeed(pos));
			for(RenderType type : model.getRenderTypes(state, random, rd))
				renderBuckets.computeIfAbsent(type, t -> new ArrayList<>()).add(tup);
			
			FluidState fluid = state.getFluidState();
			if(!fluid.isEmpty())
			{
				RenderType type = ItemBlockRenderTypes.getRenderLayer(fluid);
				fluidRenderBuckets.computeIfAbsent(type, t -> new ArrayList<>()).add(pos);
			}
		}
	}
	
	public void renderInBatches(VirtualWorld world, MultiBufferSource.BufferSource buffers, PoseStack pose)
	{
		render(world, buffers, pose);
		buffers.endLastBatch();
	}
	
	public void render(VirtualWorld world, MultiBufferSource buffers, PoseStack pose)
	{
		var mc = Minecraft.getInstance();
		var renderer = mc.getBlockRenderer();
		
		var rng = RandomSource.create(0L);
		
		// Pass 1: Solid, cutout, and other opaque layers.
		for(var entry : renderBuckets.entrySet())
		{
			RenderType type = entry.getKey();
			if(isTranslucent(type)) continue;
			renderBucket(world, renderer, buffers, pose, type, rng, entry.getValue());
		}
		for(var entry : fluidRenderBuckets.entrySet())
		{
			RenderType type = entry.getKey();
			if(isTranslucent(type)) continue;
			renderFluidBucket(world, renderer, buffers, pose, type, entry.getValue());
		}
		
		// Pass 2: Translucent layers.
		for(var entry : renderBuckets.entrySet())
		{
			RenderType type = entry.getKey();
			if(!isTranslucent(type)) continue;
			renderBucket(world, renderer, buffers, pose, type, rng, entry.getValue());
		}
		for(var entry : fluidRenderBuckets.entrySet())
		{
			RenderType type = entry.getKey();
			if(!isTranslucent(type)) continue;
			renderFluidBucket(world, renderer, buffers, pose, type, entry.getValue());
		}
	}
	
	public static boolean isTranslucent(RenderType type)
	{
		return type == RenderType.translucent()
				|| type == RenderType.tripwire();
	}
	
	public static void renderBucket(
			VirtualWorld world,
			BlockRenderDispatcher renderer,
			MultiBufferSource buffers,
			PoseStack ps,
			RenderType type,
			RandomSource rng,
			List<Map.Entry<BlockPos, ModelData>> positions
	)
	{
		var consumer = buffers.getBuffer(type);
		
		for(var entry : positions)
		{
			var pos = entry.getKey();
			BlockState state = world.getBlockState(pos);
			
			rng.setSeed(state.getSeed(pos));
			
			ps.pushPose();
			ps.translate(pos.getX(), pos.getY(), pos.getZ());
			renderer.renderBatched(
					state,
					pos,
					world,
					ps,
					consumer,
					true,
					rng,
					entry.getValue(),
					type
			);
			ps.popPose();
		}
	}
	
	public static void renderFluidBucket(
			VirtualWorld world,
			BlockRenderDispatcher renderer,
			MultiBufferSource buffers,
			PoseStack ps,
			RenderType type,
			List<BlockPos> positions
	)
	{
		var consumer = buffers.getBuffer(type);
		
		for(BlockPos pos : positions)
		{
			BlockState state = world.getBlockState(pos);
			var fs = state.getFluidState();
			if(fs.isEmpty()) continue;
			
			ps.pushPose();
			int xoff = pos.getX() & 15, yoff = pos.getY() & 15, zoff = pos.getZ() & 15;
			ps.translate(pos.getX() - xoff, pos.getY() - yoff, pos.getZ() - zoff);
			renderer.renderLiquid(
					pos,
					world,
					consumer,
					state,
					fs
			);
			ps.popPose();
		}
	}
}