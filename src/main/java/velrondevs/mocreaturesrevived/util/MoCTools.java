package velrondevs.mocreaturesrevived.util;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.EntitySpawnReason;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;
import velrondevs.mocreaturesrevived.entity.MoCEntityAnimal;
import velrondevs.mocreaturesrevived.entity.MoCEntityTameableAnimal;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityMaggot;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityThrowableRock;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityOgre;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntitySilverSkeleton;
import velrondevs.mocreaturesrevived.inventory.MoCAnimalChest;
import velrondevs.mocreaturesrevived.item.MoCItem;
import velrondevs.mocreaturesrevived.network.MoCMessageHandler;
import velrondevs.mocreaturesrevived.network.message.MoCMessageNameGUI;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.event.EventHooks;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Utilidades compartidas del mod. Nota: el AABB.expand del original ampliaba solo hacia un lado,
 * por eso aquí se usa expandTowards.
 */
public class MoCTools {

    // ---------------------------------------------------------------- criaturas e ítems sueltos

    /** Suelta slimes diminutos. */
    public static void spawnSlimes(Level level, Entity entity) {
        if (level.isClientSide()) {
            return;
        }
        Slime slime = EntityTypes.SLIME.create(level, EntitySpawnReason.MOB_SUMMONED);
        if (slime != null) {
            slime.snapTo(entity.getX() - 0.125D, entity.getY() + 0.5D, entity.getZ() - 0.125D, level.getRandom().nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(slime);
        }
    }

    public static void spawnMaggots(Level level, Entity entity) {
        if (level.isClientSide()) {
            return;
        }
        int count = 1 + level.getRandom().nextInt(4);
        for (int i = 0; i < count; ++i) {
            float offsetX = (i % 2 - 0.5F) / 4.0F;
            float offsetZ = (i / 2 - 0.5F) / 4.0F;
            MoCEntityMaggot maggot = MoCEntityTypes.MAGGOT.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (maggot != null) {
                maggot.snapTo(entity.getX() + offsetX, entity.getY() + 0.5D, entity.getZ() + offsetZ,
                        level.getRandom().nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(maggot);
            }
        }
    }

    public static void dropSaddle(MoCEntityAnimal entity, Level level) {
        if (!entity.getIsRideable() || level.isClientSide()) {
            return;
        }
        dropCustomItem(entity, level, new ItemStack(MoCItems.horsesaddle.get()));
        entity.setRideable(false);
    }

    public static void dropBags(MoCEntityAnimal entity, Level level) {
        if (level.isClientSide()) {
            return;
        }
        dropCustomItem(entity, level, new ItemStack(Blocks.CHEST));
    }

    public static void dropCustomItem(Entity entity, Level level, ItemStack stack) {
        if (level.isClientSide()) {
            return;
        }
        ItemEntity item = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), stack);
        float f = 0.05F;
        item.setDeltaMovement((float) level.getRandom().nextGaussian() * f, ((float) level.getRandom().nextGaussian() * f) + 0.2F,
                (float) level.getRandom().nextGaussian() * f);
        level.addFreshEntity(item);
    }

    public static void dropInventory(Entity entity, @Nullable MoCAnimalChest chest) {
        Level level = entity.level();
        if (chest == null || level.isClientSide()) {
            return;
        }
        int i = Mth.floor(entity.getX());
        int j = Mth.floor(entity.getBoundingBox().minY);
        int k = Mth.floor(entity.getZ());

        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            ItemStack stack = chest.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float f = (level.getRandom().nextFloat() * 0.8F) + 0.1F;
            float f1 = (level.getRandom().nextFloat() * 0.8F) + 0.1F;
            float f2 = (level.getRandom().nextFloat() * 0.8F) + 0.1F;
            float f3 = 0.05F;

            ItemEntity item = new ItemEntity(level, i + f, j + f1, k + f2, stack);
            item.setDeltaMovement((float) level.getRandom().nextGaussian() * f3, ((float) level.getRandom().nextGaussian() * f3) + 0.2F,
                    (float) level.getRandom().nextGaussian() * f3);
            level.addFreshEntity(item);
            chest.setItem(slot, ItemStack.EMPTY);
        }
    }

    // ---------------------------------------------------------------- golpes y empujones

    public static void bigsmack(Entity entity, Entity target, float force) {
        double d = entity.getX() - target.getX();
        double d1 = entity.getZ() - target.getZ();
        while (((d * d) + (d1 * d1)) < 0.0001D) {
            d = (Math.random() - Math.random()) * 0.01D;
            d1 = (Math.random() - Math.random()) * 0.01D;
        }
        double f = Math.sqrt((d * d) + (d1 * d1));
        Vec3 motion = target.getDeltaMovement().scale(0.5D);
        double motionY = Math.min(motion.y + force, force);
        target.setDeltaMovement(motion.x - (d / f) * force, motionY, motion.z - (d1 / f) * force);
        target.syncVelocity = true;
    }

    public static void buckleMobs(Mob attacker, double dist, Level level) {
        buckle(attacker, dist, level);
    }

    public static void buckleMobsNotPlayers(Mob attacker, double dist, Level level) {
        buckle(attacker, dist, level);
    }

    // Los jugadores no son Mob, así que las dos variantes del original se comportaban igual.
    private static void buckle(Mob attacker, double dist, Level level) {
        List<Entity> list = level.getEntities(attacker, attacker.getBoundingBox().expandTowards(dist, 2D, dist));
        for (Entity target : list) {
            if (!(target instanceof Mob) || (attacker.isVehicle() && target == attacker.getVehicle())) {
                continue;
            }
            target.hurt(level.damageSources().mobAttack(attacker), 2);
            bigsmack(attacker, target, 0.6F);
            playCustomSound(attacker, MoCSounds.ENTITY_GENERIC_TUD.get());
        }
    }

    // ---------------------------------------------------------------- sonidos

    /**
     * Monta una criatura o un objeto del mod sobre un jugador (ratones, aves, gatitos, camas...). En el
     * servidor vanilla ya no permite montar sobre entidades que no se guardan, como los jugadores, así
     * que se repite aquí {@code Entity.startRiding} sin esa condición. El cliente no la comprueba.
     */
    public static boolean mountOnPlayer(Entity rider, Player player, boolean force, boolean sendEvents) {
        if (player == rider.getVehicle() || !EventHooks.canMountEntity(rider, player, true)) {
            return false;
        }
        for (Entity vehicle = player; vehicle.getVehicle() != null; vehicle = vehicle.getVehicle()) {
            if (vehicle.getVehicle() == rider) {
                return false;
            }
        }
        if (!force && (rider.isShiftKeyDown() || !player.getPassengers().isEmpty())) {
            return false;
        }
        try {
            Field vehicleField = Entity.class.getDeclaredField("vehicle");
            vehicleField.setAccessible(true);
            Method addPassenger = Entity.class.getDeclaredMethod("addPassenger", Entity.class);
            addPassenger.setAccessible(true);
            if (rider.isPassenger()) {
                rider.stopRiding();
            }
            rider.setPose(Pose.STANDING);
            vehicleField.set(rider, player);
            addPassenger.invoke(player, rider);
        } catch (ReflectiveOperationException e) {
            MoCreaturesRevived.LOGGER.error("No se pudo montar la entidad sobre el jugador", e);
            return false;
        }
        if (sendEvents) {
            rider.level().gameEvent(rider, GameEvent.ENTITY_MOUNT, player.position());
        }
        return true;
    }

    /** Suelta el objeto a los pies de la entidad; en el cliente no hace nada. */
    @Nullable
    public static ItemEntity spawnAtLocation(Entity entity, ItemStack stack) {
        return entity.level() instanceof ServerLevel server ? entity.spawnAtLocation(server, stack) : null;
    }

    @Nullable
    public static ItemEntity spawnAtLocation(Entity entity, ItemLike item) {
        return spawnAtLocation(entity, new ItemStack(item));
    }

    public static void playCustomSound(Entity entity, SoundEvent sound) {
        playCustomSound(entity, sound, 1.0F);
    }

    public static void playCustomSound(Entity entity, SoundEvent sound, float volume) {
        entity.playSound(sound, volume, 1.0F + ((entity.level().getRandom().nextFloat() - entity.level().getRandom().nextFloat()) * 0.2F));
    }

    // ---------------------------------------------------------------- red y datos

    /** A los jugadores a 64 bloques de la entidad (solo servidor). */
    public static void sendToAllAround(Entity entity, CustomPacketPayload message) {
        MoCMessageHandler.sendToAllAround(entity, message);
    }

    @Nullable
    public static MoCPetMapData getPetMapData() {
        return MoCPetMapData.get();
    }

    /** Sub-etiqueta del mod dentro de los datos persistentes de la entidad. */
    public static CompoundTag getEntityData(Entity entity) {
        CompoundTag persistent = entity.getPersistentData();
        if (!persistent.contains(MoCreaturesRevived.MOD_ID)) {
            persistent.put(MoCreaturesRevived.MOD_ID, new CompoundTag());
        }
        return persistent.getCompoundOrEmpty(MoCreaturesRevived.MOD_ID);
    }

    public static void copyDataFromOld(Entity source, Entity target) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(MoCreaturesRevived.LOGGER)) {
            CompoundTag tag = saveToTag(target, reporter);
            tag.remove("Dimension");
            source.load(TagValueInput.create(reporter, source.registryAccess(), tag));
        }
    }

    /** Crea una criatura del mod por su id sin espacio de nombres; null si no existe. */
    @Nullable
    public static Mob createMoCEntity(Level level, String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        return BuiltInRegistries.ENTITY_TYPE.getOptional(MoCreaturesRevived.id(name.toLowerCase(Locale.ROOT)))
                .map(type -> type.create(level, EntitySpawnReason.MOB_SUMMONED))
                .map(entity -> entity instanceof Mob mob ? mob : null)
                .orElse(null);
    }

    // ---------------------------------------------------------------- búsquedas de entidades

    /** Ser vivo visible más cercano a "around" dentro de la caja de "self". */
    @Nullable
    public static LivingEntity getClosestLiving(Mob self, Entity around, double d, Predicate<Entity> ignore) {
        double best = -1D;
        LivingEntity result = null;
        for (Entity entity : self.level().getEntities(self, self.getBoundingBox().expandTowards(d, d, d))) {
            if (ignore.test(entity) || !(entity instanceof LivingEntity living)) {
                continue;
            }
            double dist = entity.distanceToSqr(around.getX(), around.getY(), around.getZ());
            if ((d < 0.0D || dist < (d * d)) && (best == -1D || dist < best) && living.hasLineOfSight(around)) {
                best = dist;
                result = living;
            }
        }
        return result;
    }

    @Nullable
    public static ItemEntity getClosestItemEntity(Entity self, Entity around, double d, Predicate<ItemStack> filter) {
        return getClosestItemEntity(self, around, d, filter, item -> true);
    }

    @Nullable
    public static ItemEntity getClosestItemEntity(Entity self, Entity around, double d, Predicate<ItemStack> filter,
            Predicate<ItemEntity> entityFilter) {
        double best = -1D;
        ItemEntity result = null;
        for (Entity entity : self.level().getEntities(self, self.getBoundingBox().expandTowards(d, d, d))) {
            if (!(entity instanceof ItemEntity item) || !filter.test(item.getItem()) || !entityFilter.test(item)) {
                continue;
            }
            double dist = item.distanceToSqr(around.getX(), around.getY(), around.getZ());
            if ((d < 0.0D || dist < (d * d)) && (best == -1D || dist < best)) {
                best = dist;
                result = item;
            }
        }
        return result;
    }

    @Nullable
    public static ItemEntity getClosestFood(Entity entity, double d) {
        return getClosestItemEntity(entity, entity, d, MoCTools::isItemEdible);
    }

    // ---------------------------------------------------------------- comida

    public static boolean isItemEdible(ItemStack stack) {
        return stack.has(DataComponents.FOOD) || stack.is(Tags.Items.SEEDS) || stack.is(Items.WHEAT)
                || stack.is(Items.SUGAR) || stack.is(Items.CAKE) || stack.is(Items.EGG);
    }

    public static boolean isItemEdibleforCarnivores(ItemStack stack) {
        return stack.is(Items.BEEF) || stack.is(Items.CHICKEN) || stack.is(Items.COOKED_BEEF) || stack.is(Items.COOKED_CHICKEN)
                || stack.is(Items.RABBIT) || stack.is(Items.COOKED_MUTTON) || stack.is(Items.COOKED_PORKCHOP)
                || stack.is(Items.MUTTON) || stack.is(Items.COOKED_RABBIT) || stack.is(Items.PORKCHOP)
                || isRawFish(stack) || isCookedFish(stack);
    }

    public static boolean isRawFish(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.PUFFERFISH);
    }

    public static boolean isCookedFish(ItemStack stack) {
        return stack.is(Items.COOKED_COD) || stack.is(Items.COOKED_SALMON);
    }

    // ---------------------------------------------------------------- bloques, agua y biomas

    public static boolean isLeaves(BlockState state) {
        return state.is(BlockTags.LEAVES);
    }

    private static boolean isWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    public static boolean isWaterInBox(Level level, AABB box) {
        return BlockPos.betweenClosedStream(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                        Mth.ceil(box.maxX) - 1, Mth.ceil(box.maxY) - 1, Mth.ceil(box.maxZ) - 1)
                .anyMatch(pos -> isWater(level, pos));
    }

    public static float distanceToSurface(Entity entity) {
        return distanceToSurface(entity.getX(), entity.getY(), entity.getZ(), entity.level());
    }

    public static float distanceToSurface(double x, double y, double z, Level level) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (isWater(level, pos)) {
            for (int i = 1; i < 64; i++) {
                if (!isWater(level, pos.above(i))) {
                    return i;
                }
            }
        }
        return 0F;
    }

    public static double waterSurfaceAtGivenPosition(double x, double y, double z, Level level) {
        float distance = distanceToSurface(x, y, z, level);
        return distance > 0F ? Mth.floor(y) + distance : 0D;
    }

    public static double waterSurfaceAtGivenEntity(Entity entity) {
        return waterSurfaceAtGivenPosition(entity.getX(), entity.getY(), entity.getZ(), entity.level());
    }

    public static int distanceToFloor(Entity entity) {
        BlockPos pos = entity.blockPosition();
        for (int i = 0; i < 64; i++) {
            if (!entity.level().getBlockState(pos.below(i)).isAir()) {
                return i;
            }
        }
        return 0;
    }

    /** Ruta del bioma en esa posición (por ejemplo "jungle"); cadena vacía si no tiene clave. */
    public static String biomeName(LevelAccessor level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey().map(key -> key.identifier().getPath()).orElse("");
    }

    public static Holder<Biome> Biomekind(Level level, BlockPos pos) {
        return level.getBiome(pos);
    }

    @Nullable
    public static JukeboxBlockEntity nearJukeBoxRecord(Entity entity, double dist) {
        AABB box = entity.getBoundingBox().expandTowards(dist, dist / 2D, dist);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (entity.level().getBlockState(pos).getBlock() instanceof JukeboxBlock
                    && entity.level().getBlockEntity(pos) instanceof JukeboxBlockEntity jukebox) {
                return jukebox;
            }
        }
        return null;
    }

    public static double getSqDistanceTo(Entity entity, double x, double y, double z) {
        return Math.sqrt(entity.distanceToSqr(x, y, z));
    }

    /** Bloque más cercano que cumpla la condición (x = -9999 si no hay), desplazado 2 bloques como en el original. */
    public static int[] ReturnNearestMaterialCoord(Entity entity, Predicate<BlockState> material, double dist, double yOff) {
        return nearestCoord(entity, material, dist, yOff);
    }

    public static int[] ReturnNearestBlockCoord(Entity entity, Block block, double dist) {
        return nearestCoord(entity, state -> state.is(block), dist, dist);
    }

    private static int[] nearestCoord(Entity entity, Predicate<BlockState> filter, double dist, double yOff) {
        double shortest = -1D;
        int x = -9999;
        int y = -1;
        int z = -1;
        AABB box = entity.getBoundingBox().expandTowards(dist, yOff, dist);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = entity.level().getBlockState(pos);
            if (!state.isAir() && filter.test(state)) {
                double distance = getSqDistanceTo(entity, pos.getX(), pos.getY(), pos.getZ());
                if (shortest == -1D || distance < shortest) {
                    x = pos.getX();
                    y = pos.getY();
                    z = pos.getZ();
                    shortest = distance;
                }
            }
        }
        x += entity.getX() > x ? -2 : 2;
        z += entity.getZ() > z ? -2 : 2;
        return new int[] {x, y, z};
    }

    // ---------------------------------------------------------------- movimiento y orientación

    public static void MoveCreatureToXYZ(PathfinderMob mob, int x, int y, int z, float speed) {
        Path path = mob.getNavigation().createPath(x, y, z, 0);
        if (path != null) {
            mob.getNavigation().moveTo(path, speed);
        }
    }

    public static void MoveToWater(PathfinderMob mob) {
        int[] coords = ReturnNearestMaterialCoord(mob, state -> state.getFluidState().is(FluidTags.WATER), 20D, 2D);
        if (coords[0] > -1000) {
            MoveCreatureToXYZ(mob, coords[0], coords[1], coords[2], 24F);
        }
    }

    public static void getPathToEntity(Mob mob, Entity target, float distance) {
        Path path = mob.getNavigation().createPath(target, 0);
        if (path != null && distance < 12F) {
            mob.getNavigation().moveTo(path, 1.0D);
        }
    }

    /** Ruta hasta la entidad; si no hay y está lejos, teletransporta a un bloque libre a su lado. */
    public static void getPathOrWalkableBlock(Mob mob, Entity target, float distance) {
        Path path = mob.getNavigation().createPath(target.blockPosition(), 0);
        if (path == null && distance > 8F) {
            Level level = mob.level();
            int x = Mth.floor(target.getX()) - 2;
            int z = Mth.floor(target.getZ()) - 2;
            int y = Mth.floor(target.getBoundingBox().minY);
            for (int i = 0; i <= 4; i++) {
                for (int j = 0; j <= 4; j++) {
                    BlockPos pos = new BlockPos(x + i, y, z + j);
                    if ((i < 1 || j < 1 || i > 3 || j > 3)
                            && level.getBlockState(pos.below()).isRedstoneConductor(level, pos.below())
                            && !level.getBlockState(pos).isRedstoneConductor(level, pos)
                            && !level.getBlockState(pos.above()).isRedstoneConductor(level, pos.above())) {
                        mob.snapTo(x + i + 0.5F, y, z + j + 0.5F, mob.getYRot(), mob.getXRot());
                        return;
                    }
                }
            }
        } else {
            mob.getNavigation().moveTo(path, 16F);
        }
    }

    public static void runLikeHell(Mob runner, Entity boogey) {
        Level level = runner.level();
        double angle = Math.atan2(runner.getX() - boogey.getX(), runner.getZ() - boogey.getZ());
        angle += (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.75D;
        int i = Mth.floor(runner.getX() + (Math.sin(angle) * 8D));
        int j = Mth.floor(runner.getBoundingBox().minY);
        int k = Mth.floor(runner.getZ() + (Math.cos(angle) * 8D));
        for (int attempt = 0; attempt < 16; attempt++) {
            int x = (i + level.getRandom().nextInt(4)) - level.getRandom().nextInt(4);
            int y = (j + level.getRandom().nextInt(3)) - level.getRandom().nextInt(3);
            int z = (k + level.getRandom().nextInt(4)) - level.getRandom().nextInt(4);
            BlockPos pos = new BlockPos(x, y, z);
            if (y > level.getMinY() + 4
                    && (level.getBlockState(pos).isAir() || level.getBlockState(pos).is(Blocks.SNOW_BLOCK))
                    && !level.getBlockState(pos.below()).isAir()) {
                runner.getNavigation().moveTo(x, y, z, 1.0D);
                break;
            }
        }
    }

    /** Ángulo reducido al rango de una vuelta. */
    public static float realAngle(float angle) {
        return angle % 360F;
    }

    public static float adjustRotation(float current, float target, float max) {
        float delta = Mth.wrapDegrees(target - current);
        return current + Mth.clamp(delta, -max, max);
    }

    public static void faceLocation(Mob mob, int i, int j, int k, float max) {
        double dx = i + 0.5D - mob.getX();
        double dz = k + 0.5D - mob.getZ();
        double dy = j + 0.5D - mob.getY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) (-(Math.atan2(dy, horizontal) * 180.0D / Math.PI));
        mob.setXRot(-adjustRotation(mob.getXRot(), pitch, max));
        mob.setYRot(adjustRotation(mob.getYRot(), yaw, max));
    }

    public static void faceItem(Mob mob, int i, int j, int k, float max) {
        double dx = i - mob.getX();
        double dz = k - mob.getZ();
        double dy = j - mob.getY();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) (Math.atan2(dy, horizontal) * 180.0D / Math.PI);
        mob.setXRot(-adjustRotation(mob.getXRot(), pitch, max));
        mob.setYRot(adjustRotation(mob.getYRot(), yaw, max));
    }

    public static float getMyMovementSpeed(Entity entity) {
        return (float) entity.getDeltaMovement().horizontalDistance();
    }

    /**
     * Punto de enganche del pasajero para que una criatura montada en un jugador quede a
     * 0,75 de su altura más "yOffset", como en 1.12.
     */
    public static Vec3 playerRiderOffset(Entity vehicle, double yOffset) {
        return new Vec3(0D, vehicle.getBbHeight() * 0.25D - yOffset, 0D);
    }

    /** Si quien la lleva se agacha, la criatura se baja por detrás. */
    public static boolean dismountSneakingPlayer(Mob mob) {
        if (!mob.isPassenger()) {
            return false;
        }
        if (mob.getVehicle() instanceof LivingEntity carrier && carrier.isShiftKeyDown()) {
            mob.stopRiding();
            double dist = -1.5D;
            double x = carrier.getX() + (dist * Math.sin(carrier.yBodyRot / 57.29578F));
            double z = carrier.getZ() - (dist * Math.cos(carrier.yBodyRot / 57.29578F));
            mob.setPos(x, carrier.getY() + 2D, z);
            playCustomSound(mob, SoundEvents.CHICKEN_EGG);
            return true;
        }
        return false;
    }

    public static void findMobRider(Entity mount) {
        for (Entity entity : mount.level().getEntities(mount, mount.getBoundingBox().expandTowards(4D, 2D, 4D))) {
            if (entity instanceof Monster monster && !monster.isPassenger()
                    && (monster instanceof Skeleton || monster instanceof Zombie || monster instanceof MoCEntitySilverSkeleton)) {
                if (!mount.level().isClientSide()) {
                    monster.startRiding(mount);
                }
                break;
            }
        }
    }

    public static void repelMobs(Entity center, double dist, Level level) {
        for (Entity entity : level.getEntities(center, center.getBoundingBox().expandTowards(dist, 4D, dist))) {
            if (entity instanceof Monster monster) {
                monster.setTarget(null);
                monster.getNavigation().stop();
            }
        }
    }

    public static void checkForTwistedEntities(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof LivingEntity living && living.deathTime > 0 && living.getVehicle() == null
                        && living.getHealth() > 0) {
                    living.deathTime = 0;
                }
            }
        }
    }

    // ---------------------------------------------------------------- armadura de escorpión y veneno

    public static void updatePlayerArmorEffects(Player player) {
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);

        if (boots.is(MoCItems.scorpBootsCave.get()) && legs.is(MoCItems.scorpLegsCave.get())
                && chest.is(MoCItems.scorpPlateCave.get()) && head.is(MoCItems.scorpHelmetCave.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0));
        } else if (boots.is(MoCItems.scorpBootsNether.get()) && legs.is(MoCItems.scorpLegsNether.get())
                && chest.is(MoCItems.scorpPlateNether.get()) && head.is(MoCItems.scorpHelmetNether.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 300, 0));
        } else if (boots.is(MoCItems.scorpBootsFrost.get()) && legs.is(MoCItems.scorpLegsFrost.get())
                && chest.is(MoCItems.scorpPlateFrost.get()) && head.is(MoCItems.scorpHelmetFrost.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 300, 0));
        } else if (boots.is(MoCItems.scorpBootsDirt.get()) && legs.is(MoCItems.scorpLegsDirt.get())
                && chest.is(MoCItems.scorpPlateDirt.get()) && head.is(MoCItems.scorpHelmetDirt.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 70, 0));
        }
    }

    /** Envenena a un jugador muy cercano (en el agua si se pide) que no vaya en barca. */
    public static boolean findNearPlayerAndPoison(Entity poisoner, boolean needsToBeInWater) {
        Player player = poisoner.level().getNearestPlayer(poisoner, 2D);
        if (player != null && (!needsToBeInWater || player.isInWater()) && poisoner.distanceTo(player) < 2.0F
                && !player.getAbilities().invulnerable && !(player.getVehicle() instanceof Boat)) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0));
            return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- domesticación y amuletos

    public static boolean isThisPlayerAnOP(Player player) {
        if (player.level().isClientSide()) {
            return false;
        }
        MinecraftServer server = player.level().getServer();
        return server != null && server.getPlayerList().isOp(player.nameAndId());
    }

    public static boolean isTamed(Entity entity) {
        if (entity instanceof IMoCEntity creature && creature.getIsTamed()) {
            return true;
        }
        if (entity instanceof TamableAnimal tamable && tamable.isTame()) {
            return true;
        }
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(MoCreaturesRevived.LOGGER)) {
            CompoundTag tag = saveToTag(entity, reporter);
            return tag.read("Owner", UUIDUtil.CODEC).isPresent() || !tag.getStringOr("Owner", "").isEmpty()
                    || tag.getBooleanOr("Tamed", false);
        }
    }

    private static CompoundTag saveToTag(Entity entity, ProblemReporter reporter) {
        TagValueOutput output = TagValueOutput.createWithContext(reporter, entity.registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
    }

    /**
     * Comprueba el cupo del jugador, lo pone como dueño, domestica la criatura y abre la pantalla
     * para ponerle nombre.
     */
    public static boolean tameWithName(@Nullable Player player, @Nullable IMoCTameable creature) {
        if (player == null) {
            return false;
        }
        MoCPetMapData mapData = getPetMapData();

        if (MoCConfig.enableOwnership) {
            if (creature == null) {
                player.sendSystemMessage(Component.literal(ChatFormatting.RED + "ERROR:" + ChatFormatting.WHITE
                        + "The stored creature is NULL and could not be created. Report to admin."));
                return false;
            }
            // el cupo solo cuenta para mascotas nuevas: el dueño puede estar cambiando el nombre
            if (mapData != null && !mapData.isExistingPet(player.getUUID(), creature)) {
                int max = isThisPlayerAnOP(player) ? MoCConfig.maxOPTamed : MoCConfig.maxTamed;
                if (numberTamedByPlayer(player) >= max) {
                    player.sendSystemMessage(Component.literal(ChatFormatting.DARK_RED + player.getName().getString()
                            + " can not tame more creatures, limit of " + max + " reached"));
                    return false;
                }
            }
        }
        if (creature == null) {
            return false;
        }

        creature.setOwnerId(player.getUUID()); // siempre: lo necesita el guardado de mascotas
        if (player instanceof ServerPlayer serverPlayer) {
            MoCMessageHandler.sendTo(new MoCMessageNameGUI(((Entity) creature).getId()), serverPlayer);
        }
        creature.setTamed(true);
        // necesario para que los amuletos de mascota tengan su PetId
        if (mapData != null && creature.getOwnerPetId() == -1) {
            mapData.updateOwnerPet(creature);
        }
        return true;
    }

    public static int numberTamedByPlayer(Player player) {
        MoCPetMapData mapData = getPetMapData();
        if (mapData != null && mapData.getPetData(player.getUUID()) != null) {
            return mapData.getPetData(player.getUUID()).getTamedList().size();
        }
        return 0;
    }

    /** Amuleto lleno con los datos del caballo; va al inventario del dueño o al suelo. */
    public static void dropHorseAmulet(MoCEntityTameableAnimal entity) {
        Level level = entity.level();
        if (level.isClientSide()) {
            return;
        }
        ItemStack stack = getProperAmulet(entity);
        if (stack == null) {
            return;
        }
        Player owner = entity.getOwnerId() == null ? null : level.getPlayerByUUID(entity.getOwnerId());

        CompoundTag tag = MoCItem.getData(stack);
        tag.putString("SpawnClass", "WildHorse");
        tag.putFloat("Health", entity.getHealth());
        tag.putInt("Edad", entity.getEdad());
        tag.putString("Name", entity.getPetName());
        tag.putBoolean("Rideable", entity.getIsRideable());
        tag.putInt("Armor", entity.getArmorType());
        tag.putInt("CreatureType", entity.getTypeMoC());
        tag.putBoolean("Adult", entity.getIsAdult());
        tag.putString("OwnerName", owner != null ? owner.getName().getString() : "");
        if (entity.getOwnerId() != null) {
            tag.store("OwnerUUID", UUIDUtil.CODEC, entity.getOwnerId());
        }
        tag.putInt("PetId", entity.getOwnerPetId());
        tag.putBoolean("Ghost", stack.is(MoCItems.amuletghostfull.get()));
        MoCItem.setData(stack, tag);

        if (owner != null && owner.getInventory().getFreeSlot() != -1) {
            owner.getInventory().add(stack);
        } else {
            ItemEntity item = new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), stack);
            item.setPickUpDelay(20);
            level.addFreshEntity(item);
        }
    }

    /**
     * Red (1), amuleto de mascota (2) o amuleto fantasma (3) lleno con los datos de la criatura.
     */
    public static void dropAmulet(IMoCEntity entity, int amuletType, Player player) {
        if (player.level().isClientSide()) {
            return;
        }
        Mob creature = (Mob) entity;
        ItemStack stack = new ItemStack(switch (amuletType) {
            case 2 -> MoCItems.petamuletfull.get();
            case 3 -> MoCItems.amuletghostfull.get();
            default -> MoCItems.fishnetfull.get();
        });

        CompoundTag tag = MoCItem.getData(stack);
        tag.putString("SpawnClass", BuiltInRegistries.ENTITY_TYPE.getKey(creature.getType()).getPath());
        tag.store("OwnerUUID", UUIDUtil.CODEC, player.getUUID());
        tag.putString("OwnerName", player.getName().getString());
        tag.putFloat("Health", creature.getHealth());
        tag.putInt("Edad", entity.getEdad());
        tag.putString("Name", entity.getPetName());
        tag.putInt("CreatureType", entity.getTypeMoC());
        tag.putBoolean("Adult", entity.getIsAdult());
        tag.putInt("PetId", entity.getOwnerPetId());
        tag.putBoolean("Ghost", amuletType == 3);
        MoCItem.setData(stack, tag);

        if (!player.getInventory().add(stack)) {
            ItemEntity item = new ItemEntity(creature.level(), creature.getX(), creature.getY(), creature.getZ(), stack);
            item.setPickUpDelay(20);
            creature.level().addFreshEntity(item);
        }
    }

    @Nullable
    public static ItemStack getProperAmulet(MoCEntityAnimal entity) {
        if (entity.getType() == MoCEntityTypes.WILDHORSE.get()) {
            int type = entity.getTypeMoC();
            if (type == 26 || type == 27 || type == 28) {
                return new ItemStack(MoCItems.amuletbonefull.get());
            }
            if (type > 47 && type < 60) {
                return new ItemStack(MoCItems.amuletfairyfull.get());
            }
            if (type == 39 || type == 40) {
                return new ItemStack(MoCItems.amuletpegasusfull.get());
            }
            if (type == 21 || type == 22) {
                return new ItemStack(MoCItems.amuletghostfull.get());
            }
        }
        return null;
    }

    @Nullable
    public static ItemStack getProperEmptyAmulet(MoCEntityAnimal entity) {
        if (entity.getType() == MoCEntityTypes.WILDHORSE.get()) {
            int type = entity.getTypeMoC();
            if (type == 26 || type == 27 || type == 28) {
                return new ItemStack(MoCItems.amuletbone.get());
            }
            if (type > 49 && type < 60) {
                return new ItemStack(MoCItems.amuletfairy.get());
            }
            if (type == 39 || type == 40) {
                return new ItemStack(MoCItems.amuletpegasus.get());
            }
            if (type == 21 || type == 22) {
                return new ItemStack(MoCItems.amuletghost.get());
            }
        }
        return null;
    }

    /** El anzuelo no expone su enganche: se usa el método privado de vanilla. */
    public static void setHookedEntity(FishingHook hook, @Nullable Entity entity) {
        try {
            Method method = FishingHook.class.getDeclaredMethod("setHookedEntity", Entity.class);
            method.setAccessible(true);
            method.invoke(hook, entity);
        } catch (ReflectiveOperationException e) {
            MoCreaturesRevived.LOGGER.error("No se pudo cambiar la entidad enganchada del anzuelo", e);
        }
    }

    // ---------------------------------------------------------------- destrucción de bloques

    public static boolean mobGriefing(Level level) {
        return level instanceof ServerLevel server && server.getGameRules().get(GameRules.MOB_GRIEFING);
    }

    public static void destroyDrops(Entity entity, double d) {
        if (!MoCConfig.destroyDrops) {
            return;
        }
        for (Entity other : entity.level().getEntities(entity, entity.getBoundingBox().expandTowards(d, d, d))) {
            if (other instanceof ItemEntity item && item.getAge() < 50) {
                item.discard();
            }
        }
    }

    /** Pregunta a los demás mods (con un jugador falso) si se puede romper el bloque. */
    private static boolean canBreak(ServerLevel level, BlockPos pos, BlockState state) {
        FakePlayer player = FakePlayerFactory.get(level, MoCreaturesRevived.MOCFAKEPLAYER);
        BreakBlockEvent event = new BreakBlockEvent(level, pos, state, player);
        NeoForge.EVENT_BUS.post(event);
        return !event.isCanceled();
    }

    private static void dropWithChance(ServerLevel level, BlockPos pos, BlockState state, float chance) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        for (ItemStack stack : Block.getDrops(state, level, pos, blockEntity)) {
            if (level.getRandom().nextFloat() <= chance) {
                Block.popResource(level, pos, stack);
            }
        }
    }

    public static void DestroyBlast(Entity entity, double d, double d1, double d2, float f, boolean flag) {
        Level level = entity.level();
        Player player = entity instanceof Player p ? p : null;
        level.playSound(player, d, d1, d2, MoCSounds.ENTITY_GENERIC_DESTROY.get(), SoundSource.HOSTILE, 4F,
                (1.0F + ((level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F)) * 0.7F);

        boolean mobGriefing = mobGriefing(level);
        HashSet<BlockPos> affected = new HashSet<>();
        int i = 16;
        for (int j = 0; j < i; j++) {
            for (int l = 0; l < i; l++) {
                for (int m = 0; m < i; m++) {
                    if (j != 0 && j != i - 1 && l != 0 && l != i - 1 && m != 0 && m != i - 1) {
                        continue;
                    }
                    double d3 = ((j / (i - 1.0F)) * 2.0F) - 1.0F;
                    double d4 = ((l / (i - 1.0F)) * 2.0F) - 1.0F;
                    double d5 = ((m / (i - 1.0F)) * 2.0F) - 1.0F;
                    double d6 = Math.sqrt((d3 * d3) + (d4 * d4) + (d5 * d5));
                    d3 /= d6;
                    d4 /= d6;
                    d5 /= d6;
                    float f2 = f * (0.7F + (level.getRandom().nextFloat() * 0.6F));
                    double d8 = d;
                    double d10 = d1;
                    double d12 = d2;
                    float f3 = 0.3F;
                    float hardness = 5F;
                    while (f2 > 0.0F) {
                        BlockPos pos = BlockPos.containing(d8, d10, d12);
                        BlockState state = level.getBlockState(pos);
                        if (!state.isAir()) {
                            hardness = state.getDestroySpeed(level, pos);
                            f2 -= (state.getBlock().getExplosionResistance() + 0.3F) * (f3 / 10F);
                        }
                        if (f2 > 0.0F && d10 > entity.getY() && hardness < 3F) {
                            affected.add(pos);
                        }
                        d8 += d3 * f3;
                        d10 += d4 * f3;
                        d12 += d5 * f3;
                        f2 -= f3 * 0.75F;
                    }
                }
            }
        }

        float radius = f * 2.0F;
        if (!level.isClientSide()) {
            AABB box = new AABB(Mth.floor(d - radius - 1.0D), Mth.floor(d1 - radius - 1.0D), Mth.floor(d2 - radius - 1.0D),
                    Mth.floor(d + radius + 1.0D), Mth.floor(d1 + radius + 1.0D), Mth.floor(d2 + radius + 1.0D));
            Vec3 center = new Vec3(d, d1, d2);
            for (Entity target : level.getEntities(entity, box)) {
                double d7 = Math.sqrt(target.distanceToSqr(d, d1, d2)) / radius;
                if (d7 > 1.0D || target instanceof MoCEntityOgre) {
                    continue;
                }
                Vec3 direction = target.position().subtract(center).normalize();
                double impact = (1.0D - d7) * ServerExplosion.getSeenPercent(center, target);
                target.hurt(level.damageSources().generic(), (int) ((((impact * impact + impact) / 2D) * 3D * radius) + 1.0D));
                target.setDeltaMovement(target.getDeltaMovement().add(direction.scale(impact)));
                target.syncVelocity = true;
            }
        }

        List<BlockPos> list = new ArrayList<>(affected);
        for (int l2 = list.size() - 1; l2 >= 0; l2--) {
            BlockPos pos = list.get(l2);
            BlockState state = level.getBlockState(pos);
            if (level.isClientSide()) {
                for (int n = 0; n < 5; n++) {
                    double d14 = pos.getX() + level.getRandom().nextFloat();
                    double d16 = pos.getY() + level.getRandom().nextFloat();
                    double d18 = pos.getZ() + level.getRandom().nextFloat();
                    double d20 = d14 - d;
                    double d22 = d16 - d1;
                    double d23 = d18 - d2;
                    double d24 = Math.sqrt((d20 * d20) + (d22 * d22) + (d23 * d23));
                    double d25 = 0.5D / ((d24 / f) + 0.1D);
                    d25 *= (level.getRandom().nextFloat() * level.getRandom().nextFloat()) + 0.3F;
                    d25--;
                    level.addParticle(ParticleTypes.POOF, (d14 + d) / 2D, (d16 + d1) / 2D, (d18 + d2) / 2D,
                            (d20 / d24) * d25, (d22 / d24) * (d25 - 1.0D), (d23 / d24) * d25);
                    entity.setDeltaMovement(entity.getDeltaMovement().add(-0.001D, -0.001D, 0D));
                }
            }

            if (mobGriefing && level instanceof ServerLevel serverLevel && !state.isAir() && canBreak(serverLevel, pos, state)) {
                dropWithChance(serverLevel, pos, state, 0.3F);
                Explosion explosion = new ServerExplosion(serverLevel, null, null, null,
                        new Vec3(pos.getX(), pos.getY(), pos.getZ()), 3f, false, Explosion.BlockInteraction.DESTROY);
                state.onBlockExploded(serverLevel, pos, explosion);
            }
        }

        // prender fuego
        if (mobGriefing && flag && level instanceof ServerLevel serverLevel) {
            for (int i3 = list.size() - 1; i3 >= 0; i3--) {
                BlockPos pos = list.get(i3);
                BlockState state = level.getBlockState(pos);
                if (state.isAir() && level.getRandom().nextInt(8) == 0 && canBreak(serverLevel, pos, state)) {
                    level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
                }
            }
        }
    }

    /** Rompe un bloque al azar (con aire encima ocupado) y devuelve su estado; null si no. */
    @Nullable
    public static BlockState destroyRandomBlockWithIBlockState(Entity entity, double distance) {
        Level level = entity.level();
        int range = (int) distance;
        int attempts = (int) (distance * distance * distance);
        for (int i = 0; i < attempts; i++) {
            int x = (int) (entity.getX() + level.getRandom().nextInt(range) - (range / 2));
            int y = (int) (entity.getY() + level.getRandom().nextInt(range) - (range / 2));
            int z = (int) (entity.getZ() + level.getRandom().nextInt(range) - (range / 2));
            BlockPos pos = new BlockPos(x, y, z);
            BlockState above = level.getBlockState(pos.above());
            BlockState target = level.getBlockState(pos);

            if (pos.getY() == (int) entity.getY() - 1D && pos.getX() == Mth.floor(entity.getX())
                    && pos.getZ() == Mth.floor(entity.getZ())) {
                continue;
            }
            if (!target.isAir() && !target.is(Blocks.WATER) && !target.is(Blocks.BEDROCK) && above.isAir()) {
                if (mobGriefing(level) && level instanceof ServerLevel serverLevel) {
                    if (!canBreak(serverLevel, pos, target)) {
                        continue;
                    }
                    level.removeBlock(pos, false);
                }
                return target;
            }
        }
        return null;
    }

    /** Posición al azar lejana, bajo un bloque "normal" y con algún hueco al lado. */
    public static BlockPos getRandomBlockPos(Entity entity, double distance) {
        Level level = entity.level();
        int range = (int) distance;
        int attempts = (int) (distance * distance * (distance / 2));
        for (int i = 0; i < attempts; i++) {
            int x = (int) (entity.getX() + level.getRandom().nextInt(range) - (range / 2));
            int y = (int) (entity.getY() + level.getRandom().nextInt((int) (distance / 2)) - (int) (distance / 4));
            int z = (int) (entity.getZ() + level.getRandom().nextInt(range) - (range / 2));
            BlockPos pos = new BlockPos(x, y, z);

            float tX = x - (float) entity.getX();
            float tY = y - (float) entity.getY();
            float tZ = z - (float) entity.getZ();
            float spawnDist = tX * tX + tY * tY + tZ * tZ;

            boolean open = level.getBlockState(pos).isAir() || level.getBlockState(pos.east()).isAir()
                    || level.getBlockState(pos.west()).isAir() || level.getBlockState(pos.below()).isAir()
                    || level.getBlockState(pos.south()).isAir() || level.getBlockState(pos.north()).isAir();
            if (spawnDist > 100F && open && allowedBlock(level, pos.above())) {
                return pos;
            }
        }
        return new BlockPos(-9999, -1, -1);
    }

    /**
     * Equivale a la lista de ids numéricos del original: terreno y bloques macizos, sin líquidos,
     * bloques con entidad de bloque, irrompibles ni minerales de redstone.
     */
    public static boolean allowedBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isCollisionShapeFullBlock(level, pos) && state.getFluidState().isEmpty() && !state.hasBlockEntity()
                && state.getDestroySpeed(level, pos) >= 0F && !state.is(BlockItemTags.REDSTONE_ORES.block());
    }

    /** Rompe una columna de bloques delante de la entidad; devuelve cuántos se recuperan. */
    public static int destroyBlocksInFront(Entity entity, double distance, int strength, int height) {
        if (strength == 0) {
            return 0;
        }
        int count = 0;
        double x = entity.getX() - (distance * Math.cos((realAngle(entity.getYRot() - 90F)) / 57.29578F));
        double z = entity.getZ() - (distance * Math.sin((realAngle(entity.getYRot() - 90F)) / 57.29578F));
        if (!(entity.level() instanceof ServerLevel level)) {
            return 0;
        }
        for (int i = 0; i < height; i++) {
            BlockPos pos = BlockPos.containing(x, entity.getY() + i, z);
            BlockState state = level.getBlockState(pos);
            float hardness = state.getDestroySpeed(level, pos);
            // los irrompibles (dureza negativa) se respetan
            if (!state.isAir() && hardness >= 0F && hardness <= strength && canBreak(level, pos, state)) {
                dropWithChance(level, pos, state, 0.20F * strength);
                level.removeBlock(pos, false);
                if (level.getRandom().nextInt(3) == 0) {
                    playCustomSound(entity, MoCSounds.ENTITY_GOLEM_WALK.get());
                    count++;
                }
            }
        }
        return count;
    }

    // ---------------------------------------------------------------- lanzamiento de rocas

    public static void ThrowStone(Entity thrower, Entity target, BlockState state, double speedMod, double height) {
        ThrowStone(thrower, (int) target.getX(), (int) target.getY(), (int) target.getZ(), state, speedMod, height);
    }

    public static void ThrowStone(Entity thrower, int x, int y, int z, BlockState state) {
        ThrowStone(thrower, x, y, z, state, 10D, 0.25D);
    }

    public static void ThrowStone(Entity thrower, int x, int y, int z, BlockState state, double speedMod, double height) {
        Level level = thrower.level();
        MoCEntityThrowableRock rock =
                new MoCEntityThrowableRock(level, thrower, thrower.getX(), thrower.getY() + 0.5D, thrower.getZ());
        level.addFreshEntity(rock);
        rock.setState(state);
        rock.setBehavior(0);
        rock.setDeltaMovement((x - thrower.getX()) / speedMod, (y - thrower.getY()) / speedMod + height,
                (z - thrower.getZ()) / speedMod);
    }
}
