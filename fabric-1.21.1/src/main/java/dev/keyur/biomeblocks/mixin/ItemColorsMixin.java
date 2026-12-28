package dev.keyur.biomeblocks.mixin;

import dev.keyur.biomeblocks.BiomeBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemColors.class)
abstract class ItemColorsMixin {
    @Inject(method = "getColor", at = @At("RETURN"), cancellable = true)
    private void biomeBlocks$getColor(ItemStack stack, int tintIndex, CallbackInfoReturnable<Integer> cir) {
        int original = cir.getReturnValue();
        if (original == -1) {
            return; // blocks with no tint
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                return; // no world is open, e.g. the main menu
            }

            BlockState state = blockItem.getBlock().defaultBlockState();
            if (state.is(Blocks.LILY_PAD)) { // lily pad aren't affected by biomes
                return;
            }
            BlockPos pos = mc.player.blockPosition();
            if (BiomeBlocks.entityPos != null) {
                pos = BiomeBlocks.entityPos;
            }
            int color = mc.getBlockColors().getColor(state, mc.level, pos, tintIndex);

            if (color == -1) {
                return;
            }
            cir.setReturnValue(FastColor.ARGB32.opaque(color));
        }
    }
}