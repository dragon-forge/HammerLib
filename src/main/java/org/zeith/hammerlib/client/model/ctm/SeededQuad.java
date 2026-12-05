package org.zeith.hammerlib.client.model.ctm;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

public class SeededQuad
{
	public static final FaceBakery FACE_BAKERY = new FaceBakery();
	
	public static final SeededQuad EMPTY = new SeededQuad(new BakedQuad[0]);
	
	protected final BakedQuad[] quads;
	
	public SeededQuad(BakedQuad[] quads)
	{
		this.quads = quads;
	}
	
	public void emit(RandomSource rng, ImmutableList.Builder<BakedQuad> emitter)
	{
		if(this == EMPTY || quads.length == 0) return;
		var q = quads[rng.nextInt(quads.length)];
		if(q != null) emitter.add(q);
	}
	
	public static SeededQuad bakeSeededQuad(Vector3f faceMin, Vector3f faceMax, BlockElementFace f, CTMTextureSpriteProvider spriteProvider, Direction face, ModelState trasnform, BlockElementRotation rotation, boolean uvlock_unused, boolean shade)
	{
		var sprites = spriteProvider.getSprites(face);
		BakedQuad[] quads = new BakedQuad[sprites.length];
		for(int i = 0; i < quads.length; i++)
		{
			quads[i] = FACE_BAKERY.bakeQuad(
					faceMin, faceMax,
					f,
					sprites[i], face, trasnform, rotation, shade
			);
		}
		return new SeededQuad(quads);
	}
}
