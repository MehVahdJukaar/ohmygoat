package net.mehvahdjukaar.goated.mixins;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.goated.common.MakeLoveWithSheepBehavior;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.goat.GoatAi;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(GoatAi.class)
public abstract class GoatMixin {

    @ModifyReturnValue(method = "getActivities", at = @At("RETURN"))
    private static List<ActivityData<Goat>> goated$addSheepBreeding(List<ActivityData<Goat>> activities) {
        List<ActivityData<Goat>> withGeeps = new ArrayList<>(activities.size());
        for (ActivityData<Goat> data : activities) {
            if (data.activityType() == Activity.IDLE) {
                ImmutableList.Builder<Pair<Integer, ? extends BehaviorControl<? super Goat>>> behaviors = ImmutableList.builder();
                behaviors.addAll(data.behaviorPriorityPairs());
                behaviors.add(Pair.of(0, new MakeLoveWithSheepBehavior(1)));
                data = new ActivityData<>(data.activityType(), behaviors.build(),
                        data.conditions(), data.memoriesToEraseWhenStopped());
            }
            withGeeps.add(data);
        }
        return withGeeps;
    }
}
