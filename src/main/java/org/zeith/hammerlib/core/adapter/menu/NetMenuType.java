package org.zeith.hammerlib.core.adapter.menu;

import lombok.Getter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.*;
import net.neoforged.neoforge.network.IContainerFactory;
import org.zeith.hammerlib.api.forge.ContainerAPI;
import org.zeith.hammerlib.util.java.Cast;

import java.util.function.Supplier;

public class NetMenuType<T extends AbstractContainerMenu, DATA>
		extends MenuType<T>
{
	protected final INetMenuFactory<T, DATA> menuFactory;
	
	@Getter
	protected final StreamCodec<? super RegistryFriendlyByteBuf, DATA> extraData;
	
	public NetMenuType(INetMenuFactory<T, DATA> menuFactory, StreamCodec<? super RegistryFriendlyByteBuf, DATA> extraData)
	{
		super((IContainerFactory<T>) (windowId, inv, data) ->
				menuFactory.create(windowId, inv, extraData.decode(data)), FeatureFlags.DEFAULT_FLAGS
		);
		this.menuFactory = menuFactory;
		this.extraData = extraData;
	}
	
	public boolean open(Player player, Component displayName, DATA data)
	{
		if(player instanceof ServerPlayer sp)
		{
			open(sp, displayName, data);
			return true;
		}
		return false;
	}
	
	public boolean open(Player player, Supplier<Component> displayName, DATA data)
	{
		if(player instanceof ServerPlayer sp)
		{
			open(sp, displayName, data);
			return true;
		}
		return false;
	}
	
	public void open(ServerPlayer player, Component displayName, DATA data)
	{
		open(player, Cast.constant(displayName), data);
	}
	
	public void open(ServerPlayer player, Supplier<Component> displayName, DATA data)
	{
		player.openMenu(ContainerAPI.simple(
						displayName,
						(windowId, playerInv, pPlayer) -> menuFactory.create(windowId, playerInv, data)
				), buf -> extraData.encode(buf, data)
		);
	}
}