package net.mehvahdjukaar.goated.common;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class BarbaricHelmetItem extends Item {

    protected final MutableComponent TOOLTIP = Component.translatable("tooltip.goated.barbaric_helmet")
            .withStyle(ChatFormatting.GRAY);

    public BarbaricHelmetItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, display, tooltipAdder, tooltipFlag);
        tooltipAdder.accept(TOOLTIP);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (slot == EquipmentSlot.HEAD && entity instanceof LivingEntity le) {
            applyEffects(le);
        }
    }

    private static void applyEffects(LivingEntity le) {
        float i = le.getHealth();
        if (i <= SPEED_2_THRESHOLD) {
            le.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 1, false, false, true));
        } else if (i < SPEED_1_THRESHOLD) {
            le.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0, false, false, true));
        }

        if (i <= STRENGTH_2_THRESHOLD) {
            le.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 100, 1, false, false, true));
        } else if (i < STRENGTH_1_THRESHOLD) {
            le.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 100, 0, false, false, true));
        }
    }

    private static final float SPEED_1_THRESHOLD = 6;
    private static final float STRENGTH_1_THRESHOLD = 5;
    private static final float SPEED_2_THRESHOLD = 2f;
    private static final float STRENGTH_2_THRESHOLD = 3f;
}
