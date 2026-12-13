package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIFleeFromPlayer;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIHunt;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIPanicMoC;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

/**
 * Variantes: 1 oscura (pasiva), 2 verde/marrón (pasiva), 3 naranja (venenosa), 4 verde brillante
 * (venenosa), 5 coral (venenosa, pequeña), 6 cobra (venenosa), 7 cascabel (venenosa, desierto),
 * 8 pitón (grande, pantano, no venenosa).
 */
public class MoCEntitySnake extends MoCEntityTameableAnimal {

    private float fTongue;
    private float fMouth;
    private boolean isBiting;
    private float fRattle;
    private boolean isPissed;
    private int hissCounter;

    private int movInt;
    private boolean isNearPlayer;
    public float bodyswing;

    public static final String[] snakeNames = {"Dark", "Spotted", "Orange", "Green", "Coral", "Cobra", "Rattle", "Python"};

    public MoCEntitySnake(EntityType<? extends MoCEntitySnake> type, Level level) {
        super(type, level);
        this.bodyswing = 2F;
        this.movInt = this.random.nextInt(10);
        setEdad(50 + this.random.nextInt(50));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new EntityAIPanicMoC(this, 0.8D));
        this.goalSelector.addGoal(3, new EntityAIFleeFromPlayer(this, 0.8D, 4D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new EntityAIWanderMoC2(this, 0.8D, 30));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAIHunt(this, Animal.class, true));
        this.targetSelector.addGoal(2, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityTameableAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    public void selectType() {
        checkSpawningBiome();
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(8) + 1);
        }
    }

    @Override
    public Identifier getTexture() {
        int type = getTypeMoC();
        String name = type >= 1 && type <= 8 ? "snake" + type + ".png" : "snake1.png";
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean onClimbable() {
        return this.horizontalCollision;
    }

    /** Las serpientes solo saltan en el agua. */
    @Override
    public void jumpFromGround() {
        if (this.isInWater()) {
            super.jumpFromGround();
        }
    }

    public boolean pickedUp() {
        return this.getVehicle() != null;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = this.processTameInteract(player, hand);
        if (result != null) {
            return result;
        }

        if (!getIsTamed()) {
            return InteractionResult.PASS;
        }

        if (this.getVehicle() == null) {
            if (!this.level().isClientSide() && this.startRiding(player)) {
                this.setYRot(player.getYRot());
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isNotScared() {
        return getTypeMoC() > 2 && getEdad() > 50;
    }

    /** Verdadero mientras trepa. */
    public boolean isClimbing() {
        return onClimbable() && this.getDeltaMovement().y > 0.01F;
    }

    public boolean isResting() {
        return !getNearPlayer() && this.onGround() && Math.abs(this.getDeltaMovement().x) < 0.01D
                && Math.abs(this.getDeltaMovement().z) < 0.01D;
    }

    public boolean getNearPlayer() {
        return this.isNearPlayer || this.isBiting();
    }

    public int getMovInt() {
        return this.movInt;
    }

    @Override
    public boolean swimmerEntity() {
        return false;
    }

    public void setNearPlayer(boolean flag) {
        this.isNearPlayer = flag;
    }

    @Override
    public double getYOffsetMoC() {
        if (this.getVehicle() instanceof Player) {
            return 0.1D;
        }
        return super.getYOffsetMoC();
    }

    public float getSizeF() {
        float factor = switch (getTypeMoC()) {
            case 1, 2 -> 0.8F; // pequeñas y tímidas
            case 5 -> 0.6F; // coral
            case 6 -> 1.1F; // cobra
            case 7 -> 0.9F; // cascabel
            case 8 -> 1.5F; // pitón
            default -> 1.0F;
        };
        return this.getEdad() * 0.01F * factor;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            animateClient();
        }
        if (pickedUp()) {
            this.movInt = 0;
        }

        if (isResting()) {
            this.setYRot(this.yRotO);
            this.yBodyRot = this.getYRot();
            this.yBodyRotO = this.yBodyRot;
        }

        if (!this.onGround() && this.getVehicle() != null) {
            this.setYRot(this.getVehicle().getYRot());
        }

        if (this.level().getDifficulty() != Difficulty.PEACEFUL && getNearPlayer() && !getIsTamed() && isNotScared()) {
            this.hissCounter++;

            // siseo
            if (this.hissCounter % 25 == 0) {
                setfMouth(0.3F);
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_SNAKE_ANGRY.get());
            }
            if (this.hissCounter % 35 == 0) {
                setfMouth(0.0F);
            }

            if (this.hissCounter > 100 && this.random.nextInt(50) == 0) {
                // y al azar se enfada
                setPissed(true);
                this.hissCounter = 0;
            }
        }
        if (this.hissCounter > 500) {
            this.hissCounter = 0;
        }
    }

    private void animateClient() {
        if (getfTongue() != 0.0F) {
            setfTongue(getfTongue() + 0.2F);
            if (getfTongue() > 8.0F) {
                setfTongue(0.0F);
            }
        }

        if (getfMouth() != 0.0F && this.hissCounter == 0) { // mordisco
            setfMouth(getfMouth() + 0.1F);
            if (getfMouth() > 0.5F) {
                setfMouth(0.0F);
            }
        }

        if (getTypeMoC() == 7 && getfRattle() != 0.0F) { // cascabel
            setfRattle(getfRattle() + 0.2F);
            if (getfRattle() == 1.0F) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_SNAKE_RATTLE.get());
            }
            if (getfRattle() > 8.0F) {
                setfRattle(0.0F);
            }
        }

        // saca la lengua
        if (this.random.nextInt(50) == 0 && getfTongue() == 0.0F) {
            setfTongue(0.1F);
        }

        // abre la boca
        if (this.random.nextInt(100) == 0 && getfMouth() == 0.0F) {
            setfMouth(0.1F);
        }
        if (getTypeMoC() == 7) {
            int chance = getNearPlayer() ? 30 : 100;
            if (this.random.nextInt(chance) == 0) {
                setfRattle(0.1F);
            }
        }
        // cambia el patrón de movimiento
        if (!isResting() && !pickedUp() && this.random.nextInt(50) == 0) {
            this.movInt = this.random.nextInt(10);
        }

        // animación de mordisco
        if (isBiting()) {
            this.bodyswing -= 0.5F;
            setfMouth(0.3F);

            if (this.bodyswing < 0F) {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_SNAKE_SNAP.get());
                this.bodyswing = 2.5F;
                setfMouth(0.0F);
                setBiting(false);
            }
        }
    }

    /** De 0.0 a 8.0: recorrido de la lengua. */
    public float getfTongue() {
        return this.fTongue;
    }

    public void setfTongue(float fTongue) {
        this.fTongue = fTongue;
    }

    public float getfMouth() {
        return this.fMouth;
    }

    public void setfMouth(float fMouth) {
        this.fMouth = fMouth;
    }

    public float getfRattle() {
        return this.fRattle;
    }

    public void setfRattle(float fRattle) {
        this.fRattle = fRattle;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        // deja de perseguir al azar
        if (getTarget() != null && this.random.nextInt(300) == 0) {
            setTarget(null);
        }

        Player player = this.level().getNearestPlayer(this, 12D);
        if (player != null) {
            double dist = MoCTools.getSqDistanceTo(player, this.getX(), this.getY(), this.getZ());
            setNearPlayer(isNotScared() && dist < 5D);
        } else {
            setNearPlayer(false);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        if ((getTypeMoC() < 3 || getIsTamed()) && target instanceof Player) {
            return false;
        }

        if (target instanceof Player && !shouldAttackPlayers()) {
            return false;
        }
        setBiting(true);
        boolean flag = super.doHurtTarget(serverLevel, target);
        if (flag && isVenomous() && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 150, 2), this);
        }
        return flag;
    }

    @Override
    public void performAnimation(int i) {
        setBiting(true);
    }

    public boolean isBiting() {
        return this.isBiting;
    }

    public void setBiting(boolean flag) {
        if (flag && !this.level().isClientSide()) {
            MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 0));
        }
        this.isBiting = flag;
    }

    public boolean isPissed() {
        return this.isPissed;
    }

    public void setPissed(boolean isPissed) {
        this.isPissed = isPissed;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (getTypeMoC() < 3) {
            return super.hurtServer(serverLevel, source, amount);
        }

        if (!super.hurtServer(serverLevel, source, amount)) {
            return false;
        }
        Entity entity = source.getEntity();
        if (entity != null && (this.hasIndirectPassenger(entity) || entity.hasIndirectPassenger(this))) {
            return true;
        }
        if (entity != this && entity instanceof LivingEntity living && super.shouldAttackPlayers()) {
            setPissed(true);
            setTarget(living);
        }
        return true;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (getEdad() > 60) {
            int count = this.random.nextInt(3);
            for (int i = 0; i < count; i++) {
                MoCTools.spawnAtLocation(this, MoCItemEgg.stackOf(getTypeMoC() + 20));
            }
        }
    }

    @Override
    public boolean canAttackTarget(LivingEntity entity) {
        return !(entity instanceof MoCEntitySnake) && entity.getBbHeight() < 0.5D && entity.getBbWidth() < 0.5D;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (this.isEyeInFluid(FluidTags.WATER)) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_SNAKE_SWIM.get());
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_SNAKE_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_SNAKE_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_SNAKE_AMBIENT.get();
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return getCanSpawnHereCreature(level) && getCanSpawnHereLiving(level);
    }

    @Override
    public boolean checkSpawningBiome() {
        Holder<Biome> biome = this.level().getBiome(this.blockPosition());
        int l = this.random.nextInt(10);

        if (biome.is(Tags.Biomes.IS_SNOWY)) {
            return false;
        }

        if (biome.is(Tags.Biomes.IS_SANDY)) {
            setTypeMoC(l < 5 ? 7 : 2);
        }

        if (getTypeMoC() == 7 && !biome.is(Tags.Biomes.IS_SANDY)) {
            setTypeMoC(2);
        }
        if (biome.is(BiomeTags.IS_HILL)) {
            if (l < 4) {
                setTypeMoC(1);
            } else if (l < 7) {
                setTypeMoC(5);
            } else {
                setTypeMoC(6);
            }
        }
        if (biome.is(Tags.Biomes.IS_SWAMP)) {
            // pitón, verde brillante u oscura
            if (l < 4) {
                setTypeMoC(8);
            } else if (l < 8) {
                setTypeMoC(4);
            } else {
                setTypeMoC(1);
            }
        }
        return true;
    }

    @Override
    public int nameYOffset() {
        return -30;
    }

    @Override
    public boolean isMyHealFood(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MoCItems.ratRaw.get());
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 2;
    }

    @Override
    public boolean isReadyToHunt() {
        return this.getIsAdult() && !this.isMovementCeased();
    }

    private boolean isVenomous() {
        int type = getTypeMoC();
        return type == 3 || type == 4 || type == 5 || type == 6 || type == 7 || type == 9;
    }

    @Override
    public boolean shouldAttackPlayers() {
        return this.isPissed() && super.shouldAttackPlayers();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    public boolean isAmphibian() {
        return true;
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }

    @Override
    protected double maxDivingDepth() {
        return 1D * (this.getEdad() / 100D);
    }
}
