package org.zeith.hammerlib.mixins.compat.gleam;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.thatmaidenjaden.gleam.client.lighting.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;

import static org.zeith.hammerlib.api.lighting.impl.IGlowingBlock.STATIC_LIGHT_PARTIAL_TICK;

@Mixin(GleamEmitterRegistry.class)
public class GleamEmitterRegistryMixin
{
	@Inject(
			method = "isEmitter",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void HammerLib_isEmitter(BlockState state, CallbackInfoReturnable<Boolean> cir)
	{
		if(state.getBlock() instanceof IGlowingBlock)
			cir.setReturnValue(true);
	}
	
	@Inject(
			method = "createLight",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void HammerLib_createLight(BlockState state, int x, int y, int z, CallbackInfoReturnable<GleamLight> cir)
	{
		Level level;
		if(!(state.getBlock() instanceof IGlowingBlock gb) || (level = Minecraft.getInstance().level) == null)
			return;
		
		var cl = gb.produceColoredLight(level, x, y, z, state, STATIC_LIGHT_PARTIAL_TICK);
		if(cl == null) return;
		cir.setReturnValue(GleamLight.create(cl.x, cl.y, cl.z, cl.r, cl.g, cl.b, cl.radius, cl.a * 2.5F, cl.r == 0F && cl.g == 0F && cl.b == 0F, true));
	}
}
