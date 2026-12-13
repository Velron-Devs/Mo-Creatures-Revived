package velrondevs.mocreaturesrevived.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityAnt;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityBee;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityButterfly;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityCrab;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityCricket;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityDragonfly;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityFirefly;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityFly;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityMaggot;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityRoach;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntitySnail;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityAnchovy;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityAngelFish;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityAngler;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityBass;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityClownFish;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityCod;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityDolphin;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityFishy;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityGoldFish;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityHippoTang;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityJellyFish;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityManderin;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityMantaRay;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityPiranha;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntitySalmon;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityShark;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityStingRay;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityLitterBox;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityThrowableRock;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityCaveOgre;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityFireOgre;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityFlameWraith;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGolem;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGreenOgre;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHellRat;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHorseMob;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityManticore;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityMiniGolem;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityRat;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityScorpion;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntitySilverSkeleton;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWWolf;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWerewolf;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWraith;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBird;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBlackBear;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBoar;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBunny;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityCrocodile;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityDeer;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityDuck;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityElephant;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityEnt;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityFox;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityGoat;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityGrizzlyBear;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityKitty;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityKomodo;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityLeoger;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityLeopard;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityLiard;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityLiger;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityLion;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityLither;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityManticorePet;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityMole;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityMouse;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityOstrich;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPandaBear;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPanthard;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPanther;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPanthger;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPetScorpion;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityPolarBear;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityRaccoon;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntitySnake;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityTiger;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityTurkey;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityTurtle;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityWyvern;
import velrondevs.mocreaturesrevived.entity.villager.MoCEntityEggVendor;

public class MoCEntityTypes {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MoCreaturesRevived.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityBird>> BIRD =
            register("bird", MoCEntityBird::new, MobCategory.CREATURE, 0.4F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityBlackBear>> BEAR =
            register("blackbear", MoCEntityBlackBear::new, MobCategory.CREATURE, 1.2F, 1.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityBoar>> BOAR =
            register("boar", MoCEntityBoar::new, MobCategory.CREATURE, 0.9F, 0.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityBunny>> BUNNY =
            register("bunny", MoCEntityBunny::new, MobCategory.CREATURE, 0.5F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityCrocodile>> CROCODILE =
            register("crocodile", MoCEntityCrocodile::new, MobCategory.CREATURE, 1.4F, 0.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityDuck>> DUCK =
            register("duck", MoCEntityDuck::new, MobCategory.CREATURE, 0.4F, 0.7F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityDeer>> DEER =
            register("deer", MoCEntityDeer::new, MobCategory.CREATURE, 0.9F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityElephant>> ELEPHANT =
            register("elephant", MoCEntityElephant::new, MobCategory.CREATURE, 1.1F, 3.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityEnt>> ENT =
            register("ent", MoCEntityEnt::new, MobCategory.CREATURE, 1.4F, 7.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityFox>> FOX =
            register("fox", MoCEntityFox::new, MobCategory.CREATURE, 0.6F, 0.7F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityGoat>> GOAT =
            register("goat", MoCEntityGoat::new, MobCategory.CREATURE, 0.8F, 1.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityGrizzlyBear>> GRIZZLY_BEAR =
            register("grizzlybear", MoCEntityGrizzlyBear::new, MobCategory.CREATURE, 1.2F, 1.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityKitty>> KITTY =
            register("kitty", MoCEntityKitty::new, MobCategory.CREATURE, 0.7F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityKomodo>> KOMODO_DRAGON =
            register("komododragon", MoCEntityKomodo::new, MobCategory.CREATURE, 1.6F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityLeoger>> LEOGER =
            register("leoger", MoCEntityLeoger::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityLeopard>> LEOPARD =
            register("leopard", MoCEntityLeopard::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityLiard>> LIARD =
            register("liard", MoCEntityLiard::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityLion>> LION =
            register("lion", MoCEntityLion::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityLiger>> LIGER =
            register("liger", MoCEntityLiger::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityLither>> LITHER =
            register("lither", MoCEntityLither::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityManticorePet>> MANTICORE_PET =
            register("manticorepet", MoCEntityManticorePet::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityMole>> MOLE =
            register("mole", MoCEntityMole::new, MobCategory.CREATURE, 1.0F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityMouse>> MOUSE =
            register("mouse", MoCEntityMouse::new, MobCategory.CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityOstrich>> OSTRICH =
            register("ostrich", MoCEntityOstrich::new, MobCategory.CREATURE, 1.0F, 1.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityPandaBear>> PANDA_BEAR =
            register("pandabear", MoCEntityPandaBear::new, MobCategory.CREATURE, 1.2F, 1.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityPanthard>> PANTHARD =
            register("panthard", MoCEntityPanthard::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityPanther>> PANTHER =
            register("panther", MoCEntityPanther::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityPanthger>> PANTHGER =
            register("panthger", MoCEntityPanthger::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityPetScorpion>> PET_SCORPION =
            register("petscorpion", MoCEntityPetScorpion::new, MobCategory.CREATURE, 1.4F, 0.9F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityPolarBear>> POLAR_BEAR =
            register("wildpolarbear", MoCEntityPolarBear::new, MobCategory.CREATURE, 1.2F, 1.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityRaccoon>> RACCOON =
            register("raccoon", MoCEntityRaccoon::new, MobCategory.CREATURE, 0.5F, 0.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntitySnake>> SNAKE =
            register("snake", MoCEntitySnake::new, MobCategory.CREATURE, 1.4F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityTiger>> TIGER =
            register("tiger", MoCEntityTiger::new, MobCategory.CREATURE, 1.4F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityTurtle>> TURTLE =
            register("turtle", MoCEntityTurtle::new, MobCategory.CREATURE, 0.6F, 0.4F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityTurkey>> TURKEY =
            register("turkey", MoCEntityTurkey::new, MobCategory.CREATURE, 0.8F, 1.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityHorse>> WILDHORSE =
            register("wildhorse", MoCEntityHorse::new, MobCategory.CREATURE, 1.4F, 1.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityWyvern>> WYVERN =
            register("wyvern", MoCEntityWyvern::new, MobCategory.CREATURE, 1.9F, 1.7F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityCaveOgre>> CAVE_OGRE =
            register("caveogre", MoCEntityCaveOgre::new, MobCategory.MONSTER, 1.9F, 3.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityFlameWraith>> FLAME_WRAITH =
            register("flamewraith", MoCEntityFlameWraith::new, MobCategory.MONSTER, 1.5F, 1.5F, true);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityFireOgre>> FIRE_OGRE =
            register("fireogre", MoCEntityFireOgre::new, MobCategory.MONSTER, 1.9F, 3.0F, true);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityGreenOgre>> GREEN_OGRE =
            register("greenogre", MoCEntityGreenOgre::new, MobCategory.MONSTER, 1.9F, 3.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityGolem>> BIG_GOLEM =
            register("biggolem", MoCEntityGolem::new, MobCategory.MONSTER, 1.5F, 4.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityHorseMob>> HORSEMOB =
            register("horsemob", MoCEntityHorseMob::new, MobCategory.MONSTER, 1.4F, 1.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityHellRat>> HELLRAT =
            register("hellrat", MoCEntityHellRat::new, MobCategory.MONSTER, 0.7F, 0.7F, true);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityManticore>> MANTICORE =
            register("manticore", MoCEntityManticore::new, MobCategory.MONSTER, 1.4F, 1.6F, true);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityMiniGolem>> MINI_GOLEM =
            register("minigolem", MoCEntityMiniGolem::new, MobCategory.MONSTER, 1.0F, 1.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityRat>> RAT =
            register("rat", MoCEntityRat::new, MobCategory.MONSTER, 0.5F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntitySilverSkeleton>> SILVER_SKELETON =
            register("silverskeleton", MoCEntitySilverSkeleton::new, MobCategory.MONSTER, 0.9F, 1.4F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityScorpion>> SCORPION =
            register("scorpion", MoCEntityScorpion::new, MobCategory.MONSTER, 1.4F, 0.9F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityWerewolf>> WEREWOLF =
            register("werewolf", MoCEntityWerewolf::new, MobCategory.MONSTER, 0.9F, 1.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityWraith>> WRAITH =
            register("wraith", MoCEntityWraith::new, MobCategory.MONSTER, 1.5F, 1.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityWWolf>> WWOLF =
            register("wwolf", MoCEntityWWolf::new, MobCategory.MONSTER, 0.9F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityAnchovy>> ANCHOVY =
            register("anchovy", MoCEntityAnchovy::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityAngelFish>> ANGELFISH =
            register("angelfish", MoCEntityAngelFish::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityAngler>> ANGLER =
            register("angler", MoCEntityAngler::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityBass>> BASS =
            register("bass", MoCEntityBass::new, MobCategory.WATER_CREATURE, 0.6F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityClownFish>> CLOWNFISH =
            register("clownfish", MoCEntityClownFish::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityCod>> COD =
            register("cod", MoCEntityCod::new, MobCategory.WATER_CREATURE, 0.6F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityDolphin>> DOLPHIN =
            register("dolphin", MoCEntityDolphin::new, MobCategory.WATER_CREATURE, 1.5F, 0.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityFishy>> FISHY =
            register("fishy", MoCEntityFishy::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityGoldFish>> GOLDFISH =
            register("goldfish", MoCEntityGoldFish::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityHippoTang>> HIPPOTANG =
            register("hippotang", MoCEntityHippoTang::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityJellyFish>> JELLYFISH =
            register("jellyfish", MoCEntityJellyFish::new, MobCategory.WATER_CREATURE, 0.3F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityManderin>> MANDERIN =
            register("manderin", MoCEntityManderin::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityPiranha>> PIRANHA =
            register("piranha", MoCEntityPiranha::new, MobCategory.WATER_CREATURE, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntitySalmon>> SALMON =
            register("salmon", MoCEntitySalmon::new, MobCategory.WATER_CREATURE, 0.6F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityMantaRay>> MANTARAY =
            register("mantaray", MoCEntityMantaRay::new, MobCategory.WATER_CREATURE, 1.8F, 1.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityShark>> SHARK =
            register("shark", MoCEntityShark::new, MobCategory.WATER_CREATURE, 1.7F, 0.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityStingRay>> STINGRAY =
            register("stingray", MoCEntityStingRay::new, MobCategory.WATER_CREATURE, 1.2F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityAnt>> ANT =
            register("ant", MoCEntityAnt::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityBee>> BEE =
            register("bee", MoCEntityBee::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityButterfly>> BUTTERFLY =
            register("butterfly", MoCEntityButterfly::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityCrab>> CRAB =
            register("crab", MoCEntityCrab::new, MobCategory.AMBIENT, 0.3F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityCricket>> CRICKET =
            register("cricket", MoCEntityCricket::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityDragonfly>> DRAGONFLY =
            register("dragonfly", MoCEntityDragonfly::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityFirefly>> FIREFLY =
            register("firefly", MoCEntityFirefly::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityFly>> FLY =
            register("fly", MoCEntityFly::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityMaggot>> MAGGOT =
            register("maggot", MoCEntityMaggot::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntitySnail>> SNAIL =
            register("snail", MoCEntitySnail::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityRoach>> ROACH =
            register("roach", MoCEntityRoach::new, MobCategory.AMBIENT, 0.2F, 0.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityEgg>> EGG =
            register("egg", MoCEntityEgg::new, MobCategory.MISC, 0.25F, 0.25F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityKittyBed>> KITTY_BED =
            register("kittybed", MoCEntityKittyBed::new, MobCategory.MISC, 1.0F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityLitterBox>> LITTERBOX =
            register("litterbox", MoCEntityLitterBox::new, MobCategory.MISC, 1.0F, 0.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityThrowableRock>> TROCK =
            register("trock", MoCEntityThrowableRock::new, MobCategory.MISC, 1.0F, 1.0F);
    /** Vendedor de huevos: medidas y seguimiento del vendedor ambulante. */
    public static final DeferredHolder<EntityType<?>, EntityType<MoCEntityEggVendor>> EGG_VENDOR =
            ENTITY_TYPES.register("eggvendor", id -> EntityType.Builder.of(MoCEntityEggVendor::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.62F)
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(
            String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height) {
        return register(name, factory, category, width, height, false);
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(
            String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, boolean fireImmune) {
        return ENTITY_TYPES.register(name, id -> {
            EntityType.Builder<T> builder = EntityType.Builder.of(factory, category)
                    .sized(width, height)
                    .clientTrackingRange(5)
                    .updateInterval(1);
            if (fireImmune) {
                builder.fireImmune();
            }
            if (category == MobCategory.MONSTER) {
                builder.notInPeaceful();
            }
            return builder.build(ResourceKey.create(Registries.ENTITY_TYPE, id));
        });
    }
}
