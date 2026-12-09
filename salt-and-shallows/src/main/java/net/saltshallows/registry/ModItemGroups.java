package net.saltshallows.registry;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;

/** Puts everything into the vanilla creative tabs, next to the blocks it belongs with. */
public final class ModItemGroups {
	public static void init() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(e -> e.addAfter(Items.POLISHED_TUFF_WALL,
			ModBlocks.ROSE_SALT, ModBlocks.ROSE_SALT_STAIRS, ModBlocks.ROSE_SALT_SLAB, ModBlocks.ROSE_SALT_WALL,
			ModBlocks.POLISHED_ROSE_SALT, ModBlocks.POLISHED_ROSE_SALT_STAIRS, ModBlocks.POLISHED_ROSE_SALT_SLAB, ModBlocks.POLISHED_ROSE_SALT_WALL,
			ModBlocks.ROSE_SALT_BRICKS, ModBlocks.CRACKED_ROSE_SALT_BRICKS, ModBlocks.ROSE_SALT_BRICK_STAIRS, ModBlocks.ROSE_SALT_BRICK_SLAB,
			ModBlocks.ROSE_SALT_BRICK_WALL, ModBlocks.CHISELED_ROSE_SALT_BRICKS));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(e -> {
			e.addAfter(Items.CALCITE, ModBlocks.SALT_CRUST, ModBlocks.ROSE_SALT, ModBlocks.SALT_CRYSTAL);
			e.addAfter(Items.DEAD_BUSH, ModBlocks.GLASSWORT);
		});
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(e -> {
			e.addAfter(Items.REDSTONE_LAMP, ModBlocks.SALT_LAMP);
			e.addAfter(Items.COMPOSTER, ModBlocks.SALT_PAN);
			e.addAfter(Items.GUSTER_BANNER_PATTERN, ModItems.FLAMINGO_BANNER_PATTERN);
		});
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(e -> e.addAfter(Items.REDSTONE_LAMP, ModBlocks.SALT_LAMP));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.addAfter(Items.TADPOLE_BUCKET, ModItems.BRINE_SHRIMP_BUCKET));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e -> {
			e.addAfter(Items.AMETHYST_SHARD, ModItems.SALT);
			e.addAfter(Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE, ModItems.BRINE_ARMOR_TRIM_SMITHING_TEMPLATE);
		});
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(e -> {
			e.add(ModItems.BRINED_SPAWN_EGG);
			e.add(ModItems.BRINE_SHRIMP_SPAWN_EGG);
			e.add(ModItems.FLAMINGO_SPAWN_EGG);
		});
		CompostingChanceRegistry.INSTANCE.add(ModBlocks.GLASSWORT, 0.3F);
	}

	private ModItemGroups() {
	}
}
