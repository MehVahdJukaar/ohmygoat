package net.mehvahdjukaar.goated.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import java.util.List;

public class BarbaricHelmetModel extends HumanoidModel<HumanoidRenderState> {

    private static final float HEAD_SCALE = 10 / 8f;

    public BarbaricHelmetModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        this.head.xScale = HEAD_SCALE;
        this.head.yScale = HEAD_SCALE;
        this.head.zScale = HEAD_SCALE;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        PartDefinition partDefinition = meshDefinition.getRoot();

        for (String part : List.of("hat", "body", "right_arm", "left_arm", "right_leg", "left_leg")) {
            partDefinition.addOrReplaceChild(part, CubeListBuilder.create(), PartPose.ZERO);
        }

        float o = 1f - 0.375f;

        PartDefinition head = partDefinition.addOrReplaceChild(
                "head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F + o, -4.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO
        );
        head.addOrReplaceChild("horn_r", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-8.0F, -8.0F + o, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(0, 28).addBox(-8.0F, -6.0F + o, -1.0F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-8.0F, -6.0F + o, -1.0F, 4.0F, 2.0F, 2.0F, CubeDeformation.NONE)
                        .texOffs(0, 24).addBox(-8.0F, -8.0F + o, -1.0F, 2.0F, 2.0F, 2.0F, CubeDeformation.NONE),
                PartPose.rotation(0.0F, 3.1416F, 0.0F));

        return LayerDefinition.create(meshDefinition, 32, 32);
    }
}
