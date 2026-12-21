package dev.keyur.biomeblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

import dev.keyur.biomeblocks.BiomeBlocks;

/**
 * CuboidItemModelWrapper is the item model used for normal block/item models with tint layers
 * (for example, the grass block's "tints": [{"type": "minecraft:grass", ...}]). Its update method
 * computes one color per tint layer; we swap those colors for the block's biome color.
 */
@Mixin(CuboidItemModelWrapper.class)
abstract class CuboidItemModelWrapperMixin {
	@Inject(method = "update", at = @At("HEAD"))
	private void biomeBlocks$begin(CallbackInfo ci,
			@Local(argsOnly = true) ItemStack stack,
			@Local(argsOnly = true) ClientLevel level,
			@Local(argsOnly = true) ItemOwner owner) {
		BiomeBlocks.beginItemModel(stack, level, owner);
	}

	@ModifyExpressionValue(
			method = "update",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/color/item/ItemTintSource;calculate")
	)
	private int biomeBlocks$adjustTint(int original) {
		return BiomeBlocks.adjustTint(original);
	}

	@Inject(method = "update", at = @At("RETURN"))
	private void biomeBlocks$end(CallbackInfo ci) {
		BiomeBlocks.endItemModel();
	}
}
