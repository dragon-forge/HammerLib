package org.zeith.hammerlib.api.forge;

import com.google.common.base.MoreObjects;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.annotations.*;
import org.zeith.hammerlib.api.tiles.IContainerTile;
import org.zeith.hammerlib.core.adapter.menu.*;
import org.zeith.hammerlib.util.java.Cast;

import java.util.function.*;

@SimplyRegister
public class ContainerAPI
{
	public static final Supplier<Component> NO_NAME = Component::empty;
	
	@RegistryName("tile_container")
	public static final MenuType<AbstractContainerMenu> TILE_CONTAINER = IMenuTypeExtension.create((windowId, playerInv, extraData) ->
	{
		BlockEntity tile = playerInv.player.level().getBlockEntity(extraData.readBlockPos());
		return Cast.optionally(tile, IContainerTile.class).map(ict -> ict.openContainer(playerInv.player, windowId)).orElse(null);
	});
	
	public static <T extends AbstractContainerMenu, DATA> NetMenuType<T, DATA> createType(INetMenuFactory<T, DATA> menuFactory, StreamCodec<? super RegistryFriendlyByteBuf, DATA> extraData)
	{
		return new NetMenuType<>(menuFactory, extraData);
	}
	
	public static MenuProvider forTile(BlockEntity tile)
	{
		return simple(
				() -> Cast
						.optionally(tile, IContainerTile.class)
						.map(IContainerTile::getDisplayName)
						.orElseGet(() -> tile.getBlockState().getBlock().getName()),
				(pContainerId, pPlayerInventory, pPlayer) -> Cast
						.optionally(tile, IContainerTile.class)
						.map(ict -> ict.openContainer(pPlayer, pContainerId))
						.orElse(null)
		);
	}
	
	public static void openSimple(Player player, Component displayName, MenuConstructor ctor)
	{
		openSimple(player, displayName, ctor, buf ->
				{
				}
		);
	}
	
	public static void openSimple(Player player, Component displayName, MenuConstructor ctor, Consumer<RegistryFriendlyByteBuf> extraDataWriter)
	{
		openSimple(player, displayName != null ? Cast.constant(displayName) : NO_NAME, ctor, extraDataWriter);
	}
	
	public static void openSimple(Player player, Supplier<Component> displayName, MenuConstructor ctor, Consumer<RegistryFriendlyByteBuf> extraDataWriter)
	{
		if(player instanceof ServerPlayer mp && ctor != null)
			mp.openMenu(simple(MoreObjects.firstNonNull(displayName, NO_NAME), ctor), extraDataWriter);
	}
	
	public static <T extends BlockEntity & IContainerTile> void openContainerTile(Player player, T tile)
	{
		if(player instanceof ServerPlayer mp && tile != null)
			mp.openMenu(forTile(tile), buf -> buf.writeBlockPos(tile.getBlockPos()));
	}
	
	public static MenuProvider simple(Component displayName, MenuConstructor ctor)
	{
		return simple(Cast.constant(displayName), ctor);
	}
	
	public static MenuProvider simple(Supplier<Component> displayName, MenuConstructor ctor)
	{
		return new MenuProvider()
		{
			@Override
			public Component getDisplayName()
			{
				return displayName.get();
			}
			
			@Override
			public @Nullable AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer)
			{
				return ctor.createMenu(pContainerId, pPlayerInventory, pPlayer);
			}
		};
	}
}