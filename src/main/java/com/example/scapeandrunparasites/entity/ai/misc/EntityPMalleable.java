package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.CooldownTracker;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public abstract class EntityPMalleable extends EntityParasiteBase {
    private static final DataParameter<Byte> HIT = EntityDataManager.defineId(EntityPMalleable.class, DataSerializers.BYTE);
    private ArrayList<String> resistanceS = new ArrayList<>();
    private ArrayList<Integer> resistanceI = new ArrayList<>();
    protected int newDamageCooldown = 0;
    protected float pointReduction = 0.1F;
    protected int pointCap = 10;
    protected int DamageTypeCap = 5;
    protected double chanceLearn = 0.5D;
    protected double chanceLearnFire = 0.0D;
    private int onFireA;
    private int onProj;
    protected float adaptationCap = 1.0F;
    protected float regen = 0.0F;
    protected int regenEff = 1;
    protected int regenUse = 1;
    private int lastTimeDama;
    private int stun;
    public boolean colonySpawned;
    protected int fuseOrb;
    protected int orbStartTimer;
    protected int orbItemCool;
    private int orbVersionCooldown;
    protected double foodRott = 0.0D;
    protected int foodRootNumber = 1;
    private int limitOrb;
    protected int borderOrb;
    private boolean skillOrb;

    public EntityPMalleable(EntityType<? extends MonsterEntity> type, World worldIn) {
        super(type, worldIn);
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (!this.level.isClientSide) {
            ParasiteEventEntity.checkColony(this.level, cause, this);
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HIT, (byte) 0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide) {
            if (this.srpTicks == 10) {
                if (this.hasEffect(SRPPotions.RES_E.get())) {
                    this.removeAllResistance(1);
                }
                if (this.orbVersionCooldown > 0) {
                    --this.orbVersionCooldown;
                }
            }

            if (this.onFireA > 0) --this.onFireA;
            if (this.onProj > 0) --this.onProj;
            if (this.newDamageCooldown > 0) --this.newDamageCooldown;

            if (this.lastTimeDama > 0) {
                --this.lastTimeDama;
            } else if (!this.dead && this.getHealth() > 0.0F && this.regen > 0.0F && this.killcount > 1.0D && this.getMaxHealth() > this.getHealth()) {
                this.setHealth(this.getHealth() + this.regen);
                --this.regenUse;
                if (this.regenUse <= 0) {
                    --this.killcount;
                    this.regenUse = this.regenEff;
                }
            }

            if (this.stun >= 0) {
                --this.stun;
                if (0 > this.stun && this.getParasiteStatus() == 25) {
                    this.setParasiteStatus(0);
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide) return false;

        this.entityData.set(HIT, (byte) 0);
        if (SRPConfigSystems.useOneMind && source.getEntity() instanceof LivingEntity
                && ParasiteEventEntity.alertOthers(this, (LivingEntity) source.getEntity(), this.level, 3)) {
            this.addEffect(new EffectInstance(SRPPotions.SENS_E.get(), 300, 3, false, false));
        }

        if (source != DamageSource.OUT_OF_WORLD && source != DamageSource.IN_WALL) {
            if ((source == DamageSource.IN_FIRE || source == DamageSource.ON_FIRE) && this.chanceLearnFire > this.random.nextDouble()) {
                this.onFireA = SRPConfig.fireTickWindow;
            }

            float times;
            Entity direct = source.getDirectEntity();
            Entity attacker = source.getEntity();

            if (direct instanceof LivingEntity) {
                if (direct instanceof PlayerEntity) {
                    ResourceLocation itemReg = ((PlayerEntity) direct).getMainHandItem().getItem().getRegistryName();
                    times = (float) this.hasResistance(itemReg != null ? itemReg.toString() : "", (byte) 1);
                } else {
                    ResourceLocation mobReg = direct.getType().getRegistryName();
                    times = mobReg == null
                            ? (float) this.hasResistance(source.getMsgId(), (byte) 2)
                            : (float) this.hasResistance(mobReg.toString(), (byte) 0);
                }
            } else if (attacker instanceof LivingEntity) {
                if (attacker instanceof PlayerEntity) {
                    ResourceLocation itemReg = ((PlayerEntity) attacker).getMainHandItem().getItem().getRegistryName();
                    times = (float) this.hasResistance(itemReg != null ? itemReg.toString() : "", (byte) 1);
                } else {
                    ResourceLocation mobReg = attacker.getType().getRegistryName();
                    times = mobReg == null
                            ? (float) this.hasResistance(source.getMsgId(), (byte) 2)
                            : (float) this.hasResistance(mobReg.toString(), (byte) 0);
                }
            } else {
                times = (float) this.hasResistance(source.getMsgId(), (byte) 2);
            }

            float bonus = times * this.pointReduction * amount;
            amount = Math.max(amount - bonus * this.adaptationCap, 0.0F);
            if (bonus != 0.0F && amount != 0.0F) {
                this.particleStatus((byte) 9);
                this.particleStatus((byte) 9);
            }
            if (amount == 0.0F) {
                this.particleStatus((byte) 9);
                this.particleStatus((byte) 9);
            }

            this.outOfRange(source);
            boolean flag = super.hurt(source, amount);
            if (flag) {
                this.lastTimeDama = SRPConfig.regenTimer;
                switch (this.getHitStatus()) {
                    case 1:
                        this.playSound(SRPSounds.ADAPTATION_P.get(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                        return true;
                    case 2:
                        this.playSound(SRPSounds.ADAPTATION_F.get(), this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                        return true;
                }
            }
            return flag;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        if (this.level.isClientSide) {
            return ActionResultType.SUCCESS;
        }
        Item wea = player.getMainHandItem().getItem();
        if (wea != SRPItems.itembase.get()) {
            return super.mobInteract(player, hand);
        }
        ResourceLocation id = this.getType().getRegistryName();
        StringBuilder out = new StringBuilder("Current adaptation for ")
                .append(id != null ? id.toString() : "parasite")
                .append(" (Damage type, points): ");
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            out.append("[").append(this.resistanceS.get(i)).append(", ").append(this.resistanceI.get(i)).append("] ");
        }
        player.sendMessage(new StringTextComponent(out.toString()), player.getUUID());
        return ActionResultType.SUCCESS;
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        if (this.borderOrb > 0) return false;
        boolean flag = super.doHurtTarget(entityIn);
        if (flag) {
            this.attackEntityAsMobFood(entityIn, true);
        }
        return flag;
    }

    public boolean attackEntityAsMobFood(Entity target, boolean hit) {
        if (this.random.nextDouble() >= this.foodRott && hit) return false;
        if (!(target instanceof PlayerEntity) || this.foodRootNumber <= 0) return false;

        PlayerEntity player = (PlayerEntity) target;
        if (player.abilities.invulnerable) return false;

        for (int i = 0; i < player.inventory.items.size(); ++i) {
            ItemStack invStack = player.inventory.items.get(i);
            if (!invStack.isEmpty() && invStack.isEdible()) {
                int amm = this.random.nextInt(this.foodRootNumber) + 1;
                invStack.shrink(amm);
                ItemStack stack = new ItemStack(SRPItems.infected_drop.get(), amm);
                ItemEntity entityitem = new ItemEntity(this.level, target.getX(), target.getY(), target.getZ(), stack);
                entityitem.setDefaultPickUpDelay();
                this.level.addFreshEntity(entityitem);
                return true;
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.isEdible()) {
            int amm = this.random.nextInt(this.foodRootNumber) + 1;
            offhand.shrink(amm);
            ItemStack stack = new ItemStack(SRPItems.infected_drop.get(), amm);
            ItemEntity entityitem = new ItemEntity(this.level, target.getX(), target.getY(), target.getZ(), stack);
            entityitem.setDefaultPickUpDelay();
            this.level.addFreshEntity(entityitem);
            return true;
        }
        return false;
    }
    public int hasResistance(String damage, byte type) {
        if (this.hasEffect(SRPPotions.RES_E.get()) || this.dead) return 0;
        if (this.checkList(damage, type) || this.DamageTypeCap <= 0) return 0;
        if (this.getChanceLearn() > this.random.nextDouble()) {
            this.addResistance(damage);
        }
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (this.resistanceS.get(i).equals(damage)) {
                int dama = this.resistanceI.get(i);
                this.entityData.set(HIT, (byte) (dama <= this.pointCap ? 1 : 2));
                return Math.min(dama, this.pointCap);
            }
        }
        return 0;
    }
    private double getChanceLearn() {
        double bonus = 0.0D;
        if (SRPConfig.adaptationDimStrong.length > 0) {
            int currentDim = SRPSaveData.getDimId(this.level);
            for (String entry : SRPConfig.adaptationDimStrong) {
                if (entry != null) {
                    String[] here = entry.split(";");
                    if (here.length >= 2 && Integer.parseInt(here[0]) == currentDim) {
                        bonus = Double.parseDouble(here[1]);
                        break;
                    }
                }
            }
        }
        return this.chanceLearn + this.chanceLearn * bonus;
    }
    public void addResistance(String damage) {
        if (this.onFireA > 0 || this.newDamageCooldown > 0) return;
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (this.resistanceS.get(i).equals(damage)) {
                int next = this.resistanceI.get(i) + 1;
                this.resistanceI.set(i, next);
                if (next <= this.pointCap) {
                    this.particleStatus((byte) 5);
                    this.particleStatus((byte) 5);
                }
                this.newDamageCooldown = SRPConfig.adaptationNewDamageCooldon;
                return;
            }
        }
        if (this.resistanceS.size() >= this.DamageTypeCap) return;
        this.resistanceS.add(damage);
        this.resistanceI.add(1);
        this.particleStatus((byte) 5);
        this.particleStatus((byte) 5);
        this.newDamageCooldown = SRPConfig.adaptationNewDamageCooldon;
    }
    public void removeAllResistance(int value) {
        for (int i = this.resistanceS.size() - 1; i >= 0; --i) {
            int next = this.resistanceI.get(i) - value;
            if (next <= 0) {
                this.resistanceI.remove(i);
                this.resistanceS.remove(i);
            } else {
                this.resistanceI.set(i, next);
            }
        }
    }
    public ArrayList getResistanceS() { return this.resistanceS; }
    public ArrayList getResistanceI() { return this.resistanceI; }
    public void copyResistancesFrom(EntityPMalleable in) {
        this.resistanceS = new ArrayList<>(in.getResistanceS());
        this.resistanceI = new ArrayList<>(in.getResistanceI());
    }
    public void increaseAllResistances() {
        for (int i = 0; i < this.resistanceI.size(); ++i) {
            this.resistanceI.set(i, this.resistanceI.get(i) + 1);
        }
    }
    public void cutResistances(int in) {
        if (this.DamageTypeCap <= 0) return;
        this.stun += 40;
        this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 100, false, false));
        this.setParasiteStatus(25);
        this.playSound(SRPSounds.TENDRIL.get(), 3.0F, 1.0F);
        if (SRPConfigSystems.rageEnable) {
            this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 200, 1, false, false));
        }
        SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 100, 0);
        if (in % 2 != 0) ++in;
        this.DamageTypeCap -= in;
        if (this.resistanceI.size() != this.resistanceS.size()) {
            this.resistanceI = new ArrayList<>();
            this.resistanceS = new ArrayList<>();
            this.DamageTypeCap = 0;
        } else {
            int size = this.resistanceS.size() - in;
            if (size <= 0) {
                this.resistanceI = new ArrayList<>();
                this.resistanceS = new ArrayList<>();
            } else {
                while (in > 0 && !this.resistanceI.isEmpty()) {
                    this.resistanceI.remove(0);
                    this.resistanceS.remove(0);
                    --in;
                }
            }
        }
    }
    public void increaseDamageCap(int in) {
        this.DamageTypeCap += in;
    }
    private boolean checkList(String damage, byte type) {
        switch (type) {
            case 0:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.damageTypeBlackListMob, SRPConfig.damageTypeBlackListWhite)) return true;
            case 1:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.damageTypeBlackListItem, SRPConfig.damageTypeBlackListWhite)) return true;
            case 2:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.damageTypeBlackListElse, SRPConfig.damageTypeBlackListWhite)) return true;
            default:
                return false;
        }
    }
    private void outOfRange(DamageSource source) {
        if (this.getTarget() == null) {
            if (source.getEntity() != null) {
                Entity sss = source.getEntity();
                if (sss instanceof PlayerEntity) {
                    PlayerEntity pl = (PlayerEntity) sss;
                    if (pl.abilities.invulnerable || pl.isSpectator()) return;
                }
                if (this.canSee(sss) && SRPPotions.applySense(this, 600, this.distanceToSqr(sss), 50)) {
                    this.getNavigation().moveTo(sss.getX(), sss.getY(), sss.getZ(), 1.3D);
                }
            } else if (this.getNavigation().getPath() == null) {
                Vector3d vec3d = RandomPositionGenerator.getPos(this, 16, 7);
                if (vec3d != null && !this.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.3D) && this.tickCount % 20 == 0) {
                    this.getNavigation().stop();
                    double dd0 = vec3d.x - this.getX();
                    double dd1 = vec3d.z - this.getZ();
                    float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                    if (f > 0.001F) {
                        this.setDeltaMovement(
                                this.getDeltaMovement().x * 0.2D + (dd0 / (double) f) * 0.8D,
                                0.15D,
                                this.getDeltaMovement().z * 0.2D + (dd1 / (double) f) * 0.8D
                        );
                    }
                }
            }
        }
    }
    public byte getHitStatus() { return this.entityData.get(HIT); }
    public void setOrbVersionCooldown(int in) { this.orbVersionCooldown = in; }
    public String getMostCommonDamage() {
        if (this.hasEffect(SRPPotions.RES_E.get())) return null;
        String atm = null;
        int times = 0;
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (this.resistanceI.get(i) > times) {
                times = this.resistanceI.get(i);
                atm = this.resistanceS.get(i);
            }
        }
        return atm;
    }
    public void removeCommonDamage(String damage, int times) {
        for (int i = this.resistanceS.size() - 1; i >= 0; --i) {
            if (this.resistanceS.get(i).equals(damage)) {
                int next = this.resistanceI.get(i) - times;
                if (next <= 0) {
                    this.resistanceS.remove(i);
                    this.resistanceI.remove(i);
                } else {
                    this.resistanceI.set(i, next);
                }
            }
        }
    }
    public boolean scaryOrbEffect(LivingEntity in, int totalMobs) {
        if (in instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) in;
            if (player.abilities.invulnerable) return false;
            player.causeFoodExhaustion(this.foodSteal * (float) SRPConfig.orbFoodMult);
            if (this.orbItemCool > 0) {
                CooldownTracker track = player.getCooldowns();
                for (ItemStack invStack : player.inventory.items) {
                    if (!invStack.isEmpty() && track.getCooldownPercent(invStack.getItem(), 1.0F) == 0.0F) {
                        track.addCooldown(invStack.getItem(), this.orbItemCool);
                    }
                }
            }
            this.attackEntityAsMobFood(player, false);
        } else {
            if (in == this) return false;
            ResourceLocation enti = in.getType().getRegistryName();
            if (enti == null) return false;
            if (ParasiteEventEntity.checkName(enti.toString(), SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite)) {
                return false;
            }
        }
        in.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 1200, 3, false, false));
        return true;
    }
    @Override
    protected void onDeathUpdateOG() {
        ++this.deathTime;
        if (this.deathTime == 20) {
            if (!this.level.isClientSide && (this.lastHurtByPlayerTime > 0 || this.isAlwaysExperienceDropper())) {
                int i = this.getExperienceReward(this.lastHurtByPlayer);
                i = ForgeEventFactory.getExperienceDrop(this, this.lastHurtByPlayer, i);
                while (i > 0) {
                    int j = ExperienceOrbEntity.getExperienceValue(i);
                    i -= j;
                    this.level.addFreshEntity(new ExperienceOrbEntity(this.level, this.getX(), this.getY(), this.getZ(), j));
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
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("paracolony", this.colonySpawned);
        if (this.resistanceS.size() == this.resistanceI.size()) {
            ListNBT allResS = new ListNBT();
            ListNBT allResI = new ListNBT();
            for (int i = 0; i < this.resistanceS.size(); ++i) {
                CompoundNBT resT = new CompoundNBT();
                resT.putString("resistance" + i, this.resistanceS.get(i));
                allResS.add(resT);
                CompoundNBT resU = new CompoundNBT();
                resU.putInt("resistance" + i, this.resistanceI.get(i));
                allResI.add(resU);
            }
            compound.putInt("damagetypecap", this.DamageTypeCap);
            compound.put("sprresistances", allResS);
            compound.put("sprresistancei", allResI);
        }
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("paracolony")) this.colonySpawned = compound.getBoolean("paracolony");
        if (compound.contains("damagetypecap")) this.DamageTypeCap = compound.getInt("damagetypecap");
        if (compound.contains("sprresistances")) {
            ListNBT allResS = compound.getList("sprresistances", 10);
            ListNBT allResI = compound.getList("sprresistancei", 10);
            if (allResS.size() == allResI.size()) {
                for (int i = 0; i < allResS.size(); ++i) {
                    this.resistanceS.add(i, allResS.getCompound(i).getString("resistance" + i));
                    this.resistanceI.add(i, allResI.getCompound(i).getInt("resistance" + i));
                }
            }
        }
    }
    @Override
    public boolean getFinished(byte attID) {
        if (attID == 21) return this.skillOrb;
        return super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
        if (attID == 21) {
            this.skillOrb = in;
            return;
        }
        super.setFinished(attID, in);
    }
    @Override
    public void doSpecialSkill(byte id) {
        if (id == 21) {
            this.scaryOrb();
            return;
        }
        super.doSpecialSkill(id);
    }
    private void scaryOrb() {
        if (this.borderOrb != -1 && (this.orbVersionCooldown <= 0 || this.borderOrb != 0)) {
            if (this.borderOrb == 0) {
                AxisAlignedBB box = this.getBoundingBox().inflate((double) this.fuseOrb / 2.0D + 1.0D);
                for (EntityPMalleable mob : this.level.getEntitiesOfClass(EntityPMalleable.class, box)) {
                    if (mob != this && mob.getParasiteType() <= this.getParasiteType()) {
                        mob.setOrbVersionCooldown(4);
                    }
                }
            }
            this.setParasiteStatus(9);
            this.getNavigation().stop();
            if (this.tickCount % 20 == 0) {
                ++this.borderOrb;
                if (this.borderOrb == 1) {
                    com.example.scapeandrunparasites.entity.EntityScaryOrb ttt = new com.example.scapeandrunparasites.entity.EntityScaryOrb(this.level, this, this.fuseOrb, this.orbStartTimer);
                    ttt.copyPosition(this);
                    this.level.addFreshEntity(ttt);
                    this.playSound(SRPSounds.ORB_S.get(), 1.0F, 1.0F);
                }
                if (this.borderOrb > 3) {
                    this.skillOrb = true;
                    this.setParasiteStatus(0);
                    this.borderOrb = 0;
                    this.limitOrb = 0;
                }
            }
        } else {
            this.skillOrb = true;
        }
    }
}