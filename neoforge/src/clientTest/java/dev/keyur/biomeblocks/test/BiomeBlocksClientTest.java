package dev.keyur.biomeblocks.test;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.keyur.biomeblocks.BiomeBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Creates a world, moves a small stage through several biomes, checks item colors, takes screenshots, exits. */
@Mod(value = "biomeblockstest", dist = Dist.CLIENT)
public final class BiomeBlocksClientTest {
	private static final Logger LOGGER = LoggerFactory.getLogger("BiomeBlocksTest");
	private static final int Y = 200;
	private static final String[] HOTBAR = {
			"grass_block", "oak_leaves", "fern", "short_grass", "vine", "jungle_leaves", "lily_pad", "birch_leaves", "stone"
	};
	/** Grass block colors that don't depend on position, from the biome files and the grass colormap. */
	private static final Map<String, Integer> GRASS = Map.of(
			"plains", 0x91BD59, "badlands", 0x90814D, "snowy_plains", 0x80B497, "ocean", 0x8EB971,
			"lush_caves", 0x8EB971, "nether_wastes", 0xBFB755, "dappled_forest", 0xDF6827);

	private record Step(int delay, Runnable action) {}

	private final Deque<Step> steps = new ArrayDeque<>();
	private int wait = 100;
	private int ticks;
	private int checks;
	private int failures;
	private boolean started;

	public BiomeBlocksClientTest() {
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick());
	}

	private void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (++ticks > 20 * 150) {
			finish("TIMEOUT");
			return;
		}
		if (!started) {
			if (ticks < 60) {
				return;
			}
			started = true;
			mc.createWorldOpenFlows().createFreshLevel("bbtest-" + System.currentTimeMillis(),
					new LevelSettings("BiomeBlocks test", GameType.CREATIVE,
							new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
							WorldDataConfiguration.DEFAULT),
					WorldOptions.testWorldWithRandomSeed(), WorldPresets::createTestWorldDimensions, null);
			plan();
			return;
		}
		if (mc.level == null || mc.player == null || --wait > 0) {
			return;
		}
		Step step = steps.poll();
		if (step == null) {
			finish("DONE");
			return;
		}
		try {
			step.action.run();
		} catch (Throwable t) {
			failures++;
			LOGGER.error("RESULT step crashed", t);
		}
		wait = step.delay;
	}

	private void finish(String how) {
		LOGGER.info("RESULT {} checks={} failures={}", how, checks, failures);
		steps.clear();
		Minecraft.getInstance().stop();
	}

	private void plan() {
		steps.add(new Step(20, () -> {
			run("time set noon");
			run("fill -16 %d -16 15 %d 15 minecraft:grass_block".formatted(Y - 1, Y - 1));
			run("fill 3 %d 4 4 %d 5 minecraft:oak_leaves[persistent=true]".formatted(Y, Y + 1));
			run("setblock -2 %d 7 minecraft:short_grass".formatted(Y));
			for (int i = 0; i < HOTBAR.length; i++) {
				run("item replace entity @a hotbar.%d with minecraft:%s".formatted(i, HOTBAR[i]));
			}
			run("tp @a 0.5 %d -1.5 0 30".formatted(Y));
			drop("grass_block", 2.5);
			drop("oak_leaves", 1.0);
			drop("grass_block", -1.5);
			drop("oak_leaves", -3.0);
		}));
		for (String biome : new String[] {"plains", "swamp", "badlands", "snowy_plains", "ocean", "lush_caves", "nether_wastes", "dappled_forest"}) {
			steps.add(new Step(25, () -> biome(biome, -16, 15, -16, 15)));
			steps.add(new Step(3, () -> {
				check(biome);
				shot("biome_" + biome);
			}));
		}
		// You stand in jungle; dropped items lie in swamp (left) and snowy plains (right).
		steps.add(new Step(25, () -> {
			biome("jungle", -16, 15, -16, 15);
			biome("swamp", 0, 15, 0, 15);
			biome("snowy_plains", -16, -1, 0, 15);
		}));
		steps.add(new Step(3, () -> {
			check("split");
			int left = dropped(0, 2.5);
			int right = dropped(0, -1.5);
			expect("split: the two dropped grass blocks differ", left != right, hex(left) + " vs " + hex(right));
			shot("split_jungle_player");
		}));
		// Mod switched off: vanilla's fixed color.
		steps.add(new Step(5, () -> BiomeBlocks.enabled = false));
		steps.add(new Step(3, () -> {
			int c = held(new ItemStack(net.minecraft.world.item.Items.GRASS_BLOCK));
			expect("disabled: vanilla grass color", c == 0x7CBD6B, hex(c));
			shot("split_vanilla");
			BiomeBlocks.enabled = true;
		}));
		steps.add(new Step(20, () -> { }));
	}

	private void check(String biome) {
		Minecraft mc = Minecraft.getInstance();
		for (int i = 0; i < HOTBAR.length; i++) {
			ItemStack stack = mc.player.getInventory().getItem(i);
			int actual = held(stack);
			int wanted = blockColor(stack, mc.player.blockPosition());
			expect(biome + ": held " + HOTBAR[i], actual == wanted, hex(actual) + ", placed block " + hex(wanted));
		}
		Integer grass = GRASS.get(biome);
		if (grass != null) {
			int actual = held(mc.player.getInventory().getItem(0));
			expect(biome + ": known grass color", actual == grass, hex(actual) + ", expected " + hex(grass));
		}
		int found = 0;
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (entity instanceof ItemEntity item) {
				found++;
				int actual = dropped(item);
				int wanted = blockColor(item.getItem(), item.blockPosition());
				expect(biome + ": dropped " + item.getItem(), actual == wanted, hex(actual) + ", placed block " + hex(wanted));
			}
		}
		expect(biome + ": 4 dropped items present", found == 4, "found " + found);
	}

	private static int blockColor(ItemStack stack, BlockPos pos) {
		Minecraft mc = Minecraft.getInstance();
		var state = ((BlockItem) stack.getItem()).getBlock().defaultBlockState();
		var source = mc.getBlockColors().getTintSource(state, 0);
		return source == null ? -1 : source.colorInWorld(state, mc.level, pos) & 0xFFFFFF;
	}

	private static int held(ItemStack stack) {
		Minecraft mc = Minecraft.getInstance();
		ItemStackRenderState state = new ItemStackRenderState();
		mc.getItemModelResolver().updateForLiving(state, stack, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, mc.player);
		return tint(state);
	}

	private static int dropped(ItemEntity item) {
		return tint(((ItemEntityRenderState) Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(item, 1.0F)).item);
	}

	private static int dropped(int ignored, double x) {
		for (Entity entity : Minecraft.getInstance().level.entitiesForRendering()) {
			if (entity instanceof ItemEntity item && Math.abs(item.getX() - x) < 0.3) {
				return dropped(item);
			}
		}
		return -2;
	}

	/** First tint color of a prepared item model, or -1 if it has none. */
	private static int tint(ItemStackRenderState state) {
		try {
			Field layers = ItemStackRenderState.class.getDeclaredField("layers");
			layers.setAccessible(true);
			var tints = ((ItemStackRenderState.LayerRenderState[]) layers.get(state))[0].tintLayers();
			return tints.isEmpty() ? -1 : tints.getInt(0) & 0xFFFFFF;
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private void expect(String what, boolean ok, String detail) {
		checks++;
		if (!ok) {
			failures++;
		}
		LOGGER.info("RESULT {} {} ({})", ok ? "PASS" : "FAIL", what, detail);
	}

	private static String hex(int color) {
		return color < 0 ? "untinted" : "#%06X".formatted(color);
	}

	private static void run(String command) {
		var server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
	}

	private static void biome(String biome, int x1, int x2, int z1, int z2) {
		run("fillbiome %d %d %d %d %d %d minecraft:%s".formatted(x1, Y - 16, z1, x2, Y + 15, z2, biome));
	}

	private static void drop(String item, double x) {
		run(("summon minecraft:item %s %d 2.5 {Item:{id:\"minecraft:%s\",count:1},PickupDelay:32767,Age:-32768,"
				+ "NoGravity:1b,Motion:[0.0,0.0,0.0]}").formatted(x, Y, item));
	}

	private static void shot(String name) {
		Minecraft mc = Minecraft.getInstance();
		Screenshot.grab(mc.gameDirectory, name + ".png", mc.gameRenderer.mainRenderTarget(), 1, message -> { });
	}
}