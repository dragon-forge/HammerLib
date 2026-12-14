package org.zeith.hammerlib.api.blocks;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public interface IBlockItemRegisterListener
{
	default void onItemPreRegistered(Item item, ResourceLocation id) {}
	
	default void onItemPostRegistered(Item item, ResourceLocation id) {}
}