package dev.keyur.biomeblocks;

import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = BiomeBlocks.MOD_ID, dist = Dist.CLIENT)
public final class BiomeBlocks {
	public static final String MOD_ID = "biomeblocks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static BlockPos entityPos = null;

	public BiomeBlocks() {
		LOGGER.info("BiomeBlocks loaded");
	}
}
