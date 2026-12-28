package dev.keyur.biomeblocks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.keyur.biomeblocks.BiomeBlocks;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void biomeBlocks$start(CallbackInfo ci, @Local(argsOnly = true) Entity entity) {
        BiomeBlocks.entityPos = entity.blockPosition();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void biomeBlocks$end(CallbackInfo ci) {
        BiomeBlocks.entityPos = null;
    }
}