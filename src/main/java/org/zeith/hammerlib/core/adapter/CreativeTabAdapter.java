package org.zeith.hammerlib.core.adapter;

import com.google.common.base.Suppliers;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.zeith.hammerlib.api.items.*;
import org.zeith.hammerlib.event.listeners.TagsUpdateListener;
import org.zeith.hammerlib.util.java.Cast;
import org.zeith.hammerlib.util.java.tuples.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.*;
import java.util.stream.Collectors;

@EventBusSubscriber
public class CreativeTabAdapter
{
	private static final List<Tuple2<ItemLike, CreativeTab[]>> REGISTRARS = new ArrayList<>();
	private static final ThreadLocal<BuildCreativeModeTabContentsEvent> CONTEXT_EVENT = new ThreadLocal<>();
	
	private static final List<CreativeTab> CUSTOM_TABS = new ArrayList<>();
	private static final Map<CreativeModeTab, CreativeTab> REGISTERED = new ConcurrentHashMap<>();
	private static final Supplier<Set<ITabItem>> CUSTOM_TAB_ITEMS = Suppliers.memoize(() ->
			BuiltInRegistries.ITEM
					.stream()
					.filter(ITabItem.class::isInstance)
					.map(Cast.convertTo(ITabItem.class))
					.collect(Collectors.toSet())
	);
	
	private static final Function<ItemStack, CreativeModeTab[]> TABS_BY_ITEM = Util.memoize(item ->
			CreativeModeTabs.allTabs().stream().filter(tab -> tab.contains(item)).toArray(CreativeModeTab[]::new)
	);
	
	public static CreativeModeTab[] getTabs(ItemStack item)
	{
		return TABS_BY_ITEM.apply(item);
	}
	
	@SubscribeEvent
	public static void populate(BuildCreativeModeTabContentsEvent e)
	{
		CONTEXT_EVENT.set(e);
		try
		{
			Set<ItemStack> items = ItemStackLinkedSet.createTypeAndComponentsSet();
			
			CreativeModeTab cmt = e.getTab();
			CreativeTab tab = REGISTERED.get(cmt);
			if(tab != null)
			{
				for(ItemLike item : tab.contents())
				{
					if(item instanceof ITabItem i)
					{
						if(!i.shouldAddLastInCategory(tab))
							i.fillItemCategory(cmt, items);
						continue;
					}
					items.add(item.asItem().getDefaultInstance());
				}
			}
			
			CUSTOM_TAB_ITEMS.get()
					.stream()
					.sorted(Comparator.comparingDouble(i->i.getItemCategoryWeight(tab)))
					.filter(item -> item.shouldAddLastInCategory(tab))
					.forEach(item -> item.fillItemCategory(cmt, items));
			
			e.acceptAll(items);
		} finally
		{
			CONTEXT_EVENT.remove();
		}
	}
	
	public static HolderLookup.Provider contextRegistryAccess()
	{
		var e = CONTEXT_EVENT.get();
		return e != null ? e.getParameters().holders() : TagsUpdateListener.getRegistryAccess();
	}
	
	public static Map<CreativeModeTab, CreativeTab> getRegistered()
	{
		return REGISTERED;
	}
	
	public static List<CreativeTab> getCustomTabs()
	{
		return CUSTOM_TABS;
	}
	
	/**
	 * Assigns one or more creative tabs to an item.
	 *
	 * @param item
	 * 		the item to assign the creative tabs to
	 * @param tabs
	 * 		the creative tabs to assign
	 * @param <T>
	 * 		the type of the item
	 *
	 * @return the item with the assigned creative tabs
	 */
	public static <T extends ItemLike> T bindTab(T item, CreativeTab... tabs)
	{
		REGISTRARS.add(Tuples.immutable(item, tabs)); // store ItemLike(s) so that if that is a block, it would unwrap properly.
		return item;
	}
	
	public static void deque()
	{
		while(!REGISTRARS.isEmpty())
		{
			var tup = REGISTRARS.remove(0);
			for(var t : tup.b()) t.add(tup.a());
		}
	}
}