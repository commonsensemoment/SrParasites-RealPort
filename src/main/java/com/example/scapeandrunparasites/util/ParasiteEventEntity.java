package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import net.minecraft.world.IServerWorld;

public class ParasiteEventEntity {
    public static boolean checkEntity(LivingEntity entity, String[] list, boolean inverted) {
        ResourceLocation enti = entity.getType().getRegistryName();
        return enti != null && checkName(enti.toString(), list, inverted);
    }

    public static boolean checkName(String name, String[] list, boolean inverted) {
        boolean inv = false;
        if (list.length != 0) {
            if (inverted) {
                inv = true;
            }
            for (String i : list) {
                if (i != null && name.contains(i)) {
                    return !inverted;
                }
            }
        }
        return inv;
    }

    public static boolean canSpawnNext = true;

    public static boolean isParasite(Entity entity) {
        if (entity == null) return false;
        ResourceLocation id = entity.getType().getRegistryName();
        return id != null && SRPMain.MOD_ID.equals(id.getNamespace());
    }

    /**
     * Counts how many instances of a specific LivingEntity class exist within the chunk at the given BlockPos.
     */
    public static int entityChunkCount(World world, BlockPos pos, Class<? extends LivingEntity> mobC) {
        int minX = (pos.getX() >> 4) << 4;
        int minZ = (pos.getZ() >> 4) << 4;
        AxisAlignedBB box = new AxisAlignedBB(minX, 0, minZ, minX + 16, world.getMaxBuildHeight(), minZ + 16);
        return world.getEntitiesOfClass(mobC, box).size();
    }

    /**
     * Spawns entities around a source LivingEntity based on a semicolon-delimited config array ("modid:entity;chance;count").
     */
    public static void spawnM(LivingEntity entityin, String[] out, int range, boolean cannotDespawn, String name) {
        if (entityin.level.isClientSide || !(entityin.level instanceof ServerWorld)) return;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        Random rand = new Random();
        double x = entityin.getX();
        double y = entityin.getY();
        double z = entityin.getZ();

        for (String entry : out) {
            if (entry == null) continue;
            String[] entityC = entry.split(";");
            if (entityC.length < 3) continue;

            try {
                double chance = Double.parseDouble(entityC[1]);
                int total = Integer.parseInt(entityC[2]);
                if (chance < rand.nextDouble()) continue;

                ResourceLocation entityR = new ResourceLocation(entityC[0]);
                EntityType<?> type = ForgeRegistries.ENTITIES.getValue(entityR);
                if (type == null) return;

                for (int count = 0; total > count; ++count) {
                    double randomX = (range > 0) ? (rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D)) : 0.0D;
                    double randomZ = (range > 0) ? (rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D)) : 0.0D;
                    BlockPos spawnPos = new BlockPos(x + randomX, y + (double) (entityin.getBbHeight() / 2.0F) + 0.5D, z + randomZ);
                    Entity spawned = type.spawn(serverWorld, null, null, spawnPos, SpawnReason.MOB_SUMMONED, false, false);
                    if (spawned instanceof MobEntity) {
                        if (name != null && !name.isEmpty()) {
                            spawned.setCustomName(new StringTextComponent(name));
                        }
                        if (cannotDespawn && SRPConfig.convertedDespawn) {
                            ((MobEntity) spawned).setPersistenceRequired();
                        }
                    }
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed config entries safely
            }
        }
    }

    public static boolean SummonM(LivingEntity entityin, String[] out, int range, @Nullable LivingEntity target) {
        if (entityin.level.isClientSide || !(entityin.level instanceof ServerWorld)) return false;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        Random rand = new Random();
        double x = entityin.getX();
        double y = entityin.getY();
        double z = entityin.getZ();

        int index = rand.nextInt(out.length);
        int limit = 0;

        while (true) {
            if (index >= out.length) {
                index = 0;
                ++limit;
            }
            if (limit == 2) {
                return false;
            }

            if (out[index] != null) {
                String[] entityC = out[index].split(";");
                double chance = Double.parseDouble(entityC[1]);
                if (chance >= rand.nextDouble()) {
                    double randomx = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    double randomz = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    BlockPos checkPos = new BlockPos(x + randomx, y, z + randomz);

                    if (serverWorld.getBlockState(checkPos).isAir() && !serverWorld.getBlockState(checkPos.below()).isAir()) {
                        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(entityC[0]));
                        if (type == null) return false;

                        Entity spawned = type.spawn(serverWorld, null, null, checkPos, SpawnReason.MOB_SUMMONED, false, false);
                        if (spawned instanceof MobEntity) {
                            MobEntity mobOut = (MobEntity) spawned;
                            if (target != null) {
                                mobOut.setTarget(target);
                            }
                            return true;
                        }
                    }
                }
            }
            ++index;
        }
    }

    public static boolean SummonM(LivingEntity entityin, String[] mobList, int range, double x, double y, double z, @Nullable LivingEntity target, boolean flag) {
        if (entityin.level.isClientSide || mobList == null || mobList.length == 0) {
            return false;
        }
        String chosen = mobList[entityin.level.random.nextInt(mobList.length)];
        String[] parts = chosen.split(";");
        ResourceLocation id = new ResourceLocation(parts[0]);
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(id);
        if (type == null) {
            return false;
        }
        Entity spawned = type.create(entityin.level);
        if (spawned == null) {
            return false;
        }
        double offsetX = x + (entityin.level.random.nextDouble() - 0.5D) * (double) range;
        double offsetZ = z + (entityin.level.random.nextDouble() - 0.5D) * (double) range;
        spawned.moveTo(offsetX, y, offsetZ, entityin.level.random.nextFloat() * 360.0F, 0.0F);
        if (spawned instanceof MobEntity) {
            ((MobEntity) spawned).finalizeSpawn((IServerWorld) entityin.level, entityin.level.getCurrentDifficultyAt(spawned.blockPosition()), SpawnReason.MOB_SUMMONED, null, null);
            if (target != null && target.isAlive()) {
                ((MobEntity) spawned).setTarget(target);
            }
        }
        return entityin.level.addFreshEntity(spawned);
    }

    public static void spawnNext(EntityParasiteBase oldMob, EntityParasiteBase newMob, boolean keepVariant, boolean keepTarget) {
        if (!oldMob.level.isClientSide) {
            newMob.copyPosition(oldMob);
            if (keepVariant) {
                newMob.setSkin(oldMob.getSkin());
            }
            if (keepTarget && oldMob.getTarget() != null && oldMob.getTarget().isAlive()) {
                newMob.setTarget(oldMob.getTarget());
            }
            if (oldMob.hasCustomName()) {
                newMob.setCustomName(oldMob.getCustomName());
                newMob.setCustomNameVisible(oldMob.isCustomNameVisible());
            }
            if (oldMob.level instanceof IServerWorld) {
                newMob.finalizeSpawn((IServerWorld) oldMob.level, oldMob.level.getCurrentDifficultyAt(newMob.blockPosition()), SpawnReason.CONVERSION, null, null);
            }
            oldMob.level.addFreshEntity(newMob);
            oldMob.remove();
        }
    }

    public static boolean spawnBiomassFromBeckon(EntityParasiteBase parent, int stage, @Nullable LivingEntity target, boolean checkCap, String[] groundList, String[] airList) {
        if (parent.level.isClientSide) {
            return false;
        }
        String[] chosenList = (target != null && !target.isOnGround() && airList != null && airList.length > 0) ? airList : groundList;
        if (chosenList == null || chosenList.length == 0) {
            return false;
        }
        return SummonM(parent, chosenList, 4, target);
    }

    public static void spawnFromList(Entity entityin, String[] out, @Nullable LivingEntity target) {
        if (!(entityin.level instanceof ServerWorld)) return;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        String chosen = out[entityin.level.random.nextInt(out.length)];
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(chosen));
        if (type != null) {
            Entity spawned = type.spawn(serverWorld, null, null, entityin.blockPosition(), SpawnReason.MOB_SUMMONED, false, false);
            if (spawned instanceof MobEntity && target != null) {
                ((MobEntity) spawned).setTarget(target);
            }
        }
    }

    public static void convertEntity(LivingEntity entityin, CompoundNBT tags, boolean ignoreKey, String[] list) {
        if (entityin == null) return;
        if (SRPSaveData.get(entityin.level).getEvolutionPhase(SRPSaveData.getDimId(entityin.level)) >= SRPConfigSystems.evolutionFeralNoSim) {
            if (convertEntityFeral(entityin, tags, true, list)) {
                return;
            }
        }

        if (tags.contains("srpcothimmunity")) {
            int key = tags.getInt("srpcothimmunity");
            if (key == 0 && !ignoreKey) {
                entityin.removeEffect(SRPPotions.COTH_E.get());
                return;
            }

            entityin.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
            ++key;
            tags.putInt("srpcothimmunity", key);
            if (3 > key && !ignoreKey) {
                return;
            }

            World world = entityin.level;
            if (world.isClientSide || !(world instanceof ServerWorld)) return;
            ServerWorld serverWorld = (ServerWorld) world;
            ResourceLocation regName = entityin.getType().getRegistryName();
            if (regName == null) {
                spawnInsider(entityin, world, tags);
                return;
            }
            String mobname = regName.toString();
            boolean flag = true;
            for (String s : list) {
                if (s == null) continue;
                String[] here = s.split(";");
                if (here.length <= 1 || here[0] == null || here[1] == null) {
                    spawnInsider(entityin, world, tags);
                    return;
                }
                if (here[0].equals(mobname)) {
                    EntityType<?> outType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(here[1]));
                    if (outType == null) {
                        spawnInsider(entityin, world, tags);
                        return;
                    }
                    Entity outOne = outType.spawn(serverWorld, null, null, entityin.blockPosition(), SpawnReason.CONVERSION, false, false);
                    if (outOne instanceof MobEntity) {
                        MobEntity entityout = (MobEntity) outOne;
                        entityout.moveTo(entityin.getX(), entityin.getY(), entityin.getZ(), entityin.yRot, entityin.xRot);
                        if (entityin.hasCustomName()) {
                            entityout.setCustomName(entityin.getCustomName());
                            entityout.setCustomNameVisible(entityin.isCustomNameVisible());
                        }
                        if (SRPConfig.convertedDespawn) {
                            entityout.setPersistenceRequired();
                        }
                        if (key >= 10) {
                            entityout.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), 600, 0, false, false));
                        }
                        entityin.remove();
                        world.levelEvent(null, 1026, entityout.blockPosition(), 0);
                    }
                    flag = false;
                }
            }
            if (flag && !ignoreKey) {
                spawnInsider(entityin, world, tags);
            }
        }
    }

    public static void spawnInsider(LivingEntity entity, World world, CompoundNBT tags) {
        if (!SRPConfigMobs.inhooSEnabled && !SRPConfigMobs.inhooMEnabled) return;
        if (!(world instanceof ServerWorld)) return;
        ServerWorld serverWorld = (ServerWorld) world;
        if (tags.contains("srpcothimmunity")) {
            int key = tags.getInt("srpcothimmunity");
            if (key == 0) {
                entity.removeEffect(SRPPotions.COTH_E.get());
                return;
            }
            entity.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
            ++key;
            tags.putInt("srpcothimmunity", key);
            if (3 > key) return;
            float mass = getEntityArea(entity);
            String targetId = (mass > 0.517D) ? "incompleteform_medium" : "incompleteform_small";
            EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, targetId));
            if (type != null) {
                Entity out = type.spawn(serverWorld, null, null, entity.blockPosition(), SpawnReason.CONVERSION, false, false);
                if (out instanceof MobEntity && SRPConfig.convertedDespawn) {
                    ((MobEntity) out).setPersistenceRequired();
                }
            }
            entity.remove();
            world.levelEvent(null, 1026, entity.blockPosition(), 0);
        }
    }

    private static float getEntityArea(LivingEntity entity) {
        return entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight();
    }

    public static boolean convertEntityFeral(LivingEntity entityin, CompoundNBT tags, boolean ignoreKey, String[] list) {
        if (entityin instanceof com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected) {
            ((com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected) entityin).getFeral();
            return true;
        }
        return false;
    }

    public static boolean hijackEntity(LivingEntity entityin, String[] list) {
        if (entityin == null || entityin.level.isClientSide || !(entityin.level instanceof ServerWorld)) return false;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        ResourceLocation regName = entityin.getType().getRegistryName();
        if (regName == null) return false;
        String mobname = regName.toString();
        for (String s : list) {
            if (s == null) continue;
            String[] here = s.split(";");
            if (here.length <= 1 || here[0] == null || here[1] == null) return false;
            if (here[0].equals(mobname)) {
                EntityType<?> outType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(here[1]));
                if (outType == null) return false;
                Entity outOne = outType.spawn(serverWorld, null, null, entityin.blockPosition(), SpawnReason.CONVERSION, false, false);
                if (outOne instanceof MobEntity) {
                    MobEntity entityout = (MobEntity) outOne;
                    entityout.moveTo(entityin.getX(), entityin.getY(), entityin.getZ(), entityin.yRot, entityin.xRot);
                    if (entityin.hasCustomName()) {
                        entityout.setCustomName(entityin.getCustomName());
                        entityout.setCustomNameVisible(entityin.isCustomNameVisible());
                    }
                    if (SRPConfig.convertedDespawn) {
                        entityout.setPersistenceRequired();
                    }
                    entityin.remove();
                    serverWorld.levelEvent(null, 1026, entityout.blockPosition(), 0);
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean merge(LivingEntity entityin, int code, String name) {
        if (SRPConfigSystems.mergeMobTable.length == 0) return false;
        Random rand = new Random();
        if (!SRPConfigSystems.mergeRandom) {
            for (String entry : SRPConfigSystems.mergeMobTable) {
                if (entry != null) {
                    String[] entityC = entry.split(";");
                    int points = Integer.parseInt(entityC[1]);
                    if (points == code) {
                        spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
                        if (SRPConfigSystems.useEvolution) {
                            SRPSaveData.get(entityin.level).setTotalKills(SRPSaveData.getDimId(entityin.level), SRPConfigSystems.valueMerge, true, entityin.level, true);
                        }
                        return true;
                    }
                }
            }
        }
        int index = rand.nextInt(SRPConfigSystems.mergeMobTable.length);
        for (int limit = 0; 2 > limit; ++index) {
            if (index >= SRPConfigSystems.mergeMobTable.length) {
                index = 0;
                ++limit;
            }
            if (SRPConfigSystems.mergeMobTable[index] != null) {
                String[] entityC = SRPConfigSystems.mergeMobTable[index].split(";");
                spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
                if (SRPConfigSystems.useEvolution) {
                    SRPSaveData.get(entityin.level).setTotalKills(SRPSaveData.getDimId(entityin.level), SRPConfigSystems.valueMerge, true, entityin.level, true);
                }
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static BlockPos getFloor(World worldIn, BlockPos pos, int loop) {
        if (loop <= 0) return null;
        --loop;
        if (worldIn.getBlockState(pos).isAir()) {
            return !worldIn.getBlockState(pos.below()).isAir() ? pos : getFloor(worldIn, pos.below(), loop);
        }
        return getFloor(worldIn, pos.above(), loop);
    }

    @Nullable
    public static BlockPos getFloorBuilding(World worldIn, BlockPos pos, int loop) {
        if (loop <= 0) return null;
        --loop;
        BlockState current = worldIn.getBlockState(pos);
        if (!current.getMaterial().isSolid()) {
            BlockState below = worldIn.getBlockState(pos.below());
            Block belowBlock = below.getBlock();
            if (below.getMaterial().isSolid()
                    && !(belowBlock instanceof BushBlock)
                    && !belowBlock.is(BlockTags.LEAVES)
                    && !belowBlock.is(BlockTags.LOGS)) {
                return pos;
            }
            return getFloorBuilding(worldIn, pos.below(), loop);
        }
        Block currentBlock = current.getBlock();
        if (!(currentBlock instanceof BushBlock)
                && !currentBlock.is(BlockTags.LEAVES)
                && !currentBlock.is(BlockTags.LOGS)) {
            return getFloorBuilding(worldIn, pos.above(), loop);
        }
        return getFloorBuilding(worldIn, pos.below(), loop);
    }

    public static boolean spawnTurrets(LivingEntity entityin, int range, byte type, int stage) {
        if (stage <= 2 || entityin.level.getDifficulty() == Difficulty.PEACEFUL) return false;
        if (!(entityin.level instanceof ServerWorld)) return false;
        ServerWorld world = (ServerWorld) entityin.level;
        Random rand = new Random();
        for (int limit = 0; 5 > limit; ++limit) {
            double randomx = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
            double randomz = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
            BlockPos floor = getFloor(world, new BlockPos(entityin.getX() + randomx, entityin.getY(), entityin.getZ() + randomz), 5);
            if (floor != null && world.getBlockState(floor.below()).getBlock() == SRPBlocks.InfestedStain.get()) {
                String turretId = (type == 1) ? "sentry" : "kyphosis";
                if ((type == 1 && !SRPConfigMobs.unvoEnabled) || (type == 2 && !SRPConfigMobs.tonroEnabled)) {
                    return false;
                }
                EntityType<?> turretType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, turretId));
                if (turretType != null) {
                    Entity spawned = turretType.spawn(world, null, null, floor, SpawnReason.MOB_SUMMONED, false, false);
                    if (spawned instanceof MobEntity) {
                        ((MobEntity) spawned).setTarget(entityin);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void alertAllPlayerDim(World worldIn, String message, int warning) {
        for (PlayerEntity entityPlayer : worldIn.players()) {
            entityPlayer.sendMessage(new StringTextComponent(message), entityPlayer.getUUID());
            if (entityPlayer instanceof ServerPlayerEntity) {
                SRPMain.NETWORK.send(
                        net.minecraftforge.fml.network.PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) entityPlayer),
                        new com.example.scapeandrunparasites.network.SRPPacketMovingSound(warning, 0)
                );
            }
        }
        if (warning == -7 && "Phase decreased".equals(message) && worldIn instanceof ServerWorld) {
            for (Entity entity : ((ServerWorld) worldIn).getAllEntities()) {
                if (isParasite(entity) && entity instanceof LivingEntity) {
                    ((LivingEntity) entity).addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 2400, 1, false, false));
                }
            }
        }
    }

    public static void alertAllPlayerSer(String message, World w) {
        MinecraftServer server = w.getServer();
        if (server == null) return;
        for (ServerPlayerEntity player : server.getPlayerList().getPlayers()) {
            player.sendMessage(new StringTextComponent(message), player.getUUID());
        }
    }

    public static boolean spawnFromBlock(World world, String[] out, int range, BlockPos pos) {
        if (world.isClientSide || !(world instanceof ServerWorld)) return false;
        ServerWorld serverWorld = (ServerWorld) world;
        Random rand = new Random();
        int index = rand.nextInt(out.length);
        for (int limit = 0; 2 > limit; ++index) {
            if (index >= out.length) {
                index = 0;
                ++limit;
            }
            if (out[index] != null) {
                String[] entityC = out[index].split(";");
                double chance = Double.parseDouble(entityC[1]);
                if (chance >= rand.nextDouble()) {
                    double randomx = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    double randomz = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    BlockPos helper = getFloor(world, new BlockPos(pos.getX() + randomx, pos.getY(), pos.getZ() + randomz), 3);
                    if (helper != null) {
                        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(entityC[0]));
                        if (type != null) {
                            type.spawn(serverWorld, null, null, helper, SpawnReason.MOB_SUMMONED, false, false);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static void spawnBeckon(World world, DamageSource cause, LivingEntity in) {
        if (1.0F >= in.getBbWidth() && 1.0F >= in.getBbHeight()) return;
        if (!SRPConfigSystems.rsEnabled) return;
        SRPWorldData data = SRPWorldData.get(world);
        if (SRPConfigSystems.rsPlayer && !(cause.getEntity() instanceof PlayerEntity)) {
            return;
        }
        if (SRPConfigSystems.useEvolution) {
            spawnBeckonE(data, world, in);
        } else {
            spawnBeckonNE(data, (double) SRPConfigSystems.rschance, world, in);
        }
    }

    public static void leaveScent(World worldIn, DamageSource source, EntityParasiteBase entityin) {
        if (!worldIn.isClientSide && SRPConfigSystems.useScent && entityin.getCCDeathValue() > 0) {
            EntityParasiticScent scent = new EntityParasiticScent(worldIn);
            scent.moveTo(entityin.getX(), entityin.getY(), entityin.getZ(), 0.0F, 0.0F);
            scent.increaseDanger(entityin.getCCDeathValue(), true);
            scent.increaseActivity(1, true);
            worldIn.addFreshEntity(scent);
        }
    }

    public static boolean spawnBiomassFromVomit(EntityParasiteBase parent, String[] mobList, @Nullable LivingEntity target) {
        return SummonM(parent, mobList, 3, target);
    }

    public static boolean spawnBiomassFromProjectile(EntityParasiteBase parent, String[] mobList, @Nullable LivingEntity target) {
        return SummonM(parent, mobList, 3, target);
    }

    public static void spawnBeckonNE(SRPWorldData data, double chance, World world, LivingEntity in) {
        long worldT = world.getGameTime();
        long seconds = (worldT - SRPAttributes.lastTimeD1) / 20L;
        Random rand = new Random();
        if (chance > rand.nextDouble() && SRPConfigSystems.rsMaxVenkrols > data.getCurrentV()
                && Math.abs(seconds) > (long) SRPConfigSystems.rsCooldown) {
            LivingEntity target = (in instanceof MobEntity) ? ((MobEntity) in).getTarget() : null;
            if (SummonM(in, new String[]{getRSColony(data)}, 7, target)) {
                if (SRPConfigSystems.rsSounds) {
                    world.playSound(null, in.blockPosition(), SRPSounds.VENKROLSI.get(), SoundCategory.HOSTILE, 4.0F, 1.0F);
                }
                data.setCurrentV(1);
                SRPAttributes.lastTimeD1 = worldT;
            }
        }
    }

    public static String getRSColony(SRPWorldData data) {
        if (SRPConfigWorld.coloniesActivated) {
            int totalColonyPoints = data.totalColonyPoints(0);
            double bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraRSChancePoint * SRPConfigWorld.colonyExtraRSChanceValue);
            if (bonus > 2.0D) {
                return "srparasites:beckon_siii;1;1";
            }
            if (bonus > 1.0D) {
                return "srparasites:beckon_sii;1;1";
            }
        }
        return "srparasites:beckon_si;1;1";
    }

    public static void spawnBeckonE(SRPWorldData data, World world, LivingEntity in) {
        double chance = getRSchance(world);
        if (chance > 0.0D) {
            spawnBeckonNE(data, chance, world, in);
        }
    }

    public static double getRSchance(World world) {
        switch (SRPSaveData.get(world).getEvolutionPhase(SRPSaveData.getDimId(world))) {
            case 1: return SRPConfigSystems.reinforcementSystemChanceOne;
            case 2: return SRPConfigSystems.reinforcementSystemChanceTwo;
            case 3: return SRPConfigSystems.reinforcementSystemChanceThree;
            case 4: return SRPConfigSystems.reinforcementSystemChanceFour;
            case 5: return SRPConfigSystems.reinforcementSystemChanceFive;
            case 6: return SRPConfigSystems.reinforcementSystemChanceSix;
            case 7: return SRPConfigSystems.reinforcementSystemChanceSeven;
            case 8: return SRPConfigSystems.reinforcementSystemChanceEight;
            default: return 0.0D;
        }
    }

    public static boolean alertOthers(MobEntity pin, LivingEntity target, World world, int loop) {
        if (target == null) return false;
        if (!(target instanceof PlayerEntity) && SRPConfigSystems.oneMindPlayer) return false;
        if (!target.isAlive() || loop <= 0) return false;
        --loop;
        int cap = SRPConfigSystems.oneMinRangeCap;
        ModifiableAttributeInstance followAttr = pin.getAttribute(Attributes.FOLLOW_RANGE);
        double d0 = followAttr != null ? followAttr.getValue() : 16.0D;
        AxisAlignedBB box = pin.getBoundingBox().inflate(d0, 10.0D, d0);
        for (MobEntity entitycreature : world.getEntitiesOfClass(MobEntity.class, box)) {
            if (pin != entitycreature && isParasite(entitycreature) && entitycreature.isAlive()
                    && (entitycreature.getTarget() == null || !entitycreature.getTarget().isAlive())) {
                if (entitycreature.canSee(target)) {
                    if (SRPPotions.applySense(entitycreature, 200, entitycreature.distanceToSqr(target), cap)) {
                        entitycreature.setTarget(target);
                        alertOthers(entitycreature, target, world, loop);
                    }
                } else if (SRPPotions.applySense(entitycreature, 200, entitycreature.distanceToSqr(pin), cap)) {
                    entitycreature.setTarget(pin);
                    alertOthers(entitycreature, target, world, loop);
                }
            }
        }
        return false;
    }

    public static int getScentBonus(byte in) {
        if (!SRPConfigSystems.useEvolution) return 1;
        switch (in) {
            case 0: return SRPConfigSystems.phaseScentBonusZero;
            case 1: return SRPConfigSystems.phaseScentBonusOne;
            case 2: return SRPConfigSystems.phaseScentBonusTwo;
            case 3: return SRPConfigSystems.phaseScentBonusThree;
            case 4: return SRPConfigSystems.phaseScentBonusFour;
            case 5: return SRPConfigSystems.phaseScentBonusFive;
            case 6: return SRPConfigSystems.phaseScentBonusSix;
            case 7: return SRPConfigSystems.phaseScentBonusSeven;
            case 8: return SRPConfigSystems.phaseScentBonusEight;
            default: return 1;
        }
    }

    public static byte getScentReactionBonus(byte in) {
        if (!SRPConfigSystems.useEvolution) return SRPConfigSystems.scentGoActive;
        switch (in) {
            case 0: return SRPConfigSystems.phaseScentReactionZero;
            case 1: return SRPConfigSystems.phaseScentReactionOne;
            case 2: return SRPConfigSystems.phaseScentReactionTwo;
            case 3: return SRPConfigSystems.phaseScentReactionThree;
            case 4: return SRPConfigSystems.phaseScentReactionFour;
            case 5: return SRPConfigSystems.phaseScentReactionFive;
            case 6: return SRPConfigSystems.phaseScentReactionSix;
            case 7: return SRPConfigSystems.phaseScentReactionSeven;
            case 8: return SRPConfigSystems.phaseScentReactionEight;
            default: return SRPConfigSystems.scentGoActive;
        }
    }

    public static Explosion createExplosion(World worldIn, @Nullable Entity entityIn, double x, double y, double z, float strength, boolean isSmoking) {
        Explosion.Mode mode = isSmoking ? Explosion.Mode.BREAK : Explosion.Mode.NONE;
        return worldIn.explode(entityIn, x, y, z, strength, mode);
    }

    public static void orbApplyEffects(LivingEntity target, EntityParasiteBase in, String[] effects, int mobs) {
        for (String i : effects) {
            if (i == null) continue;
            String[] here = i.split(";");
            if (6 > here.length || here[5] == null) {
                return;
            }

            Effect potionE = ForgeRegistries.POTIONS.getValue(new ResourceLocation(here[3]));
            if (potionE != null) {
                int self = Integer.parseInt(here[0]);
                int duration = Integer.parseInt(here[1]) * 20;
                int amp = Integer.parseInt(here[2]);
                int enemiesA = Integer.parseInt(here[4]);
                int enemiesD = Integer.parseInt(here[5]);
                if (enemiesA != 0) {
                    amp += mobs / enemiesA;
                }
                if (enemiesD != 0) {
                    duration += mobs / enemiesD * 20;
                }

                if (self == 1) {
                    in.addEffect(new EffectInstance(potionE, duration, amp, false, false));
                } else if (self == 2) {
                    if (target instanceof EntityParasiteBase) {
                        SRPPotions.applyStackPotion(potionE, target, duration, amp);
                    }
                } else if (!(target instanceof EntityParasiteBase)) {
                    SRPPotions.applyStackPotion(potionE, target, duration, amp);
                }
            }
        }
    }

    public static void checkColony(World world, DamageSource cause, com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable in) {
        if (!in.isOnFire() && SRPConfigWorld.coloniesActivated) {
            if (ParasiteEventWorld.numberofColonies(world) > 0) {
                double chance = 0.0D;
                EffectInstance link = in.getEffect(SRPPotions.LINK_E.get());
                if (link != null) {
                    chance = (double) (link.getAmplifier() + 1) * SRPConfigSystems.adapsChance;
                }

                if (ParasiteEventWorld.rangeOfColony(world, in.blockPosition(), true) != null || chance > world.random.nextDouble()) {
                    SRPWorldData data = SRPWorldData.get(world);
                    if (in.colonySpawned) {
                        in.removeCommonDamage(data.getMostCommonDamageS(), data.getMostCommonDamageI());
                    }

                    String da = in.getMostCommonDamage();
                    if (da == null) {
                        return;
                    }

                    data.addGlobalResistance(da);
                    SRPMain.NETWORK.send(
                            net.minecraftforge.fml.network.PacketDistributor.ALL.noArg(),
                            new com.example.scapeandrunparasites.network.SRPPacketParticle(in.getX(), in.getY(), in.getZ(), in.getBbWidth(), in.getBbHeight(), (byte) 4)
                    );
                }
            }
        }
    }

    public static boolean teleportDigging(EntityParasiteBase in, float maxHardness, BlockPos posIn, int range, int mini) {
        if (!in.hasEffect(Effects.MOVEMENT_SLOWDOWN)) {
            in.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, 4, false, false));
            return false;
        } else {
            Random rand = new Random();
            double x = (double) posIn.getX();
            double y = (double) posIn.getY();
            double z = (double) posIn.getZ();
            double randomx = (double) (rand.nextInt(range) + mini);
            double randomz = (double) (rand.nextInt(range) + mini);
            if (rand.nextInt(2) == 0) {
                randomx *= -1.0D;
            }
            if (rand.nextInt(2) == 0) {
                randomz *= -1.0D;
            }

            for (int limit = 0; 5 > limit; ++limit) {
                BlockPos pos = new BlockPos(x + randomx, y, z + randomz);
                pos = getFloor(in.level, pos, 5);
                if (pos != null && in.level.getBlockState(pos.below()).isSolidRender(in.level, pos.below())) {
                    float bHard = 0.0F;

                    for (int i = 1; 4 > i; ++i) {
                        BlockPos checkPos = pos.below(i);
                        BlockState state = in.level.getBlockState(checkPos);
                        float atm = state.getDestroySpeed(in.level, checkPos);
                        if (0.0F >= atm) {
                            return false;
                        }
                        bHard += atm;
                    }

                    if (bHard >= maxHardness) {
                        return false;
                    }

                    AxisAlignedBB axisalignedbb = (new AxisAlignedBB(
                            (double) pos.getX(), (double) pos.getY(), (double) pos.getZ(),
                            (double) (pos.getX() + 1), (double) (pos.getY() + 1), (double) (pos.getZ() + 1)))
                            .inflate(1.0D);

                    List moblist = in.level.getEntitiesOfClass(com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak.class, axisalignedbb);
                    if (moblist.isEmpty()) {
                        in.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, in.yRot, in.xRot);
                        return true;
                    }
                }

                randomx = (double) (rand.nextInt(range) + mini);
                randomz = (double) (rand.nextInt(range) + mini);
                if (rand.nextInt(2) == 0) {
                    randomx *= -1.0D;
                }
                if (rand.nextInt(2) == 0) {
                    randomz *= -1.0D;
                }
            }

            return false;
        }
    }
}
