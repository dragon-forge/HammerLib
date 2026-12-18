package org.zeith.hammerlib.util.mcf;

import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceLocation;

public record TranslationGroup(String category)
{
	public MutableComponent translate(ResourceLocation path)
	{
		return Component.translatable(path.toLanguageKey(category));
	}
	
	public MutableComponent translate(String suffix, ResourceLocation path)
	{
		return Component.translatable(path.toLanguageKey(category, suffix));
	}
	
	public MutableComponent translate(ResourceLocation path, Object... args)
	{
		return Component.translatable(path.toLanguageKey(category), args);
	}
	
	public MutableComponent translate(String suffix, ResourceLocation path, Object... args)
	{
		return Component.translatable(path.toLanguageKey(category, suffix), args);
	}
}