package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityManticore;

public class MoCModelManticore<T extends Entity> extends MoCModelNewBigCat<T> {

    @Override
    public void updateAnimationModifiers(Entity entity) {
        MoCEntityManticore bigcat = (MoCEntityManticore) entity;
        this.isFlyer = true;
        this.isSaddled = bigcat.getIsRideable();
        this.flapwings = (bigcat.wingFlapCounter != 0);
        this.floating = (this.isFlyer && bigcat.isOnAir());
        this.poisoning = bigcat.swingingTail();
        this.isRidden = (bigcat.isVehicle());
        this.hasMane = true;
        this.hasSaberTeeth = true;
        this.onAir = (bigcat.isOnAir());
        this.hasStinger = true;
        this.isMovingVertically = bigcat.getDeltaMovement().y != 0;
        this.hasChest = false;
        this.isTamed = false;
        this.hasChest = false;

    }
}
