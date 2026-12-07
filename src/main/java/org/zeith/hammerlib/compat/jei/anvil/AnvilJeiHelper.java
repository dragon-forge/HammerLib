package org.zeith.hammerlib.compat.jei.anvil;

import lombok.RequiredArgsConstructor;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.recipe.vanilla.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.HammerLib;
import org.zeith.hammerlib.abstractions.recipes.IAnvilRepairVisualizer;
import org.zeith.hammerlib.proxy.HLConstants;

import java.util.*;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class AnvilJeiHelper
{
	private static @Nullable AnvilMenu ANVIL_MENU = null;
	
	final IIngredientHelper<ItemStack> ingredientHelper;
	final IVanillaRecipeFactory vanillaRecipeFactory;
	
	ItemStack getAnvilOutput(ItemStack leftStack, ItemStack rightStack)
	{
		AnvilMenu result = setAnvilMenu(getFakeAnvilMenu(), leftStack, rightStack);
		if(result == null)
		{
			return ItemStack.EMPTY;
		}
		Slot resultSlot = result.getSlot(AnvilMenu.RESULT_SLOT);
		return resultSlot.getItem().copy();
	}
	
	public Stream<IJeiAnvilRecipe> getRepairRecipes(IAnvilRepairVisualizer repairData)
	{
		Ingredient repairIngredient = repairData.getRepairIngredient();
		List<ItemStack> repairables = repairData.getRepairables();
		
		List<ItemStack> repairMaterials = List.of(repairIngredient.getItems());
		
		return repairables
				.stream()
				.mapMulti((itemStack, consumer) ->
				{
					String uid = ingredientHelper.getResourceLocation(itemStack).toString();
					String ingredientIdPath = sanitizePath(uid);
					String itemModId = ingredientHelper.getResourceLocation(itemStack).getNamespace();
					
					ItemStack damagedThreeQuarters = itemStack.copy();
					damagedThreeQuarters.setDamageValue(damagedThreeQuarters.getMaxDamage() * 3 / 4);
					ItemStack sameItemOutput = getAnvilOutput(damagedThreeQuarters, damagedThreeQuarters);
					
					var damagedThreeQuartersSingletonList = List.of(damagedThreeQuarters);
					
					if(!sameItemOutput.isEmpty() && repairData.showRepairWithSelf())
					{
						IJeiAnvilRecipe repairWithSame = vanillaRecipeFactory.createAnvilRecipe(
								damagedThreeQuartersSingletonList,
								damagedThreeQuartersSingletonList,
								List.of(sameItemOutput),
								HLConstants.id(itemModId + "/anvil.self_repair." + ingredientIdPath)
						);
						consumer.accept(repairWithSame);
					}
					
					if(!repairMaterials.isEmpty() && repairData.showRepairWithMaterial())
					{
						ItemStack damagedFully = itemStack.copy();
						damagedFully.setDamageValue(damagedFully.getMaxDamage());
						ItemStack materialOutput = getAnvilOutput(damagedFully, repairMaterials.getFirst());
						if(!materialOutput.isEmpty())
						{
							IJeiAnvilRecipe repairWithMaterial = vanillaRecipeFactory.createAnvilRecipe(
									List.of(damagedFully),
									repairMaterials,
									List.of(materialOutput),
									HLConstants.id(itemModId + "/anvil.materials_repair." + ingredientIdPath)
							);
							consumer.accept(repairWithMaterial);
						}
					}
				});
	}
	
	public static String sanitizePath(String path)
	{
		char[] charArray = path.toCharArray();
		boolean valid = true;
		for(int i = 0; i < charArray.length; i++)
		{
			char c = charArray[i];
			if(!ResourceLocation.validPathChar(c))
			{
				charArray[i] = '.';
				valid = false;
			}
		}
		if(valid)
		{
			return path;
		}
		return new String(charArray);
	}
	
	public static AnvilMenu getFakeAnvilMenu()
	{
		if(ANVIL_MENU == null)
		{
			Minecraft minecraft = Minecraft.getInstance();
			Player player = Objects.requireNonNull(minecraft.player);
			Inventory fakeInventory = new Inventory(player);
			ANVIL_MENU = new AnvilMenu(0, fakeInventory);
		}
		return ANVIL_MENU;
	}
	
	@Nullable
	public static AnvilMenu setAnvilMenu(AnvilMenu anvilMenu, ItemStack leftStack, ItemStack rightStack)
	{
		try
		{
			Slot leftSlot = anvilMenu.slots.get(0);
			Slot rightSlot = anvilMenu.slots.get(1);
			
			// setting the stack triggers a recalculation of the recipe, so avoid it when possible
			if(leftSlot.getItem() != leftStack)
			{
				leftSlot.set(leftStack);
			}
			if(rightSlot.getItem() != rightStack)
			{
				rightSlot.set(rightStack);
			}
			return anvilMenu;
		} catch(RuntimeException | LinkageError e)
		{
			String left = getItemStackInfo(leftStack);
			String right = getItemStackInfo(rightStack);
			HammerLib.LOG.error("Could not set anvil recipe for: ({} and {}).", left, right, e);
			return null;
		}
	}
	
	private static String getItemStackInfo(@Nullable ItemStack itemStack)
	{
		if(itemStack == null) return "null";
		Item item = itemStack.getItem();
		String itemName = getItemName(item);
		String components = itemStack.getComponentsPatch().toString();
		return itemStack + " " + itemName + " components:" + components;
	}
	
	private static String getItemName(Item item)
	{
		Registry<Item> itemRegistry = BuiltInRegistries.ITEM;
		ResourceLocation key = itemRegistry.getKey(item);
		
		if(key != null)
		{
			return key.toString();
		} else if(item instanceof BlockItem blockItem)
		{
			final String blockName = getBlockName(blockItem);
			return "BlockItem(" + blockName + ")";
		}
		return item.getClass().getName();
	}
	
	private static String getBlockName(BlockItem blockItem)
	{
		Block block = blockItem.getBlock();
		if(block == null)
		{
			return "null";
		}
		Registry<Block> blockRegistry = BuiltInRegistries.BLOCK;
		ResourceLocation key = blockRegistry.getKey(block);
		if(key != null)
		{
			return key.toString();
		}
		return block.getClass().getName();
	}
}
