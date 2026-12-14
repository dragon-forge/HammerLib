package org.zeith.hammerlib.client.model.ctm;

import com.google.common.collect.ImmutableList;
import lombok.extern.log4j.Log4j2;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.*;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.*;
import org.joml.Vector3f;
import org.zeith.hammerlib.api.blocks.ctm.*;
import org.zeith.hammerlib.client.model.IBakedModel;

import java.util.*;

@Log4j2
public class BakedConnectedModel
		implements IBakedModel
{
	protected final CTMTextureSpriteProvider particle;
	protected final @Unmodifiable Map<String, CTMTextureSpriteProvider> textures;
	protected final ConnectedModelUvs uv;
	protected final AABB boundary;
	protected final RenderTypeGroup renderTypes;
	
	protected final DirectionalQuadSet[] faces;
	protected final boolean ambientOcclusion;
	
	protected final ChunkRenderTypeSet blockRenderTypes;
	protected final List<RenderType> itemRenderTypes;
	protected final List<RenderType> fabulousItemRenderTypes;
	
	private static final FaceData EMPTY_FACE = FaceData.standalone();
	
	public BakedConnectedModel(@Unmodifiable Map<String, CTMTextureSpriteProvider> textures, ConnectedModelUvs uv, AABB boundary, RenderTypeGroup renderTypes, boolean ambientOcclusion)
	{
		this.particle = textures.get("particle");
		this.textures = textures;
		this.uv = uv;
		this.boundary = boundary;
		this.faces = makeQuads();
		this.ambientOcclusion = ambientOcclusion;
		
		this.renderTypes = renderTypes;
		this.blockRenderTypes = !renderTypes.isEmpty() ? ChunkRenderTypeSet.of(renderTypes.block()) : null;
		this.itemRenderTypes = !renderTypes.isEmpty() ? List.of(renderTypes.entity()) : null;
		this.fabulousItemRenderTypes = !renderTypes.isEmpty() ? List.of(renderTypes.entityFabulous()) : null;
	}
	
	@Override
	public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData)
	{
		if(!modelData.has(ConnectedBlockState.BLOCK_CONNECTIONS))
			return modelData
					.derive()
					.with(ConnectedBlockState.BLOCK_CONNECTIONS, ConnectedBlockState.gather(level, pos, state, modelData.get(IFacePredicate.CTM_FACE_PREDICATE)))
					.build();
		return modelData;
	}
	
	@Override
	public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData mData, @Nullable RenderType renderType)
	{
		// There are no unculled quads here.
		if(side == null)
			return Collections.emptyList();
		
		var fd = mData.get(ConnectedBlockState.BLOCK_CONNECTIONS);
		var data = fd != null ? fd.getFace(side) : EMPTY_FACE;
		
		var random = rand.forkPositional().at(side.ordinal(), 0, 0);
		
		ImmutableList.Builder<BakedQuad> quads = ImmutableList.builder();
		
		gatherQuads(data, side, random, quads);
		
		return quads.build();
	}
	
	protected void gatherQuads(FaceData face, Direction side, RandomSource random, ImmutableList.Builder<BakedQuad> builder)
	{
		DirectionalQuadSet quadSet = this.faces[side.ordinal()];
		
		// Always add base
		quadSet.base.emit(random, builder);
		
		for(int i = 0; i < 4; i++)
		{
			switch(face.edges[i])
			{
				case FULL -> quadSet.edgesFull[i].emit(random, builder);
				case SHORT -> quadSet.edgesShort[i].emit(random, builder);
			}
			
			switch(face.corners[i])
			{
				case INNER -> quadSet.innerCorners[i].emit(random, builder);
				case LINE_HORIZONTAL -> quadSet.cornerHorizLines[i].emit(random, builder);
				case OUTER -> quadSet.outerCorners[i].emit(random, builder);
				case LINE_VERTICAL -> quadSet.cornerVertLines[i].emit(random, builder);
			}
		}
	}
	
	@Override
	public boolean useAmbientOcclusion()
	{
		return ambientOcclusion;
	}
	
	@Override
	public boolean isGui3d()
	{
		return true;
	}
	
	@Override
	public boolean usesBlockLight()
	{
		return true;
	}
	
	@Override
	public boolean isCustomRenderer()
	{
		return false;
	}
	
	@Override
	public TextureAtlasSprite getParticleIcon()
	{
		var f = particle.getSprites(Direction.UP);
		return f[(int) (Math.random() * f.length)];
	}
	
	@Override
	public ItemOverrides getOverrides()
	{
		return ItemOverrides.EMPTY;
	}
	
	@Override
	public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data)
	{
		if(blockRenderTypes != null)
			return blockRenderTypes;
		return IBakedModel.super.getRenderTypes(state, rand, data);
	}
	
	@Override
	public List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous)
	{
		if(!fabulous)
		{
			if(itemRenderTypes != null)
				return itemRenderTypes;
		} else
		{
			if(fabulousItemRenderTypes != null)
				return fabulousItemRenderTypes;
		}
		return IBakedModel.super.getRenderTypes(itemStack, fabulous);
	}
	
	protected DirectionalQuadSet[] makeQuads()
	{
		DirectionalQuadSet[] quads = new DirectionalQuadSet[6];
		
		var boundary = this.boundary;
		Vector3f min = new Vector3f((float) boundary.minX, (float) boundary.minY, (float) boundary.minZ);
		Vector3f max = new Vector3f((float) boundary.maxX, (float) boundary.maxY, (float) boundary.maxZ);
		
		float rescale = uv.size / 16F;
		
		final float pushout = 0.03F;
		
		for(var face : Direction.values())
		{
			int f = face.ordinal();
			
			DirectionalQuadSet set = new DirectionalQuadSet();
			
			set.base = SeededQuad.bakeSeededQuad(
					min, max,
					uv.base,
					textures.get(uv.base.texture()), face, BlockModelRotation.X0_Y0, null, false, true
			);
			
			for(int i = 0; i < 4; i++)
			{
				set.edgesFull[i] = makeEdgeQuad(min, max, face, uv.full_edges, i, rescale, pushout);
				set.edgesShort[i] = makeEdgeQuad(min, max, face, uv.short_edges, i, rescale, pushout);
			}
			
			for(int i = 0; i < 4; i++)
			{
				set.innerCorners[i] = makeCorneredQuad(min, max, face, uv.inner, i, rescale, pushout);
				set.cornerHorizLines[i] = makeCorneredQuad(min, max, face, uv.horiz_corners, i, rescale, pushout);
				set.outerCorners[i] = makeCorneredQuad(min, max, face, uv.outer, i, rescale, pushout);
				set.cornerVertLines[i] = makeCorneredQuad(min, max, face, uv.vert_corners, i, rescale, pushout);
			}
			
			quads[f] = set;
		}
		
		return quads;
	}
	
	public SeededQuad makeEdgeQuad(Vector3f min, Vector3f max, Direction face, EdgeData ctr, int index, float rescale, float pushout)
	{
		if(ctr.isZeroArea(index))
			return SeededQuad.EMPTY;
		
		var f = ctr.getByIndex(index);
		var tex = textures.get(f.texture());
		var u = f.uv();
		
		float width = (u.uvs[2] - u.uvs[0]) * rescale, halfWidth = width / 2F;
		float height = (u.uvs[3] - u.uvs[1]) * rescale, halfHeight = height / 2F;
		
		Vector3f faceMin = new Vector3f(min);
		Vector3f faceMax = new Vector3f(max);
		
		float minX = 0, maxX = 16, minY = 0, maxY = 16;
		switch(index % 4)
		{
			case 0 -> // top
			{
				minX = 8F - halfWidth;
				maxX = 8F + halfWidth;
				maxY = height;
			}
			case 1 -> // right
			{
				minX = 16 - width;
				minY = 8F - halfHeight;
				maxY = 8F + halfHeight;
			}
			case 2 -> // bottom
			{
				minX = 8F - halfWidth;
				maxX = 8F + halfWidth;
				minY = 16 - height;
			}
			case 3 -> // left
			{
				maxX = width;
				minY = 8F - halfHeight;
				maxY = 8F + halfHeight;
			}
			default -> {}
		}
		
		switch(face.getAxis())
		{
			case X ->
			{
				faceMin.z = minX;
				faceMax.z = maxX;
				
				faceMin.y = 16 - maxY;
				faceMax.y = 16 - minY;
			}
			case Y ->
			{
				faceMin.x = minX;
				faceMax.x = maxX;
				
				faceMin.z = minY;
				faceMax.z = maxY;
			}
			case Z ->
			{
				faceMin.x = minX;
				faceMax.x = maxX;
				
				faceMin.y = 16 - maxY;
				faceMax.y = 16 - minY;
			}
		}
		
		if(face == Direction.EAST)
		{
			faceMin.z = 16 - maxX;
			faceMax.z = 16 - minX;
		} else if(face == Direction.NORTH)
		{
			faceMin.x = 16 - maxX;
			faceMax.x = 16 - minX;
		} else if(face == Direction.DOWN)
		{
			faceMin.z = 16 - maxY;
			faceMax.z = 16 - minY;
		}

//		int xOff = Math.abs(face.getXOffset()), yOff = Math.abs(face.getYOffset()), zOff = Math.abs(face.getZOffset());
//		faceMin.add(-pushout * xOff, -pushout * yOff, -pushout * zOff);
//		faceMax.add(pushout * xOff, pushout * yOff, pushout * zOff);
		
		faceMin.add(-pushout, -pushout, -pushout);
		faceMax.add(pushout, pushout, pushout);
		
		return SeededQuad.bakeSeededQuad(
				faceMin, faceMax,
				f,
				tex, face, BlockModelRotation.X0_Y0, null, false, true
		);
	}
	
	public SeededQuad makeCorneredQuad(Vector3f min, Vector3f max, Direction face, CornerData ctr, int index, float rescale, float pushout)
	{
		if(ctr.isZeroArea(index)) return SeededQuad.EMPTY;
		
		var f = ctr.getByIndex(index);
		var tex = textures.get(f.texture());
		var u = f.uv();
		float width = (u.uvs[2] - u.uvs[0]) * rescale;
		float height = (u.uvs[3] - u.uvs[1]) * rescale;
		
		Vector3f faceMin = new Vector3f(min);
		Vector3f faceMax = new Vector3f(max);
		
		float minX = 0, maxX = 16, minY = 0, maxY = 16;
		switch(index % 4)
		{
			case 0 -> // top-left
			{
				maxX = width;
				maxY = height;
			}
			case 1 -> // top-right
			{
				minX = 16 - width;
				maxY = height;
			}
			case 2 -> // bottom-right
			{
				minX = 16 - width;
				minY = 16 - height;
			}
			case 3 -> // bottom-left
			{
				maxX = width;
				minY = 16 - height;
			}
			default -> {}
		}
		
		switch(face.getAxis())
		{
			case X ->
			{
				faceMin.z = minX;
				faceMax.z = maxX;
				
				faceMin.y = 16 - maxY;
				faceMax.y = 16 - minY;
			}
			case Y ->
			{
				faceMin.x = minX;
				faceMax.x = maxX;
				
				faceMin.z = minY;
				faceMax.z = maxY;
			}
			case Z ->
			{
				faceMin.x = minX;
				faceMax.x = maxX;
				
				faceMin.y = 16 - maxY;
				faceMax.y = 16 - minY;
			}
		}
		
		if(face == Direction.EAST)
		{
			faceMin.z = 16 - maxX;
			faceMax.z = 16 - minX;
		} else if(face == Direction.NORTH)
		{
			faceMin.x = 16 - maxX;
			faceMax.x = 16 - minX;
		} else if(face == Direction.DOWN)
		{
			faceMin.z = 16 - maxY;
			faceMax.z = 16 - minY;
		}
		
		faceMin.add(-pushout, -pushout, -pushout);
		faceMax.add(pushout, pushout, pushout);
		
		return SeededQuad.bakeSeededQuad(
				faceMin, faceMax,
				f,
				tex, face, BlockModelRotation.X0_Y0, null, false, true
		);
	}
}