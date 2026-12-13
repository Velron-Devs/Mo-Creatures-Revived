package velrondevs.custommobspawner;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.custommobspawner.utils.CMSLog;
import velrondevs.custommobspawner.utils.CMSUtils;

/**
 * Despawn forzado ({@code forceDespawns}) y de criaturas subterráneas.
 */
public final class CustomDespawner {

    private CustomDespawner() {
    }

    static void onDespawn(MobDespawnEvent event) {
        if (event.getResult() != MobDespawnEvent.Result.DEFAULT || !CMSConfiguration.isLoaded()) {
            return;
        }
        Mob mob = event.getEntity();
        EnvironmentSettings environment = CMSConfiguration.environment(mob.level());
        boolean force = environment.isForceDespawns();
        EntityData data = MoCSpawnSettings.get(environment.name(), mob.getType());
        boolean underground = data != null && data.type() == EntitySpawnType.UNDERGROUND;
        if (!force && !underground) {
            return;
        }
        if (mob.isPersistenceRequired() || mob.requiresCustomPersistence() || CMSUtils.isTamed(mob)) {
            return;
        }
        if (!underground) {
            if (mob instanceof Enemy || mob instanceof RangedAttackMob || mob instanceof Npc || mob instanceof AbstractVillager) {
                return;
            }
            if (isFarmAnimal(mob) && !CMSUtils.isValidDespawnLightLevel(mob, environment.minDespawnLight(),
                    environment.maxDespawnLight())) {
                return;
            }
        }
        Player player = mob.level().getNearestPlayer(mob, -1.0D);
        if (player == null) {
            return;
        }
        double distance = player.distanceToSqr(mob);
        if (distance > 16384.0D || mob.getNoActionTime() > 600 && distance >= 1024.0D) {
            event.setResult(MobDespawnEvent.Result.ALLOW);
            if (environment.debug.get()) {
                CMSLog.info(environment.name(), "Despawn forzado de " + mob.getType().toShortString() + " en " + mob.blockPosition().toShortString());
            }
        }
    }

    public static boolean isFarmAnimal(Mob mob) {
        return mob instanceof Sheep || mob instanceof Pig || mob instanceof AbstractCow || mob instanceof Chicken;
    }
}
