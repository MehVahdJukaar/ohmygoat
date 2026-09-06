package net.mehvahdjukaar.goated.client;

import net.mehvahdjukaar.goated.Goated;
import net.mehvahdjukaar.goated.GoatedClient;
import net.mehvahdjukaar.goated.common.Geep;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class GeepRenderer extends AgeableMobRenderer<Geep, GeepRenderState, GeepModel> {
    private static final Identifier LOCATION = Goated.res("textures/entity/geep/geep.png");

    public GeepRenderer(EntityRendererProvider.Context context) {
        super(context, new GeepModel(context.bakeLayer(GoatedClient.GEEP)),
                new GeepModel(context.bakeLayer(GoatedClient.GEEP_BABY)), 0.7F);
        this.addLayer(new GeepFurLayer(this, context.getModelSet()));
    }

    @Override
    public GeepRenderState createRenderState() {
        return new GeepRenderState();
    }

    @Override
    public void extractRenderState(Geep geep, GeepRenderState state, float partialTicks) {
        super.extractRenderState(geep, state, partialTicks);
        state.headEatPositionScale = geep.getHeadEatPositionScale(partialTicks);
        state.headEatAngleScale = geep.getHeadEatAngleScale(partialTicks);
        state.isSheared = geep.isSheared();
        state.isJebGeep = checkMagicName(geep, "jeb_");
    }

    @Override
    public Identifier getTextureLocation(GeepRenderState state) {
        return LOCATION;
    }
}
