package velrondevs.mocreaturesrevived.network;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import velrondevs.mocreaturesrevived.client.gui.helpers.MoCGUIEntityNamer;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGolem;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityOgre;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAppear;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAttachedEntity;
import velrondevs.mocreaturesrevived.network.message.MoCMessageExplode;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHealth;
import velrondevs.mocreaturesrevived.network.message.MoCMessageHeart;
import velrondevs.mocreaturesrevived.network.message.MoCMessageNameGUI;
import velrondevs.mocreaturesrevived.network.message.MoCMessageShuffle;
import velrondevs.mocreaturesrevived.network.message.MoCMessageTwoBytes;
import velrondevs.mocreaturesrevived.network.message.MoCMessageVanish;

/** Recepción en el cliente (ya en el hilo principal). Solo se carga en el cliente. */
final class MoCClientPayloadHandler {

    private MoCClientPayloadHandler() {
    }

    private static Entity entity(IPayloadContext context, int id) {
        Level level = context.player().level();
        return level.getEntity(id);
    }

    static void animation(MoCMessageAnimation message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof IMoCEntity creature) {
            creature.performAnimation(message.animationType());
        }
    }

    static void appear(MoCMessageAppear message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof MoCEntityHorse horse) {
            horse.MaterializeFX();
        }
    }

    static void attachedEntity(MoCMessageAttachedEntity message, IPayloadContext context) {
        Entity source = entity(context, message.sourceEntityId());
        Entity target = entity(context, message.targetEntityId());
        if (source != null && target != null) {
            source.startRiding(target);
        }
    }

    static void explode(MoCMessageExplode message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof MoCEntityOgre ogre) {
            ogre.performDestroyBlastAttack();
        }
    }

    static void health(MoCMessageHealth message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof LivingEntity living) {
            living.setHealth(message.health());
        }
    }

    static void heart(MoCMessageHeart message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof IMoCTameable tameable) {
            tameable.spawnHeart();
        }
    }

    static void nameGui(MoCMessageNameGUI message, IPayloadContext context) {
        MoCGUIEntityNamer.open(message.entityId());
    }

    static void shuffle(MoCMessageShuffle message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof MoCEntityHorse horse && !message.flag()) {
            horse.shuffleCounter = 0;
        }
    }

    static void twoBytes(MoCMessageTwoBytes message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof MoCEntityGolem golem) {
            golem.saveGolemCube(message.slot(), message.value());
        }
    }

    static void vanish(MoCMessageVanish message, IPayloadContext context) {
        if (entity(context, message.entityId()) instanceof MoCEntityHorse horse) {
            horse.setVanishC((byte) 1);
        }
    }
}
