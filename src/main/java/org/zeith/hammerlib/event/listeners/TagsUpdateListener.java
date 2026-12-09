package org.zeith.hammerlib.event.listeners;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.zeith.hammerlib.util.SidedLocal;

import java.util.*;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

@EventBusSubscriber
public class TagsUpdateListener
{
	private static final SidedLocal<RegistryAccess> REGISTRY_ACCESS = SidedLocal.initializeForBoth(() -> RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
	private static final Map<ResourceKey<? extends Registry>, Map> TAG_CACHE = new HashMap<>();
	
	public static final ICondition.IContext REMOTE_TAG_ACCESS = new ICondition.IContext()
	{
		@Override
		public <T> Map<ResourceLocation, Collection<Holder<T>>> getAllTags(ResourceKey<? extends Registry<T>> registry)
		{
			if(TAG_CACHE.containsKey(registry))
				return TAG_CACHE.get(registry);
			
			Map<ResourceLocation, Collection<Holder<T>>> gen = REGISTRY_ACCESS
					.get()
					.registry(registry)
					.map(Registry::getTags)
					.stream()
					.flatMap(UnaryOperator.identity())
					.collect(Collectors.toMap(
									tag -> tag.getFirst().location(),
									tag -> tag.getSecond().stream().toList()
							)
					);
			
			TAG_CACHE.put(registry, gen);
			
			return gen;
		}
	};
	
	public static RegistryAccess getRegistryAccess()
	{
		return REGISTRY_ACCESS.get();
	}
	
	public static RegistryAccess getRegistryAccess(LogicalSide side)
	{
		return REGISTRY_ACCESS.get(side);
	}
	
	@SubscribeEvent
	public static void receiveClientsideTags(TagsUpdatedEvent e)
	{
		if(e.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED)
		{
			REGISTRY_ACCESS.set(LogicalSide.CLIENT, e.getRegistryAccess());
			TAG_CACHE.clear();
		} else if(e.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)
		{
			REGISTRY_ACCESS.set(LogicalSide.SERVER, e.getRegistryAccess());
		}
	}
}