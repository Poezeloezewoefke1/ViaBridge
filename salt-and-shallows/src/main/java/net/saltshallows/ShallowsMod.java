package net.saltshallows;

import net.fabricmc.api.ModInitializer;
import net.saltshallows.registry.ModBlocks;
import net.saltshallows.registry.ModEntities;
import net.saltshallows.registry.ModFeatures;
import net.saltshallows.registry.ModItemGroups;
import net.saltshallows.registry.ModItems;
import net.saltshallows.registry.ModSounds;
import net.saltshallows.registry.ModTrades;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Salt &amp; Shallows: salt flats, pink brine shallows, and the things that live (and sleep) there.
 */
public class ShallowsMod implements ModInitializer {
	public static final String MOD_ID = "shallows";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModSounds.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModItemGroups.init();
		ModFeatures.init();
		ModTrades.init();
		LOGGER.info("Salt & Shallows loaded");
	}
}
