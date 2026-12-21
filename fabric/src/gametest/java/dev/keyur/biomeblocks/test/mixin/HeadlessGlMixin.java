package dev.keyur.biomeblocks.test.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.mojang.renderpearl.backend.opengl.GlBackend;

/**
 * TEST ONLY (not part of the BiomeBlocks mod jar). The headless test machine renders with Mesa's
 * software OpenGL, whose X windows can't be sRGB-capable, so the game can't open a window there.
 * This drops the sRGB request (SDL_GL_FRAMEBUFFER_SRGB_CAPABLE = 22) so the test can run.
 */
@Mixin(GlBackend.class)
abstract class HeadlessGlMixin {
	@WrapOperation(method = "createWindow", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_GL_SetAttribute(II)Z"))
	private boolean biomeblocksTest$noSrgb(int attribute, int value, Operation<Boolean> original) {
		return original.call(attribute, attribute == 22 ? 0 : value);
	}
}
