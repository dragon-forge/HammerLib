package org.zeith.hammerlib.abstractions.recipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public interface IAnvilRepairVisualizer
{
	Ingredient getRepairIngredient();
	
	List<ItemStack> getRepairables();
	
	boolean showRepairWithMaterial();
	
	boolean showRepairWithSelf();
	
	record SimpleAnvilRepairVisual(Ingredient repairIngredient, List<ItemStack> repairables, boolean showRepairWithMaterial, boolean showRepairWithSelf)
			implements IAnvilRepairVisualizer
	{
		@Override
		public Ingredient getRepairIngredient()
		{
			return repairIngredient;
		}
		
		@Override
		public List<ItemStack> getRepairables()
		{
			return repairables;
		}
	}
}