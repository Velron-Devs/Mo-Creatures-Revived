package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.client.MoCClientFX;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ai.EntityAINearestAttackableTargetMoC;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityThrowableRock;
import velrondevs.mocreaturesrevived.network.message.MoCMessageAnimation;
import velrondevs.mocreaturesrevived.network.message.MoCMessageTwoBytes;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MoCEntityGolem extends MoCEntityMob implements IEntityWithComplexSpawn {

    /** Hueco vacío del cuerpo. */
    private static final byte EMPTY = 30;
    private static final int CUBES = 23;

    public int tcounter;
    public MoCEntityThrowableRock tempRock;
    private final byte[] golemCubes = new byte[CUBES];
    private int dCounter = 0;
    private int sCounter;
    // 0 recién aparecido / 1 invocando rocas / 2 completo / 3 media vida (más peligroso) / 4 muriendo
    private static final EntityDataAccessor<Integer> GOLEM_STATE = SynchedEntityData.defineId(MoCEntityGolem.class, EntityDataSerializers.INT);

    public MoCEntityGolem(EntityType<? extends MoCEntityGolem> type, Level level) {
        super(type, level);
        this.texture = "golemt.png";
        initGolemCubes();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(1, new EntityAINearestAttackableTargetMoC(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityMob.createAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        for (int i = 0; i < CUBES; i++) {
            buffer.writeByte(this.golemCubes[i]);
        }
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        for (int i = 0; i < CUBES; i++) {
            this.golemCubes[i] = additionalData.readByte();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GOLEM_STATE, 0);
    }

    public int getGolemState() {
        return this.entityData.get(GOLEM_STATE);
    }

    public void setGolemState(int i) {
        this.entityData.set(GOLEM_STATE, i);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            if (getGolemState() == 0) { // recién aparecido
                if (this.level().getNearestPlayer(this, 8D) != null) {
                    setGolemState(1); // activado
                }
            }

            if (getGolemState() == 1 && !isMissingCubes()) {
                setGolemState(2); // completo
            }

            if (getGolemState() > 2 && getGolemState() != 4 && this.getTarget() == null) {
                setGolemState(1);
            }

            if (getGolemState() > 1 && this.getTarget() != null && this.random.nextInt(20) == 0) {
                if (getHealth() >= 30) {
                    setGolemState(2);
                }
                if (getHealth() < 30 && getHealth() >= 10) {
                    setGolemState(3); // más peligroso
                }
                if (getHealth() < 10) {
                    setGolemState(4); // muriendo
                }
            }

            if (getGolemState() != 0 && getGolemState() != 4 && isMissingCubes()) {
                int freq = 21 - (getGolemState() * this.level().getDifficulty().getId());
                if (getGolemState() == 1) {
                    freq = 10;
                }
                if (this.random.nextInt(Math.max(1, freq)) == 0) {
                    acquireRock(2);
                }
            }

            if (getGolemState() == 4) {
                this.getNavigation().stop();
                this.dCounter++;

                if (this.dCounter < 80 && this.random.nextInt(3) == 0) {
                    acquireRock(4);
                }

                if (this.dCounter == 120) {
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOLEM_DYING.get(), 3F);
                    MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 1));
                }

                if (this.dCounter > 140) {
                    MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOLEM_EXPLODE.get(), 3F);
                    destroyGolem();
                }
            }
        }

        if (this.tcounter == 0 && this.getTarget() != null && this.canShoot()) {
            if (this.distanceTo(this.getTarget()) > 6F) {
                this.tcounter = 1;
                MoCTools.sendToAllAround(this, new MoCMessageAnimation(this.getId(), 0));
            }
        }
        if (this.tcounter != 0) {
            LivingEntity target = this.getTarget();
            if (this.tcounter++ == 70 && target != null && this.canShoot() && target.isAlive()
                    && this.hasLineOfSight(target)) {
                shootBlock(target);
            } else if (this.tcounter > 90) {
                this.tcounter = 0;
            }
        }

        if (MoCConfig.getParticleFX() > 0 && getGolemState() == 4 && this.sCounter > 0) {
            for (int i = 0; i < 10; i++) {
                this.level().addParticle(ParticleTypes.POOF, this.getX(), this.getY(), this.getZ(),
                        this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian());
            }
        }
    }

    private void destroyGolem() {
        List<Integer> usedBlocks = usedCubes();
        if (!usedBlocks.isEmpty() && MoCTools.mobGriefing(this.level()) && MoCConfig.golemDestroyBlocks) {
            for (int slot : usedBlocks) {
                dropBlockMoC(generateBlock(this.golemCubes[slot]));
            }
        }
        this.discard();
    }

    private void dropBlockMoC(Block block) {
        ItemStack stack = new ItemStack(block);
        if (stack.isEmpty()) {
            return;
        }
        ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
        item.setPickUpDelay(10);
        this.level().addFreshEntity(item);
    }

    @Override
    public boolean isMovementCeased() {
        return getGolemState() == 4;
    }

    /** Arranca (o fabrica) una roca cercana para rellenar un hueco del cuerpo. */
    protected void acquireRock(int type) {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        BlockPos rockPos = MoCTools.getRandomBlockPos(this, 24D);
        // (-9999, -1, -1) es el valor de "no encontrado"
        if (rockPos == null || (rockPos.getX() == -9999 && rockPos.getY() == -1)) {
            return;
        }

        boolean canDestroyBlocks = MoCTools.mobGriefing(server) && MoCConfig.golemDestroyBlocks;
        BlockState state = server.getBlockState(rockPos);
        if (state.isAir()) {
            return;
        }
        if (canDestroyBlocks) {
            FakePlayer fakePlayer = FakePlayerFactory.get(server, MoCreaturesRevived.MOCFAKEPLAYER);
            BreakBlockEvent event = new BreakBlockEvent(server, rockPos, state, fakePlayer);
            NeoForge.EVENT_BUS.post(event);
            canDestroyBlocks = !event.isCanceled();
        }
        if (canDestroyBlocks) {
            server.removeBlock(rockPos, false); // destruye la roca original
        } else {
            state = returnRandomCheapBlock().defaultBlockState(); // fabrica rocas baratas
        }

        MoCEntityThrowableRock rock =
                new MoCEntityThrowableRock(server, this, rockPos.getX(), rockPos.getY() + 1, rockPos.getZ());
        rock.setState(state);
        rock.setBehavior(type); // 2 sigue al gólem, 4 lo rodea
        server.addFreshEntity(rock);
    }

    /** Bloque al azar cuando el gólem no puede romper bloques. */
    private Block returnRandomCheapBlock() {
        return switch (this.random.nextInt(4)) {
            case 1 -> Blocks.COBBLESTONE;
            case 2 -> Blocks.OAK_PLANKS;
            case 3 -> Blocks.ICE;
            default -> Blocks.DIRT;
        };
    }

    /** El gólem recibe una roca (lo llama la propia roca). */
    public void receiveRock(BlockState state) {
        if (this.level().isClientSide()) {
            return;
        }
        byte myBlock = translateOre(state);
        byte slot = (byte) getRandomCubeAdj();
        if (slot != -1 && slot < CUBES && myBlock != -1 && getGolemState() != 4) {
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOLEM_ATTACH.get(), 3F);
            int h = this.level().getDifficulty().getId();
            this.setHealth(getHealth() + h);
            if (getHealth() > getMaxHealth()) {
                this.setHealth(getMaxHealth());
            }
            saveGolemCube(slot, myBlock);
        } else {
            // el original creaba aquí un ítem que nunca llegaba a añadir al mundo
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_TURTLE_HURT.get(), 2F);
        }
    }

    @Override
    public void performAnimation(int animationType) {
        if (animationType == 0) { // lanzar roca
            this.tcounter = 1;
        }
        if (animationType == 1) { // humo
            this.sCounter = 1;
        }
    }

    /** Dispara uno de los bloques de los brazos. */
    private void shootBlock(Entity entity) {
        if (entity == null) {
            return;
        }
        List<Integer> armBlocks = new ArrayList<>();

        for (int i = 9; i < 15; i++) {
            if (this.golemCubes[i] != EMPTY) {
                armBlocks.add(i);
            }
        }
        if (armBlocks.isEmpty()) {
            return;
        }

        int i = armBlocks.get(this.random.nextInt(armBlocks.size()));
        int x = i;

        if (i == 9 || i == 12) {
            if (this.golemCubes[i + 2] != EMPTY) {
                x = i + 2;
            } else if (this.golemCubes[i + 1] != EMPTY) {
                x = i + 1;
            }
        }

        if (i == 10 || i == 13) {
            if (this.golemCubes[i + 1] != EMPTY) {
                x = i + 1;
            }
        }
        MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOLEM_SHOOT.get(), 3F);
        MoCTools.ThrowStone(this, entity, generateBlock(this.golemCubes[x]).defaultBlockState(), 10D, 0.4D);
        saveGolemCube((byte) x, EMPTY);
        this.tcounter = 0;
    }

    private boolean canShoot() {
        int x = 0;
        for (int i = 9; i < 15; i++) {
            if (this.golemCubes[i] != EMPTY) {
                x++;
            }
        }
        return x != 0 && getGolemState() != 4 && getGolemState() != 1;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        // /kill y el vacío siempre funcionan
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(serverLevel, source, amount);
        }
        if (getGolemState() == 4) {
            return false;
        }

        boolean uncoveredChest = missingChestCubes().size() == 4;
        if (!openChest() && !uncoveredChest && getGolemState() != 1) {
            int j = this.level().getDifficulty().getId();
            if (!this.level().isClientSide() && this.random.nextInt(Math.max(1, j)) == 0) {
                destroyRandomGolemCube();
            } else {
                MoCTools.playCustomSound(this, MoCSounds.ENTITY_TURTLE_HURT.get(), 2F);
            }
            return angerAt(source.getEntity());
        }
        if (amount > 5) {
            amount = 5; // no se le puede pegar demasiado fuerte
        }
        if (getGolemState() != 1 && super.hurtServer(serverLevel, source, amount)) {
            return angerAt(source.getEntity());
        }
        if (getGolemState() == 1) {
            return angerAt(source.getEntity());
        }
        return false;
    }

    private boolean angerAt(@Nullable Entity entity) {
        if (entity != this && this.level().getDifficulty().getId() > 0 && entity instanceof LivingEntity living) {
            this.setTarget(living);
            return true;
        }
        return false;
    }

    /** Arranca un cubo al azar, empezando por las extremidades, y lo suelta. */
    private void destroyRandomGolemCube() {
        int i = getRandomUsedCube();
        if (i == 4 || i == -1) {
            return; // el cubo de la espalda no se destruye
        }

        int x = i;
        if (i == 10 || i == 13 || i == 16 || i == 19) {
            if (this.golemCubes[i + 1] != EMPTY) {
                x = i + 1;
            }
        }

        if (i == 9 || i == 12 || i == 15 || i == 18) {
            if (this.golemCubes[i + 2] != EMPTY) {
                x = i + 2;
            } else if (this.golemCubes[i + 1] != EMPTY) {
                x = i + 1;
            }
        }

        if (this.golemCubes[x] != EMPTY) {
            Block block = generateBlock(this.golemCubes[x]);
            saveGolemCube((byte) x, EMPTY);
            MoCTools.playCustomSound(this, MoCSounds.ENTITY_GOLEM_HURT.get(), 3F);
            if (MoCTools.mobGriefing(this.level()) && MoCConfig.golemDestroyBlocks) {
                dropBlockMoC(block);
            }
        }
    }

    @Override
    public float getAdjustedYOffset() {
        if (this.golemCubes[17] != EMPTY || this.golemCubes[20] != EMPTY) {
            return 0F; // tiene pies
        }
        if (this.golemCubes[16] != EMPTY || this.golemCubes[19] != EMPTY) {
            return 0.4F; // rodillas sin pies
        }
        if (this.golemCubes[15] != EMPTY || this.golemCubes[18] != EMPTY) {
            return 0.7F; // muslos sin rodillas ni pies
        }
        if (this.golemCubes[1] != EMPTY || this.golemCubes[3] != EMPTY) {
            return 0.8F; // pecho inferior
        }
        return 1.45F; // le falta todo
    }

    @Override
    public float getSizeFactor() {
        return 1.8F;
    }

    /** Tipo de bloque guardado en ese hueco (30 = vacío). */
    public byte getBlockText(int i) {
        return this.golemCubes[i];
    }

    @Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("golemState", getGolemState());
        ValueOutput.ValueOutputList cubeList = tag.childrenList("GolemBlocks");

        for (int i = 0; i < CUBES; i++) {
            cubeList.addChild().putByte("Slot", this.golemCubes[i]);
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        setGolemState(tag.getIntOr("golemState", 0));
        List<ValueInput> cubes = tag.childrenListOrEmpty("GolemBlocks").stream().toList();
        if (cubes.size() >= CUBES) {
            for (int i = 0; i < CUBES; i++) {
                this.golemCubes[i] = cubes.get(i).getByteOr("Slot", (byte) 0);
            }
        }
    }

    private void initGolemCubes() {
        Arrays.fill(this.golemCubes, EMPTY);
        this.golemCubes[4] = (byte) switch (this.random.nextInt(4)) {
            case 0 -> 7;
            case 1 -> 11;
            case 2 -> 15;
            default -> 21;
        };
    }

    /** Guarda el cubo del hueco y, en el servidor, lo envía a los clientes. */
    public void saveGolemCube(byte slot, byte value) {
        this.golemCubes[slot] = value;
        if (!this.level().isClientSide() && this.isAddedToLevel()) {
            MoCTools.sendToAllAround(this, new MoCMessageTwoBytes(this.getId(), slot, value));
        }
    }

    private List<Integer> missingCubes() {
        List<Integer> emptyBlocks = new ArrayList<>();
        for (int i = 0; i < CUBES; i++) {
            if (this.golemCubes[i] == EMPTY) {
                emptyBlocks.add(i);
            }
        }
        return emptyBlocks;
    }

    public boolean isMissingCubes() {
        for (int i = 0; i < CUBES; i++) {
            if (this.golemCubes[i] == EMPTY) {
                return true;
            }
        }
        return false;
    }

    private List<Integer> missingChestCubes() {
        List<Integer> emptyChestBlocks = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (this.golemCubes[i] == EMPTY) {
                emptyChestBlocks.add(i);
            }
        }
        return emptyChestBlocks;
    }

    private List<Integer> usedCubes() {
        List<Integer> usedBlocks = new ArrayList<>();
        for (int i = 0; i < CUBES; i++) {
            if (this.golemCubes[i] != EMPTY) {
                usedBlocks.add(i);
            }
        }
        return usedBlocks;
    }

    /** Hueco ocupado al azar, o -1 si el gólem está vacío. */
    private int getRandomUsedCube() {
        List<Integer> usedBlocks = usedCubes();
        if (usedBlocks.isEmpty()) {
            return -1;
        }
        return usedBlocks.get(this.random.nextInt(usedBlocks.size()));
    }

    /** Hueco libre al azar (primero los del pecho), o -1 si está completo. */
    private int getRandomMissingCube() {
        List<Integer> emptyChestBlocks = missingChestCubes();
        if (!emptyChestBlocks.isEmpty()) {
            return emptyChestBlocks.get(this.random.nextInt(emptyChestBlocks.size()));
        }

        List<Integer> emptyBlocks = missingCubes();
        if (emptyBlocks.isEmpty()) {
            return -1;
        }
        return emptyBlocks.get(this.random.nextInt(emptyBlocks.size()));
    }

    /** Hueco donde añadir el cubo, con la lógica de las extremidades. */
    private int getRandomCubeAdj() {
        int i = getRandomMissingCube();

        if (i == 10 || i == 13 || i == 16 || i == 19) {
            if (this.golemCubes[i - 1] != EMPTY) {
                saveGolemCube((byte) i, this.golemCubes[i - 1]);
            }
            return i - 1;
        }

        if (i == 11 || i == 14 || i == 17 || i == 20) {
            if (this.golemCubes[i - 2] == EMPTY && this.golemCubes[i - 1] == EMPTY) {
                return i - 2;
            }
            if (this.golemCubes[i - 1] == EMPTY) {
                saveGolemCube((byte) (i - 1), this.golemCubes[i - 2]);
                return i - 2;
            }
            saveGolemCube((byte) i, this.golemCubes[i - 1]);
            saveGolemCube((byte) (i - 1), this.golemCubes[i - 2]);
            return i - 2;
        }
        return i;
    }

    @Override
    public float rollRotationOffset() {
        int leftLeg = 0;
        int rightLeg = 0;
        for (int i = 15; i < 18; i++) {
            if (this.golemCubes[i] != EMPTY) {
                leftLeg++;
            }
        }
        for (int i = 18; i < 21; i++) {
            if (this.golemCubes[i] != EMPTY) {
                rightLeg++;
            }
        }
        return (leftLeg - rightLeg) * 10F;
    }

    /** El pecho se abre cuando faltan cubos y las rocas invocadas están cerca. */
    public boolean openChest() {
        if (isMissingCubes()) {
            for (Entity entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(2D, 2D, 2D))) {
                if (entity instanceof MoCEntityThrowableRock) {
                    if (this.level().isClientSide() && MoCConfig.getParticleFX() > 0) {
                        MoCClientFX.VacuumFX(this);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    /** Bloque del mundo a número de textura de cubo; -1 si el gólem no lo admite. */
    private byte translateOre(BlockState state) {
        if (state.isAir() || state.is(Blocks.STONE) || state.is(Blocks.GRANITE) || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)) {
            return 0;
        }
        if (state.is(Blocks.OAK_LEAVES) || state.is(Blocks.SPRUCE_LEAVES) || state.is(Blocks.BIRCH_LEAVES)
                || state.is(Blocks.JUNGLE_LEAVES)) {
            return 10;
        }
        if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL)) {
            return 1;
        }
        if (state.is(Blocks.COBBLESTONE) || state.is(Blocks.MOSSY_COBBLESTONE)) {
            return 2;
        }
        if (state.is(BlockTags.PLANKS)) {
            return 3;
        }
        if (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)) {
            return 4;
        }
        if (state.is(Blocks.GRAVEL)) {
            return 5;
        }
        // todas las menas pasan a mena de diamante
        if (state.is(BlockItemTags.COAL_ORES.block()) || state.is(BlockItemTags.LAPIS_ORES.block()) || state.is(BlockItemTags.DIAMOND_ORES.block())
                || state.is(BlockItemTags.REDSTONE_ORES.block())) {
            return 24;
        }
        if (state.is(Blocks.GOLD_ORE) || state.is(Blocks.GOLD_BLOCK)) {
            return 7;
        }
        if (state.is(Blocks.IRON_ORE) || state.is(Blocks.IRON_BLOCK)) {
            return 11;
        }
        if (state.is(Blocks.DIAMOND_BLOCK)) {
            return 15;
        }
        if (state.is(Blocks.OAK_LOG) || state.is(Blocks.SPRUCE_LOG) || state.is(Blocks.BIRCH_LOG)
                || state.is(Blocks.JUNGLE_LOG)) {
            return 6;
        }
        if (state.is(Blocks.GLASS)) {
            return 8;
        }
        if (state.is(Blocks.LAPIS_BLOCK) || state.is(BlockTags.WOOL)) {
            return 9;
        }
        if (state.is(Blocks.BRICKS)) {
            return 12;
        }
        if (state.is(Blocks.OBSIDIAN)) {
            return 14;
        }
        if (state.is(Blocks.CRAFTING_TABLE)) {
            return 16;
        }
        if (state.is(Blocks.FURNACE)) {
            return 17;
        }
        if (state.is(Blocks.SNOW) || state.is(Blocks.ICE)) {
            return 18;
        }
        if (state.is(Blocks.CACTUS)) {
            return 19;
        }
        if (state.is(Blocks.CLAY)) {
            return 20;
        }
        if (state.is(Blocks.PUMPKIN) || state.is(Blocks.CARVED_PUMPKIN) || state.is(Blocks.JACK_O_LANTERN)
                || state.is(Blocks.MELON)) {
            return 22;
        }
        if (state.is(Blocks.NETHERRACK)) {
            return 23;
        }
        if (state.is(Blocks.GLOWSTONE)) {
            return 25;
        }
        if (state.is(BlockTags.STONE_BRICKS)) {
            return 26;
        }
        if (state.is(Blocks.NETHER_BRICKS)) {
            return 27;
        }
        if (state.is(BlockItemTags.EMERALD_ORES.block()) || state.is(Blocks.EMERALD_BLOCK)) {
            return 21;
        }
        return -1;
    }

    /** Bloque que corresponde a un número de cubo (mismos ids que el original). */
    private Block generateBlock(int golemBlock) {
        return switch (golemBlock) {
            case 0 -> Blocks.STONE;
            case 1 -> Blocks.DIRT;
            case 2 -> Blocks.COBBLESTONE;
            case 3 -> Blocks.OAK_PLANKS;
            case 4 -> Blocks.SAND;
            case 5 -> Blocks.GRAVEL;
            case 6 -> Blocks.OAK_LOG;
            case 7 -> Blocks.GOLD_BLOCK;
            case 8 -> Blocks.GLASS;
            case 9 -> Blocks.WOOL.white();
            case 10 -> Blocks.OAK_LEAVES;
            case 11 -> Blocks.IRON_BLOCK;
            case 12 -> Blocks.BRICKS;
            case 14 -> Blocks.OBSIDIAN;
            case 15 -> Blocks.DIAMOND_BLOCK;
            case 16 -> Blocks.CRAFTING_TABLE;
            case 17 -> Blocks.FIRE; // el original usaba el id 51
            case 18 -> Blocks.ICE;
            case 19 -> Blocks.CACTUS;
            case 20 -> Blocks.CLAY;
            case 21 -> Blocks.EMERALD_BLOCK;
            case 22 -> Blocks.CARVED_PUMPKIN;
            case 23 -> Blocks.NETHERRACK;
            case 24 -> Blocks.DIAMOND_ORE;
            case 25 -> Blocks.GLOWSTONE;
            case 26 -> Blocks.STONE_BRICKS;
            case 27 -> Blocks.NETHER_BRICKS;
            default -> Blocks.GRASS_BLOCK;
        };
    }

    private int countLegBlocks() {
        int x = 0;
        for (int i = 15; i < 21; i++) {
            if (this.golemCubes[i] != EMPTY) {
                x++;
            }
        }
        return x;
    }

    @Override
    public float getSpeed() {
        return 0.15F * (countLegBlocks() / 6F);
    }

    /** Textura del aura de poder. */
    @Nullable
    public Identifier getEffectTexture() {
        int state = getGolemState();
        if (state < 1 || state > 4) {
            return null;
        }
        return MoCreaturesRevived.id("textures/models/golemeffect" + state + ".png");
    }

    /** Color de las partículas (i: 1 rojo, 2 verde, 3 azul). */
    public float colorFX(int i) {
        float[] color = switch (getGolemState()) {
            case 1 -> new float[] {65F, 157F, 254F};
            case 2 -> new float[] {244F, 248F, 36F};
            case 3 -> new float[] {255F, 154F, 21F};
            case 4 -> new float[] {248F, 10F, 10F};
            default -> null;
        };
        if (color == null || i < 1 || i > 3) {
            return 0F;
        }
        return color[i - 1] / 255F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(MoCSounds.ENTITY_GOLEM_WALK.get(), 1.0F, 1.0F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MoCSounds.ENTITY_GOLEM_AMBIENT.get();
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return super.checkSpawnRules(level, reason) && level.canSeeSky(this.blockPosition()) && this.getY() > 50D;
    }
}
