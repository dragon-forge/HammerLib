package org.zeith.hammerlib.abstractions.recipes;

import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.UnmodifiableView;
import org.zeith.hammerlib.HammerLib;
import org.zeith.hammerlib.event.listeners.TagsUpdateListener;
import org.zeith.hammerlib.util.java.Cast;
import org.zeith.hammerlib.util.java.consumers.Consumer2;
import org.zeith.hammerlib.util.java.tuples.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

public class RecipeVisualizationRegistry
{
	private final Map<RecipeType<?>, IRecipeVisualizer<?, ?>> registry = new HashMap<>();
	private final List<IAnvilRepairVisualizer> anvilRepairRegistry = new ArrayList<>();
	
	protected <T extends Recipe<?>> void register(RecipeType<T> type, IRecipeVisualizer<T, ?> visualizer)
	{
		synchronized(registry)
		{
			registry.put(type, visualizer);
		}
	}
	
	@UnmodifiableView
	public List<IAnvilRepairVisualizer> getAnvilRepairRegistry()
	{
		return Collections.unmodifiableList(anvilRepairRegistry);
	}
	
	protected void registerAnvilRepair(IAnvilRepairVisualizer repair)
	{
		synchronized(anvilRepairRegistry)
		{
			anvilRepairRegistry.add(repair);
		}
	}
	
	public <T extends Recipe<?>> Optional<IRecipeVisualizer<T, ?>> getVisualizer(RecipeType<T> type)
	{
		return Optional.ofNullable(Cast.cast(registry.get(type)));
	}
	
	public Stream<RecipeType<?>> getVisualizedRecipeTypes()
	{
		return registry.keySet().stream();
	}
	
	public Stream<Tuple2<RecipeType<?>, IRecipeVisualizer<?, ?>>> getVisualizedEntries()
	{
		return registry.entrySet()
		               .stream()
		               .map(e -> Tuples.immutable(e.getKey(), e.getValue()));
	}
	
	public void reload()
	{
		registry.clear();
		anvilRepairRegistry.clear();
		
		var evt = new RegisterRecipeVisualizationEvent(this);
		HammerLib.postEvent(evt);
		HammerLib.postNeoEvent(evt);
		
		for(RecipeType<?> type : BuiltInRegistries.RECIPE_TYPE)
		{
			if(type instanceof IVisualizedRecipeType<?> visual)
			{
				AtomicReference<IRecipeVisualizer<?, ?>> visualizer = new AtomicReference<>();
				visual.initVisuals(visualizer::set);
				var vis = visualizer.get();
				if(vis != null)
					register(type, Cast.cast(vis));
			}
		}
	}
	
	public static class RegisterRecipeVisualizationEvent
			extends Event
	{
		protected final RecipeVisualizationRegistry registry;
		
		public RegisterRecipeVisualizationEvent(RecipeVisualizationRegistry registry)
		{
			this.registry = registry;
		}
		
		public RecipeVisualizationRegistry registry()
		{
			return registry;
		}
		
		public RegistryAccess getRegistries()
		{
			return TagsUpdateListener.getRegistryAccess();
		}
		
		public <T extends Recipe<?>> void register(RecipeType<T> type, IRecipeVisualizer<T, ?> visualizer)
		{
			registry.register(type, visualizer);
		}
		
		public void registerAnvilRepair(Ingredient repairIngredient, ItemStack... repairables)
		{
			registerAnvilRepair(repairIngredient, true, true, NonNullList.of(ItemStack.EMPTY, repairables));
		}
		
		public void registerAnvilRepair(Ingredient repairIngredient, boolean showRepairWithMaterial, boolean showRepairWithSelf, ItemStack... repairables)
		{
			registerAnvilRepair(repairIngredient, showRepairWithMaterial, showRepairWithSelf, NonNullList.of(ItemStack.EMPTY, repairables));
		}
		
		public void registerAnvilRepair(Ingredient repairIngredient, boolean showRepairWithMaterial, boolean showRepairWithSelf, List<ItemStack> repairables)
		{
			registerAnvilRepair(new IAnvilRepairVisualizer.SimpleAnvilRepairVisual(repairIngredient, repairables, showRepairWithMaterial, showRepairWithSelf));
		}
		
		public void registerAnvilRepair(IAnvilRepairVisualizer repair)
		{
			registry.registerAnvilRepair(repair);
		}
	}
	
	public static class RegisterIngredientInfoEvent
			extends Event
	{
		protected final Consumer2<List<ItemStack>, Component[]> stackInfo;
		protected final Consumer2<List<FluidStack>, Component[]> fluidInfo;
		
		public RegisterIngredientInfoEvent(Consumer2<List<ItemStack>, Component[]> stackInfo, Consumer2<List<FluidStack>, Component[]> fluidInfo)
		{
			this.stackInfo = stackInfo;
			this.fluidInfo = fluidInfo;
		}
		
		public <T extends Recipe<?>> void registerStack(ItemStack item, Component... tooltip)
		{
			stackInfo.accept(List.of(item), tooltip);
		}
		
		public <T extends Recipe<?>> void registerStacks(List<ItemStack> items, Component... tooltip)
		{
			stackInfo.accept(items, tooltip);
		}
		
		public <T extends Recipe<?>> void registerFluid(FluidStack fluid, Component... tooltip)
		{
			fluidInfo.accept(List.of(fluid), tooltip);
		}
		
		public <T extends Recipe<?>> void registerFluids(List<FluidStack> fluids, Component... tooltip)
		{
			fluidInfo.accept(fluids, tooltip);
		}
	}
}