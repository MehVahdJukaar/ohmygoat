package net.mehvahdjukaar.goated.platform;

import com.google.common.base.Suppliers;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.mehvahdjukaar.goated.Goated;
import net.mehvahdjukaar.goated.GoatedClient;
import net.mehvahdjukaar.goated.client.BarbaricHelmetModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;

import java.util.function.Supplier;

public class GoatHelmetArmorRenderer {

    public static void register() {
        ArmorRenderer.register(GoatHelmetArmorRenderer::create, Goated.BARBARIC_HELMET.get());
    }

    private static ArmorRenderer create(EntityRendererProvider.Context context) {
        EquipmentLayerRenderer equipmentRenderer = context.getEquipmentRenderer();
        Supplier<BarbaricHelmetModel> model = Suppliers.memoize(() ->
                new BarbaricHelmetModel(context.getModelSet().bakeLayer(GoatedClient.BARBARIC_HELMET)));

        return (poseStack, collector, stack, state, slot, light, contextModel) -> {
            EquipmentClientInfo.LayerType layerType = state.isBaby
                    ? EquipmentClientInfo.LayerType.HUMANOID_BABY
                    : EquipmentClientInfo.LayerType.HUMANOID;
            equipmentRenderer.renderLayers(layerType, Goated.BARBARIC_ARMOR_MATERIAL.assetId(), model.get(),
                    state, stack, poseStack, collector, light, state.outlineColor);
        };
    }
}
