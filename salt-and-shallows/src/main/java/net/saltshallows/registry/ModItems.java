package net.saltshallows.registry;

import java.util.function.Function;
import net.minecraft.block.entity.BannerPattern;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.EntityBucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.SmithingTemplateItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Rarity;
import net.saltshallows.ShallowsMod;

public final class ModItems {
	public static final TagKey<BannerPattern> FLAMINGO_PATTERN_ITEM =
		TagKey.of(RegistryKeys.BANNER_PATTERN, ShallowsMod.id("pattern_item/flamingo"));

	public static final Item SALT = register("salt", Item::new, new Item.Settings());
	public static final Item BRINE_SHRIMP_BUCKET = register("brine_shrimp_bucket",
		s -> new EntityBucketItem(ModEntities.BRINE_SHRIMP, Fluids.WATER, ModSounds.BUCKET_EMPTY_BRINE_SHRIMP, s),
		new Item.Settings().maxCount(1).component(DataComponentTypes.BUCKET_ENTITY_DATA, NbtComponent.DEFAULT));
	public static final Item FLAMINGO_BANNER_PATTERN = register("flamingo_banner_pattern", Item::new,
		new Item.Settings().maxCount(1).rarity(Rarity.UNCOMMON).component(DataComponentTypes.PROVIDES_BANNER_PATTERNS, FLAMINGO_PATTERN_ITEM));
	public static final Item BRINE_ARMOR_TRIM_SMITHING_TEMPLATE = register("brine_armor_trim_smithing_template",
		SmithingTemplateItem::of, new Item.Settings().rarity(Rarity.UNCOMMON));

	public static final Item FLAMINGO_SPAWN_EGG = spawnEgg("flamingo_spawn_egg", ModEntities.FLAMINGO);
	public static final Item BRINE_SHRIMP_SPAWN_EGG = spawnEgg("brine_shrimp_spawn_egg", ModEntities.BRINE_SHRIMP);
	public static final Item BRINED_SPAWN_EGG = spawnEgg("brined_spawn_egg", ModEntities.BRINED);

	private static Item spawnEgg(String name, EntityType<?> type) {
		return register(name, SpawnEggItem::new, new Item.Settings().spawnEgg(type));
	}

	private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
		RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, ShallowsMod.id(name));
		return Registry.register(Registries.ITEM, key, factory.apply(settings.registryKey(key)));
	}

	public static void init() {
	}

	private ModItems() {
	}
}
