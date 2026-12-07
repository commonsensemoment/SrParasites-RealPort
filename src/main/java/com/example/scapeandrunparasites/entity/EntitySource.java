package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.init.SRPEntities;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.BossInfo;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntitySource extends Entity {
    private final ServerBossInfo bossEvent;
    private float total;
    private float charging;

    public EntitySource(EntityType<? extends EntitySource> type, World parent) {
        super(type, parent);
        this.bossEvent = (ServerBossInfo) (new ServerBossInfo(this.getDisplayName(), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS)).setDarkenScreen(false);
        this.total = 100.0F;
    }

    public EntitySource(World parent) {
        this(SRPEntities.SOURCE.get(), parent);
    }

    @Override
    public void tick() {
        super.tick();
        this.bossEvent.setPercent(this.charging / this.total);
        if (this.tickCount % 20 == 0 && !this.level.isClientSide) {
            ++this.charging;
            if (this.charging > this.total) {
                this.attack();
            }
        }
    }

    private void attack() {
        if (this.charging > 200.0F) {
            this.remove();
        }
    }

    @Override
    public void setCustomName(@Nullable ITextComponent name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayerEntity player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayerEntity player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public ITextComponent getDisplayName() {
        return new StringTextComponent("The Source");
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT compound) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT compound) {
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public boolean is(Entity entityIn) {
        return this == entityIn;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}