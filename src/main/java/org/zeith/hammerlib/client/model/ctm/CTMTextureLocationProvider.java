package org.zeith.hammerlib.client.model.ctm;

import com.google.gson.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;
import java.util.function.Function;

public class CTMTextureLocationProvider
{
	protected final ResourceLocation[][] txMatrix = new ResourceLocation[6][];
	
	public static CTMTextureLocationProvider parse(JsonElement element)
	{
		if(element instanceof JsonObject o)
		{
			CTMTextureLocationProvider prov = new CTMTextureLocationProvider();
			for(Map.Entry<String, JsonElement> e : o.entrySet())
			{
				var face = Direction.byName(e.getKey());
				if(face == null)
				{
					// "all" will default things first, so we can then have overrides.
					if("all".equals(e.getKey()))
					{
						var locs = parseLocations(e.getValue());
						Arrays.fill(prov.txMatrix, locs);
						continue;
					}
					return null;
				}
				prov.txMatrix[face.ordinal()] = parseLocations(e.getValue());
			}
			return prov;
		}
		return simple(parseLocations(element));
	}
	
	private static ResourceLocation[] parseLocations(JsonElement element)
	{
		if(element instanceof JsonArray a)
		{
			var locs = new ResourceLocation[a.size()];
			for(int i = 0; i < locs.length; i++)
				locs[i] = Resources.location(a.get(i).getAsString());
			return locs;
		} else
			return new ResourceLocation[] {Resources.location(element.getAsString())};
	}
	
	private static CTMTextureLocationProvider simple(ResourceLocation... locations)
	{
		CTMTextureLocationProvider prov = new CTMTextureLocationProvider();
		Arrays.fill(prov.txMatrix, locations);
		return prov;
	}
	
	public Set<ResourceLocation> getAllTextures()
	{
		Set<ResourceLocation> locations = new HashSet<>();
		for(var matrix : txMatrix)
			locations.addAll(Arrays.asList(matrix));
		return locations;
	}
	
	public CTMTextureSpriteProvider bake(Function<ResourceLocation, TextureAtlasSprite> spriteGetter)
	{
		CTMTextureSpriteProvider spriteProvider = new CTMTextureSpriteProvider();
		for(int i = 0; i < 6; i++)
		{
			var lArr = txMatrix[i];
			var sArr = spriteProvider.spriteMatrix[i] = new TextureAtlasSprite[lArr.length];
			for(int j = 0; j < lArr.length; j++)
				sArr[j] = spriteGetter.apply(lArr[j]);
		}
		return spriteProvider;
	}
}