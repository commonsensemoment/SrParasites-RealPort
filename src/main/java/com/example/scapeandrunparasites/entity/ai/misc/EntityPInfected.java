package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAIInfectedSearch;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

public abstract class EntityPInfected extends EntityParasiteBase implements EntityCanSpawn {
    private String host;
    private int check;
    private int timer;
    private int tiick;
    protected boolean thisMelting;

    public EntityPInfected(EntityType<? extends EntityPInfected> type, World worldIn) {
        super(type, worldIn);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate<LivingEntity>) null, SRPConfig.infectedSneakPen, SRPConfig.infectedInviPen));
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.infectedSneakPen, SRPConfig.infectedInviPen));
        }

        this.xpReward = SRPAttributes.XP_INFECTED;
        this.damageCap = SRPConfig.infectedCap;
        this.canD = SRPConfig.infecteddespawn;
        this.MiniDamage = SRPConfig.infectedMinDamage;
        this.oneMindDeathValue = SRPConfig.infectedOneMindDeathV;
        this.foodSteal = 0.1F;
        this.tiick = 0;
        this.check = 0;
        this.timer = 0;
        this.host = "";
        this.valueEvDeath = SRPConfig.infectedLoosingEPValue;
        this.thisMelting = false;
    }

    @Override
    public int getIDSpawn() {
        return this.getParasiteIDRegister();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        ++this.tiick;
        if (this.tiick >= 20 && !this.level.isClientSide) {
            this.tiick = 0;
            if (ParasiteEventEntity.canSpawnNext) {
                if (this.killcount > SRPConfig.primitiveKills) {
                    this.goalSelector.addGoal(3, new EntityAIInfectedSearch(this, 1.1D, this.thisMelting));
                    this.killcount = 0.0D;
                }

                if (this.killcount > SRPConfig.feralKills) {
                    EntityPFeral out = this.getFeral();
                    if (out != null) {
                        ParasiteEventEntity.spawnNext(this, out, true, false);
                        return;
                    }
                }
            }

            if (this.host.length() != 0) {
                if (this.check == 0) {
                    EntityType<?> hostType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.host));
                    Entity entityout = hostType != null ? hostType.create(this.level) : null;
                    if (entityout instanceof LivingEntity && !(entityout instanceof MonsterEntity) && SRPConfig.infectedAssimilation) {
                        this.check = 2;
                        this.level.broadcastEntityEvent(this, (byte) 14);
                    } else {
                        this.check = 1;
                        this.level.broadcastEntityEvent(this, (byte) 15);
                    }
                }

                ++this.timer;
                if (this.check >= 2 && this.timer > 20) {
                    if (SRPConfigSystems.useEvolution) {
                        if (SRPConfigSystems.evolutionAssimilatedDehiding > this.phaseCreated) {
                            this.transform();
                        }
                    } else {
                        this.transform();
                    }
                }
            }

            this.InfectNearby(this, SRPConfigSystems.cothAura);
        }

        if (this.check >= 3 && this.level.isClientSide) {
            this.spawnParticles(SRPEnumParticle.GSPLASH, 0, 0, 0);
        }
    }

    @Override
    public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
        super.setTarget(entitylivingbaseIn);
        this.check = 0;
        this.level.broadcastEntityEvent(this, (byte) 17);
    }

    protected void fearPlayer(LivingEntity player) {
        try {
            if (player == null) {
                return;
            }
            if (!this.canSee(player)) {
                return;
            }
            EffectInstance fear = player.getEffect(SRPPotions.FEAR_E.get());
            if (fear == null || 0 > fear.getAmplifier()) {
                player.addEffect(new EffectInstance(SRPPotions.FEAR_E.get(), 300, 0, false, false));
            }
        } catch (Exception var3) {
        }
    }

    private void transform() {
        if (this.getTarget() == null && !this.hasEffect(SRPPotions.EPEL_E.get())) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(10.0D, 3.0D, 10.0D);
            List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
            boolean flag = true;

            for (LivingEntity mob : moblist) {
                if (mob != this && !(mob instanceof EntityParasiteBase)) {
                    if (mob instanceof PlayerEntity) {
                        PlayerEntity player = (PlayerEntity) mob;
                        if (player.isCreative()) {
                            continue;
                        }
                    }

                    CompoundNBT tags = mob.getPersistentData();
                    if (!tags.contains("srpcothimmunity") || tags.getInt("srpcothimmunity") == 0) {
                        flag = false;
                        this.check = 2;
                        this.timer = 0;
                        this.level.broadcastEntityEvent(this, (byte) 14);
                        break;
                    }
                }
            }

            if (flag) {
                ++this.check;
                this.level.broadcastEntityEvent(this, (byte) 16);
                this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 3, false, false));
                SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), this.getBbWidth(), this.getBbHeight(), (byte) 1));
                if (25 > this.timer) {
                    return;
                }

                EntityType<?> hostType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.host));
                Entity created = hostType != null ? hostType.create(this.level) : null;
                if (created instanceof LivingEntity) {
                    LivingEntity entityout = (LivingEntity) created;
                    entityout.copyPosition(this);
                    this.particleStatus((byte) 7);
                    this.remove();
                    if (this.hasCustomName()) {
                        entityout.setCustomName(this.getCustomName());
                        entityout.setCustomNameVisible(this.isCustomNameVisible());
                    }

                    entityout.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
                    this.level.addFreshEntity(entityout);
                    this.level.levelEvent((PlayerEntity) null, 1026, entityout.blockPosition(), 0);
                }
            }
        } else {
            this.timer = -200;
        }
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && entityIn instanceof LivingEntity && (double) SRPConfigSystems.cothInfected > this.random.nextDouble()) {
            LivingEntity target = (LivingEntity) entityIn;
            if (!target.hasEffect(SRPPotions.COTH_E.get())) {
                if (target.hasEffect(SRPPotions.EPEL_E.get())) {
                    if (this.random.nextDouble() >= SRPConfigSystems.epelChanceCOTH) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                } else {
                    target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                }
            }
        }
        return flag;
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        this.timer = -200;
        return super.hurt(source, amount);
    }
    @Override
    public void killed(net.minecraft.world.server.ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        this.particleStatus((byte) 5);
        if (!this.level.isClientSide && this.killcount > SRPConfig.primitiveKills) {
            this.goalSelector.addGoal(3, new EntityAIInfectedSearch(this, 1.1D, this.thisMelting));
            this.killcount = 0.0D;
        }
    }
    private void InfectNearby(LivingEntity entity, int range) {
        if (SRPConfigSystems.cothAura != 0) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entity.getX(), entity.getY(), entity.getZ(), entity.getX() + 1.0D, entity.getY() + 1.0D, entity.getZ() + 1.0D)).inflate((double) range);
            for (LivingEntity mob : entity.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                if (mob != entity && !mob.hasEffect(SRPPotions.COTH_E.get())) {
                    if (mob.hasEffect(SRPPotions.EPEL_E.get())) {
                        if (mob.level.random.nextDouble() >= SRPConfigSystems.epelChanceCOTH) {
                            mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 4800, 0, false, false));
                        }
                    } else {
                        mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 4800, 0, false, false));
                    }
                }
            }
        }
    }
    public void setHost(String mobname) {
        this.host = mobname;
    }
    public String getHost() {
        return this.host;
    }
    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        Item wea = player.getItemBySlot(EquipmentSlotType.MAINHAND).getItem();
        if (wea == SRPItems.itemAssimilate.get() && this.host.length() != 0 && hand == Hand.MAIN_HAND) {
            this.level.broadcastEntityEvent(this, (byte) 16);
            this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 3, false, false));
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), this.getBbWidth(), this.getBbHeight(), (byte) 1));
            EntityType<?> hostType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.host));
            Entity created = hostType != null ? hostType.create(this.level) : null;
            if (created instanceof LivingEntity) {
                LivingEntity entityout = (LivingEntity) created;
                entityout.copyPosition(this);
                this.particleStatus((byte) 7);
                this.remove();
                if (this.hasCustomName()) {
                    entityout.setCustomName(this.getCustomName());
                    entityout.setCustomNameVisible(this.isCustomNameVisible());
                }
                entityout.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
                this.level.addFreshEntity(entityout);
                this.level.levelEvent((PlayerEntity) null, 1026, entityout.blockPosition(), 0);
            }
            return ActionResultType.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }
    public EntityPFeral getFeral() {
        return null;
    }
    protected void spawnGore() {
        int range = 2;
        double i1 = (double) MathHelper.floor(this.getY() + 0.1D);
        double l1 = this.getX();
        double i2 = this.getZ();
        for (int k2 = -1 * range; 1 * range >= k2 && SRPConfig.paraGore; ++k2) {
            for (int l2 = -1 * range; 1 * range >= l2; ++l2) {
                double i3 = l1 + (double) k2;
                double l = i2 + (double) l2;
                BlockPos blockpos = new BlockPos(i3, i1, l);
                Block block = this.level.getBlockState(blockpos).getBlock();
                Block blockDown = this.level.getBlockState(blockpos.below()).getBlock();
                if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender(this.level, blockpos.below()) && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(6) == 0) {
                    this.level.setBlockAndUpdate(blockpos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SIM_FLAT));
                }
            }
        }
        BlockPos pos = this.blockPosition();
        if (this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below()) && (this.level.getBlockState(pos).getBlock() instanceof BushBlock || this.level.getBlockState(pos).getBlock() == Blocks.AIR)) {
            this.level.setBlockAndUpdate(pos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SIM_BIG));
            EntityRemain nnn = new EntityRemain(this.level);
            nnn.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, 0.0F, 0.0F);
            ResourceLocation reg = this.getType().getRegistryName();
            if (reg != null) {
                nnn.setParasite(reg.toString());
            }
            nnn.setSkin((byte) this.getSkin());
            nnn.setGoal(20 * SRPConfig.infectedRemainValue);
            this.level.addFreshEntity(nnn);
        }
        for (int i = 0; 3 > i && SRPConfig.paraGore; ++i) {
            double d0 = (double) ((float) this.getX() + this.level.random.nextFloat());
            double d1 = (double) ((float) this.getY() + this.level.random.nextFloat());
            double d2 = (double) ((float) this.getZ() + this.level.random.nextFloat());
            double d3 = d0 - this.getX();
            double d4 = d1 - this.getY();
            double d5 = d2 - this.getZ();
            double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            d3 /= d6;
            d4 /= d6;
            d5 /= d6;
            double d7 = 0.5D / (d6 / 4.0D + 0.1D);
            d7 *= (double) (this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
            d3 *= d7;
            d4 = d4 * d7 * 2.0D;
            d5 *= d7;
            EntityGore bomb = new EntityGore(this.level);
            bomb.setType((byte) 1);
            bomb.copyPosition(this);
            bomb.setMotion(d3, d4, d5, 0.1D, 0.5D);
            this.level.addFreshEntity(bomb);
        }
    }
    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 100 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticlesGore(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }
        for (int i = 0; 20 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("parasitehost", this.host);
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("parasitehost", 8)) {
            this.setHost(compound.getString("parasitehost"));
        }
    }
    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 14) {
            this.check = 2;
        } else if (id == 15) {
            this.check = 1;
        } else if (id == 16) {
            ++this.check;
        } else if (id == 17) {
            this.check = 0;
        } else {
            super.handleEntityEvent(id);
        }
    }
}