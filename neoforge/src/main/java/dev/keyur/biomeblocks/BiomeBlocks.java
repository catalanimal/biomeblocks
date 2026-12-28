package dev.keyur.biomeblocks;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * Makes biome-tinted block items (grass, ferns, leaves, vines, and modded equivalents)
 * use the same color their block would have at the item's location.
 *
 * <p>How it works: when an item model with tint layers is prepared for rendering, vanilla asks each
 * of the item's tint sources for a color. For block items, this mod instead asks the block's own
 * in-world tint source (the same one used when the block is placed) for the color at a position:
 * <ul>
 *   <li>a dropped item: where the item entity is lying</li>
 *   <li>an item held or worn by any entity, or in an item frame: where that entity is</li>
 *   <li>your inventory, hotbar and first-person hand: where you are standing</li>
 * </ul>
 * Only items whose models are already tinted are touched, so nothing else changes color.
 */
@Mod(value = BiomeBlocks.MOD_ID, dist = Dist.CLIENT)
public final class BiomeBlocks {
	public static final String MOD_ID = "biomeblocks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** When false, items use vanilla's fixed colors. Used by the screenshot test for before/after shots. */
	public static volatile boolean enabled = true;

	/** Position of the entity currently being prepared for rendering (dropped item, item frame, mob...). */
	private static @Nullable BlockPos entityPos;

	/** State for the item model currently being prepared. */
	private static @Nullable ItemStack currentStack;
	private static @Nullable ClientLevel currentLevel;
	private static @Nullable Object currentOwner;
	private static int tintIndex;

	public BiomeBlocks() {
		LOGGER.info("BiomeBlocks loaded: biome-colored block items now follow the biome they're in.");
	}

	// ---- Called from mixins ------------------------------------------------------------------

	/** Returns the previous value so nested entity renders can restore it. */
	public static @Nullable BlockPos pushEntity(@Nullable Entity entity) {
		BlockPos previous = entityPos;
		entityPos = entity == null ? null : entity.blockPosition();
		return previous;
	}

	public static void popEntity(@Nullable BlockPos previous) {
		entityPos = previous;
	}

	public static void beginItemModel(ItemStack stack, @Nullable ClientLevel level, @Nullable Object owner) {
		currentStack = stack;
		currentLevel = level;
		currentOwner = owner;
		tintIndex = 0;
	}

	public static void endItemModel() {
		currentStack = null;
		currentLevel = null;
		currentOwner = null;
	}

	/**
	 * Given the color vanilla computed for the next tint layer of the current item, returns
	 * the biome-aware color instead, or the original if this item isn't a biome-tinted block.
	 */
	public static int adjustTint(int original) {
		int index = tintIndex++;
		ItemStack stack = currentStack;
		if (!enabled || stack == null || !(stack.getItem() instanceof BlockItem blockItem)) {
			return original;
		}

		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = currentLevel != null ? currentLevel : mc.level;
		if (level == null) {
			return original; // main menu, etc.
		}

		BlockPos pos = resolvePosition(mc);
		if (pos == null || !level.isLoaded(pos)) {
			return original;
		}

		BlockState state = blockItem.getBlock().defaultBlockState();
		List<BlockTintSource> sources = mc.getBlockColors().getTintSources(state);
		if (index >= sources.size()) {
			return original;
		}
		BlockTintSource source = sources.get(index);
		if (source == null) {
			return original;
		}

		int color = source.colorInWorld(state, level, pos);
		if (color == -1) {
			return original; // block isn't actually tinted on this layer; keep vanilla's item color
		}
		if (state.is(Blocks.LILY_PAD)) {
			return original; // lily pa aren't affected by biomes
		}
		return ARGB.opaque(color);
	}

	private static @Nullable BlockPos resolvePosition(Minecraft mc) {
		if (entityPos != null) {
			return entityPos;
		}
		if (currentOwner instanceof Entity entity) {
			return entity.blockPosition();
		}
		return mc.player != null ? mc.player.blockPosition() : null;
	}
}
