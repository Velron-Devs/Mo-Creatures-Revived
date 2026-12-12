package velrondevs.mocreaturesrevived.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import velrondevs.mocreaturesrevived.client.model.MoCModelAnt;
import velrondevs.mocreaturesrevived.client.model.MoCModelBear;
import velrondevs.mocreaturesrevived.client.model.MoCModelBee;
import velrondevs.mocreaturesrevived.client.model.MoCModelBird;
import velrondevs.mocreaturesrevived.client.model.MoCModelBoar;
import velrondevs.mocreaturesrevived.client.model.MoCModelBunny;
import velrondevs.mocreaturesrevived.client.model.MoCModelButterfly;
import velrondevs.mocreaturesrevived.client.model.MoCModelCrab;
import velrondevs.mocreaturesrevived.client.model.MoCModelCricket;
import velrondevs.mocreaturesrevived.client.model.MoCModelCrocodile;
import velrondevs.mocreaturesrevived.client.model.MoCModelDeer;
import velrondevs.mocreaturesrevived.client.model.MoCModelDolphin;
import velrondevs.mocreaturesrevived.client.model.MoCModelDragonfly;
import velrondevs.mocreaturesrevived.client.model.MoCModelDuck;
import velrondevs.mocreaturesrevived.client.model.MoCModelEgg;
import velrondevs.mocreaturesrevived.client.model.MoCModelElephant;
import velrondevs.mocreaturesrevived.client.model.MoCModelEnt;
import velrondevs.mocreaturesrevived.client.model.MoCModelFirefly;
import velrondevs.mocreaturesrevived.client.model.MoCModelFishy;
import velrondevs.mocreaturesrevived.client.model.MoCModelFly;
import velrondevs.mocreaturesrevived.client.model.MoCModelFox;
import velrondevs.mocreaturesrevived.client.model.MoCModelGoat;
import velrondevs.mocreaturesrevived.client.model.MoCModelGolem;
import velrondevs.mocreaturesrevived.client.model.MoCModelJellyFish;
import velrondevs.mocreaturesrevived.client.model.MoCModelKitty;
import velrondevs.mocreaturesrevived.client.model.MoCModelKittyBed;
import velrondevs.mocreaturesrevived.client.model.MoCModelKittyBed2;
import velrondevs.mocreaturesrevived.client.model.MoCModelKomodo;
import velrondevs.mocreaturesrevived.client.model.MoCModelLitterBox;
import velrondevs.mocreaturesrevived.client.model.MoCModelMaggot;
import velrondevs.mocreaturesrevived.client.model.MoCModelManticore;
import velrondevs.mocreaturesrevived.client.model.MoCModelMediumFish;
import velrondevs.mocreaturesrevived.client.model.MoCModelMiniGolem;
import velrondevs.mocreaturesrevived.client.model.MoCModelMole;
import velrondevs.mocreaturesrevived.client.model.MoCModelMouse;
import velrondevs.mocreaturesrevived.client.model.MoCModelNewBigCat;
import velrondevs.mocreaturesrevived.client.model.MoCModelNewHorse;
import velrondevs.mocreaturesrevived.client.model.MoCModelNewHorseMob;
import velrondevs.mocreaturesrevived.client.model.MoCModelOgre;
import velrondevs.mocreaturesrevived.client.model.MoCModelOstrich;
import velrondevs.mocreaturesrevived.client.model.MoCModelPetScorpion;
import velrondevs.mocreaturesrevived.client.model.MoCModelRaccoon;
import velrondevs.mocreaturesrevived.client.model.MoCModelRat;
import velrondevs.mocreaturesrevived.client.model.MoCModelRay;
import velrondevs.mocreaturesrevived.client.model.MoCModelRoach;
import velrondevs.mocreaturesrevived.client.model.MoCModelScorpion;
import velrondevs.mocreaturesrevived.client.model.MoCModelShark;
import velrondevs.mocreaturesrevived.client.model.MoCModelSilverSkeleton;
import velrondevs.mocreaturesrevived.client.model.MoCModelSmallFish;
import velrondevs.mocreaturesrevived.client.model.MoCModelSnail;
import velrondevs.mocreaturesrevived.client.model.MoCModelSnake;
import velrondevs.mocreaturesrevived.client.model.MoCModelTurkey;
import velrondevs.mocreaturesrevived.client.model.MoCModelTurtle;
import velrondevs.mocreaturesrevived.client.model.MoCModelWere;
import velrondevs.mocreaturesrevived.client.model.MoCModelWereHuman;
import velrondevs.mocreaturesrevived.client.model.MoCModelWolf;
import velrondevs.mocreaturesrevived.client.model.MoCModelWraith;
import velrondevs.mocreaturesrevived.client.model.MoCModelWyvern;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderBird;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderBunny;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderButterfly;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderCricket;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderCrocodile;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderDolphin;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderEgg;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderEggVendor;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderFirefly;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderGoat;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderGolem;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderHellRat;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderHorseMob;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderInsect;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderKitty;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderKittyBed;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderLitterBox;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderMoC;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderMouse;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderNewHorse;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderOstrich;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderPetScorpion;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderRat;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderScorpion;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderShark;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderSnake;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderTRock;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderTurtle;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderWWolf;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderWerewolf;
import velrondevs.mocreaturesrevived.client.renderer.entity.MoCRenderWraith;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

/** Registro de los renderers de todas las criaturas (antes en MoCClientProxy.registerRenderInformation). */
public final class MoCRenderers {

    private MoCRenderers() {
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MoCEntityTypes.BUNNY.get(),
                c -> new MoCRenderBunny(c, new MoCModelBunny<>(), 0.3F));
        event.registerEntityRenderer(MoCEntityTypes.BIRD.get(),
                c -> new MoCRenderBird(c, new MoCModelBird<>(), 0.3F));
        event.registerEntityRenderer(MoCEntityTypes.TURTLE.get(),
                c -> new MoCRenderTurtle(c, new MoCModelTurtle<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.MOUSE.get(),
                c -> new MoCRenderMouse(c, new MoCModelMouse<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.SNAKE.get(),
                c -> new MoCRenderSnake(c, new MoCModelSnake<>(), 0.0F));
        event.registerEntityRenderer(MoCEntityTypes.TURKEY.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelTurkey<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.BUTTERFLY.get(),
                c -> new MoCRenderButterfly(c, new MoCModelButterfly<>()));
        event.registerEntityRenderer(MoCEntityTypes.WILDHORSE.get(),
                c -> new MoCRenderNewHorse(c, new MoCModelNewHorse<>()));
        event.registerEntityRenderer(MoCEntityTypes.HORSEMOB.get(),
                c -> new MoCRenderHorseMob(c, new MoCModelNewHorseMob<>()));
        event.registerEntityRenderer(MoCEntityTypes.BOAR.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelBoar<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.BEAR.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelBear<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.GRIZZLY_BEAR.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelBear<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.PANDA_BEAR.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelBear<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.POLAR_BEAR.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelBear<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.DUCK.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelDuck<>(), 0.3F));
        event.registerEntityRenderer(MoCEntityTypes.DEER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelDeer<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.WWOLF.get(),
                c -> new MoCRenderWWolf(c, new MoCModelWolf<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.WRAITH.get(),
                c -> new MoCRenderWraith<>(c, new MoCModelWraith<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.FLAME_WRAITH.get(),
                c -> new MoCRenderWraith<>(c, new MoCModelWraith<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.WEREWOLF.get(),
                c -> new MoCRenderWerewolf(c, new MoCModelWereHuman<>(), new MoCModelWere<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.FOX.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelFox<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.SHARK.get(),
                c -> new MoCRenderShark(c, new MoCModelShark<>(), 0.6F));
        event.registerEntityRenderer(MoCEntityTypes.DOLPHIN.get(),
                c -> new MoCRenderDolphin(c, new MoCModelDolphin<>(), 0.6F));
        event.registerEntityRenderer(MoCEntityTypes.FISHY.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelFishy<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.EGG_VENDOR.get(), MoCRenderEggVendor::new);
        event.registerEntityRenderer(MoCEntityTypes.EGG.get(),
                c -> new MoCRenderEgg(c, new MoCModelEgg<>(), 0.0F));
        event.registerEntityRenderer(MoCEntityTypes.KITTY.get(),
                c -> new MoCRenderKitty(c, new MoCModelKitty<>(0.0F, 15F), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.KITTY_BED.get(),
                c -> new MoCRenderKittyBed(c, new MoCModelKittyBed<>(), new MoCModelKittyBed2<>(), 0.3F));
        event.registerEntityRenderer(MoCEntityTypes.LITTERBOX.get(),
                c -> new MoCRenderLitterBox(c, new MoCModelLitterBox<>(), 0.3F));
        event.registerEntityRenderer(MoCEntityTypes.RAT.get(),
                c -> new MoCRenderRat<>(c, new MoCModelRat<>(), 0.2F));
        event.registerEntityRenderer(MoCEntityTypes.HELLRAT.get(),
                c -> new MoCRenderHellRat(c, new MoCModelRat<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.SCORPION.get(),
                c -> new MoCRenderScorpion(c, new MoCModelScorpion<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.CROCODILE.get(),
                c -> new MoCRenderCrocodile(c, new MoCModelCrocodile<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.MANTARAY.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelRay<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.STINGRAY.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelRay<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.JELLYFISH.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelJellyFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.GOAT.get(),
                c -> new MoCRenderGoat(c, new MoCModelGoat<>(), 0.3F));
        event.registerEntityRenderer(MoCEntityTypes.OSTRICH.get(),
                c -> new MoCRenderOstrich(c, new MoCModelOstrich<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.BEE.get(),
                c -> new MoCRenderInsect<>(c, new MoCModelBee<>()));
        event.registerEntityRenderer(MoCEntityTypes.FLY.get(),
                c -> new MoCRenderInsect<>(c, new MoCModelFly<>()));
        event.registerEntityRenderer(MoCEntityTypes.DRAGONFLY.get(),
                c -> new MoCRenderInsect<>(c, new MoCModelDragonfly<>()));
        event.registerEntityRenderer(MoCEntityTypes.FIREFLY.get(),
                c -> new MoCRenderFirefly(c, new MoCModelFirefly<>()));
        event.registerEntityRenderer(MoCEntityTypes.CRICKET.get(),
                c -> new MoCRenderCricket(c, new MoCModelCricket<>()));
        event.registerEntityRenderer(MoCEntityTypes.SNAIL.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSnail<>(), 0.0F));
        event.registerEntityRenderer(MoCEntityTypes.BIG_GOLEM.get(),
                c -> new MoCRenderGolem(c, new MoCModelGolem<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.TROCK.get(),
                c -> new MoCRenderTRock(c));
        event.registerEntityRenderer(MoCEntityTypes.PET_SCORPION.get(),
                c -> new MoCRenderPetScorpion(c, new MoCModelPetScorpion<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.ELEPHANT.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelElephant<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.KOMODO_DRAGON.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelKomodo<>(), 0.3F));
        event.registerEntityRenderer(MoCEntityTypes.WYVERN.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelWyvern<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.GREEN_OGRE.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelOgre<>(), 0.6F));
        event.registerEntityRenderer(MoCEntityTypes.CAVE_OGRE.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelOgre<>(), 0.6F));
        event.registerEntityRenderer(MoCEntityTypes.FIRE_OGRE.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelOgre<>(), 0.6F));
        event.registerEntityRenderer(MoCEntityTypes.ROACH.get(),
                c -> new MoCRenderInsect<>(c, new MoCModelRoach<>()));
        event.registerEntityRenderer(MoCEntityTypes.MAGGOT.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelMaggot<>(), 0F));
        event.registerEntityRenderer(MoCEntityTypes.CRAB.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelCrab<>(), 0.2F));
        event.registerEntityRenderer(MoCEntityTypes.RACCOON.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelRaccoon<>(), 0.4F));
        event.registerEntityRenderer(MoCEntityTypes.MINI_GOLEM.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelMiniGolem<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.SILVER_SKELETON.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSilverSkeleton<>(), 0.6F));
        event.registerEntityRenderer(MoCEntityTypes.ANT.get(),
                c -> new MoCRenderInsect<>(c, new MoCModelAnt<>()));
        event.registerEntityRenderer(MoCEntityTypes.COD.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelMediumFish<>(), 0.2F));
        event.registerEntityRenderer(MoCEntityTypes.SALMON.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelMediumFish<>(), 0.2F));
        event.registerEntityRenderer(MoCEntityTypes.BASS.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelMediumFish<>(), 0.2F));
        event.registerEntityRenderer(MoCEntityTypes.ANCHOVY.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.ANGELFISH.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.ANGLER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.CLOWNFISH.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.GOLDFISH.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.HIPPOTANG.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.MANDERIN.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.PIRANHA.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelSmallFish<>(), 0.1F));
        event.registerEntityRenderer(MoCEntityTypes.ENT.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelEnt<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.MOLE.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelMole<>(), 0F));
        event.registerEntityRenderer(MoCEntityTypes.MANTICORE.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelManticore<>(), 0.7F));
        event.registerEntityRenderer(MoCEntityTypes.LION.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.TIGER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.PANTHER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.LEOPARD.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.MANTICORE_PET.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.LIGER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.LEOGER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.PANTHGER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.PANTHARD.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.LITHER.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
        event.registerEntityRenderer(MoCEntityTypes.LIARD.get(),
                c -> new MoCRenderMoC<>(c, new MoCModelNewBigCat<>(), 0.5F));
    }
}
