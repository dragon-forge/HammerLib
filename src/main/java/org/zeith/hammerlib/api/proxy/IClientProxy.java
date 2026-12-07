package org.zeith.hammerlib.api.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface IClientProxy
		extends IProxy
{
	@Override
	default Player getClientPlayer()
	{
		return Minecraft.getInstance().player;
	}
	
	@Override
	default Level getClientLevel()
	{
		return Minecraft.getInstance().level;
	}
}