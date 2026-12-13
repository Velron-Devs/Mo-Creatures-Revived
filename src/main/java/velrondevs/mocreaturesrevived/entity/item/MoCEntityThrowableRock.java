package velrondevs.mocreaturesrevived.entity.item;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGolem;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

/**
 * Roca lanzada por gólems y ogros. Comportamientos: 0 proyectil, 1 sostenida, 2 vuelve a su
 * dueño, 4 implosión, 5 explosión.
 */
public class MoCEntityThrowableRock extends Entity {

    public int rockTimer;
    public int acceleration = 100;
    private double oPosX;
    private double oPosY;
    private double oPosZ;

    private static final EntityDataAccessor<BlockState> ROCK_STATE = SynchedEntityData.defineId(MoCEntityThrowableRock.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Integer> MASTERS_ID = SynchedEntityData.defineId(MoCEntityThrowableRock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEHAVIOUR_TYPE = SynchedEntityData.defineId(MoCEntityThrowableRock.class, EntityDataSerializers.INT);

    public MoCEntityThrowableRock(EntityType<? extends MoCEntityThrowableRock> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public MoCEntityThrowableRock(Level level, Entity thrower, double x, double y, double z) {
        this(MoCEntityTypes.TROCK.get(), level);
        this.setPos(x, y, z);
        this.rockTimer = 250;
        this.xo = this.oPosX = x;
        this.yo = this.oPosY = y;
        this.zo = this.oPosZ = z;
        this.setMasterID(thrower.getId());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BEHAVIOUR_TYPE, 0);
        builder.define(ROCK_STATE, Blocks.STONE.defaultBlockState());
        builder.define(MASTERS_ID, 0);
    }

    public void setState(BlockState state) {
        this.entityData.set(ROCK_STATE, state);
    }

    public BlockState getState() {
        return this.entityData.get(ROCK_STATE);
    }

    public void setMasterID(int id) {
        this.entityData.set(MASTERS_ID, id);
    }

    public int getMasterID() {
        return this.entityData.get(MASTERS_ID);
    }

    public void setBehavior(int behavior) {
        this.entityData.set(BEHAVIOUR_TYPE, behavior);
    }

    public int getBehavior() {
        return this.entityData.get(BEHAVIOUR_TYPE);
    }

    public Block getMyBlock() {
        return getState().getBlock();
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        tag.putInt("Behavior", getBehavior());
        tag.putInt("MasterID", getMasterID());
        tag.store("BlockState", BlockState.CODEC, getState());
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        setBehavior(tag.getIntOr("Behavior", 0));
        setMasterID(tag.getIntOr("MasterID", 0));
        setState(tag.read("BlockState", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState()));
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    /** El daño no le afecta. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        Entity master = this.level().getEntity(getMasterID());
        // solo el servidor decide cuándo desaparece: el cliente no conoce rockTimer
        if (this.rockTimer-- <= -50 && getBehavior() == 0 && !this.level().isClientSide()) {
            transformToItem();
            return;
        }
        // las rocas sostenidas no necesitan ajustar su posición
        if (getBehavior() == 1) {
            return;
        }
        // daño de la roca (para todos los comportamientos)
        if (!this.onGround()) {
            Vec3 motion = this.getDeltaMovement();
            AABB box = this.getBoundingBox().contract(motion.x, motion.y, motion.z).expandTowards(1.0D, 1.0D, 1.0D);
            for (Entity entity : this.level().getEntities(this, box)) {
                if ((master != null && entity.getId() == master.getId()) || entity instanceof MoCEntityGolem
                        || !(entity instanceof LivingEntity)) {
                    continue;
                }
                if (master instanceof LivingEntity living) {
                    entity.hurt(this.damageSources().mobAttack(living), 4);
                } else {
                    entity.hurt(this.damageSources().generic(), 4);
                }
            }
        }
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();

        if (getBehavior() == 2) {
            if (master == null) {
                setBehavior(0);
                this.rockTimer = -50;
                return;
            }
            // va hacia su dueño; cuanto mayor el número, más despacio
            --this.acceleration;
            if (this.acceleration < 10) {
                this.acceleration = 10;
            }
            float tX = (float) this.getX() - (float) master.getX();
            float tZ = (float) this.getZ() - (float) master.getZ();
            if (tX * tX + tZ * tZ < 1.5F && master instanceof MoCEntityGolem golem) {
                golem.receiveRock(this.getState());
                this.setBehavior(0);
                this.discard();
            }
            moveTowards(master.getX(), master.getY(), master.getZ());
            return;
        }

        if (getBehavior() == 4) { // roca que implosiona o explota
            if (master == null) {
                if (!this.level().isClientSide()) {
                    setBehavior(5);
                }
                return;
            }
            this.acceleration = 10;
            float tX = (float) this.getX() - (float) master.getX();
            float tZ = (float) this.getZ() - (float) master.getZ();
            if (tX * tX + tZ * tZ < 2.5F && master instanceof MoCEntityGolem) {
                this.setDeltaMovement(Vec3.ZERO);
                applyMovement();
                return;
            }
            moveTowards(master.getX(), master.getY(), master.getZ());
            return;
        }

        if (getBehavior() == 5) { // roca que explota
            this.acceleration = 5;
            moveTowards(this.oPosX, this.oPosY, this.oPosZ);
            setBehavior(0);
            return;
        }

        this.setDeltaMovement(this.getDeltaMovement().add(0D, -0.04D, 0D));
        applyMovement();
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.699D, -0.5D, 0.699D));
        }
    }

    private void moveTowards(double x, double y, double z) {
        double speed = this.acceleration;
        this.setDeltaMovement((x - this.getX()) / speed, (y - this.getY()) / 20D + 0.15D, (z - this.getZ()) / speed);
        applyMovement();
    }

    private void applyMovement() {
        if (!this.level().isClientSide()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
        }
    }

    private void transformToItem() {
        // con mobGriefing desactivado no se sueltan rocas, para no duplicar bloques
        if (MoCTools.mobGriefing(this.level()) && MoCConfig.golemDestroyBlocks) {
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(),
                    new ItemStack(getState().getBlock()));
            item.setPickUpDelay(10);
            item.lifespan = 1200; // como la vida creativa del original
            this.level().addFreshEntity(item);
        }
        this.discard();
    }
}
