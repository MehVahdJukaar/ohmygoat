package net.mehvahdjukaar.goated.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.goated.Goated;
import net.mehvahdjukaar.goated.GoatedClient;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class GeepFurLayer extends RenderLayer<GeepRenderState, GeepModel> {
    private static final Identifier LOCATION = Goated.res("textures/entity/geep/geep_fur.png");

    private final GeepModel adultModel;
    private final GeepModel babyModel;

    public GeepFurLayer(RenderLayerParent<GeepRenderState, GeepModel> renderLayerParent, EntityModelSet modelSet) {
        super(renderLayerParent);
        this.adultModel = new GeepModel(modelSet.bakeLayer(GoatedClient.GEEP_FUR));
        this.babyModel = new GeepModel(modelSet.bakeLayer(GoatedClient.GEEP_FUR_BABY));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                       GeepRenderState state, float yRot, float xRot) {
        if (state.isSheared) return;

        GeepModel model = state.isBaby ? this.babyModel : this.adultModel;
        if (state.isInvisible) {
            if (state.appearsGlowing()) {
                collector.submitModel(model, state, poseStack, RenderTypes.outline(LOCATION), lightCoords,
                        LivingEntityRenderer.getOverlayCoords(state, 0.0F), -16777216, null, state.outlineColor, null);
            }
        } else {
            coloredCutoutModelCopyLayerRender(model, LOCATION, poseStack, collector, lightCoords, state,
                    state.getWoolColor(), 0);
        }
    }
}
