package net.saltshallows.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.saltshallows.ShallowsMod;
import net.saltshallows.client.model.BrineShrimpModel;
import net.saltshallows.client.model.FlamingoModel;
import net.saltshallows.client.render.BrineShrimpRenderer;
import net.saltshallows.client.render.BrinedRenderer;
import net.saltshallows.client.render.FlamingoRenderer;
import net.saltshallows.registry.ModBlocks;
import net.saltshallows.registry.ModEntities;

public class ShallowsClient implements ClientModInitializer {
	public static final EntityModelLayer FLAMINGO = new EntityModelLayer(ShallowsMod.id("flamingo"), "main");
	public static final EntityModelLayer BRINE_SHRIMP = new EntityModelLayer(ShallowsMod.id("brine_shrimp"), "main");

	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(FLAMINGO, FlamingoModel::getTexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(BRINE_SHRIMP, BrineShrimpModel::getTexturedModelData);

		EntityRendererRegistry.register(ModEntities.FLAMINGO, FlamingoRenderer::new);
		EntityRendererRegistry.register(ModEntities.BRINE_SHRIMP, BrineShrimpRenderer::new);
		EntityRendererRegistry.register(ModEntities.BRINED, BrinedRenderer::new);

		BlockRenderLayerMap.putBlocks(BlockRenderLayer.CUTOUT, ModBlocks.SALT_CRYSTAL, ModBlocks.GLASSWORT, ModBlocks.SALT_PAN);
	}
}
