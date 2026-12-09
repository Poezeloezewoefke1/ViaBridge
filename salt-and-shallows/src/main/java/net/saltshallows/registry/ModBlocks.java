package net.saltshallows.registry;

import java.util.function.Function;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;
import net.saltshallows.ShallowsMod;
import net.saltshallows.block.GlasswortBlock;
import net.saltshallows.block.SaltCrystalBlock;
import net.saltshallows.block.SaltLampBlock;
import net.saltshallows.block.SaltPanBlock;

public final class ModBlocks {
	// --- Rose Salt building set -------------------------------------------------------
	public static final Block ROSE_SALT = register("rose_salt", Block::new, roseSalt());
	public static final Block ROSE_SALT_STAIRS = register("rose_salt_stairs", s -> new StairsBlock(ROSE_SALT.getDefaultState(), s), roseSalt());
	public static final Block ROSE_SALT_SLAB = register("rose_salt_slab", SlabBlock::new, roseSalt());
	public static final Block ROSE_SALT_WALL = register("rose_salt_wall", WallBlock::new, roseSalt().solid());

	public static final Block POLISHED_ROSE_SALT = register("polished_rose_salt", Block::new, roseSalt());
	public static final Block POLISHED_ROSE_SALT_STAIRS = register("polished_rose_salt_stairs", s -> new StairsBlock(POLISHED_ROSE_SALT.getDefaultState(), s), roseSalt());
	public static final Block POLISHED_ROSE_SALT_SLAB = register("polished_rose_salt_slab", SlabBlock::new, roseSalt());
	public static final Block POLISHED_ROSE_SALT_WALL = register("polished_rose_salt_wall", WallBlock::new, roseSalt().solid());

	public static final Block ROSE_SALT_BRICKS = register("rose_salt_bricks", Block::new, roseSalt());
	public static final Block ROSE_SALT_BRICK_STAIRS = register("rose_salt_brick_stairs", s -> new StairsBlock(ROSE_SALT_BRICKS.getDefaultState(), s), roseSalt());
	public static final Block ROSE_SALT_BRICK_SLAB = register("rose_salt_brick_slab", SlabBlock::new, roseSalt());
	public static final Block ROSE_SALT_BRICK_WALL = register("rose_salt_brick_wall", WallBlock::new, roseSalt().solid());
	public static final Block CRACKED_ROSE_SALT_BRICKS = register("cracked_rose_salt_bricks", Block::new, roseSalt());
	public static final Block CHISELED_ROSE_SALT_BRICKS = register("chiseled_rose_salt_bricks", Block::new, roseSalt());

	// --- Natural blocks ------------------------------------------------------------------
	public static final Block SALT_CRUST = register("salt_crust", Block::new, AbstractBlock.Settings.create()
		.mapColor(MapColor.OFF_WHITE).instrument(NoteBlockInstrument.SNARE).strength(0.6F).sounds(ModSounds.SALT_CRUST));
	public static final Block SALT_CRYSTAL = register("salt_crystal", SaltCrystalBlock::new, AbstractBlock.Settings.create()
		.mapColor(MapColor.PINK).solid().nonOpaque().noCollision().strength(0.3F).sounds(BlockSoundGroup.SMALL_AMETHYST_BUD)
		.luminance(state -> 4).pistonBehavior(PistonBehavior.DESTROY));
	public static final Block GLASSWORT = register("glasswort", GlasswortBlock::new, AbstractBlock.Settings.create()
		.mapColor(MapColor.PINK).replaceable().noCollision().breakInstantly().sounds(BlockSoundGroup.GRASS)
		.offset(AbstractBlock.OffsetType.XZ).burnable().pistonBehavior(PistonBehavior.DESTROY));

	// --- Functional blocks ---------------------------------------------------------------
	public static final Block SALT_LAMP = register("salt_lamp", SaltLampBlock::new, AbstractBlock.Settings.create()
		.mapColor(MapColor.PINK).strength(0.8F).sounds(BlockSoundGroup.AMETHYST_BLOCK)
		.luminance(state -> state.get(SaltLampBlock.LIT) ? 13 : 0));
	public static final Block SALT_PAN = register("salt_pan", SaltPanBlock::new, AbstractBlock.Settings.create()
		.mapColor(MapColor.TERRACOTTA_WHITE).requiresTool().strength(1.0F, 3.0F).sounds(ModSounds.ROSE_SALT).nonOpaque().ticksRandomly());

	private static AbstractBlock.Settings roseSalt() {
		return AbstractBlock.Settings.create()
			.mapColor(MapColor.TERRACOTTA_WHITE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresTool()
			.strength(1.2F, 4.0F)
			.sounds(ModSounds.ROSE_SALT);
	}

	private static Block register(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
		RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, ShallowsMod.id(name));
		Block block = Registry.register(Registries.BLOCK, key, factory.apply(settings.registryKey(key)));
		RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, ShallowsMod.id(name));
		BlockItem item = new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey());
		item.appendBlocks(Item.BLOCK_ITEMS, item);
		Registry.register(Registries.ITEM, itemKey, item);
		return block;
	}

	public static void init() {
	}

	private ModBlocks() {
	}
}
