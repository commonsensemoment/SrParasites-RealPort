package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIParasiteFollow;
import com.example.scapeandrunparasites.entity.ai.EntityAIWanderStatus;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import com.example.scapeandrunparasites.item.tool.WeaponToolRangeBase;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.EndGatewayBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.item.minecart.AbstractMinecartEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.FlyingPathNavigator;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIParasiteFollow;
import com.example.scapeandrunparasites.entity.ai.EntityAIWanderStatus;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import net.minecraft.entity.merchant.villager.VillagerEntity;

public abstract class EntityParasiteBase extends MonsterEntity {
    protected double killcount = 0.0D;
    protected boolean canD = true;
    private int waitInt;
    private boolean canWorkTask;
    private EntityParasiteBase owner;
    private EntityParasiteBase notOwner;
    public boolean canChangeVariant = false;
    private static final DataParameter<Byte> SPECIAL = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BYTE);
    private static final DataParameter<Integer> SELFE = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.INT);
    private static final DataParameter<Byte> SKIN = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BYTE);
    private static final DataParameter<Boolean> COLD_L = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BOOLEAN);
    protected int srpTicks;
    protected int lastActiveTime;
    protected int timeSinceIgnited;
    protected int fuseTime = 40;
    protected byte canModRender = 0;
    protected int attackCooldown;
    private byte madeRng = -1;
    private boolean spawnedByColo;
    protected byte type = 0;
    protected int damageCap = 1;
    protected float MiniDamage = 0.0F;
    protected float miniCap;
    protected boolean miniCapA = false;
    protected byte phaseCreated;
    protected EntityAIJumping jumpT;
    protected EntityAIWait wait;
    protected EntityAIParasiteFollow folow;
    protected EntityAIWanderStatus aiWander;
    protected int oneMindDeathValue;
    protected float foodSteal;
    private float aniticks;
    private boolean still;
    private int stillTicks;
    private int canBeStored;
    private int dodFatherID = 0;
    public boolean canSpawnSpawn;
    protected int valueEvDeath;
    protected int liquidLeap;
    protected float blockH;
    protected int BGheight;
    protected int BGrange;
    protected boolean SkillBGflag;
    private ArrayList<String> inbBlockName = new ArrayList<>();
    private ArrayList<Integer> inbBlockNumber = new ArrayList<>();
    protected int attacking;
    protected double targetX;
    protected double targetZ;
    protected float leapMotionY;
    protected double jumpSpeed;
    protected int jumpR;
    protected boolean SkillLeapFlag;

    public EntityParasiteBase(EntityType<? extends MonsterEntity> type, World worldIn) {
        super(type, worldIn);
        this.canBeStored = 0;
        this.attackCooldown = 0;
        this.canWorkTask = true;
        this.srpTicks = 0;
        this.madeRng = -1;
        this.foodSteal = 0.001F;
        this.spawnedByColo = false;
        this.SkillBGflag = false;
        this.SkillLeapFlag = false;
        this.canChangeVariant = false;
        this.oneMindDeathValue = 1;
        this.canSpawnSpawn = true;
        this.still = false;
        this.miniCap = SRPConfig.miniminiCap;
    }

    public static AttributeModifierMap.MutableAttribute createDefaultParasiteAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    @Override
    protected void registerGoals() {
        this.wait = new EntityAIWait();
        this.jumpT = new EntityAIJumping(this);
        this.folow = new EntityAIParasiteFollow(this, 1.0D, 32.0D, 2.0D, false);
        this.aiWander = new EntityAIWanderStatus(this, 1.0D, 0.001F, false);
        this.goalSelector.addGoal(0, this.wait);
        this.goalSelector.addGoal(4, this.folow);
        this.goalSelector.addGoal(5, this.aiWander);
        this.goalSelector.addGoal(5, this.jumpT);
    }

    public void setCreatedPhase(byte in) {
        this.phaseCreated = in;
    }

    public abstract int getParasiteIDRegister();

    public void applyBonuses(int colony, int node, byte phase) {
        if (!this.spawnedByColo) {
            this.phaseCreated = phase;
            this.targetSelector.addGoal(2, new EntityAINearestAttackableTargetStatus<>(this, VillagerEntity.class, true));
            this.targetSelector.addGoal(3, new EntityAINearestAttackableTargetStatus<>(this, LivingEntity.class, true));
            this.setColonyBonus(colony);
            this.setNodeBonus(node);
            this.spawnedByColo = true;
        }
    }

    protected void setColonyBonus(int totalColonyPoints) {
        if (totalColonyPoints != 0) {
            double bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraHealthPoint * SRPConfigWorld.colonyExtraHealthValue);
            ModifiableAttributeInstance healthAttr = this.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttr != null) {
                healthAttr.setBaseValue(healthAttr.getBaseValue() + healthAttr.getBaseValue() * bonus);
                this.setHealth((float) healthAttr.getBaseValue());
            }

            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraArmorPoint * SRPConfigWorld.colonyExtraArmorValue);
            ModifiableAttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
            if (armorAttr != null) {
                armorAttr.setBaseValue(armorAttr.getBaseValue() + armorAttr.getBaseValue() * bonus);
            }

            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraDamagePoint * SRPConfigWorld.colonyExtraDamageValue);
            ModifiableAttributeInstance damageAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);

            if (damageAttr != null) {
                damageAttr.setBaseValue(damageAttr.getBaseValue() + damageAttr.getBaseValue() * bonus);
            }
            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraKDResPoint * SRPConfigWorld.colonyExtraKDResValue);
            ModifiableAttributeInstance kbAttr = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kbAttr != null) {
                kbAttr.setBaseValue(kbAttr.getBaseValue() + kbAttr.getBaseValue() * bonus);
            }
            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyDamageCapPoint * SRPConfigWorld.colonyDamageCapValue);
            this.damageCap = (int) ((double) this.damageCap + (double) this.damageCap * bonus);
        }
    }
    protected void setNodeBonus(int totalPoints) {
        if (totalPoints != 0) {
            for (String i : SRPConfigWorld.potionEffectForNodes) {
                if (i == null) continue;
                String[] here = i.split(";");
                if (here.length >= 3) {
                    int level = Integer.parseInt(here[0]);
                    if (totalPoints >= level) {
                        int amp = Integer.parseInt(here[2]);
                        Effect potion = ForgeRegistries.POTIONS.getValue(new ResourceLocation(here[1]));
                        if (potion != null) {
                            this.addEffect(new EffectInstance(potion, 7777, amp));
                        }
                    }
                }
            }
        }
    }
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SPECIAL, (byte) 0);
        this.entityData.define(SELFE, -1);
        this.entityData.define(SKIN, (byte) 0);
        this.entityData.define(COLD_L, false);
    }
    public void cannotDespawn(boolean in) {
        this.canD = in;
    }
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.canD;
    }
    public void setApplyColonyB(boolean in) {
        this.spawnedByColo = in;
    }
    public boolean getApplyColonyB() {
        return this.spawnedByColo;
    }
    @Override
    public void aiStep() {
        ++this.srpTicks;
        if (!this.isNoAi()) {
            if (this.getWait() > 0) {
                int j1 = this.getWait() - 1;
                if (j1 == 0) {
                    this.setParasiteStatus(0);
                }
                this.setWait(j1);
            } else {
                super.aiStep();
            }
            if (!this.level.isClientSide) {
                int k = this.getParasiteStatus();
                if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2) {
                    if (this.getAttackCooldownAni() != 0) {
                        this.setAttackCooldownAni(this.getAttackCooldownAni() - 1);
                    }
                    if (k == 1 || k == 2) {
                        if (this.getTarget() != null) {
                            if (!this.getTarget().isAlive()) {
                                this.setTarget(null);
                                this.setParasiteStatus(0);
                            }
                        } else {
                            this.setParasiteStatus(0);
                            this.setTarget(null);
                        }
                    }
                }
                if (this.srpTicks % 15 == 0 && this.level.getBlockState(this.blockPosition()).getBlock() instanceof FlowingFluidBlock && this.getTarget() != null) {
                    ++this.liquidLeap;
                    if (this.liquidLeap > 4) {
                        this.liquidLeap = 4;
                    }
                }
                if (this.srpTicks > 20) {
                    this.srpTicks = 0;
                    if (!this.inbBlockName.isEmpty() && this.random.nextInt(50) == 0) {
                        this.spawnCyst();
                    }
                    if (this.getTarget() instanceof PlayerEntity) {
                        this.fearPlayer(this.getTarget());
                    }
                    if (SRPConfigSystems.useEvolution && this.killcount >= 0.0D) {
                        switch (this.phaseCreated) {
                            case 1:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusOne;
                                break;
                            case 2:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusTwo;
                                break;
                            case 3:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusThree;
                                break;
                            case 4:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusFour;
                                break;
                            case 5:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusFive;
                                break;
                            case 6:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusSix;
                                break;
                            case 7:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusSeven;
                                break;
                            case 8:
                                this.killcount += SRPConfigSystems.phaseKillCountPlusEight;
                                break;
                        }
                    } else if (this.level.getDifficulty() == Difficulty.HARD && this.killcount >= 0.0D) {
                        this.killcount += SRPConfig.killcountplus;
                    }
                    this.placeNidus();
                }
                if (this.liquidLeap >= 1) {
                    double h = 0.3D;
                    double str = 1.0D;
                    this.getNavigation().stop();
                    LivingEntity entitylivingbase = this.getTarget();
                    if (entitylivingbase != null) {
                        --this.liquidLeap;
                        double dd0 = entitylivingbase.getX() - this.getX();
                        double dd1 = entitylivingbase.getZ() - this.getZ();
                        float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                        if (f > 0.001F) {
                            this.setDeltaMovement(
                                    this.getDeltaMovement().x * 0.2D + (dd0 / (double) f) * str * 0.8D,
                                    h,
                                    this.getDeltaMovement().z * 0.2D + (dd1 / (double) f) * str * 0.8D
                            );
                        }
                        this.getLookControl().setLookAt(entitylivingbase.getX(), entitylivingbase.getEyeY(), entitylivingbase.getZ(), 10.0F, 40.0F);
                    }
                }
            } else if (this.srpTicks > 20) {
                this.srpTicks = 0;
            }
            if (this.getX() == this.xo && this.getZ() == this.zo) {
                ++this.stillTicks;
            } else {
                this.canBeStored = 55;
                this.stillTicks = 0;
                this.still = false;
            }
            if (this.stillTicks > 25) {
                this.still = true;
            }
            if (this.still) {
                this.aniticks += 0.0012F;
            } else {
                this.aniticks = 0.0F;
            }
            if (this.canBeStored > 0) {
                --this.canBeStored;
            }
        }
    }
    protected void fearPlayer(LivingEntity player) {
    }
    protected void placeNidus() {
    }

    public void setDodFatherID(int in) {
        this.dodFatherID = in;
    }
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.getWait() > 0) {
            int j1 = this.getWait() - 1;
            if (j1 == 0) {
                this.setParasiteStatus(0);
            }
            this.setWait(j1);
        }
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide) {
            return false;
        }
        this.canBeStored = 55;
        if (this.madeRng == -1) {
            this.madeRng = (byte) this.random.nextInt(2);
            if (this.madeRng == 0) {
                this.level.broadcastEntityEvent(this, (byte) 40);
            }
        }
        if (source == DamageSource.OUT_OF_WORLD) {
            return super.hurt(source, amount);
        }
        if (source == DamageSource.IN_WALL) {
            this.skillBreakBlocks();
        }
        if (source == DamageSource.IN_FIRE || source == DamageSource.ON_FIRE) {
            if (this.fireImmune()) {
                return false;
            }
            if (this.random.nextInt(5) == 0 && !this.hasEffect(SRPPotions.RAGE_E.get())) {
                this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 200, 1, false, false));
            }
            amount = this.getSkin() == 120 ? amount * (SRPConfig.firemultyplier - SRPConfig.firemultyplier / 2.0F) : amount * SRPConfig.firemultyplier;
        }
        if (this.notOwner != null) {
            if (this.notOwner.isAlive()) {
                if (this.hasEffect(SRPPotions.PIVOT_E.get())) {
                    EffectInstance pivotInst = this.getEffect(SRPPotions.PIVOT_E.get());
                    int amp = pivotInst != null ? pivotInst.getAmplifier() : 0;
                    this.notOwner.hurt(source, amount * (float) (amp + 1) * SRPConfigSystems.pivotDamageRHost);
                    return super.hurt(source, amount * SRPConfigSystems.pivotDamageRNotHost);
                }
                this.removeEffect(SRPPotions.PIVOT_E.get());
                this.notOwner = null;
            } else {
                this.notOwner = null;
            }
        }
        boolean flagWeak = SRPConfig.parasiteWeakToMobs.length > 0 || SRPConfig.parasiteWeakToItems.length > 0 || SRPConfig.parasiteWeakToElse.length > 0;
        boolean flagCap = this.damageCap > 1;
        String damageName = "";
        byte sourceType = 0;
        if (flagWeak || flagCap) {
            Entity attacker = source.getDirectEntity();
            if (attacker instanceof PlayerEntity) {
                ResourceLocation itemReg = ((PlayerEntity) attacker).getMainHandItem().getItem().getRegistryName();
                damageName = itemReg != null ? itemReg.toString() : "";
                sourceType = 1;
            } else if (attacker instanceof LivingEntity) {
                ResourceLocation mobReg = attacker.getType().getRegistryName();
                damageName = mobReg != null ? mobReg.toString() : "";
                sourceType = 2;
            } else {
                damageName = source.getMsgId();
                sourceType = 3;
            }
        }
        if (flagWeak) {
            String[] table = sourceType == 1 ? SRPConfig.parasiteWeakToItems : (sourceType == 2 ? SRPConfig.parasiteWeakToMobs : SRPConfig.parasiteWeakToElse);
            for (String entry : table) {
                if (entry != null) {
                    String[] here = entry.split(";");
                    if (here.length >= 2 && here[0].equals(damageName)) {
                        amount *= Float.parseFloat(here[1]);
                    }
                }
            }
        }
        if (flagCap) {
            String[] blackList = sourceType == 1 ? SRPConfig.damageCapBlackListItem : (sourceType == 2 ? SRPConfig.damageCapBlackListMob : SRPConfig.damageCapBlackListElse);
            if (ParasiteEventEntity.checkName(damageName, blackList, SRPConfig.damageCapBlackListWhite)) {
                return super.hurt(source, amount);
            }
            float damageLimit = this.getMaxHealth() / (float) this.damageCap + (this.getMaxHealth() % (float) this.damageCap) * 0.5F;
            if (amount >= damageLimit) {
                source.bypassArmor();
                if (!this.hasEffect(SRPPotions.RAGE_E.get())) {
                    this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 200, 1, false, false));
                }
            }
            return super.hurt(source, Math.min(amount, damageLimit));
        }
        if (SRPConfigSystems.useOneMind && source.getDirectEntity() instanceof LivingEntity && this.getTarget() == source.getDirectEntity()) {
            ParasiteEventEntity.alertOthers(this, this.getTarget(), this.level, 3);
        }
        return super.hurt(source, amount);
    }
    @Override
    public boolean doHurtTarget(Entity entityIn) {
        if (this.level.isClientSide) {
            return false;
        }
        this.canBeStored = 55;
        boolean isLiving = entityIn instanceof LivingEntity;
        if (isLiving) {
            this.attackEntityAsMobMinimum((LivingEntity) entityIn);
        }
        boolean flag = super.doHurtTarget(entityIn);
        if (flag) {
            if (this.getSkin() == 120) {
                SRPPotions.applyStackPotion(Effects.MOVEMENT_SLOWDOWN, (LivingEntity) entityIn, 100, 1);
            }
            if (isLiving) {
                this.setAttackCooldownAni(100);
                if (SRPConfigSystems.useOneMind) {
                    ParasiteEventEntity.alertOthers(this, (LivingEntity) entityIn, this.level, 3);
                }
            }
        }
        return flag;
    }
    public boolean attackEntityAsMobMinimum(LivingEntity target) {
        if (this.MiniDamage == 0.0F) return false;
        float currentHealth = target.getHealth();
        if (0.0F >= currentHealth || (this.miniCap >= currentHealth && this.miniCapA)) {
            return false;
        }
        if (target instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) target;
            if (player.abilities.invulnerable) return false;
            player.causeFoodExhaustion(this.foodSteal);
            ItemStack useItem = player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY;
            if (useItem.getItem() instanceof ShieldItem && player.isBlocking() && !player.getCooldowns().isOnCooldown(useItem.getItem())) {
                float disableChance = 0.25F + (float) EnchantmentHelper.getBlockEfficiency(this) * 0.05F;
                if (disableChance > this.random.nextFloat() && this.type >= 31) {
                    player.getCooldowns().addCooldown(useItem.getItem(), 100);
                    this.level.broadcastEntityEvent(player, (byte) 30);
                }
                this.blockUsingShield(target);
                return true;
            }
        }
        DamageSource source = DamageSource.mobAttack(this);
        float damage = 0.0F;
        if (target.hasEffect(SRPPotions.VIRA_E.get())) {
            EffectInstance vira = target.getEffect(SRPPotions.VIRA_E.get());
            damage = this.MiniDamage * (float) ((vira != null ? vira.getAmplifier() : 0) + 1);
        }
        damage += this.MiniDamage;
        if (target.getAbsorptionAmount() > 0.0F) {
            target.setHealth(currentHealth - damage / 2.0F);
            target.setAbsorptionAmount(Math.max(0.0F, target.getAbsorptionAmount() - damage / 2.0F));
        } else {
            target.setHealth(currentHealth - damage);
        }
        this.level.broadcastEntityEvent(target, (byte) 2);
        if (0.0F >= target.getHealth()) {
            ItemStack totem = ItemStack.EMPTY;
            for (Hand hand : Hand.values()) {
                ItemStack held = target.getItemInHand(hand);
                if (held.getItem() == Items.TOTEM_OF_UNDYING) {
                    totem = held.copy();
                    held.shrink(1);
                    break;
                }
            }
            if (!totem.isEmpty()) {
                if (target instanceof ServerPlayerEntity) {
                    ServerPlayerEntity serverPlayer = (ServerPlayerEntity) target;
                    serverPlayer.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING));
                    CriteriaTriggers.USED_TOTEM.trigger(serverPlayer, totem);
                }
                target.setHealth(1.0F);
                target.removeAllEffects();
                target.addEffect(new EffectInstance(Effects.REGENERATION, 900, 1));
                target.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
                target.level.broadcastEntityEvent(target, (byte) 35);
            } else {
                target.die(source);
                ++this.killcount;
            }
        }
        return true;
    }
    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        if (this.killcount >= 0.0D) {
            if (this.getSkin() != 120 || this.random.nextInt(3) == 0) {
                ++this.killcount;
            }
        }
        if (SRPConfigSystems.useEvolution) {
            int dimId = SRPSaveData.getDimId(this.level);
            if (this.hasEffect(SRPPotions.PIVOT_E.get())) {
                EffectInstance pivot = this.getEffect(SRPPotions.PIVOT_E.get());
                int amp = pivot != null ? pivot.getAmplifier() : 0;
                SRPSaveData.get(this.level).setTotalKills(dimId, SRPConfigSystems.valueKill * SRPConfigSystems.pivotPointMultiplier * (amp + 1), true, this.level, true);
            } else {
                SRPSaveData.get(this.level).setTotalKills(dimId, SRPConfigSystems.valueKill, true, this.level, true);
            }
        }
        if (entityLivingIn.hasEffect(SRPPotions.COTH_E.get()) && SRPConfigSystems.cothConvert > this.random.nextDouble()) {
            ParasiteEventEntity.convertEntity(entityLivingIn, entityLivingIn.getPersistentData(), true, SRPConfigSystems.COTHVictimParasite);
        }
        this.addEffect(new EffectInstance(Effects.REGENERATION, 80, 0, false, false));
        this.setWait(10);
    }
    @Override
    public boolean canBeAffected(EffectInstance potioneffectIn) {
        Effect potion = potioneffectIn.getEffect();
        if (potion == Effects.POISON
                || potion == SRPPotions.COTH_E.get()
                || potion == SRPPotions.VIRA_E.get()
                || potion == SRPPotions.CORRO_E.get()
                || potion == SRPPotions.DLER_E.get()) {
            return false;
        }
        return super.canBeAffected(potioneffectIn);
    }
    @Override
    public boolean startRiding(Entity entityIn, boolean force) {
        if (entityIn instanceof BoatEntity || entityIn instanceof AbstractMinecartEntity) {
            return false;
        }
        return super.startRiding(entityIn, force);
    }
    @Override
    public boolean canAttackType(EntityType<?> typeIn) {
        if (typeIn == EntityType.PLAYER) return true;
        ResourceLocation id = typeIn.getRegistryName();
        if (id == null) return true;
        String name = id.toString();
        if (name.contains("srparasites")) return false;
        return !SRPConfig.mobAttackingFull || !ParasiteEventEntity.checkName(name, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
    }
    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.UNDEAD;
    }
    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        if (!this.level.isClientSide) {
            Item wea = player.getMainHandItem().getItem();
            if (wea == SRPItems.itemEvolve.get()) {
                this.killcount += 3.0E9D;
                return ActionResultType.SUCCESS;
            } else if (wea == SRPItems.itemDevolve.get()) {
                this.canChangeVariant = true;
                this.die(DamageSource.GENERIC);
                this.remove();
                return ActionResultType.SUCCESS;
            } else if (wea == SRPItems.itemVariant.get() && this.level instanceof IServerWorld) {
                this.canChangeVariant = true;
                this.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(this.blockPosition()), SpawnReason.SPAWN_EGG, null, null);
                this.canChangeVariant = false;
                return ActionResultType.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }
    public int canBeStored() { return this.canBeStored; }
    public int getSelfeState() { return this.entityData.get(SELFE); }
    public void setSelfeState(int state) { this.entityData.set(SELFE, state); }
    public float getMiniDamage() { return this.MiniDamage; }
    public int getLLeap() { return this.liquidLeap; }
    public void setWorkTask(boolean in) { this.canWorkTask = in; }
    public boolean shouldWorkTask() { return this.canWorkTask; }
    public void setParasiteToFollow(@Nullable EntityParasiteBase in) {
        this.owner = in;
    }
    @Nullable
    public EntityParasiteBase getParasiteFollowing() {
        if (this.owner != null) {
            if (this.owner.isAlive()) return this.owner;
            this.setParasiteToFollow(null);
        }
        return null;
    }
    public void SetRooter(@Nullable EntityParasiteBase in) {
        this.notOwner = in;
    }
    @Nullable
    public EntityParasiteBase getRooter() {
        if (this.notOwner != null) {
            if (this.notOwner.isAlive()) return this.notOwner;
            this.SetRooter(null);
        }
        return null;
    }
    public byte getParasiteStatus() { return this.entityData.get(SPECIAL); }
    public void setParasiteStatus(int state) { this.entityData.set(SPECIAL, (byte) state); }
    public void setWait(int in) { this.waitInt = in; }
    public int getWait() { return this.waitInt; }
    public void resetIdleTime() { this.noActionTime = 0; }
    public byte getPhaseCreated() { return this.phaseCreated; }
    public int getSkin() { return this.entityData.get(SKIN).intValue(); }
    public boolean getColdL() { return this.entityData.get(COLD_L); }
    public void setSkin(int texture) {
        if (this.getSkin() == 120) {
            if (!this.canChangeVariant) return;
            if (this.random.nextInt(3) == 0) return;
        }
        this.entityData.set(SKIN, (byte) texture);
    }
    public int getCCDeathValue() { return this.oneMindDeathValue; }
    public void setAttackCooldownAni(int i) { this.attackCooldown = i; }
    public int getAttackCooldownAni() { return this.attackCooldown; }
    public void setKillC(double i) { this.killcount = i; }
    public double getKillC() { return this.killcount; }
    public byte getParasiteType() { return this.type; }
    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (!this.level.isClientSide) {
            this.spawnCyst();
            ParasiteEventEntity.spawnBeckon(this.level, cause, this);
            ParasiteEventEntity.leaveScent(this.level, cause, this);
            if (SRPConfigSystems.useEvolution && !this.hasEffect(SRPPotions.DEBAR_E.get())) {
                SRPSaveData.get(this.level).setTotalKills(SRPSaveData.getDimId(this.level), -this.valueEvDeath, true, this.level, false);
            }
            if (cause.getDirectEntity() instanceof PlayerEntity) {
                this.checkWeapon((PlayerEntity) cause.getDirectEntity());
            }
        }
    }
    private void checkWeapon(PlayerEntity playerIn) {
        if (SRPConfigSystems.useScent) {
            Item ga = playerIn.getMainHandItem().getItem();
            if ((ga instanceof WeaponToolMeleeBase || ga instanceof WeaponToolRangeBase) && this.random.nextInt(10) == 0) {
                playerIn.addEffect(new EffectInstance(SRPPotions.PREY_E.get(), 600, 0, false, false));
            }
        }
    }
    @Override
    protected void tickDeath() {
        if (this.canModRender == 1) {
            if (this.madeRng == 0) {
                this.setSelfeState(1);
                this.setParasiteStatus(6);
                this.dyingBurst(true, 1);
            } else {
                this.onDeathUpdateOG();
            }
        } else if (this.canModRender == 2) {
            if (this.madeRng == 0) {
                this.selfExplode();
                this.OnDeathHelper();
            } else {
                this.onDeathUpdateOG();
            }
        } else {
            this.onDeathUpdateOG();
        }
    }
    protected void onDeathUpdateOG() {
        ++this.deathTime;
        if (this.deathTime == 20) {
            if (!this.level.isClientSide && (this.lastHurtByPlayerTime > 0 || this.isAlwaysExperienceDropper()) && !this.hasEffect(SRPPotions.DEBAR_E.get())) {
                boolean allowXp = !SRPConfigSystems.useEvolution
                        || SRPConfigSystems.evolutionPArasitesWithoutXP > SRPSaveData.get(this.level).getEvolutionPhase(SRPSaveData.getDimId(this.level));
                if (allowXp) {
                    int i = this.getExperienceReward(this.lastHurtByPlayer);
                    i = ForgeEventFactory.getExperienceDrop(this, this.lastHurtByPlayer, i);
                    while (i > 0) {
                        int j = ExperienceOrbEntity.getExperienceValue(i);
                        i -= j;
                        this.level.addFreshEntity(new ExperienceOrbEntity(this.level, this.getX(), this.getY(), this.getZ(), j));
                    }
                }
            }
            this.remove();
            if (this.level.isClientSide) {
                for (int k = 0; 20 > k; ++k) {
                    this.spawnParticles(ParticleTypes.POOF);
                }
            }
        }
    }
    protected void dyingBurst(boolean fromDeath, int value) {
        int i = this.getSelfeState();
        this.timeSinceIgnited += i * value;
        if (0 > this.timeSinceIgnited) {
            this.timeSinceIgnited = 0;
        }
        if (this.timeSinceIgnited >= this.fuseTime) {
            this.timeSinceIgnited = this.fuseTime;
            this.selfExplode();
            if (fromDeath) {
                this.OnDeathHelper();
            }
        }
    }
    public void OnDeathHelper() {
        if (!this.level.isClientSide && (this.lastHurtByPlayerTime > 0 || this.isAlwaysExperienceDropper())) {
            int i = this.getExperienceReward(this.lastHurtByPlayer);
            i = ForgeEventFactory.getExperienceDrop(this, this.lastHurtByPlayer, i);
            while (i > 0) {
                int j = ExperienceOrbEntity.getExperienceValue(i);
                i -= j;
                this.level.addFreshEntity(new ExperienceOrbEntity(this.level, this.getX(), this.getY(), this.getZ(), j));
            }
        }
    }
    protected void selfExplode() {
        if (this.level.isClientSide) {
            this.spawnEffectsGore();
        } else {
            this.spawnGore();
            this.playSound(SRPSounds.MOBEXPLOTION.get(), 1.0F, 1.0F);
            this.dead = true;
            this.remove();
        }
    }
    protected void spawnGore() {
    }
    public boolean checkSpawnRules(IServerWorld worldIn, SpawnReason spawnReasonIn) {
        if (this.level.getDifficulty() == Difficulty.PEACEFUL) return false;
        if (SRPConfig.spawnDays > (int) this.level.getGameTime()) return false;
        boolean ignoreSun = SRPConfigSystems.useEvolution
                ? this.phaseCreated >= SRPConfigSystems.evolutionSpawningIgnoreSunlight
                : SRPConfig.ignoreL;
        return ignoreSun ? this.isValidLightLevelTwo() : this.isValidLightLevelOne();
    }
    @Override
    public void checkDespawn() {
        Event.Result result;
        if (this.isPersistenceRequired()) {
            this.noActionTime = 0;
        } else if ((this.noActionTime & 31) == 31 && (result = ForgeEventFactory.canEntityDespawn(this)) != Event.Result.DEFAULT) {
            if (result == Event.Result.DENY) {
                this.noActionTime = 0;
            } else {
                this.spawnCyst();
                this.storeBefDes();
                this.remove();
            }
        } else {
            PlayerEntity entity = this.level.getNearestPlayer(this, -1.0D);
            if (entity != null) {
                double d3 = entity.distanceToSqr(this);
                if (this.removeWhenFarAway(d3) && d3 > 16384.0D) {
                    this.spawnCyst();
                    this.storeBefDes();
                    this.remove();
                }
                if (this.noActionTime > 600 && this.random.nextInt(800) == 0 && d3 > 1024.0D && this.removeWhenFarAway(d3)) {
                    this.spawnCyst();
                    this.storeBefDes();
                    this.remove();
                } else if (1024.0D > d3) {
                    this.noActionTime = 0;
                }
            }
        }
    }
    protected void storeBefDes() {
        if (!this.level.isClientSide && this.dodFatherID != 0) {
            Entity parent = this.level.getEntity(this.dodFatherID);
            if (parent instanceof EntityPDispatcher) {
                ((EntityPDispatcher) parent).storeParasite(this);
            }
        }
    }
    protected boolean isValidLightLevelOne() {
        BlockPos blockpos = new BlockPos(this.getX(), this.getBoundingBox().minY, this.getZ());
        if (this.level.getBrightness(LightType.SKY, blockpos) > this.random.nextInt(32)) {
            return false;
        }
        int i = this.level.getMaxLocalRawBrightness(blockpos);
        return i <= this.random.nextInt(8) && this.getWalkTargetValue(blockpos) >= 0.0F;
    }
    protected boolean isValidLightLevelTwo() {
        BlockPos blockpos = new BlockPos(this.getX(), this.getBoundingBox().minY, this.getZ());
        int light = this.level.getBrightness(LightType.BLOCK, blockpos);
        if (light <= this.random.nextInt(1000) && light <= 7) {
            return this.random.nextInt(8) == 0;
        }
        return false;
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
        if (SRPConfigSystems.useEvolution) {
            this.phaseCreated = SRPSaveData.get(this.level).getEvolutionPhase(SRPSaveData.getDimId(this.level));
            if (this.phaseCreated >= SRPConfigSystems.evolutionParasiteStatIncrease) {
                double mult = 1.0F + SRPConfigSystems.evolutionParasiteStatIncreaseValue;
                ModifiableAttributeInstance hp = this.getAttribute(Attributes.MAX_HEALTH);
                if (hp != null) {
                    hp.setBaseValue(hp.getBaseValue() * mult);
                    this.setHealth((float) hp.getBaseValue());
                }
                ModifiableAttributeInstance armor = this.getAttribute(Attributes.ARMOR);
                if (armor != null) armor.setBaseValue(armor.getBaseValue() * mult);
                ModifiableAttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
                if (dmg != null) dmg.setBaseValue(dmg.getBaseValue() * mult);
            }
        }
        return floo;
    }
    protected boolean applyColdBiome() {
        Biome c = this.level.getBiome(this.blockPosition());
        if (0.15F > c.getTemperature(this.blockPosition()) || this.canChangeVariant) {
            this.setSkin(120);
            ModifiableAttributeInstance spd = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (spd != null) spd.setBaseValue(spd.getBaseValue() * 0.6D);
            ModifiableAttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (dmg != null) dmg.setBaseValue(dmg.getBaseValue() * 1.4D);
            ModifiableAttributeInstance flw = this.getAttribute(Attributes.FOLLOW_RANGE);
            if (flw != null) flw.setBaseValue(flw.getBaseValue() * 1.3D);
            return true;
        }
        return false;
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("parasitetype", this.getSkin());
        compound.putBoolean("parasitedespawn", this.canD);
        compound.putFloat("parasitekills", (float) this.getKillC());
        compound.putBoolean("parasitecolob", this.getApplyColonyB());
        compound.putBoolean("parasitecoldl", this.entityData.get(COLD_L));
        compound.putByte("phasecreat", this.phaseCreated);
        if (this.inbBlockName.size() == this.inbBlockNumber.size()) {
            ListNBT allResS = new ListNBT();
            ListNBT allResI = new ListNBT();
            for (int i = 0; i < this.inbBlockName.size(); ++i) {
                CompoundNBT resT = new CompoundNBT();
                resT.putString("blocks" + i, this.inbBlockName.get(i));
                allResS.add(resT);
                CompoundNBT resU = new CompoundNBT();
                resU.putInt("blocki" + i, this.inbBlockNumber.get(i));
                allResI.add(resU);
            }
            compound.put("srpinvblocksname", allResS);
            compound.put("srpinvblocksnumber", allResI);
        }
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("parasitetype")) this.setSkin(compound.getInt("parasitetype"));
        if (compound.contains("parasitedespawn")) this.cannotDespawn(compound.getBoolean("parasitedespawn"));
        if (compound.contains("parasitekills")) this.setKillC(compound.getFloat("parasitekills"));
        if (compound.contains("parasitecolob")) this.setApplyColonyB(compound.getBoolean("parasitecolob"));
        if (compound.contains("parasitecoldl")) this.entityData.set(COLD_L, compound.getBoolean("parasitecoldl"));
        if (compound.contains("phasecreat")) this.phaseCreated = compound.getByte("phasecreat");
        if (compound.contains("srpinvblocksname")) {
            ListNBT allResS = compound.getList("srpinvblocksname", 10);
            ListNBT allResI = compound.getList("srpinvblocksnumber", 10);
            if (allResS.size() == allResI.size()) {
                for (int i = 0; i < allResS.size(); ++i) {
                    this.inbBlockName.add(i, allResS.getCompound(i).getString("blocks" + i));
                    this.inbBlockNumber.add(i, allResI.getCompound(i).getInt("blocki" + i));
                }
            }
        }
    }
    public void particleStatus(byte id) {
        this.level.broadcastEntityEvent(this, id);
    }
    @OnlyIn(Dist.CLIENT)
    protected void spawnEffectsGore() {
    }
    @Override
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        switch (id) {
            case 5:
                for (int i = 0; i <= 10; ++i) this.spawnParticles(ParticleTypes.HAPPY_VILLAGER);
                break;
            case 6:
            case 11:
            case 12:
                for (int i = 0; i <= 10; ++i) this.spawnParticles(ParticleTypes.POOF);
                break;
            case 7:
                for (int i = 0; i <= 10; ++i) this.spawnParticles(ParticleTypes.EXPLOSION);
                break;
            case 8:
            case 13:
                for (int i = 0; i <= 10; ++i) this.spawnParticles(ParticleTypes.ITEM_SLIME);
                break;
            case 10:
                for (int i = 0; i <= 40; ++i) this.spawnParticles(ParticleTypes.ENCHANTED_HIT);
                break;
            case 40:
                this.madeRng = 0;
                break;
            case 43:
                BlockState state = this.level.getBlockState(this.blockPosition().below());
                for (int i = 0; i <= 10; ++i) {
                    this.level.addParticle(new BlockParticleData(ParticleTypes.BLOCK, state),
                            this.getRandomX(1.0D), this.getY(), this.getRandomZ(1.0D),
                            this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
                }
                break;
            default:
                super.handleEntityEvent(id);
                break;
        }
    }
    @OnlyIn(Dist.CLIENT)
    public void spawnParticles(IParticleData particleType) {
        this.level.addParticle(particleType,
                this.getRandomX(1.0D),
                this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()),
                this.getRandomZ(1.0D),
                this.random.nextGaussian() * 0.02D,
                this.random.nextGaussian() * 0.02D,
                this.random.nextGaussian() * 0.02D);
    }

    public void spawnParticles(SRPEnumParticle particle, int r, int g, int b) {
        if (this.level.isClientSide) {
            double d0 = this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            double d1 = this.getY() + this.random.nextDouble() * (double) this.getBbHeight();
            double d2 = this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            ParticleSpawner.spawnParticle(particle, d0, d1, d2, 0.0D, 0.0D, 0.0D, r, g, b);
        }
    }

    public void spawnParticlesGoreBox(SRPEnumParticle particle, int r, int g, int b, double speed, double yOffset) {
        if (this.level.isClientSide) {
            double d0 = this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            double d1 = this.getY() + this.random.nextDouble() * (double) this.getBbHeight() + yOffset;
            double d2 = this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            double vx = (this.random.nextDouble() - 0.5D) * speed;
            double vy = this.random.nextDouble() * speed;
            double vz = (this.random.nextDouble() - 0.5D) * speed;
            ParticleSpawner.spawnParticle(particle, d0, d1, d2, vx, vy, vz, r, g, b);
        }
    }

    public void spawnParticlesGore(SRPEnumParticle particle, int r, int g, int b) {
        if (this.level.isClientSide) {
            double d0 = this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth();
            double d1 = this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight());
            double d2 = this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth();
            double vx = this.random.nextGaussian() * 0.02D;
            double vy = this.random.nextGaussian() * 0.02D;
            double vz = this.random.nextGaussian() * 0.02D;
            ParticleSpawner.spawnParticle(particle, d0, d1, d2, vx, vy, vz, r, g, b);
        }
    }

    public void spawnParticlesGore(SRPEnumParticle particle, int r, int g, int b, double speed, double yOffset) {
        this.spawnParticlesGoreBox(particle, r, g, b, speed, yOffset);
    }

    public void spawnParticlesGoreMouth(SRPEnumParticle particle, int r, int g, int b, double speed, double yOffset) {
        this.spawnParticlesGoreBox(particle, r, g, b, speed, yOffset);
    }

    public void spawnParticles(SRPEnumParticle particle, int r, int g, int b, double x, double y, double z, double vx, double vy, double vz) {
        if (this.level.isClientSide) {
            ParticleSpawner.spawnParticle(particle, x, y, z, vx, vy, vz, r, g, b);
        }
    }
    @OnlyIn(Dist.CLIENT)
    public float getSelfeFlashIntensity(float partialTicks) {
        return ((float) this.lastActiveTime + (float) (this.timeSinceIgnited - this.lastActiveTime) * partialTicks) / (float) (this.fuseTime - 2);
    }
    @OnlyIn(Dist.CLIENT)
    public boolean isSwingingArms() { return false; }
    @OnlyIn(Dist.CLIENT)
    public float getscale(float partialTicks) { return 0.0F; }
    @OnlyIn(Dist.CLIENT)
    public boolean getStillAni() { return this.still; }
    @OnlyIn(Dist.CLIENT)
    public float getAniTick() { return this.aniticks; }
    public void doSpecialSkill(byte id) {
        switch (id) {
            case 13: this.skillBreakBlocks(); break;
            case 14: this.skillLeap(); break;
            default: break;
        }
    }
    public boolean getFinished(byte attID) {
        switch (attID) {
            case 13: return this.SkillBGflag;
            case 14: return this.SkillLeapFlag;
            default: return false;
        }
    }
    public void setFinished(byte attID, boolean in) {
        switch (attID) {
            case 13: this.SkillBGflag = in; break;
            case 14: this.SkillLeapFlag = in; break;
            default: break;
        }
    }
    public void setSkillBreakBlocksValues(float hardness, int heightIn, int rangeIn) {
        this.blockH = hardness;
        this.BGheight = heightIn;
        this.BGrange = rangeIn;
    }
    public float getBlockH() {
        if (this.getSkin() == 120) return this.blockH * 1.5F;
        return this.getSkin() == 7 ? this.blockH * 2.0F : this.blockH;
    }
    public void skillBreakBlocks() {
        if (this.dead || this.getBlockH() == 0.0F) return;
        if (!ForgeEventFactory.getMobGriefingEvent(this.level, this)) return;
        int baseY = MathHelper.floor(this.getY() + 0.1D);
        double baseX = this.getX();
        double baseZ = this.getZ();
        int rangeBackup = this.BGrange;
        int offsetT = 0;
        if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            if (9.0D > target.distanceToSqr(this.getX(), target.getY(), this.getZ())) {
                if (-1.0D > target.getY() - this.getY()) {
                    offsetT -= 2;
                    if (!this.onGround) --offsetT;
                } else if (target.getY() - this.getY() > 2.0D) {
                    ++offsetT;
                    this.BGrange = 0;
                }
            }
        }
        for (int dx = -this.BGrange; dx <= this.BGrange; ++dx) {
            for (int dz = -this.BGrange; dz <= this.BGrange; ++dz) {
                for (int dy = 1 + offsetT; dy <= this.BGheight + offsetT; ++dy) {
                    BlockPos blockpos = new BlockPos(baseX + dx, baseY + dy, baseZ + dz);
                    BlockState blockstate = this.level.getBlockState(blockpos);
                    Block block = blockstate.getBlock();
                    float bHard = blockstate.getDestroySpeed(this.level, blockpos);
                    if (bHard <= this.getBlockH() && bHard > 0.0F
                            && block != SRPBlocks.BiomeHeart.get()
                            && block != SRPBlocks.ColonyHeart.get()
                            && block != SRPBlocks.ParasiteRubbleDense.get()
                            && block != SRPBlocks.ParasiteCanisterActive.get()
                            && block != SRPBlocks.dodN.get()
                            && !(block instanceof FlowingFluidBlock)
                            && !(block instanceof NetherPortalBlock)
                            && !(block instanceof EndGatewayBlock)
                            && !(block instanceof EndPortalFrameBlock)
                            && blockstate.getMaterial() != Material.BARRIER) {
                        ResourceLocation reg = block.getRegistryName();
                        String name = reg != null ? reg.toString() : "";
                        if (!this.blockException(name) && !blockstate.isAir()
                                && blockstate.canEntityDestroy(this.level, blockpos, this)
                                && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, blockstate)) {
                            if (!SRPConfig.cystActive) {
                                this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                            } else {
                                this.destroyBlockPos(blockpos, false);
                                if (SRPConfig.doTileDrops) {
                                    this.addToBlockInv(name + ";0");
                                }
                            }
                        }
                    }
                }
            }
        }
        this.BGrange = rangeBackup;
        this.SkillBGflag = true;
    }
    protected boolean destroyBlockPos(BlockPos pos, boolean dropBlock) {
        BlockState blockstate = this.level.getBlockState(pos);
        if (blockstate.isAir()) return false;
        if (SRPConfig.blockParticleChance > this.random.nextDouble()) {
            this.level.levelEvent(2001, pos, Block.getId(blockstate));
        }
        if (SRPConfig.blockSoundChance > this.random.nextDouble()) {
            SoundType soundtype = blockstate.getSoundType(this.level, pos, null);
            this.level.playSound(null, pos, soundtype.getBreakSound(), SoundCategory.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
        }
        return this.level.destroyBlock(pos, dropBlock && SRPConfig.blockDropChance > this.random.nextDouble());
    }
    protected boolean blockException(String name) {
        return ParasiteEventEntity.checkName(name, SRPConfig.parasiteGriefingBlackList, SRPConfig.parasiteGriefingWhite);
    }
    public void addToBlockInv(String name) {
        for (int i = 0; i < this.inbBlockName.size(); ++i) {
            if (this.inbBlockName.get(i).equals(name) && this.inbBlockNumber.get(i) <= 64) {
                this.inbBlockNumber.set(i, this.inbBlockNumber.get(i) + 1);
                return;
            }
        }
        if (this.inbBlockName.size() >= 22) {
            this.spawnCyst();
        }
        this.inbBlockName.add(name);
        this.inbBlockNumber.add(1);
    }
    protected void spawnCyst() {
        if (!this.level.isClientSide && !this.inbBlockName.isEmpty()) {
            EntityGore gore = new EntityGore(this.level, this.getX(), this.getY() + 0.5D, this.getZ(), this, 0.0F);
            gore.setType((byte) 10);
            gore.inbBlockName.addAll(this.inbBlockName);
            gore.inbBlockNumber.addAll(this.inbBlockNumber);
            this.level.addFreshEntity(gore);
        }
        this.inbBlockName.clear();
        this.inbBlockNumber.clear();
    }
    public void setskillLeapValues(float leapY, double leapSpeed, int jumpRad) {
        this.leapMotionY = leapY;
        this.jumpSpeed = leapSpeed;
        this.jumpR = jumpRad;
    }
    protected void skillLeap() {
        if (this.leapMotionY == 0.0F) return;
        if (this.getTarget() != null && this.shouldWorkTask() && !this.hasEffect(Effects.MOVEMENT_SLOWDOWN) && this.getParasiteStatus() <= 2) {
            LivingEntity entitylivingbase = this.getTarget();
            if (this.attacking == 0) {
                ++this.attacking;
                this.targetX = entitylivingbase.getX();
                this.targetZ = entitylivingbase.getZ();
            }
        }
        if (this.attacking >= 1) {
            ++this.attacking;
            this.skillBreakBlocks();
            if (this.attacking == 2 && this.onGround) {
                this.setParasiteStatus(10);
                this.getNavigation().stop();
                double d0 = this.targetX - this.getX();
                double d1 = this.targetZ - this.getZ();
                double f = MathHelper.sqrt(d0 * d0 + d1 * d1);
                if (f > 0.001D) {
                    this.setDeltaMovement(
                            this.getDeltaMovement().x * 0.3D + (d0 / f) * this.jumpSpeed * 0.9D,
                            this.leapMotionY,
                            this.getDeltaMovement().z * 0.3D + (d1 / f) * this.jumpSpeed * 0.9D
                    );
                }
            }
            if (this.attacking > 2 && this.onGround) {
                if (this.jumpR != 0) {
                    AxisAlignedBB box = this.getBoundingBox().inflate(this.jumpR, 2.0D, this.jumpR);
                    for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, box)) {
                        if (mob != this && !(mob instanceof EntityParasiteBase)) {
                            mob.knockback(2.5F, this.getX() - mob.getX(), this.getZ() - mob.getZ());
                            this.doHurtTarget(mob);
                        }
                    }
                }
                this.setParasiteStatus(0);
                this.attacking = 0;
                if (this.type >= 31 && this.getBbHeight() > 2.0F) {
                    this.playSound(SRPSounds.HITGROUND.get(), 15.0F, 1.0F);
                }
                this.SkillLeapFlag = true;
            }
        }
    }
    class EntityAIWait extends Goal {
        public EntityAIWait() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }
        @Override
        public boolean canUse() {
            return EntityParasiteBase.this.getWait() > 0;
        }
    }
    public static class EntityAIJumping extends Goal {
        private final MobEntity parent;
        private int secs;
        public EntityAIJumping(MobEntity parentIn) {
            this.parent = parentIn;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP));
            if (parentIn.getNavigation() instanceof GroundPathNavigator) {
                ((GroundPathNavigator) parentIn.getNavigation()).setCanOpenDoors(true);
            } else if (parentIn.getNavigation() instanceof FlyingPathNavigator) {
                ((FlyingPathNavigator) parentIn.getNavigation()).setCanOpenDoors(true);
            }
        }
        @Override
        public boolean canUse() {
            ++this.secs;
            if (10 > this.secs) return false;
            this.secs = 0;
            LivingEntity target = this.parent.getTarget();
            if (target == null) return false;
            if (4.0D > target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ())
                    && target.getY() - (this.parent.getY() + (double) this.parent.getEyeHeight()) > 1.0D
                    && this.parent.isOnGround()) {
                this.parent.getNavigation().stop();
                double dd0 = target.getX() - this.parent.getX();
                double dd1 = target.getZ() - this.parent.getZ();
                float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                if (f > 0.001F) {
                    this.parent.setDeltaMovement(
                            this.parent.getDeltaMovement().x * 0.2D + (dd0 / (double) f) * 0.5D * 0.8D,
                            0.2D + (double) this.parent.getBbHeight() * 0.15D,
                            this.parent.getDeltaMovement().z * 0.2D + (dd1 / (double) f) * 0.5D * 0.8D
                    );
                }
            }
            return false;
        }
        @Override
        public void tick() {
            if (0.8F > this.parent.getRandom().nextFloat()) {
                this.parent.getJumpControl().jump();
            }
        }
    }
}