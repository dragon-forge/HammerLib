package org.zeith.hammerlib.client.model.ctm;

import com.google.common.collect.ImmutableMap;
import com.google.gson.*;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.client.model.*;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.Map;
import java.util.function.Function;

@LoadUnbakedGeometry(path = "ctm")
public class UnbakedConnectedModel
		implements IUnbakedGeometry<UnbakedConnectedModel>
{
	protected final Map<String, CTMTextureLocationProvider> textures;
	protected final ConnectedModelUvs uv;
	protected final AABB boundary;
	protected final boolean ambientOcclusion;
	
	public UnbakedConnectedModel(JsonObject obj, JsonDeserializationContext context)
			throws JsonParseException
	{
		ConnectedModelTextureData data = context.deserialize(obj, ConnectedModelTextureData.class);
		if(data != null) data.fix();
		
		if(data == null || !data.isValid())
			throw new JsonParseException("Couldn't deserialize a ConnectedModelTextureData");
		
		this.uv = data.uv;
		
		this.boundary = new AABB(data.min.x, data.min.y, data.min.z, data.max.x, data.max.y, data.max.z);
		
		this.textures = parseTextures(obj.getAsJsonObject("textures"));
		
		this.ambientOcclusion = GsonHelper.getAsBoolean(obj, "ambient_occlusion", true);
	}
	
	public static Map<String, CTMTextureLocationProvider> parseTextures(JsonObject textures)
	{
		ImmutableMap.Builder<String, CTMTextureLocationProvider> map = ImmutableMap.builder();
		
		for(var e : textures.entrySet())
		{
			var v = CTMTextureLocationProvider.parse(e.getValue());
			if(v == null) throw new JsonParseException("Unable to parse textures JSON: " + e.getValue());
			map.put(e.getKey(), v);
		}
		
		return map.build();
	}
	
	@Override
	public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides)
	{
		ImmutableMap.Builder<String, CTMTextureSpriteProvider> spriteMap = ImmutableMap.builder();
		for(var e : textures.entrySet())
			spriteMap.put(e.getKey(), e.getValue().bake(spriteGetter.compose(res -> new Material(InventoryMenu.BLOCK_ATLAS, res))));
		
		var renderTypeHint = context.getRenderTypeHint();
		var renderTypes = renderTypeHint != null ? context.getRenderType(renderTypeHint) : context.getRenderType(Resources.location("cutout"));
		
		return new BakedConnectedModel(spriteMap.build(), uv, boundary, renderTypes, ambientOcclusion);
	}
}
