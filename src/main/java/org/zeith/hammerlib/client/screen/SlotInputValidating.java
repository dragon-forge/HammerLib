package org.zeith.hammerlib.client.screen;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotInputValidating
		extends Slot
{
	public SlotInputValidating(Container pContainer, int index, int x, int y)
	{
		super(pContainer, index, x, y);
	}
	
	@Override
	public boolean mayPlace(ItemStack pStack)
	{
		return container.canPlaceItem(index, pStack);
	}
}
