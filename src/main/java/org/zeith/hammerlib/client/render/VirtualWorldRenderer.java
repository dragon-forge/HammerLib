package org.zeith.hammerlib.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.zeith.hammerlib.util.world.VirtualWorld;

import java.util.*;

import static net.neoforged.neoforge.client.model.data.ModelData.EMPTY;

public abstract class VirtualWorldRenderer
{
	private final Map<RenderType, List<Map.Entry<BlockPos, ModelData>>> renderBuckets = new LinkedHashMap<>();
	private final Map<RenderType, List<BlockPos>> fluidRenderBuckets = new LinkedHashMap<>();
	
	public abstract VirtualWorld getWorld();
	
	public void collectRenderBuckets()
	{
		renderBuckets.clear();
		fluidRenderBuckets.clear();
		
		var blockRenderer = Minecraft.getInstance().getBlockRenderer();
		var shaper = blockRenderer.getBlockModelShaper();
		
		var world = getWorld();
		for(BlockPos pos : world)
		{
			BlockState state = world.getBlockState(pos);
			if(state.is(Blocks.AIR)) continue;
			
			var model = shaper.getBlockModel(state);
			var rd = model.getModelData(world, pos, state, EMPTY);
			var tup = Map.entry(pos, rd);
			for(RenderType type : model.getRenderTypes(state, RandomSource.create(state.getSeed(pos)), rd))
				renderBuckets.computeIfAbsent(type, t -> new ArrayList<>()).add(tup);
			
			FluidState fluid = state.getFluidState();
			if(!fluid.isEmpty())
			{
				RenderType type = ItemBlockRenderTypes.getRenderLayer(fluid);
				fluidRenderBuckets.computeIfAbsent(type, t -> new ArrayList<>()).add(pos);
			}
		}
	}
	
	public void render(MultiBufferSource.BufferSource buffers, PoseStack pose)
	{
		var mc = Minecraft.getInstance();
		var renderer = mc.getBlockRenderer();
		
		var world = getWorld();
		
		// Pass 1: Solid, cutout, and other opaque layers.
		for(var entry : renderBuckets.entrySet())
		{
			RenderType type = entry.getKey();
			if(isTranslucent(type)) continue;
			renderBucket(world, renderer, buffers, pose, type, entry.getValue());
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
			renderBucket(world, renderer, buffers, pose, type, entry.getValue());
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
			MultiBufferSource.BufferSource buffers,
			PoseStack ps,
			RenderType type,
			List<Map.Entry<BlockPos, ModelData>> positions
	)
	{
		var consumer = buffers.getBuffer(type);
		
		for(var entry : positions)
		{
			var pos = entry.getKey();
			BlockState state = world.getBlockState(pos);
			
			ps.pushPose();
			ps.translate(pos.getX(), pos.getY(), pos.getZ());
			renderer.renderBatched(
					state,
					pos,
					world,
					ps,
					consumer,
					false,
					RandomSource.create(state.getSeed(pos)),
					entry.getValue(),
					type
			);
			ps.popPose();
		}
		
		buffers.endBatch(type);
	}
	
	public static void renderFluidBucket(
			VirtualWorld world,
			BlockRenderDispatcher renderer,
			MultiBufferSource.BufferSource buffers,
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
		
		buffers.endBatch(type);
	}
}
