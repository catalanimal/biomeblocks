package dev.keyur.biomeblocks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

import dev.keyur.biomeblocks.BiomeBlocks;

/**
 * While any entity's render state is being extracted (a dropped item, an item frame, a mob or
 * another player holding something, an armor stand...), items it shows use that entity's biome.
 * Optional (require = 0): if this hook point moves in a future version, ItemEntityRendererMixin
 * still covers dropped items.
 */
@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherMixin {
	@Inject(method = "extractEntity", at = @At("HEAD"), require = 0)
	private void biomeBlocks$push(CallbackInfoReturnable<?> cir,
			@Local(argsOnly = true) Entity entity,
			@Share("previous") LocalRef<BlockPos> previous) {
		previous.set(BiomeBlocks.pushEntity(entity));
	}

	@Inject(method = "extractEntity", at = @At("RETURN"), require = 0)
	private void biomeBlocks$pop(CallbackInfoReturnable<?> cir,
			@Share("previous") LocalRef<BlockPos> previous) {
		BiomeBlocks.popEntity(previous.get());
	}
}
