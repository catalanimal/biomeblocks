package dev.keyur.biomeblocks.test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;

import dev.keyur.biomeblocks.BiomeBlocks;

/**
 * Builds a small grass stage high in the sky, switches its biome with /fillbiome, and takes
 * screenshots showing the hotbar, the held item, placed blocks and dropped items in each biome.
 */
@SuppressWarnings("UnstableApiUsage")
public class BiomeBlocksScreenshotTest implements FabricClientGameTest {
	private static final int Y = 200; // stage floor is at Y - 1
	private static final String[] BIOMES = {
			"plains", "swamp", "jungle", "badlands", "snowy_plains", "dark_forest", "mangrove_swamp"
	};
	private static final String[] HOTBAR = {
			"grass_block", "oak_leaves", "fern", "short_grass", "vine", "jungle_leaves", "acacia_leaves",
			"birch_leaves", "stone"
	};

	private final List<Path> shots = new ArrayList<>();

	@Override
	public void runTest(ClientGameTestContext context) {
		context.getInput().resizeWindow(1280, 720);

		try (TestSingleplayerContext sp = context.worldBuilder()
				.adjustSettings(s -> s.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE))
				.create()) {
			TestServerContext server = sp.getServer();
			server.runCommand("time set noon");
			server.runCommand("weather clear");
			context.runOnClient(mc -> mc.options.bobView().set(false));

			buildStage(server);
			for (int slot = 0; slot < HOTBAR.length; slot++) {
				server.runCommand("item replace entity @p hotbar.%d with minecraft:%s".formatted(slot, HOTBAR[slot]));
			}
			server.runCommand("tp @p 0.5 %d -1.5 0 30".formatted(Y));

			// One shot per biome.
			for (String biome : BIOMES) {
				setBiome(server, biome, -16, 15, -16, 15);
				dropItems(server);
				settle(context, sp);
				shot(context, "biome_" + biome);
			}

			// Before/after: the same badlands scene with the mod switched off (vanilla colors).
			setBiome(server, "badlands", -16, 15, -16, 15);
			settle(context, sp);
			BiomeBlocks.enabled = false;
			settle(context, sp);
			shot(context, "compare_badlands_vanilla");
			BiomeBlocks.enabled = true;
			settle(context, sp);
			shot(context, "compare_badlands_biomeblocks");

			// Split scene: you stand in jungle, the left half of the ground ahead is swamp and the
			// right half is snowy plains. Dropped items should follow the ground they're lying on,
			// while the hotbar and hand follow the jungle you're standing in.
			setBiome(server, "jungle", -16, 15, -16, 15);
			setBiome(server, "swamp", 0, 15, 0, 15);      // x >= 0 is on screen-left when facing south
			setBiome(server, "snowy_plains", -16, -1, 0, 15);
			dropItems(server);
			settle(context, sp);
			shot(context, "split_jungle_player_swamp_left_snowy_right");

			// Inventory screen in two biomes.
			for (String biome : new String[] {"swamp", "badlands"}) {
				setBiome(server, biome, -16, 15, -16, 15);
				settle(context, sp);
				context.getInput().pressKey(options -> options.keyInventory);
				context.waitTicks(5);
				shot(context, "inventory_" + biome);
				context.setScreen(() -> null);
				context.waitTicks(2);
			}
		}

		BiomeBlocks.LOGGER.info("BiomeBlocks screenshots:");
		for (Path p : shots) {
			BiomeBlocks.LOGGER.info("  SHOT {}", p.toAbsolutePath());
		}
	}

	private static void buildStage(TestServerContext server) {
		server.runCommand("fill -16 %d -16 15 %d 15 minecraft:air".formatted(Y, Y + 15));
		server.runCommand("fill -16 %d -16 15 %d 15 minecraft:grass_block".formatted(Y - 1, Y - 1));
		// Placed reference blocks: a leaf block on each side, plus some ferns and grass.
		server.runCommand("fill 3 %d 4 4 %d 5 minecraft:oak_leaves[persistent=true]".formatted(Y, Y + 1));
		server.runCommand("fill -4 %d 4 -3 %d 5 minecraft:jungle_leaves[persistent=true]".formatted(Y, Y + 1));
		server.runCommand("setblock 2 %d 7 minecraft:fern".formatted(Y));
		server.runCommand("setblock -2 %d 7 minecraft:short_grass".formatted(Y));
	}

	private static void setBiome(TestServerContext server, String biome, int x1, int x2, int z1, int z2) {
		server.runCommand("fillbiome %d %d %d %d %d %d minecraft:%s".formatted(x1, Y - 16, z1, x2, Y + 15, z2, biome));
	}

	/** Dropped items that never get picked up, float in place, and never despawn. */
	private static void dropItems(TestServerContext server) {
		server.runCommand("kill @e[type=item]");
		String[][] drops = {
				{"grass_block", "2.5", "2.5"}, {"oak_leaves", "1.0", "2.5"},
				{"grass_block", "-1.5", "2.5"}, {"oak_leaves", "-3.0", "2.5"},
				{"fern", "0.5", "1.5"}
		};
		for (String[] d : drops) {
			server.runCommand(("summon minecraft:item %s %d %s {Item:{id:\"minecraft:%s\",count:1},"
					+ "PickupDelay:32767,Age:-32768,NoGravity:1b,Motion:[0.0,0.0,0.0]}")
					.formatted(d[1], Y, d[2], d[0]));
		}
	}

	private static void settle(ClientGameTestContext context, TestSingleplayerContext sp) {
		sp.getConnection().waitForClientboundPackets();
		context.waitTicks(10);
		sp.getConnection().waitForChunksRender();
		context.runOnClient(mc -> mc.gui.hud.getChat().clearMessages(false));
		context.waitTicks(2);
	}

	private void shot(ClientGameTestContext context, String name) {
		shots.add(context.takeScreenshot(name));
	}
}
