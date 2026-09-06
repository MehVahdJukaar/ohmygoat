package net.mehvahdjukaar.goated.common;

import net.mehvahdjukaar.goated.Goated;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Geep extends Animal implements Shearable {
    public static final EntityDimensions LONG_JUMPING_DIMENSIONS = Goat.LONG_JUMPING_DIMENSIONS;

    protected static final List<SensorType<? extends Sensor<? super Geep>>> SENSOR_TYPES = List.of(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.NEAREST_PLAYERS,
            SensorType.NEAREST_ITEMS,
            Goated.GEEP_ADULT_SENSOR.get(),
            SensorType.HURT_BY,
            SensorType.FOOD_TEMPTATIONS
    );
    private static final Brain.Provider<Geep> BRAIN_PROVIDER = Brain.provider(SENSOR_TYPES,
            geep -> GeepAI.getActivities());

    private static final ResourceKey<LootTable> WOOL_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            Goated.res("entities/geep_wool"));
    public static final int GOAT_FALL_DAMAGE_REDUCTION = 10;
    public static final EntityDataAccessor<Boolean> IS_SHEARED = SynchedEntityData.defineId(Geep.class, EntityDataSerializers.BOOLEAN);

    private int eatAnimationTick;

    public Geep(EntityType<? extends Geep> entityType, Level level) {
        super(entityType, level);
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(PathType.POWDER_SNOW, -1.0F);
        this.setPathfindingMalus(PathType.ON_TOP_OF_POWDER_SNOW, -1.0F);
    }

    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled) {
        if (!this.isSheared()) {
            this.dropFromLootTable(level, source, playerKilled, WOOL_LOOT_TABLE);
            return;
        }
        super.dropFromLootTable(level, source, playerKilled);
    }

    @Override
    protected Brain<Geep> makeBrain(Brain.Packed packedBrain) {
        return BRAIN_PROVIDER.makeBrain(this, packedBrain);
    }

    @Override
    protected int calculateFallDamage(double fallDistance, float damageMultiplier) {
        return super.calculateFallDamage(fallDistance, damageMultiplier) - GOAT_FALL_DAMAGE_REDUCTION;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return Goated.AMBIENT_SOUND.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return Goated.HURT_SOUND.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return Goated.DEATH_SOUND.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.GOAT_STEP, 0.15F, 1.0F);
    }

    protected SoundEvent getMilkingSound() {
        return Goated.MILK_SOUND.get();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return Goated.GEEP.get().create(level, EntitySpawnReason.BREEDING);
    }

    private int infestationCounter = 0;

    @Override
    protected void customServerAiStep(ServerLevel level) {
        this.getBrain().tick(level, this);

        GeepAI.updateActivity(this);

        if (infestationCounter > 0) this.infestationCounter--;
        else if (level.getGameTime() % (20 * 10) == 0 && level.getRandom().nextInt(20) == 0) {
            Optional<List<LivingEntity>> memory = this.brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
            if (memory.isPresent()) {
                var l = memory.get();
                List<Geep> geeps = new ArrayList<>();
                int count = 0;
                for (var e : l) {
                    if (e instanceof Geep g) {
                        geeps.add(g);
                        if (e.distanceToSqr(this) < 8 * 8) {
                            count++;
                        }
                        if (count >= 5) {
                            this.playSound(Goated.INFESTATION_SOUND.get());
                            geeps.forEach(gg -> gg.infestationCounter = 20 * 30);
                            this.infestationCounter = 20 * 60;
                            break;
                        }
                    }
                }
            }
        }

        super.customServerAiStep(level);
    }

    @Override
    public void aiStep() {
        if (this.level().isClientSide()) {
            this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
        }

        super.aiStep();
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 10) {
            this.eatAnimationTick = 40;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void ate() {
        super.ate();
        this.setSheared(false);
        if (this.canAgeUp()) {
            this.ageUp(60);
        }
    }

    @Override
    public Brain<Geep> getBrain() {
        return (Brain<Geep>) super.getBrain();
    }

    @Override
    public int getMaxHeadYRot() {
        return 15;
    }

    @Override
    public void setYHeadRot(float yHeadRot) {
        int i = this.getMaxHeadYRot();
        float f = Mth.degreesDifference(this.yBodyRot, yHeadRot);
        float g = Mth.clamp(f, (-i), i);
        super.setYHeadRot(this.yBodyRot + g);
    }

    @Override
    protected void playEatingSound() {
        this.playSound(Goated.EAT_SOUND.get(), 1.0F, Mth.randomBetween(this.random, 0.8F, 1.2F));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        Level level = this.level();
        if (itemStack.is(Items.BUCKET) && !this.isBaby()) {
            player.playSound(this.getMilkingSound(), 1.0F, 1.0F);
            ItemStack filled = ItemUtils.createFilledResult(itemStack, player, Items.MILK_BUCKET.getDefaultInstance());
            player.setItemInHand(hand, filled);
            return InteractionResult.SUCCESS;
        } else if (itemStack.is(Items.SHEARS)) {
            if (level instanceof ServerLevel serverLevel && this.readyForShearing()) {
                this.shear(serverLevel, SoundSource.PLAYERS, itemStack);
                this.gameEvent(GameEvent.SHEAR, player);
                itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                return InteractionResult.SUCCESS_SERVER;
            } else {
                return InteractionResult.CONSUME;
            }
        } else {
            return super.mobInteract(player, hand);
        }
    }

    @Override
    public void setInLove(@Nullable Player player) {
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        RandomSource randomSource = level.getRandom();
        GeepAI.initMemories(this, randomSource);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return pose == Pose.LONG_JUMPING ? LONG_JUMPING_DIMENSIONS.scale(this.getAgeScale()) : super.getDefaultDimensions(pose);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Sheared", this.isSheared());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setSheared(input.getBooleanOr("Sheared", false));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Goated.GEEP_FOOD);
    }

    public boolean isSheared() {
        return this.entityData.get(IS_SHEARED);
    }

    public void setSheared(boolean sheared) {
        this.entityData.set(IS_SHEARED, sheared);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_SHEARED, false);
    }

    public float getHeadEatPositionScale(float partialTick) {
        if (this.eatAnimationTick <= 0) {
            return 0.0F;
        } else if (this.eatAnimationTick >= 4 && this.eatAnimationTick <= 36) {
            return 1.0F;
        } else {
            return this.eatAnimationTick < 4
                    ? (this.eatAnimationTick - partialTick) / 4.0F
                    : -((this.eatAnimationTick - 40) - partialTick) / 4.0F;
        }
    }

    public float getHeadEatAngleScale(float partialTick) {
        if (this.eatAnimationTick > 4 && this.eatAnimationTick <= 36) {
            float f = ((this.eatAnimationTick - 4) - partialTick) / 32.0F;
            return ((float) (Math.PI / 5)) + 0.21991149F * Mth.sin(f * 28.7F);
        } else {
            if (this.eatAnimationTick > 0) {
                return (float) (Math.PI / 5);
            } else return this.getXRot(partialTick) * (float) (Math.PI / 180.0);
        }
    }


    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isSheared() && !this.isBaby();
    }

    @Override
    public void shear(ServerLevel level, SoundSource source, ItemStack tool) {
        level.playSound(null, this, SoundEvents.SHEEP_SHEAR, source, 1.0F, 1.0F);
        this.setSheared(true);
        int i = 1 + this.random.nextInt(3);
        for (int j = 0; j < i; ++j) {
            ItemEntity itementity = this.spawnAtLocation(level, new ItemStack(Items.WHITE_WOOL), 1.0F);
            if (itementity != null) {
                itementity.setDeltaMovement(
                        itementity.getDeltaMovement()
                                .add(
                                        ((this.random.nextFloat() - this.random.nextFloat()) * 0.1F),
                                        (this.random.nextFloat() * 0.05F),
                                        ((this.random.nextFloat() - this.random.nextFloat()) * 0.1F)
                                )
                );
            }
        }
    }


    public static boolean checkGeepSpawnRules(EntityType<? extends Animal> geep, LevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.GOATS_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 9.0)
                .add(Attributes.MOVEMENT_SPEED, 0.215F);
    }
}
