package org.zeith.hammerlib.client.flowgui.objects;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.*;
import org.zeith.hammerlib.client.flowgui.*;
import org.zeith.hammerlib.client.flowgui.util.ScrollData;
import org.zeith.hammerlib.client.screen.IAdvancedComponent;
import org.zeith.hammerlib.client.utils.VirtualWorld;
import org.zeith.hammerlib.util.math.*;

import java.util.*;

import static net.neoforged.neoforge.client.model.data.ModelData.EMPTY;

public class GuiVirtualWorldObject
		extends GuiObject
		implements IAdvancedComponent
{
	public static final float PIXELS_PER_BLOCK = 16.0F;
	
	public final VirtualWorld world;
	
	public float minZoom = 0.25F;
	public float maxZoom = 4.0F;
	public boolean grabbable = true;
	public boolean pannable = true;
	public boolean zoomable = true;
	public boolean provideIngredient = true;
	
	protected boolean isGrabbed;
	protected boolean isPanning;
	private float lastMouseX, lastMouseY;
	
	public float zoom = 1.0F;
	
	/** Horizontal rotation in degrees. */
	public float yaw = 0;
	
	/** Vertical rotation in degrees, clamped to [-90, 90]. */
	public float pitch = 25;
	
	/** Rotation speed in degrees per pixel of mouse movement. */
	public float rotateSensitivity = 2.0F;
	
	/** Screen-space pan offset in pixels (added on top of the widget center). */
	public double panX, panY;
	
	/** GUI z-plane the scene is centered on. Negative values keep the scene behind widgets. */
	public float depthBias = 100;
	
	@Nullable
	public BlockHitResult positionUnderCursor;
	
	public Vec3 pivot = new Vec3(0.5, 0.5, 0.5);
	
	private final RandomSource random = RandomSource.create();
	
	public GuiVirtualWorldObject(String name, VirtualWorld world)
	{
		super(name);
		this.world = world;
	}
	
	@Override
	protected boolean onMouseClicked(Point globalMousePos, MousePos pos, int button, boolean fake)
	{
		if(!pos.isMouseWithin(this)) return false;
		if(fake) return true;
		
		lastMouseX = pos.relX();
		lastMouseY = pos.relY();
		
		if(button == 0 && grabbable)
		{
			isGrabbed = true;
			return true;
		}
		if((button == 1 || button == 2) && pannable)
		{
			isPanning = true;
			return true;
		}
		return false;
	}
	
	@Override
	protected boolean onMouseDragged(Point globalMousePos, MousePos pos, int button, MousePos dragPos)
	{
		if(!isGrabbed && !isPanning) return false;
		
		float dx = pos.relX() - lastMouseX;
		float dy = pos.relY() - lastMouseY;
		lastMouseX = pos.relX();
		lastMouseY = pos.relY();
		
		if(isGrabbed)
		{
			yaw += dx * rotateSensitivity;
			pitch = Mth.clamp(pitch + dy * rotateSensitivity, -90.0F, 90.0F);
		} else
		{
			panX += dx;
			panY += dy;
		}
		
		return true;
	}
	
	@Override
	protected boolean onMouseReleased(Point globalMousePos, MousePos pos, int button)
	{
		if(isGrabbed || isPanning)
		{
			isGrabbed = false;
			isPanning = false;
			return true;
		}
		return false;
	}
	
	@Override
	protected boolean onMouseScrolled(Point globalMousePos, MousePos pos, ScrollData delta)
	{
		if(zoomable && pos.isMouseWithin(this))
		{
			float factor = delta.scrollY() > 0 ? 1.25F : 0.8F;
			zoom = Mth.clamp(zoom * factor, minZoom, maxZoom);
			return true;
		}
		return false;
	}
	
	@Override
	public Object getIngredientUnderMouse(double mouseX, double mouseY)
	{
		if(!provideIngredient) return null;
		if(mouseX >= 0 && mouseY >= 0 && mouseX < width && mouseY < height)
		{
			var hit = pick(mouseX, mouseY);
			var it = getItemFromHitResult(hit);
			if(!it.isEmpty()) return it;
		}
		return null;
	}
	
	public ItemStack getItemFromHitResult()
	{
		return getItemFromHitResult(positionUnderCursor);
	}
	
	public ItemStack getItemFromHitResult(BlockHitResult hit)
	{
		var player = Minecraft.getInstance().player;
		if(hit != null && player != null)
		{
			var state = world.getBlockState(hit.getBlockPos());
			return state.getCloneItemStack(hit, world, hit.getBlockPos(), player);
		}
		return ItemStack.EMPTY;
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		positionUnderCursor = pos.isMouseWithin(this) ? pick(pos.relX(), pos.relY()) : null;
		
		var ps = gfx.gfx().pose();
		ps.pushPose();
		
		try
		{
			applyWorldTransform(ps);
			
			var mc = Minecraft.getInstance();
			var renderer = mc.getBlockRenderer();
			var buffers = gfx.gfx().bufferSource();
			
			collectRenderBuckets();
			
			RenderSystem.enableDepthTest();
			
			// Pass 1: Solid, cutout, and other opaque layers.
			for(var entry : renderBuckets.entrySet())
			{
				RenderType type = entry.getKey();
				if(isTranslucent(type)) continue;
				renderBucket(renderer, buffers, ps, type, entry.getValue());
			}
			for(var entry : fluidRenderBuckets.entrySet())
			{
				RenderType type = entry.getKey();
				if(isTranslucent(type)) continue;
				renderFluidBucket(renderer, buffers, ps, type, entry.getValue());
			}
			
			// Pass 2: Translucent layers.
			for(var entry : renderBuckets.entrySet())
			{
				RenderType type = entry.getKey();
				if(!isTranslucent(type)) continue;
				renderBucket(renderer, buffers, ps, type, entry.getValue());
			}
			for(var entry : fluidRenderBuckets.entrySet())
			{
				RenderType type = entry.getKey();
				if(!isTranslucent(type)) continue;
				renderFluidBucket(renderer, buffers, ps, type, entry.getValue());
			}
			
			RenderSystem.disableDepthTest();
		} finally
		{
			ps.popPose();
		}
	}
	
	private Matrix4f getWorldTransform()
	{
		var ps = new PoseStack();
		applyWorldTransform(ps);
		return ps.last().pose();
	}
	
	private void applyWorldTransform(PoseStack ps)
	{
		ps.translate(
				getUnscaledWidth() / 2.0F + (float) panX,
				getUnscaledHeight() / 2.0F + (float) panY,
				depthBias
		);
		
		float s = pixelsPerBlock();
		
		ps.scale(s, -s, s);
		
		ps.mulPose(Axis.XP.rotationDegrees(pitch));
		ps.mulPose(Axis.YP.rotationDegrees(yaw));
		ps.mulPose(Axis.YP.rotationDegrees(180));
		ps.mulPose(Axis.YP.rotationDegrees(45));
		
		ps.translate(-pivot.x, -pivot.y, -pivot.z);
	}
	
	private final Map<RenderType, List<Map.Entry<BlockPos, ModelData>>> renderBuckets = new LinkedHashMap<>();
	private final Map<RenderType, List<BlockPos>> fluidRenderBuckets = new LinkedHashMap<>();
	
	private void collectRenderBuckets()
	{
		renderBuckets.clear();
		fluidRenderBuckets.clear();
		
		var blockRenderer = Minecraft.getInstance().getBlockRenderer();
		var shaper = blockRenderer.getBlockModelShaper();
		
		for(BlockPos pos : world)
		{
			BlockState state = world.getBlockState(pos);
			if(state.is(Blocks.AIR)) continue;
			
			var model = shaper.getBlockModel(state);
			var rd = model.getModelData(world, pos, state, EMPTY);
			var tup = Map.entry(pos, rd);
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
	
	private boolean isTranslucent(RenderType type)
	{
		return type == RenderType.translucent()
				|| type == RenderType.tripwire();
	}
	
	private void renderBucket(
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
					random,
					entry.getValue(),
					type
			);
			ps.popPose();
		}
		
		buffers.endBatch(type);
	}
	
	private void renderFluidBucket(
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
	
	private float pixelsPerBlock()
	{
		return zoom * PIXELS_PER_BLOCK;
	}
	
	private Vec3 transformPoint(Matrix4fc matrix, Vec3 point)
	{
		Vector4f v = matrix.transform(new Vector4f(
				(float) point.x,
				(float) point.y,
				(float) point.z,
				1.0F
		));
		
		return new Vec3(v.x, v.y, v.z);
	}
	
	@Nullable
	public BlockHitResult pick(double relX, double relY)
	{
		Matrix4f inverse = getWorldTransform().invert();
		
		float s = pixelsPerBlock();
		
		Vec3 start = transformPoint(inverse, new Vec3(relX, relY, depthBias + 10000 * s));
		Vec3 end = transformPoint(inverse, new Vec3(relX, relY, depthBias - 10000 * s));
		
		AABB worldBounds = world.getWorldBoundary().inflate(1);
		start = worldBounds.clip(start, end).orElse(start);
		end = worldBounds.clip(end, start).orElse(end);
		
		if(start.distanceTo(end) > 1000)
			return null;
		
		for(BoxHit hit : GridTraversal.traversable(start, end))
		{
			BlockPos pos = hit.pos();
			BlockState state = world.getBlockState(pos);
			
			if(state.is(Blocks.AIR)) continue;
			
			VoxelShape shape = state.getShape(world, pos);
			if(shape.isEmpty()) continue;
			
			BlockHitResult result = shape.clip(start, end, pos);
			if(result != null) return result;
		}
		
		return null;
	}
}