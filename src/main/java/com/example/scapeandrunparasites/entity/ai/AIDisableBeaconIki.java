package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.monster.primitive.EntityIki;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.ForgeEventFactory;

public class AIDisableBeaconIki extends Goal {
   private static final double SCAN_RADIUS_D = (double)64.0F;
   private static final int PICKUP_RADIUS = 6;
   private static final int RESCAN_TICKS = 100;
   private static final double REACH_SQ = (double)4.0F;
   private static final int STALL_TICKS = 40;
   private static final int PHASE_BUDGET = 200;
   private final EntityIki host;
   private BlockState carried = null;
   private TileEntityBeacon targetBeacon = null;
   private BlockPos beaconPos = null;
   private BlockPos placePos = null;
   private int timeout = 0;
   private int cooldown = 0;
   private Phase phase;
   private BlockPos pickupPos;
   private int progressTicks;
   private double lastDistSq;

   public AIDisableBeaconIki(EntityIki host) {
      this.phase = AIDisableBeaconIki.Phase.SEARCH;
      this.pickupPos = null;
      this.progressTicks = 0;
      this.lastDistSq = Double.MAX_VALUE;
      this.host = host;
      this.setFlags(1);
   }

   public boolean canUse() {
      if (this.host.getTarget() != null) {
         return false;
      } else {
         return !this.host.level.isClientSide && ForgeEventFactory.getMobGriefingEvent(this.host.level, this.host) && this.host.isAlive();
      }
   }

   public boolean canContinueToUse() {
      return this.host.getTarget() != null ? false : this.canUse();
   }

   public void stop() {
      this.targetBeacon = null;
      this.beaconPos = null;
      this.placePos = null;
      this.pickupPos = null;
      this.carried = null;
      this.timeout = 0;
      this.progressTicks = 0;
      this.lastDistSq = Double.MAX_VALUE;
      this.phase = AIDisableBeaconIki.Phase.SEARCH;
   }

   public void tick() {
      if (!this.host.level.isClientSide) {
         if (this.cooldown > 0) {
            --this.cooldown;
         }

         switch (this.phase) {
            case SEARCH:
               if (this.cooldown <= 0) {
                  this.targetBeacon = this.findNearestEmittingBeacon();
                  if (this.targetBeacon != null) {
                     this.beaconPos = this.targetBeacon.getBlockPos();
                     this.placePos = null;
                     this.pickupPos = null;
                     this.phase = this.carried == null ? AIDisableBeaconIki.Phase.PICK_TARGET_BLOCK : AIDisableBeaconIki.Phase.MOVE_TO_BEAM;
                     this.timeout = 200;
                  } else {
                     this.cooldown = 100;
                  }
               }
               break;
            case PICK_TARGET_BLOCK:
               this.pickupPos = this.findNearbyPickupBlock();
               this.progressTicks = 0;
               this.lastDistSq = Double.MAX_VALUE;
               if (this.pickupPos != null) {
                  this.phase = AIDisableBeaconIki.Phase.MOVE_TO_BLOCK;
                  this.timeout = 200;
               } else {
                  this.cooldown = 100;
                  this.phase = AIDisableBeaconIki.Phase.COOLDOWN;
               }
               break;
            case MOVE_TO_BLOCK:
               if (this.pickupPos == null) {
                  this.phase = AIDisableBeaconIki.Phase.PICK_TARGET_BLOCK;
               } else if (!this.isPickupStillValid(this.pickupPos)) {
                  this.phase = AIDisableBeaconIki.Phase.PICK_TARGET_BLOCK;
               } else {
                  this.flyTo(this.pickupPos, 1.1);
                  double d2 = this.host.distanceToSqr((double)this.pickupPos.getX() + (double)0.5F, (double)this.pickupPos.getY() + (double)0.5F, (double)this.pickupPos.getZ() + (double)0.5F);
                  if (d2 + 0.01 < this.lastDistSq) {
                     this.lastDistSq = d2;
                     this.progressTicks = 0;
                  } else {
                     ++this.progressTicks;
                  }

                  if (d2 <= (double)4.0F) {
                     this.phase = AIDisableBeaconIki.Phase.PICKUP;
                  } else if (--this.timeout <= 0 || this.progressTicks >= 40) {
                     this.phase = AIDisableBeaconIki.Phase.PICK_TARGET_BLOCK;
                  }
               }
               break;
            case PICKUP:
               if (this.pickupPos != null && this.isPickupStillValid(this.pickupPos)) {
                  this.carried = this.host.level.getBlockState(this.pickupPos);
                  this.host.level.removeBlock(this.pickupPos);
               }

               this.pickupPos = null;
               this.progressTicks = 0;
               this.lastDistSq = Double.MAX_VALUE;
               this.phase = AIDisableBeaconIki.Phase.MOVE_TO_BEAM;
               this.timeout = 200;
               break;
            case MOVE_TO_BEAM:
               if (!this.isBeaconEmitting(this.beaconPos)) {
                  this.phase = AIDisableBeaconIki.Phase.SEARCH;
               } else {
                  if (this.placePos == null) {
                     this.placePos = this.pickBeamPlacement(this.beaconPos);
                     if (this.placePos == null) {
                        this.cooldown = 100;
                        this.phase = AIDisableBeaconIki.Phase.COOLDOWN;
                        break;
                     }

                     this.progressTicks = 0;
                     this.lastDistSq = Double.MAX_VALUE;
                  }

                  this.flyTo(this.placePos, 1.1);
                  double d2 = this.host.distanceToSqr((double)this.placePos.getX() + (double)0.5F, (double)this.placePos.getY() + (double)0.5F, (double)this.placePos.getZ() + (double)0.5F);
                  if (d2 + 0.01 < this.lastDistSq) {
                     this.lastDistSq = d2;
                     this.progressTicks = 0;
                  } else {
                     ++this.progressTicks;
                  }

                  if (this.progressTicks == 20) {
                     BlockPos alt = this.pickBeamPlacement(this.beaconPos);
                     if (alt != null && !alt.equals(this.placePos)) {
                        this.placePos = alt;
                        this.progressTicks = 0;
                        this.lastDistSq = Double.MAX_VALUE;
                     }
                  }

                  if (d2 <= (double)4.0F) {
                     this.phase = AIDisableBeaconIki.Phase.PLACE;
                  } else if (--this.timeout <= 0 || this.progressTicks >= 40) {
                     this.cooldown = 100;
                     this.phase = AIDisableBeaconIki.Phase.COOLDOWN;
                  }
               }
               break;
            case PLACE:
               if (this.carried != null && this.placePos != null && this.canPlaceAt(this.placePos)) {
                  this.host.level.setBlock(this.placePos, this.carried, 3);
               }

               this.carried = null;
               this.cooldown = 100;
               this.phase = AIDisableBeaconIki.Phase.COOLDOWN;
               break;
            case COOLDOWN:
               if (this.cooldown <= 0) {
                  this.phase = AIDisableBeaconIki.Phase.SEARCH;
               }
         }

      }
   }

   private boolean canPlaceAt(BlockPos pos) {
      if (!this.host.level.hasChunkAt(pos)) {
         return false;
      } else {
         BlockState st = this.host.level.getBlockState(pos);
         return st.getMaterial().func_76222_j() || st.getBlock() == Blocks.AIR;
      }
   }

   private boolean isBeaconStillActive() {
      if (this.targetBeacon == null) {
         return false;
      } else {
         TileEntity te = this.host.level.getBlockEntity(this.targetBeacon.getBlockPos());
         if (!(te instanceof TileEntityBeacon)) {
            return false;
         } else {
            return ((TileEntityBeacon)te).func_191979_s() > 0;
         }
      }
   }

   private void flyTo(BlockPos pos, double speed) {
      this.host.getMoveControl().setWantedPosition((double)pos.getX() + (double)0.5F, (double)pos.getY(), (double)pos.getZ() + (double)0.5F, speed);
      this.host.getLookControl().setLookAt((double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F, 30.0F, 30.0F);
   }

   private TileEntityBeacon findNearestEmittingBeacon() {
      double bestD2 = (double)4096.0F;
      TileEntityBeacon best = null;

      for(TileEntity te : this.host.level.field_147482_g) {
         if (te instanceof TileEntityBeacon) {
            BlockPos p = te.getBlockPos();
            double d2 = this.host.distanceToSqr((double)p.getX() + (double)0.5F, (double)p.getY() + (double)0.5F, (double)p.getZ() + (double)0.5F);
            if (!(d2 > bestD2) && this.isBeaconEmitting(p)) {
               best = (TileEntityBeacon)te;
               bestD2 = d2;
            }
         }
      }

      return best;
   }

   private boolean isPickupStillValid(BlockPos p) {
      if (!this.host.level.hasChunkAt(p)) {
         return false;
      } else if (!this.host.level.isEmptyBlock(p.above())) {
         return false;
      } else {
         BlockState st = this.host.level.getBlockState(p);
         return this.host.level.getBlockEntity(p) != null ? false : this.isPickupWhitelisted(st.getBlock());
      }
   }

   private boolean isBeaconEmitting(BlockPos beacon) {
      if (beacon == null) {
         return false;
      } else {
         TileEntity te = this.host.level.getBlockEntity(beacon);
         if (!(te instanceof TileEntityBeacon)) {
            return false;
         } else if (((TileEntityBeacon)te).func_191979_s() <= 0) {
            return false;
         } else {
            int top = this.host.level.getMaxBuildHeight();

            for(int y = beacon.getY() + 1; y < top; ++y) {
               BlockPos q = new BlockPos(beacon.getX(), y, beacon.getZ());
               Block b = this.host.level.getBlockState(q).getBlock();
               if (b != Blocks.AIR && b != Blocks.GLASS && b != Blocks.field_150399_cn && b != Blocks.field_150397_co) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private BlockPos pickBeamPlacement(BlockPos beacon) {
      BlockPos p = this.pickBeamPlacementStrict(beacon);
      if (p == null) {
         p = this.pickBeamPlacementLoose(beacon);
      }

      return p;
   }

   private BlockPos pickBeamPlacementStrict(BlockPos beacon) {
      int bx = beacon.getX();
      int by = beacon.getY();
      int bz = beacon.getZ();
      int top = this.host.level.getMaxBuildHeight();

      for(int y = Math.min(top - 1, by + 64); y >= by + 1; --y) {
         BlockPos c = new BlockPos(bx, y, bz);
         if (this.canPlaceAt(c) && this.hasAttachSupport(c) && this.hasLineOfSightTo(c)) {
            return c;
         }
      }

      for(int y = by + 1; y < Math.min(top, by + 64); ++y) {
         BlockPos c = new BlockPos(bx, y, bz);
         if (this.canPlaceAt(c) && this.hasAttachSupport(c) && this.hasLineOfSightTo(c)) {
            return c;
         }
      }

      return null;
   }

   private boolean hasAttachSupport(BlockPos pos) {
      for(Direction f : Direction.values()) {
         BlockPos n = pos.getCollisionShape(f);
         if (this.host.level.hasChunkAt(n)) {
            BlockState ns = this.host.level.getBlockState(n);
            if (ns.getBlock() != Blocks.AIR && ns.isSideSolid(this.host.level, n, f.getOpposite())) {
               return true;
            }
         }
      }

      return false;
   }

   private BlockPos pickBeamPlacementLoose(BlockPos beacon) {
      int bx = beacon.getX();
      int by = beacon.getY();
      int bz = beacon.getZ();
      int top = this.host.level.getMaxBuildHeight();

      for(int y = Math.min(top - 1, by + 64); y >= by + 1; --y) {
         BlockPos c = new BlockPos(bx, y, bz);
         if (this.canPlaceAt(c) && this.hasAttachSupport(c)) {
            return c;
         }
      }

      for(int y = by + 1; y < Math.min(top, by + 64); ++y) {
         BlockPos c = new BlockPos(bx, y, bz);
         if (this.canPlaceAt(c) && this.hasAttachSupport(c)) {
            return c;
         }
      }

      return null;
   }

   private boolean hasLineOfSightTo(BlockPos pos) {
      double ex = this.host.getX();
      double ey = this.host.getY() + (double)this.host.getStandingEyeHeight();
      double ez = this.host.getZ();
      Vector3d start = new Vector3d(ex, ey, ez);
      Vector3d end = new Vector3d((double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F);
      RayTraceResult hit = this.host.level.func_147447_a(start, end, false, true, false);
      return hit == null || hit.getType() == Type.MISS;
   }

   private BlockPos findNearbyPickupBlock() {
      BlockPos origin = new BlockPos(this.host);
      int r = 6;

      for(int dy = -1; dy <= 1; ++dy) {
         for(int dx = -r; dx <= r; ++dx) {
            for(int dz = -r; dz <= r; ++dz) {
               BlockPos p = origin.offset(dx, dy, dz);
               if (this.host.level.hasChunkAt(p)) {
                  BlockState st = this.host.level.getBlockState(p);
                  Block b = st.getBlock();
                  if (this.isPickupWhitelisted(b) && this.host.level.getBlockEntity(p) == null && this.host.level.isEmptyBlock(p.above()) && b != Blocks.field_150461_bJ) {
                     return p;
                  }
               }
            }
         }
      }

      return null;
   }

   private boolean isPickupWhitelisted(Block b) {
      return b == Blocks.DIRT || b == Blocks.GRASS_BLOCK || b == Blocks.SAND || b == Blocks.GRAVEL || b == Blocks.COBBLESTONE || b == Blocks.NETHERRACK;
   }

   private TileEntityBeacon findNearestActiveBeacon() {
      double bestD2 = (double)4096.0F;
      TileEntityBeacon best = null;

      for(TileEntity te : this.host.level.field_147482_g) {
         if (te instanceof TileEntityBeacon) {
            BlockPos p = te.getBlockPos();
            double d2 = this.host.distanceToSqr((double)p.getX() + (double)0.5F, (double)p.getY() + (double)0.5F, (double)p.getZ() + (double)0.5F);
            if (!(d2 > bestD2)) {
               TileEntityBeacon b = (TileEntityBeacon)te;
               if (b.func_191979_s() > 0) {
                  best = b;
                  bestD2 = d2;
               }
            }
         }
      }

      return best;
   }

   private static enum Phase {
      SEARCH,
      PICK_TARGET_BLOCK,
      MOVE_TO_BLOCK,
      PICKUP,
      MOVE_TO_BEAM,
      PLACE,
      COOLDOWN;
   }
}
