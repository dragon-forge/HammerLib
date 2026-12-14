package org.zeith.hammerlib.api.items;

import net.minecraft.world.item.*;

import java.util.*;

public interface ITabItem
{
	default boolean allowedIn(CreativeModeTab tab)
	{
		if(getCreativeTabs().stream().anyMatch(t -> t == tab)) return true;
		CreativeModeTab creativemodetab = this.getItemCategory();
		return creativemodetab != null && tab == creativemodetab;
	}
	
	CreativeModeTab getItemCategory();
	
	default Set<CreativeModeTab> getCreativeTabs()
	{
		var c = getItemCategory();
		return c != null ? Collections.singleton(c) : Collections.emptySet();
	}
	
	default void fillItemCategory(CreativeModeTab tab, Set<ItemStack> items)
	{
		if(allowedIn(tab))
		{
			items.add(((Item) this).getDefaultInstance());
		}
	}
	
	default float getItemCategoryWeight(CreativeTab tab)
	{
		return 0F;
	}
	
	default boolean shouldAddLastInCategory(CreativeTab tab)
	{
		return true;
	}
}