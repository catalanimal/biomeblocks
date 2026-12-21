package dev.keyur.biomeblocks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;

import dev.keyur.biomeblocks.BiomeBlocks;

/**
 * Dropped items on the ground use the biome they're lying in.
 * (Backup for EntityRenderDispatcherMixin, which already covers this when it applies.)
 */
@Mixin(ItemEntityRenderer.class)
abstract class ItemEntityRendererMixin {
	private static final String EXTRACT = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V";

	@Inject(method = EXTRACT, at = @At("HEAD"), require = 0)
	private void biomeBlocks$push(CallbackInfo ci,
			@Local(argsOnly = true) ItemEntity entity,
			@Share("previous") LocalRef<BlockPos> previous) {
		previous.set(BiomeBlocks.pushEntity(entity));
	}

	@Inject(method = EXTRACT, at = @At("RETURN"), require = 0)
	private void biomeBlocks$pop(CallbackInfo ci,
			@Share("previous") LocalRef<BlockPos> previous) {
		BiomeBlocks.popEntity(previous.get());
	}
}
