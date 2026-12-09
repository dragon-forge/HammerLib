package org.zeith.hammerlib.core.adapter.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface INetMenuFactory<T extends AbstractContainerMenu, DATA>
{
	T create(int windowId, Inventory inv, DATA data);
}