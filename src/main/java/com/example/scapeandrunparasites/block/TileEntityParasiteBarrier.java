package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.tile.ITickableTileEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class TileEntityParasiteBarrier extends TileEntity implements ITickableTileEntity {
   public TileEntityParasiteBarrier() {
      super(SRPBlocks.PARASITE_BARRIER_TILE.get());
   }

   private int centerChunkX;
   private int centerChunkZ;
   private int radiusChunks = 1;
   private final Map<Integer, Integer> insideTicks = new HashMap();

   public void initCenterFromPos(BlockPos pos) {
      this.centerChunkX = pos.getX() >> 4;
      this.centerChunkZ = pos.getZ() >> 4;
      this.notifySync();
   }

   public int getRadiusChunks() {
      return this.radiusChunks;
   }

   public void setRadiusChunks(int r) {
      r = Math.max(1, Math.min(10, r));
      if (r != this.radiusChunks) {
         this.radiusChunks = r;
         this.notifySync();
         this.scrubMobsAroundField();
      }

   }

   public int[] currentWorldBounds() {
      int r = this.radiusChunks;
      int minChunkX = this.centerChunkX - r;
      int maxChunkX = this.centerChunkX + r;
      int minChunkZ = this.centerChunkZ - r;
      int maxChunkZ = this.centerChunkZ + r;
      int minX = minChunkX * 16;
      int maxX = (maxChunkX + 1) * 16 - 1;
      int minZ = minChunkZ * 16;
      int maxZ = (maxChunkZ + 1) * 16 - 1;
      return new int[]{minX, maxX, minZ, maxZ};
   }

   private boolean isInside(int[] bb, Entity e) {
      double x = e.getX();
      double z = e.getZ();
      return x >= (double)bb[0] && x <= (double)bb[1] && z >= (double)bb[2] && z <= (double)bb[3];
   }

   private boolean isSRP(Entity e) {
      String n = e.getClass().getName();
      return n.startsWith("com.example.scapeandrunparasites") || n.contains(".srparasites.");
   }

   public void tick() {
      if (this.level != null) {
         if (this.level.isClientSide) {
            this.spawnBorderParticlesClient();
         } else if (this.level.getGameTime() % 2L == 0L) {
            int[] bb = this.currentWorldBounds();
            AxisAlignedBB search = new AxisAlignedBB((double)(bb[0] - 48), (double)0.0F, (double)(bb[2] - 48), (double)(bb[1] + 48), (double)this.level.getMaxBuildHeight(), (double)(bb[3] + 48));

            for(MobEntity attacker : this.level.getEntitiesOfClass(MobEntity.class, search)) {
               this.clearCrossFactionAggroIfTargetInside(attacker, bb);
            }

            List<Entity> list = this.level.getEntitiesOfClass(Entity.class, search, this::isSRP);
            if (list.isEmpty()) {
               this.insideTicks.clear();
            } else {
               for(Entity e : list) {
                  this.clearAggroIfTargetInside(e, bb);
                  this.clearPathIfTouchesInside(e, bb);
                  if (this.isInside(bb, e)) {
                     this.pushOrTeleportOutside(bb, e);
                     if (this.isInside(bb, e)) {
                        int t = (Integer)this.insideTicks.getOrDefault(e.getId(), 0) + 2;
                        if (t >= 100) {
                           this.pushOrTeleportOutside(bb, e);
                           this.pushOrTeleportOutside(bb, e);
                           t = 0;
                        }

                        this.insideTicks.put(e.getId(), t);
                     } else {
                        this.insideTicks.remove(e.getId());
                     }
                  } else {
                     this.insideTicks.remove(e.getId());
                  }
               }

            }
         }
      }
   }

   public void scrubMobsAroundField() {
      if (this.level != null && !this.level.isClientSide) {
         int[] bb = this.currentWorldBounds();
         AxisAlignedBB search = new AxisAlignedBB((double)(bb[0] - 48), (double)0.0F, (double)(bb[2] - 48), (double)(bb[1] + 48), (double)this.level.getMaxBuildHeight(), (double)(bb[3] + 48));

         for(Entity e : this.level.getEntitiesOfClass(Entity.class, search, this::isSRP)) {
            this.clearAggroIfTargetInside(e, bb);
            this.clearPathIfTouchesInside(e, bb);
         }

      }
   }

   private void clearCrossFactionAggroIfTargetInside(MobEntity attacker, int[] bb) {
      LivingEntity tgt = attacker.getTarget();
      if (tgt == null) {
         tgt = attacker.func_70643_av();
      }

      if (tgt != null) {
         boolean targetInside = tgt.getX() >= (double)bb[0] && tgt.getX() <= (double)bb[1] && tgt.getZ() >= (double)bb[2] && tgt.getZ() <= (double)bb[3];
         if (targetInside) {
            boolean attackerIsSRP = this.isSRP(attacker);
            boolean targetIsSRP = this.isSRP(tgt);
            if (attackerIsSRP || targetIsSRP) {
               attacker.setTarget((LivingEntity)null);
               attacker.setLastHurtByMob((LivingEntity)null);
               if (attacker.getNavigation() != null) {
                  attacker.getNavigation().stop();
               }
            }

         }
      }
   }

   private void clearAggroIfTargetInside(Entity e, int[] bb) {
      if (e instanceof MobEntity) {
         MobEntity el = (MobEntity)e;
         LivingEntity tgt = el.getTarget();
         if (tgt != null && this.isInside(bb, tgt)) {
            el.setTarget((LivingEntity)null);
            el.setLastHurtByMob((LivingEntity)null);
            if (el.getNavigation() != null) {
               el.getNavigation().stop();
            }

         } else {
            LivingEntity rev = el.func_70643_av();
            if (rev != null && this.isInside(bb, rev)) {
               el.setLastHurtByMob((LivingEntity)null);
               if (el.getNavigation() != null) {
                  el.getNavigation().stop();
               }
            }

         }
      }
   }

   private void clearPathIfTouchesInside(Entity e, int[] bb) {
      if (e instanceof MobEntity) {
         MobEntity el = (MobEntity)e;
         if (el.getNavigation() != null) {
            Path path = el.getNavigation().getPath();
            if (path != null) {
               int n = path.func_75874_d();

               for(int i = 0; i < n; ++i) {
                  PathPoint p = path.func_75877_a(i);
                  if (p != null && p.x >= bb[0] && p.x <= bb[1] && p.z >= bb[2] && p.z <= bb[3]) {
                     el.getNavigation().stop();
                     if (el.getTarget() != null && this.isInside(bb, el.getTarget())) {
                        el.setTarget((LivingEntity)null);
                        el.setLastHurtByMob((LivingEntity)null);
                     }

                     return;
                  }
               }

            }
         }
      }
   }

   private void pushOrTeleportOutside(int[] bb, Entity e) {
      double x = e.getX();
      double z = e.getZ();
      double dxMin = Math.abs(x - (double)bb[0]);
      double dxMax = Math.abs((double)bb[1] - x);
      double dzMin = Math.abs(z - (double)bb[2]);
      double dzMax = Math.abs((double)bb[3] - z);
      int edge = 0;
      double best = dxMin;
      if (dxMax < dxMin) {
         best = dxMax;
         edge = 1;
      }

      if (dzMin < best) {
         best = dzMin;
         edge = 2;
      }

      if (dzMax < best) {
         edge = 3;
      }

      double OUT = 0.6;
      double tx = x;
      double tz = z;
      if (edge == 0) {
         tx = (double)bb[0] - 0.6;
      } else if (edge == 1) {
         tx = (double)bb[1] + 0.6;
      } else if (edge == 2) {
         tz = (double)bb[2] - 0.6;
      } else {
         tz = (double)bb[3] + 0.6;
      }

      BlockPos top = this.level.getHeightmapPos(new BlockPos(MathHelper.floor(tx), 0, MathHelper.floor(tz)));
      double ty = (double)top.getY() + 0.1;
      e.setPos(tx, ty, tz);
      e.xd *= 0.1;
      e.zd *= 0.1;
      e.yd = Math.min(e.yd, (double)0.0F);
      e.fallDistance = 0.0F;
   }

   @OnlyIn(Dist.CLIENT)
   private void spawnBorderParticlesClient() {
      EntityPlayerSP p = Minecraft.getInstance().player;
      if (p != null) {
         ItemStack mh = p.getMainHandItem();
         ItemStack oh = p.getOffhandItem();
         Predicate<ItemStack> isBarrierItem = (st) -> {
            if (st != null && !st.isEmpty()) {
               ResourceLocation rl = st.getItem().getRegistryName();
               return rl != null && "srparasites".equals(rl.getNamespace()) && "parasite_barrier".equals(rl.getPath());
            } else {
               return false;
            }
         };
         if (isBarrierItem.test(mh) || isBarrierItem.test(oh)) {
            int[] bb = this.currentWorldBounds();
            int minX = bb[0];
            int maxX = bb[1];
            int minZ = bb[2];
            int maxZ = bb[3];
            int R = 48;
            int STEP = 2;
            double y = MathHelper.clamp(p.getY(), (double)2.0F, (double)(this.level.getMaxBuildHeight() - 2));
            int px = MathHelper.floor(p.getX());
            int pz = MathHelper.floor(p.getZ());
            int fromX = MathHelper.clamp(px - 48, minX, maxX);
            int toX = MathHelper.clamp(px + 48, minX, maxX);
            int fromZ = MathHelper.clamp(pz - 48, minZ, maxZ);
            int toZ = MathHelper.clamp(pz + 48, minZ, maxZ);
            double xA = (double)minX + (double)0.5F;
            double xB = (double)maxX + (double)0.5F;

            for(int z = fromZ; z <= toZ; z += 2) {
               double zz = (double)z + (double)0.5F;
               this.level.addParticle(ParticleTypes.BARRIER, xA, y, zz, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
               this.level.addParticle(ParticleTypes.BARRIER, xB, y, zz, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }

            double zA = (double)minZ + (double)0.5F;
            double zB = (double)maxZ + (double)0.5F;

            for(int x = fromX; x <= toX; x += 2) {
               double xx = (double)x + (double)0.5F;
               this.level.addParticle(ParticleTypes.BARRIER, xx, y, zA, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
               this.level.addParticle(ParticleTypes.BARRIER, xx, y, zB, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }

         }
      }
   }

   private void notifySync() {
      if (this.level != null) {
         BlockState st = this.level.getBlockState(this.worldPosition);
         this.level.sendBlockUpdated(this.worldPosition, st, st, 3);
         this.setChanged();
      }
   }

   public CompoundNBT save(CompoundNBT nbt) {
      super.save(nbt);
      nbt.putInt("centerChunkX", this.centerChunkX);
      nbt.putInt("centerChunkZ", this.centerChunkZ);
      nbt.putInt("radiusChunks", this.radiusChunks);
      return nbt;
   }

   public void load(CompoundNBT nbt) {
      super.load(nbt);
      this.centerChunkX = nbt.getInt("centerChunkX");
      this.centerChunkZ = nbt.getInt("centerChunkZ");
      int r = nbt.getInt("radiusChunks");
      this.radiusChunks = Math.max(1, Math.min(10, r == 0 ? 1 : r));
   }

   public CompoundNBT func_189517_E_() {
      return this.save(new CompoundNBT());
   }

   public void handleUpdateTag(CompoundNBT nbt) {
      this.load(nbt);
   }

   public SPacketUpdateTileEntity func_189518_D_() {
      return new SPacketUpdateTileEntity(this.worldPosition, 0, this.func_189517_E_());
   }

   public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
      this.handleUpdateTag(pkt.func_148857_g());
   }
}
