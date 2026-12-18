package org.zeith.hammerlib.client.screen;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotOutputOnly
		extends Slot
{
	public SlotOutputOnly(Container pContainer, int pSlot, int pX, int pY)
	{
		super(pContainer, pSlot, pX, pY);
	}
	
	@Override
	public boolean mayPlace(ItemStack pStack)
	{
		return false;
	}
}