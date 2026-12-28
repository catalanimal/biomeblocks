package dev.keyur.biomeblocks;

import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ClientModInitializer;

public final class BiomeBlocks implements ClientModInitializer {
	public static final String MOD_ID = "biomeblocks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static BlockPos entityPos = null;

	@Override
	public void onInitializeClient() {
		LOGGER.info("BiomeBlocks loaded");
	}
}
