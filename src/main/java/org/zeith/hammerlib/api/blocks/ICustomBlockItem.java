package org.zeith.hammerlib.api.blocks;

import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;

/**
 * Interface to be implemented by blocks that have custom {@link BlockItem}s.
 */
public interface ICustomBlockItem
{
	/**
	 * Creates and returns the custom {@link BlockItem} for this block.
	 *
	 * @return the custom {@link BlockItem} for this block
	 */
	default BlockItem createBlockItem()
	{
		return new BlockItem((Block) this, new Item.Properties());
	}
	
	default BlockItem createBlockItem(Item.Properties properties)
	{
		return createBlockItem();
	}
}