package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.EndGatewayBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class EntityAIBlockLight extends Goal {
    private final EntityParasiteBase parent;
    private int ticks = 0;
    private int range;
    private int lightTrigger;
    private BlockPos target;
    private World world;
    private int progressB;
    private int idle;
    private int neededTime;
    private Block block;
    private int disss;
    private int prevProgressB = -1;
    private ArrayList<Long> cant;

    public EntityAIBlockLight(EntityParasiteBase in, int range, int lightLook) {
        this.parent = in;
        this.world = this.parent.level;
        this.range = range;
        this.lightTrigger = lightLook;
        this.cant = new ArrayList<Long>();
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        ++this.ticks;
        if (40 > this.ticks) {
            return false;
        } else {
            this.ticks = 0;
            if (this.parent.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && this.parent.getTarget() == null) {
                BlockPos ll = this.findSource();
                if (ll != null) {
                    this.target = ll;
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && this.world.getBlockState(this.target).getBlock() == this.block && this.parent.getTarget() == null;
    }

    @Override
    public void start() {
        this.progressB = 0;
        this.idle = 0;
        this.block = this.world.getBlockState(this.target).getBlock();
        float multiplier = 10.0F;
        BlockState state = this.world.getBlockState(this.target);
        this.neededTime = (int) (state.getDestroySpeed(this.world, this.target) * Math.max(0.0F, multiplier));
    }

    @Override
    public void stop() {
        this.parent.getNavigation().stop();
        this.prevProgressB = -1;
        this.target = null;
    }

    @Override
    public void tick() {
        double r = 5.0D;
        double distance = this.realdistanceSq(this.target, this.parent.getX(), this.parent.getY(), this.parent.getZ());
        if (distance > r) {
            this.parent.getNavigation().moveTo((double) this.target.getX(), (double) this.target.getY(), (double) this.target.getZ(), 1.1D);
        }

        if (this.parent.isPassenger()) {
            this.stop();
        } else {
            ++this.idle;
            if ((int) Math.round(distance) == this.disss) {
                ++this.idle;
            } else {
                this.idle = 0;
            }

            if (this.idle == 120) {
                this.parent.skillBreakBlocks();
            }

            if (this.idle >= 240) {
                boolean canAdd = true;

                for (int p = 0; this.cant.size() > p; ++p) {
                    if (this.cant.get(p) == this.target.asLong()) {
                        canAdd = false;
                    }
                }

                if (canAdd) {
                    this.cant.add(this.target.asLong());
                }

                this.stop();
                this.ticks += 30;
            } else {
                this.disss = (int) Math.round(distance);
                if (r >= distance && this.target != null) {
                    this.parent.getNavigation().moveTo((double) this.target.getX(), (double) this.target.getY(), (double) this.target.getZ(), 0.0D);
                    ++this.progressB;
                    this.idle = 0;
                    int i = this.neededTime > 0 ? (int) ((float) this.progressB / (float) this.neededTime) : 10;
                    if (i != this.prevProgressB) {
                        this.world.destroyBlockProgress(this.parent.getId(), this.target, i);
                        this.prevProgressB = i;
                    }

                    if (this.progressB >= this.neededTime) {
                        this.world.destroyBlock(this.target, true);
                        this.progressB = 0;
                        this.ticks += 30;
                    }
                }
            }
        }
    }

    private BlockPos findSource() {
        if (this.lightTrigger > this.world.getBrightness(LightType.BLOCK, this.parent.blockPosition()) && this.world.random.nextInt(3) != 0) {
            return null;
        } else {
            double distanceM = 40000.0D;
            BlockPos light = null;
            if (this.parent.isPassenger()) {
                return light;
            } else {
                List<BlockPos> sources = new ArrayList<BlockPos>();

                for (int i = -this.range; this.range >= i; ++i) {
                    for (int j = -4; this.parent.getBbHeight() >= (float) j; ++j) {
                        for (int k = -this.range; this.range >= k; ++k) {
                            BlockPos atm = new BlockPos(this.parent.getX() + (double) i, this.parent.getY() + (double) j, this.parent.getZ() + (double) k);
                            BlockState state = this.world.getBlockState(atm);
                            Block block = state.getBlock();
                            if (!(block instanceof FlowingFluidBlock)
                                    && !(block instanceof NetherPortalBlock)
                                    && !(block instanceof EndGatewayBlock)
                                    && !(block instanceof EndPortalFrameBlock)
                                    && state.getMaterial() != Material.BARRIER
                                    && block.getRegistryName() != null
                                    && !ParasiteEventEntity.checkName(block.getRegistryName().toString(), SRPConfig.parasiteGriefingBlackList, SRPConfig.parasiteGriefingWhite)
                                    && (state.getLightEmission(this.world, atm) >= this.lightTrigger || state.getMaterial() == Material.FIRE)) {
                                if (this.cant.isEmpty()) {
                                    sources.add(atm);
                                } else {
                                    boolean canAdd = true;

                                    for (int p = 0; this.cant.size() > p; ++p) {
                                        if (this.cant.get(p) == atm.asLong()) {
                                            canAdd = false;
                                            break;
                                        }
                                    }

                                    if (canAdd) {
                                        sources.add(atm);
                                    }
                                }
                            }
                        }
                    }
                }

                for (BlockPos pos : sources) {
                    double distance = pos.distSqr(this.parent.getX(), this.parent.getY(), this.parent.getZ(), true);
                    if (distanceM > distance) {
                        light = pos;
                        distanceM = distance;
                    }
                }

                return light;
            }
        }
    }

    private double realdistanceSq(BlockPos pos, double toX, double toY, double toZ) {
        double d0 = (double) pos.getX() + 0.5D - toX;
        double d1 = (double) pos.getY() + 0.5D - toY;
        double d2 = (double) pos.getZ() + 0.5D - toZ;
        return d0 * d0 + d1 * d1 + d2 * d2;
    }
}

