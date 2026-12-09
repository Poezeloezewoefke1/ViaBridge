package net.saltshallows.registry;

import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.saltshallows.ShallowsMod;

public final class ModTags {
	public static final TagKey<Block> FLAMINGOS_SPAWNABLE_ON = TagKey.of(RegistryKeys.BLOCK, ShallowsMod.id("flamingos_spawnable_on"));
	public static final TagKey<Block> SALT_FLATS_REPLACEABLE = TagKey.of(RegistryKeys.BLOCK, ShallowsMod.id("salt_flats_replaceable"));

	private ModTags() {
	}
}
