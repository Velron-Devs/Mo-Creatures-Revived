package velrondevs.mocreaturesrevived.entity.passive;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.entity.MoCEntityAnimal;
import velrondevs.mocreaturesrevived.entity.ai.EntityAIWanderMoC2;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

public class MoCEntityEnt extends MoCEntityAnimal {

    public MoCEntityEnt(EntityType<? extends MoCEntityEnt> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new EntityAIWanderMoC2(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityAnimal.createAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.STEP_HEIGHT, 2.0D);
    }

    @Override
    public void selectType() {
        if (getTypeMoC() == 0) {
            setTypeMoC(this.random.nextInt(2) + 1);
        }
    }

    @Override
    public Identifier getTexture() {
        String name = getTypeMoC() == 2 ? "ent_birch.png" : "ent_oak.png";
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    // Solo le afectan las hachas y el fuego (además de /kill y el vacío).
    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player && player.getMainHandItem().getItem() instanceof AxeItem) {
            if (super.shouldAttackPlayers()) {
                setTarget(player);
            }
            return super.hurtServer(serverLevel, source, amount);
        }
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(serverLevel, source, amount);
        }
        return false;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        int i = this.random.nextInt(3);
        int quantity = this.random.nextInt(12) + 4;
        boolean birch = getTypeMoC() == 2;
        Item item;
        if (i == 0) {
            item = birch ? Items.BIRCH_LOG : Items.OAK_LOG;
        } else if (i == 1) {
            item = Items.STICK;
        } else {
            item = birch ? Items.BIRCH_SAPLING : Items.OAK_SAPLING;
        }
        MoCTools.spawnAtLocation(this, new ItemStack(item, quantity));
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MoCSounds.ENTITY_ENT_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_ENT_HURT.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_ENT_AMBIENT.get();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.getTarget() == null && this.random.nextInt(500) == 0) {
                plantOnFertileGround();
            }
            if (this.random.nextInt(100) == 0) {
                attractCritter();
            }
        }
    }

    /** Atrae animalitos cercanos. */
    private void attractCritter() {
        int n = this.random.nextInt(3) + 1;
        int j = 0;
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(8D, 3D, 8D))) {
            if (entity instanceof Animal animal && animal.getBbWidth() < 0.6F && animal.getBbHeight() < 0.6F
                    && animal.getTarget() == null && !MoCTools.isTamed(animal)) {
                Path path = animal.getNavigation().createPath(this, 0);
                animal.setTarget(this);
                if (path != null) {
                    animal.getNavigation().moveTo(path, 1D);
                }
                j++;
                if (j > n) {
                    return;
                }
            }
        }
    }

    /** Convierte la tierra en césped o siembra plantas a su alrededor. */
    private void plantOnFertileGround() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        BlockPos pos = this.blockPosition();
        BlockState under = server.getBlockState(pos.below());
        if (under.is(Blocks.DIRT)) {
            BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
            FakePlayer fakePlayer = FakePlayerFactory.get(server, MoCreaturesRevived.MOCFAKEPLAYER);
            BreakBlockEvent event = new BreakBlockEvent(server, pos, grass, fakePlayer);
            NeoForge.EVENT_BUS.post(event);
            if (!event.isCanceled()) {
                server.setBlock(pos.below(), grass, Block.UPDATE_ALL);
            }
            return;
        }
        if (under.is(Blocks.GRASS_BLOCK) && server.getBlockState(pos).isAir()) {
            BlockState plant = getBlockStateToBePlanted();
            int plantChance = plant.is(Blocks.OAK_SAPLING) || plant.is(Blocks.BIRCH_SAPLING) ? 10 : 3;
            for (int x = -1; x < 2; x++) {
                for (int z = -1; z < 2; z++) {
                    BlockPos target = pos.offset(x, 0, z);
                    if (this.random.nextInt(plantChance) == 0 && server.getBlockState(target).isAir()) {
                        placePlant(server, target, plant);
                    }
                }
            }
        }
    }

    private void placePlant(ServerLevel server, BlockPos pos, BlockState plant) {
        if (!plant.canSurvive(server, pos)) {
            return;
        }
        if (plant.getBlock() instanceof DoublePlantBlock) {
            if (server.getBlockState(pos.above()).isAir()) {
                DoublePlantBlock.placeAt(server, plant, pos, Block.UPDATE_ALL);
            }
        } else {
            server.setBlock(pos, plant, Block.UPDATE_ALL);
        }
    }

    private BlockState getBlockStateToBePlanted() {
        Block block = switch (this.random.nextInt(20)) {
            case 8, 9, 10 -> pick(Blocks.SUNFLOWER, Blocks.LILAC, Blocks.TALL_GRASS, Blocks.LARGE_FERN,
                    Blocks.ROSE_BUSH, Blocks.PEONY);
            case 11, 12, 13 -> Blocks.DANDELION;
            case 14, 15, 16 -> pick(Blocks.POPPY, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.RED_TULIP,
                    Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP, Blocks.OXEYE_DAISY);
            case 17 -> Blocks.BROWN_MUSHROOM;
            case 18 -> Blocks.RED_MUSHROOM;
            case 19 -> getTypeMoC() == 2 ? Blocks.BIRCH_SAPLING : Blocks.OAK_SAPLING;
            default -> pick(Blocks.SHORT_GRASS, Blocks.FERN);
        };
        return block.defaultBlockState();
    }

    private Block pick(Block... options) {
        return options[this.random.nextInt(options.length)];
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean doHurtTarget(ServerLevel serverLevel, Entity target) {
        boolean flag = super.doHurtTarget(serverLevel, target);
        if (flag) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOAT_SMACK.get());
            MoCTools.bigsmack(this, target, 1F);
        }
        return flag;
    }

    @Override
    public boolean isNotScared() {
        return true;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }
}
