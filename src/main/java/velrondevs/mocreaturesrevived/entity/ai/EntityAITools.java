package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

public class EntityAITools {

    protected static boolean IsNearPlayer(LivingEntity entity, double d) {
        return entity.level().getNearestPlayer(entity, d) != null;
    }

    protected static Player getIMoCTameableOwner(IMoCTameable pet) {
        if (pet.getOwnerId() == null) {
            return null;
        }
        return ((Mob) pet).level().getPlayerByUUID(pet.getOwnerId());
    }
}
