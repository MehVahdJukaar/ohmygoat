package net.mehvahdjukaar.goated.mixins.neoforge;

import net.mehvahdjukaar.goated.common.Geep;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.IShearable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Geep.class)
public abstract class SelfGeepMixin extends Animal implements Shearable, IShearable {

    protected SelfGeepMixin(EntityType<? extends Animal> arg, Level arg2) {
        super(arg, arg2);
    }
}
