package net.mehvahdjukaar.goated.platform;

import com.google.common.base.Suppliers;
import net.mehvahdjukaar.goated.Goated;
import net.mehvahdjukaar.goated.GoatedClient;
import net.mehvahdjukaar.goated.client.BarbaricHelmetModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.function.Supplier;

@EventBusSubscriber(modid = Goated.MOD_ID, value = Dist.CLIENT)
public class GoatedForgeClient {

    private static final Supplier<BarbaricHelmetModel> MODEL = Suppliers.memoize(() ->
            new BarbaricHelmetModel(Minecraft.getInstance().getEntityModels().bakeLayer(GoatedClient.BARBARIC_HELMET)));

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public Model getHumanoidArmorModel(ItemStack stack, EquipmentClientInfo.LayerType layerType, Model original) {
                if (layerType != EquipmentClientInfo.LayerType.HUMANOID
                        && layerType != EquipmentClientInfo.LayerType.HUMANOID_BABY) {
                    return original;
                }
                return MODEL.get();
            }
        }, Goated.BARBARIC_HELMET.get());
    }
}
