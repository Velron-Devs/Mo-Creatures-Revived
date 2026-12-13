package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFollowHerd;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;

public class MoCEntityPiranha extends MoCEntitySmallFish {

    public static final String[] fishNames = {"Piranha"};

    public MoCEntityPiranha(EntityType<? extends MoCEntityPiranha> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(4, new EntityAIFollowHerd(this, 0.6D, 4D, 20D, 1));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntitySmallFish.createAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public void selectType() {
        setTypeMoC(1);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/smallfish_piranha.png");
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (super.hurtServer(serverLevel, source, amount) && this.level().getDifficulty() != Difficulty.PEACEFUL) {
            Entity entity = source.getEntity();
            if (entity instanceof LivingEntity living) {
                if (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this)) {
                    return true;
                }
                if (entity != this) {
                    this.setTarget(living);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isNotScared() {
        return true;
    }

    /** El original repetía el drop del pez pequeño cambiando solo el tipo de huevo. */
    @Override
    protected int getEggNumber() {
        return 90;
    }
}
