package org.zeith.hammerlib.client.screen;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotDisabled
		extends Slot
{
	public SlotDisabled(Container pContainer, int pSlot, int pX, int pY)
	{
		super(pContainer, pSlot, pX, pY);
	}
	
	@Override
	public boolean mayPlace(ItemStack pStack)
	{
		return false;
	}
	
	@Override
	public boolean mayPickup(Player pPlayer)
	{
		return false;
	}
}