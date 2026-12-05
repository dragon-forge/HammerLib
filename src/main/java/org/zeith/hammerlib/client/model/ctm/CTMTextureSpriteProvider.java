package org.zeith.hammerlib.client.model.ctm;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

public class CTMTextureSpriteProvider
{
	protected final TextureAtlasSprite[][] spriteMatrix = new TextureAtlasSprite[6][];
	
	public TextureAtlasSprite[] getSprites(Direction face)
	{
		return spriteMatrix[face.ordinal()];
	}
}