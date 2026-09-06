package net.mehvahdjukaar.goated.client;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class GeepModel extends QuadrupedModel<GeepRenderState> {

    public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5f);

    public GeepModel(ModelPart modelPart) {
        super(modelPart);
    }

    public static LayerDefinition createBodyLayer() {
        return createLayer(0, 0, CubeDeformation.NONE, CubeDeformation.NONE);
    }

    public static LayerDefinition createFurLayer() {
        return createLayer(4, 1, new CubeDeformation(0.5f), new CubeDeformation(1.75f));
    }

    private static LayerDefinition createLayer(int lefOffset, int widthIncrement, CubeDeformation legDef, CubeDeformation bodyDef) {
        MeshDefinition meshDefinition = new MeshDefinition();

        PartDefinition partDefinition = meshDefinition.getRoot();

        CubeListBuilder cubeListBuilder = CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10f - lefOffset, 4.0F, legDef);
        partDefinition.addOrReplaceChild("right_hind_leg", cubeListBuilder, PartPose.offset(-3.0F, 14, 7.0F));
        partDefinition.addOrReplaceChild("left_hind_leg", cubeListBuilder, PartPose.offset(3.0F, 14, 7.0F));
        partDefinition.addOrReplaceChild("right_front_leg", cubeListBuilder, PartPose.offset(-3.0F, 14, -5.0F));
        partDefinition.addOrReplaceChild("left_front_leg", cubeListBuilder, PartPose.offset(3.0F, 14, -5.0F));

        var head = partDefinition.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(56, 0)
                        .addBox(-5.0F, -4.0F, -2.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE)
                        .texOffs(56, 3)
                        .addBox(3.0F, -4.0F, -2.0F, 2.0F, 2.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 5.0F, -8.0F));

        head.addOrReplaceChild("goat_head", CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-3.0F, -6.0F, -10.0F, 6.0F, 6.0F, 10.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.6109F, 0.0F, 0.0F));

        partDefinition.addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F - widthIncrement, -0.0F, -8.0F, 8.0F + 2 * widthIncrement, 9, 16, bodyDef),
                PartPose.offset(0.0F, 5.0F, 0.0F)
        );
        return LayerDefinition.create(meshDefinition, 64, 32);
    }

    @Override
    public void setupAnim(GeepRenderState state) {
        super.setupAnim(state);
        this.head.y = 5 + state.headEatPositionScale * 9.0F;
        this.head.xRot = state.headEatAngleScale;
    }
}
