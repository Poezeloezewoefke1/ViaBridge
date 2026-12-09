package net.saltshallows.registry;

import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerProfession;

/**
 * Salt is a trade good: fishermen and butchers buy it (to preserve fish and meat),
 * masons sell the Rose Salt set, and wandering traders carry shrimp and glasswort.
 */
public final class ModTrades {
	public static void init() {
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FISHERMAN, 2, f -> f.add(buy(ModItems.SALT, 16, 16, 10)));
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.BUTCHER, 2, f -> f.add(buy(ModItems.SALT, 14, 16, 10)));
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.MASON, 2, f -> f.add(sell(ModBlocks.ROSE_SALT_BRICKS, 1, 4, 12, 10)));
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.MASON, 3, f -> f.add(sell(ModBlocks.POLISHED_ROSE_SALT, 1, 4, 12, 10)));
		TradeOfferHelper.registerWanderingTraderOffers(builder -> builder.addOffersToPool(
			TradeOfferHelper.WanderingTraderOffersBuilder.SELL_COMMON_ITEMS_POOL,
			sell(ModItems.BRINE_SHRIMP_BUCKET, 5, 1, 4, 1),
			sell(ModBlocks.GLASSWORT, 1, 2, 12, 1)));
	}

	/** Villager gives one emerald for {@code count} of {@code item}. */
	private static TradeOffers.Factory buy(ItemConvertible item, int count, int maxUses, int xp) {
		return (world, entity, random) -> new TradeOffer(new TradedItem(item, count), new ItemStack(Items.EMERALD), maxUses, xp, 0.05F);
	}

	/** Villager sells {@code count} of {@code item} for {@code price} emeralds. */
	private static TradeOffers.Factory sell(ItemConvertible item, int price, int count, int maxUses, int xp) {
		return (world, entity, random) -> new TradeOffer(new TradedItem(Items.EMERALD, price), new ItemStack(item, count), maxUses, xp, 0.05F);
	}

	private ModTrades() {
	}
}
