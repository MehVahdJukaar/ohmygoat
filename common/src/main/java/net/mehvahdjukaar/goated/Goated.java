package net.mehvahdjukaar.goated;

import net.mehvahdjukaar.goated.common.*;
import net.mehvahdjukaar.moonlight.api.misc.RegSupplier;
import net.mehvahdjukaar.moonlight.api.misc.WorldSavedDataType;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Author: MehVahdJukaar
 */
public class Goated {

    public static final String MOD_ID = "goated";
    public static final Logger LOGGER = LogManager.getLogger();

    public static Identifier res(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

    //todo: use fake player to break blocks

    public static final boolean HAS_OTHER_CHEVON = PlatHelper.isModLoaded("windswept") ||
            PlatHelper.isModLoaded("delightful");

    public static void commonInit() {
        if (PlatHelper.getPhysicalSide().isClient()) {
            GoatedClient.init();
        }
        PlatHelper.addCommonSetup(Goated::commonSetup);
        RegHelper.addAttributeRegistration(Goated::registerEntityAttributes);
        RegHelper.addItemsToTabsRegistration(Goated::registerItemsToTabs);
        RegHelper.registerDynamicResourceProvider(new PackProvider());
    }

    public static void commonSetup() {
    }


    private static void registerItemsToTabs(RegHelper.ItemToTabEvent event) {
        var tabFood = getTabFood();
        if (tabFood != null) {
            event.addAfter(tabFood, i -> i.is(Items.COOKED_MUTTON), RAW_CHEVON.get(), COOKED_CHEVON.get());
        }
        event.addAfter(CreativeModeTabs.COMBAT, i -> i.is(Items.TURTLE_HELMET), BARBARIC_HELMET.get());
        event.add(CreativeModeTabs.SPAWN_EGGS, GEEP_SPAWN_EGG.get());
        event.add(CreativeModeTabs.FUNCTIONAL_BLOCKS, RAM_BLOCK.get());
        event.addBefore(CreativeModeTabs.REDSTONE_BLOCKS, i -> i.is(Items.PISTON), RAM_BLOCK.get().asItem());
        RegHelper.VariantType.addToTab(event, THATCH_BLOCKS);
    }

    private static void registerEntityAttributes(RegHelper.AttributeEvent event) {
        event.register(GEEP.get(), Geep.createAttributes());
    }

    public static final TagKey<Block> BREAK_BLACKLIST = TagKey.create(Registries.BLOCK, res("ram_block_blacklist"));
    public static final TagKey<Item> GEEP_FOOD = TagKey.create(Registries.ITEM, res("geep_food"));

    public static final Supplier<SoundEvent> HURT_SOUND = RegHelper.registerSound(res("geep.hurt"));
    public static final Supplier<SoundEvent> DEATH_SOUND = RegHelper.registerSound(res("geep.death"));
    public static final Supplier<SoundEvent> AMBIENT_SOUND = RegHelper.registerSound(res("geep.ambient"));
    public static final Supplier<SoundEvent> MILK_SOUND = RegHelper.registerSound(res("geep.milk"));
    public static final Supplier<SoundEvent> EAT_SOUND = RegHelper.registerSound(res("geep.eat"));
    public static final Supplier<SoundEvent> LONG_JUMP_SOUND = RegHelper.registerSound(res("geep.long_jump"));
    public static final Supplier<SoundEvent> INFESTATION_SOUND = RegHelper.registerSound(res("geep.infestation"));

    public static final Supplier<SensorType<GeepAdultSensor>> GEEP_ADULT_SENSOR = RegHelper.registerSensor(
            res("geep_adult"), () -> new SensorType<>(GeepAdultSensor::new));

    public static final WorldSavedDataType<RamBreakingData> RAM_BREAKING_DATA = RegHelper.registerWorldSavedData(
            res("ram_breaking_progress"), l -> new RamBreakingData(), () -> RamBreakingData.CODEC, null, true);

    public static final ArmorMaterial BARBARIC_ARMOR_MATERIAL = RegHelper.makeArmorMaterial(
            res("barbaric"), 11, 15, 5, SoundEvents.ARMOR_EQUIP_IRON,
            0, 0.02f, ItemTags.REPAIRS_COPPER_ARMOR);


    public static final Supplier<EntityType<Geep>> GEEP = RegHelper.registerEntityType(res("geep"),
            EntityType.Builder.of(Geep::new, MobCategory.CREATURE)
                    .sized(0.9f, 1.3f)
                    .clientTrackingRange(10)
                    .updateInterval(3));

    public static final Supplier<Item> GEEP_SPAWN_EGG = RegHelper.registerItem(res("geep_spawn_egg"),
            p -> PlatHelper.newSpawnEgg(GEEP, 0xd6c4b5, 0xd6c4b5, p));

    public static final RegSupplier<RamBlock> RAM_BLOCK = RegHelper.registerBlockWithItem(
            res("ram_block"), RamBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DRIPSTONE_BLOCK).strength(4.0f));

    public static final Supplier<Item> BARBARIC_HELMET = RegHelper.registerItem(
            res("barbaric_helmet"), BarbaricHelmetItem::new,
            new Item.Properties().humanoidArmor(BARBARIC_ARMOR_MATERIAL, ArmorType.HELMET));

    public static final Supplier<Item> RAW_CHEVON = RegHelper.registerItem(
            res("chevon"), Item::new,
            new Item.Properties().food(Foods.MUTTON));

    public static final Supplier<Item> COOKED_CHEVON = RegHelper.registerItem(
            res("cooked_chevon"), Item::new,
            new Item.Properties().food(Foods.COOKED_MUTTON));

    public static final Map<RegHelper.VariantType, Supplier<Block>> THATCH_BLOCKS =
            RegHelper.registerReducedBlockSet(res("thatch"), BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK)
                    .mapColor(MapColor.TERRACOTTA_BROWN));


    private static ResourceKey<CreativeModeTab> getTabFood() {
        return Goated.HAS_OTHER_CHEVON ? null : CreativeModeTabs.FOOD_AND_DRINKS;
    }

}
