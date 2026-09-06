package net.mehvahdjukaar.goated.client;

import net.minecraft.client.color.ColorLerper;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.DyeColor;

public class GeepRenderState extends LivingEntityRenderState {
    public float headEatPositionScale;
    public float headEatAngleScale;
    public boolean isSheared;
    public boolean isJebGeep;

    public int getWoolColor() {
        return this.isJebGeep ? ColorLerper.getLerpedColor(ColorLerper.Type.SHEEP, this.ageInTicks)
                : ColorLerper.Type.SHEEP.getColor(DyeColor.WHITE);
    }
}
