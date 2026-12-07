package com.example.scapeandrunparasites.world;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.ProtectionEnchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;

public class SRPExplosion extends Explosion {
    private boolean causesFire;
    private boolean damagesTerrain;
    private Random random;
    private World world;
    private double x;
    private double y;
    private double z;
    private Entity exploder;
    private float size;
    private List<BlockPos> affectedBlockPositions;
    EntityParasiteBase shooterTwo;

    @OnlyIn(Dist.CLIENT)
    public SRPExplosion(World worldIn, Entity entityIn, double x, double y, double z, float size, List<BlockPos> affectedPositions) {
        this(worldIn, entityIn, x, y, z, size, false, true, affectedPositions);
    }

    @OnlyIn(Dist.CLIENT)
    public SRPExplosion(World worldIn, Entity entityIn, double x, double y, double z, float size, boolean causesFire, boolean damagesTerrain, List<BlockPos> affectedPositions) {
        this(worldIn, entityIn, x, y, z, size, causesFire, damagesTerrain);
        this.affectedBlockPositions.addAll(affectedPositions);
    }

    public SRPExplosion(World worldIn, Entity entityIn, double x, double y, double z, float size, boolean flaming, boolean damagesTerrain) {
        super(worldIn, entityIn, (DamageSource) null, null, x, y, z, size, flaming, damagesTerrain ? Explosion.Mode.BREAK : Explosion.Mode.NONE);
        this.random = new Random();
        this.affectedBlockPositions = Lists.newArrayList();
        this.world = worldIn;
        this.exploder = entityIn;
        this.size = size;
        this.x = x;
        this.y = y;
        this.z = z;
        this.causesFire = flaming;
        this.damagesTerrain = damagesTerrain;
        if (entityIn instanceof EntityParasiteBase) {
            this.shooterTwo = (EntityParasiteBase) entityIn;
        }
    }

    @Override
    public void explode() {
        if (!this.world.isClientSide) {
            Set<BlockPos> set = Sets.newHashSet();
            int i = 16;

            for (int j = 0; i > j; ++j) {
                for (int k = 0; i > k; ++k) {
                    for (int l = 0; i > l; ++l) {
                        if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
                            double d0 = (double) ((float) j / 15.0F * 2.0F - 1.0F);
                            double d1 = (double) ((float) k / 15.0F * 2.0F - 1.0F);
                            double d2 = (double) ((float) l / 15.0F * 2.0F - 1.0F);
                            double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                            d0 /= d3;
                            d1 /= d3;
                            d2 /= d3;
                            float f = this.size * (0.7F + this.world.random.nextFloat() * 0.6F);
                            double d4 = this.x;
                            double d6 = this.y;
                            double d8 = this.z;

                            for (; f > 0.0F; f -= 0.22500001F) {
                                BlockPos blockpos = new BlockPos(d4, d6, d8);
                                BlockState iblockstate = this.world.getBlockState(blockpos);
                                if (iblockstate.getMaterial() != Material.AIR) {
                                    float f2 = this.exploder != null
                                            ? this.exploder.getBlockExplosionResistance(this, this.world, blockpos, iblockstate, this.world.getFluidState(blockpos), f)
                                            : iblockstate.getBlock().getExplosionResistance(iblockstate, this.world, blockpos, this);
                                    f -= (f2 + 0.3F) * 0.3F;
                                }

                                if (f > 0.0F && (this.exploder == null || this.exploder.shouldBlockExplode(this, this.world, blockpos, iblockstate, f))) {
                                    set.add(blockpos);
                                }

                                d4 += d0 * 0.3D;
                                d6 += d1 * 0.3D;
                                d8 += d2 * 0.3D;
                            }
                        }
                    }
                }
            }

            this.affectedBlockPositions.addAll(set);
            float f3 = this.size * 2.0F;
            double df1 = (double) f3 - 1.0D;
            double df2 = (double) f3 + 1.0D;
            int k1 = MathHelper.floor(this.x - df1);
            int l1 = MathHelper.floor(this.x + df2);
            int i2 = MathHelper.floor(this.y - df1);
            int i1 = MathHelper.floor(this.y + df2);
            int j2 = MathHelper.floor(this.z - df1);
            int j1 = MathHelper.floor(this.z + df2);
            List<Entity> list = this.world.getEntities(this.exploder, new AxisAlignedBB((double) k1, (double) i2, (double) j2, (double) l1, (double) i1, (double) j1));
            ForgeEventFactory.onExplosionDetonate(this.world, this, list, (double) f3);
            Vector3d vec3d = new Vector3d(this.x, this.y, this.z);

            for (Entity entity : list) {
                if ((!(entity instanceof EntityParasiteBase) || !SRPConfig.explotionDamPara) && !entity.ignoreExplosion()) {
                    double d12 = Math.sqrt(entity.distanceToSqr(this.x, this.y, this.z)) / (double) f3;
                    if (1.0D >= d12) {
                        double d5 = entity.getX() - this.x;
                        double d7 = entity.getY() + (double) entity.getEyeHeight() - this.y;
                        double d9 = entity.getZ() - this.z;
                        double d13 = (double) MathHelper.sqrt(d5 * d5 + d7 * d7 + d9 * d9);
                        if (d13 != 0.0D) {
                            d5 /= d13;
                            d7 /= d13;
                            d9 /= d13;
                            double d14 = (double) Explosion.getSeenPercent(vec3d, entity);
                            double d10 = (1.0D - d12) * d14;
                            entity.hurt(DamageSource.explosion(this), (float) ((int) ((d10 * d10 + d10) / 2.0D * 7.0D * (double) f3 + 1.0D)));
                            double d11 = d10;
                            if (entity instanceof LivingEntity) {
                                d11 = ProtectionEnchantment.getExplosionKnockbackAfterDampener((LivingEntity) entity, d10);
                            }

                            entity.setDeltaMovement(entity.getDeltaMovement().add(d5 * d11, d7 * d11, d9 * d11));
                            if (entity instanceof PlayerEntity) {
                                PlayerEntity entityplayer = (PlayerEntity) entity;
                                if (!entityplayer.isSpectator() && (!entityplayer.isCreative() || !entityplayer.abilities.flying)) {
                                    this.getHitPlayers().put(entityplayer, new Vector3d(d5 * d10, d7 * d10, d9 * d10));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void finalizeExplosion(boolean spawnParticles) {
        this.world.playLocalSound(this.x, this.y, this.z, SoundEvents.GENERIC_EXPLODE, SoundCategory.BLOCKS, 4.0F, (1.0F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.2F) * 0.7F, false);
        if (this.size >= 2.0F && this.damagesTerrain) {
            this.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.x, this.y, this.z, 1.0D, 0.0D, 0.0D);
        } else {
            this.world.addParticle(ParticleTypes.EXPLOSION, this.x, this.y, this.z, 1.0D, 0.0D, 0.0D);
        }

        if (this.damagesTerrain) {
            for (BlockPos blockpos : this.affectedBlockPositions) {
                BlockState iblockstate = this.world.getBlockState(blockpos);
                Block block = iblockstate.getBlock();
                if (spawnParticles) {
                    double d0 = (double) ((float) blockpos.getX() + this.world.random.nextFloat());
                    double d1 = (double) ((float) blockpos.getY() + this.world.random.nextFloat());
                    double d2 = (double) ((float) blockpos.getZ() + this.world.random.nextFloat());
                    double d3 = d0 - this.x;
                    double d4 = d1 - this.y;
                    double d5 = d2 - this.z;
                    double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
                    d3 /= d6;
                    d4 /= d6;
                    d5 /= d6;
                    double d7 = 0.5D / (d6 / (double) this.size + 0.1D);
                    d7 *= (double) (this.world.random.nextFloat() * this.world.random.nextFloat() + 0.3F);
                    d3 *= d7;
                    d4 *= d7;
                    d5 *= d7;
                    this.world.addParticle(ParticleTypes.POOF, (d0 + this.x) / 2.0D, (d1 + this.y) / 2.0D, (d2 + this.z) / 2.0D, d3, d4, d5);
                    this.world.addParticle(ParticleTypes.SMOKE, d0, d1, d2, d3, d4, d5);
                }
                if (iblockstate.getMaterial() != Material.AIR) {
                    if (block.dropFromExplosion(this) && this.shooterTwo != null && block.getRegistryName() != null) {
                        this.shooterTwo.addToBlockInv(block.getRegistryName().toString() + ";0");
                    }
                    block.onBlockExploded(iblockstate, this.world, blockpos, this);
                }
            }
        }
        if (this.causesFire) {
            for (BlockPos blockpos1 : this.affectedBlockPositions) {
                if (this.world.getBlockState(blockpos1).getMaterial() == Material.AIR && this.world.getBlockState(blockpos1.below()).isSolidRender(this.world, blockpos1.below()) && this.random.nextInt(3) == 0) {
                    this.world.setBlockAndUpdate(blockpos1, Blocks.FIRE.defaultBlockState());
                }
            }
        }
    }
}