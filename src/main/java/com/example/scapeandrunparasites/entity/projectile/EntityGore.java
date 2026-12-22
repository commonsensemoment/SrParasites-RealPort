package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.block.BlockInfestedRemain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.tile.TileEntityCanister;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

public class EntityGore extends Entity {
   private static final DataParameter<Integer> SKIN = EntityDataManager.defineId(EntityGore.class, DataSerializers.INT);
   private int groun;
   private byte type;
   public ArrayList<String> inbBlockName;
   public ArrayList<Integer> inbBlockNumber;
   public String entityName;

   public EntityGore(EntityType<? extends EntityGore> type, World worldIn) {
      super(type, worldIn);
      this.noCulling = true;
   }

   public EntityGore(World worldIn) {
      this(SRPEntities.GORE.get(), worldIn);
   }

   public EntityGore(World worldIn, double x, double y, double z, LivingEntity igniter, float stren) {
      this(worldIn);
      this.setPos(x, y, z);
      float f = (float) (Math.random() * (Math.PI * 2.0D));
      this.setDeltaMovement((double) (-((float) Math.sin((double) f)) * 0.02F), 0.2D, (double) (-((float) Math.cos((double) f)) * 0.02F));
      this.xo = x;
      this.yo = y;
      this.zo = z;
      this.inbBlockName = new ArrayList<String>();
      this.inbBlockNumber = new ArrayList<Integer>();
   }

   @Override
   protected void defineSynchedData() {
      this.entityData.define(SKIN, 0);
   }

   @Override
   protected boolean isMovementNoisy() {
      return false;
   }

   @Override
   public boolean isPickable() {
      return false;
   }

   public void tick() {
      if (this.tickCount % 20 == 0 && this.level.getBlockState(this.blockPosition()).getMaterial() == Material.WATER) {
         this.remove();
      } else {
         this.xo = this.getX();
         this.yo = this.getY();
         this.zo = this.getZ();
         if (!this.isNoGravity()) {
            this.yd -= (double)0.04F;
         }

         this.move(MoverType.SELF, this.xd, this.yd, this.zd);
         this.xd *= (double)0.98F;
         this.yd *= (double)0.98F;
         this.zd *= (double)0.98F;
         if (this.onGround) {
            this.xd *= (double)0.7F;
            this.zd *= (double)0.7F;
         }

         this.updateInWaterStateAndDoFluidPushing();
         if (this.level.isClientSide && this.tickCount % 5 == 0 && !this.onGround) {
            switch (this.getSkin()) {
               case 1:
                  for(int i = 0; i <= 0; ++i) {
                     this.spawnParticles(SRPEnumParticle.GSPLASH, 0, 0, 0);
                     this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
                  }
                  break;
               case 2:
                  for(int i = 0; i <= 0; ++i) {
                     this.spawnParticles(SRPEnumParticle.GCLOUD, 150, 0, 0);
                     this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
                  }
                  break;
               case 3:
                  for(int i = 0; i <= 0; ++i) {
                     this.spawnParticles(SRPEnumParticle.GCLOUD, 200, 200, 0);
                     this.spawnParticles(SRPEnumParticle.GSPLASH, 3, -1, -1);
                  }
                  break;
               case 4:
                  for(int i = 0; i <= 0; ++i) {
                     this.spawnParticles(SRPEnumParticle.GSPLASH, 0, 0, 0);
                  }
            }
         }

         if (this.onGround) {
            ++this.groun;
         }

         if (this.tickCount >= 200) {
            this.remove();
         }

         if (this.groun >= 1) {
            if (!this.level.isClientSide) {
               switch (this.type) {
                  case 1:
                     this.placeBlood(SRPBlocks.goreSim.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SMALL));
                     break;
                  case 2:
                     this.placeBlood(SRPBlocks.gorePri.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SMALL));
                     break;
                  case 3:
                     this.placeBlood(SRPBlocks.goreAda.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SMALL));
                     break;
                  case 4:
                     this.placeBlood(SRPBlocks.gorePur.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SMALL));
                     break;
                  case 5:
                     this.placeBlood(SRPBlocks.goreFer.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SMALL));
                     break;
                  case 6:
                     this.placeBlood(SRPBlocks.goreMar.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SMALL));
                     break;
                  case 10:
                     Block block = this.level.getBlockState(this.blockPosition()).getBlock();
                     if (block != Blocks.AIR && block != Blocks.GRASS_BLOCK) {
                        BlockPos helper = this.blockPosition();
                        int i = 4;

                        for(int rand = this.random.nextInt(4); i >= 0; rand = (rand + 1) % 4) {
                           --i;
                           helper = directionToSpread(this.blockPosition(), rand);
                           block = this.level.getBlockState(helper).getBlock();
                           if (block == Blocks.AIR || block == Blocks.GRASS_BLOCK) {
                              this.level.setBlock(helper, SRPBlocks.ParasiteCanisterActive.get().defaultBlockState(), 3);
                              this.addCystItems(helper);
                              this.remove();
                              return;
                           }
                        }

                        this.level.setBlock(this.blockPosition(), SRPBlocks.ParasiteCanisterActive.get().defaultBlockState(), 3);
                        this.addCystItems(this.blockPosition());
                     } else {
                        this.level.setBlock(this.blockPosition(), SRPBlocks.ParasiteCanisterActive.get().defaultBlockState(), 3);
                        this.addCystItems(this.blockPosition());
                     }
                     break;
                  case 11:
                     Block block = this.level.getBlockState(this.blockPosition()).getBlock();
                     if (block != Blocks.AIR && block != Blocks.GRASS_BLOCK) {
                        BlockPos helper = this.blockPosition();
                        int i = 4;

                        for(int rand = this.random.nextInt(4); i >= 0; rand = (rand + 1) % 4) {
                           --i;
                           helper = directionToSpread(this.blockPosition(), rand);
                           block = this.level.getBlockState(helper).getBlock();
                           if (block == Blocks.AIR || block == Blocks.GRASS_BLOCK) {
                              this.level.setBlock(helper, SRPBlocks.dodN.get().defaultBlockState(), 3);
                              this.remove();
                              return;
                           }
                        }
                     } else {
                        this.level.setBlock(this.blockPosition(), SRPBlocks.dodN.get().defaultBlockState(), 3);
                     }
                     break;
                  case 12:
                     BlockState state = SRPBlocks.InfestRemain.get().func_176203_a(1);
                     Block block22 = this.level.getBlockState(this.blockPosition()).getBlock();
                     if ((block22 == Blocks.AIR || block22 instanceof BushBlock) && block22 != SRPBlocks.goreSim.get()) {
                        this.level.setBlock(this.blockPosition(), state);
                     } else {
                        BlockPos helper = this.blockPosition();
                        int i = 4;
                        int rand = this.random.nextInt(4);
                        int ccc = 0;

                        while(i >= 0) {
                           --i;
                           helper = directionToSpread(this.blockPosition(), rand);
                           block22 = this.level.getBlockState(helper).getBlock();
                           if ((block22 == Blocks.AIR || block22 instanceof BushBlock) && block22 != SRPBlocks.goreSim.get()) {
                              this.level.setBlock(helper, state);
                              ++ccc;
                              if (ccc > 2) {
                                 return;
                              }

                              rand = (rand + 1) % 4;
                           } else {
                              rand = (rand + 1) % 4;
                           }
                        }
                     }
                     break;
                  case 111:
                     if (this.entityName != null && this.level.getBlockState(this.blockPosition().below()).isSolidRender() && (this.level.getBlockState(this.blockPosition()).getBlock() instanceof BushBlock || this.level.getBlockState(this.blockPosition()).getBlock() == Blocks.AIR)) {
                        this.level.setBlock(this.blockPosition(), SRPBlocks.goreSim.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.BIG));
                        EntityRemain nnn = new EntityRemain(this.level);
                        nnn.moveTo((double)this.blockPosition().getX() + (double)0.5F, (double)this.blockPosition().getY(), (double)this.blockPosition().getZ() + (double)0.5F, 0.0F, 0.0F);
                        nnn.setParasite(this.entityName);
                        nnn.setSkin((byte)this.getSkin());
                        nnn.setGoal(20 * SRPConfig.feralRemainValue);
                        this.level.addFreshEntity(nnn);
                     }
               }
            }

            this.remove();
            if (this.level.isClientSide) {
               for(int k = 0; k < 10; ++k) {
                  this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
               }
            }
         }

      }
   }
   private void addCystItems(BlockPos pos) {
      if (this.inbBlockName != null && !this.inbBlockName.isEmpty()) {
         TileEntity tileentity = this.level.getBlockEntity(pos);
         if (tileentity instanceof TileEntityCanister) {
            TileEntityCanister cyst = (TileEntityCanister) tileentity;
            List preDrops = new ArrayList();
            int loop = 0;
            for (int i = 0; this.inbBlockName.size() > i; ++i) {
               String[] here = this.inbBlockName.get(i).split(";");
               String name = here[0];
               Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(name));
               if (block == null) {
                  continue;
               }
               for (; this.inbBlockNumber.get(i) > loop; ++loop) {
                  boolean fat = true;
                  try {
                     if (this.level instanceof ServerWorld) {
                        preDrops.addAll(Block.getDrops(block.defaultBlockState(), (ServerWorld) this.level, pos, (TileEntity) null));
                        fat = false;
                     }
                  } catch (Exception var13) {
                  }
                  if (fat) {
                     preDrops.add(new ItemStack(block));
                  }
               }
               cyst.addStack(preDrops);
               loop = 0;
               preDrops = new ArrayList();
            }
         }
      }
   }

   private void placeBlood(BlockState state) {
      Block block = this.level.getBlockState(this.blockPosition()).getBlock();
      if ((block == Blocks.AIR || block instanceof BushBlock) && !(block instanceof BlockGore)) {
         this.level.setBlock(this.blockPosition(), state);
      } else {
         BlockPos helper = this.blockPosition();
         int i = 4;

         for(int rand = this.random.nextInt(4); i >= 0; rand = (rand + 1) % 4) {
            --i;
            helper = directionToSpread(this.blockPosition(), rand);
            block = this.level.getBlockState(helper).getBlock();
            if ((block == Blocks.AIR || block instanceof BushBlock) && !(block instanceof BlockGore)) {
               this.level.setBlock(helper, state);
               return;
            }
         }
      }

   }
   private static BlockPos directionToSpread(BlockPos atm, int choice) {
      switch (choice) {
         case 0:
            return atm.north();
         case 1:
            return atm.east();
         case 2:
            return atm.west();
         default:
            return atm.south();
      }
   }

   public void setType(byte in) {
      this.type = in;
      if (this.type == 12) {
         in = 4;
      }

      if (this.type == 111) {
         in = 1;
      }

      this.setSkin(in);
   }
   public void onLivingUpdate() {
   }
   protected void collideWithNearbyEntities() {
   }
   protected void collideWithEntity(Entity entityIn) {
      entityIn.push(this);
   }
   public void setMotion(double xSpeedIn, double ySpeedIn, double zSpeedIn, double capX, double capY) {
      xSpeedIn = Math.min(xSpeedIn, capX);
      ySpeedIn = Math.min(ySpeedIn, capY);
      zSpeedIn = Math.min(zSpeedIn, capX);
      this.setDeltaMovement(xSpeedIn * (Math.random() * 2.0D - 1.0D), ySpeedIn, zSpeedIn * (Math.random() * 2.0D - 1.0D));
   }
   @Override
   protected void addAdditionalSaveData(CompoundNBT compound) {
      compound.putInt("parasitetype", this.getSkin());
      compound.putInt("bloodtype", this.type);
      ListNBT allResS = new ListNBT();
      ListNBT allResI = new ListNBT();
      if (this.inbBlockName != null) {
         for (int i = 0; this.inbBlockName.size() > i; ++i) {
            String res = this.inbBlockName.get(i);
            CompoundNBT resT = new CompoundNBT();
            resT.putString("block" + i, res);
            allResS.add(resT);
            int resi = this.inbBlockNumber.get(i);
            CompoundNBT resU = new CompoundNBT();
            resU.putInt("block" + i, resi);
            allResI.add(resU);
         }
         compound.put("srpinvblocksname", allResS);
         compound.put("srpinvblocksnumber", allResI);
      }
   }
   @Override
   protected void readAdditionalSaveData(CompoundNBT compound) {
      if (compound.contains("parasitetype", 99)) {
         this.setSkin(compound.getInt("parasitetype"));
      }
      if (compound.contains("bloodtype", 99)) {
         this.type = (byte) compound.getInt("bloodtype");
      }
      if (compound.contains("srpinvblocksname")) {
         ListNBT allResS = compound.getList("srpinvblocksname", 10);
         ListNBT allResI = compound.getList("srpinvblocksnumber", 10);
         if (allResS.size() != allResI.size()) {
            return;
         }
         if (this.inbBlockName == null) {
            this.inbBlockName = new ArrayList();
            this.inbBlockNumber = new ArrayList();
         }
         for (int i = 0; allResS.size() > i; ++i) {
            CompoundNBT resT = allResS.getCompound(i);
            String res = resT.getString("block" + i);
            this.inbBlockName.add(i, res);
            CompoundNBT resU = allResI.getCompound(i);
            int resi = resU.getInt("block" + i);
            this.inbBlockNumber.add(i, resi);
         }
      }
   }
   @Override
   public float getEyeHeight(Pose pose) {
      return 0.0F;
   }
   public int getSkin() {
      return this.entityData.get(SKIN);
   }
   public void setSkin(int texture) {
      this.entityData.set(SKIN, texture);
   }
   @OnlyIn(Dist.CLIENT)
   public void spawnParticles(SRPEnumParticle particleType, int r, int g, int b) {
      double d0 = this.random.nextGaussian() * 0.02D;
      double d1 = this.random.nextGaussian() * 0.02D;
      double d2 = this.random.nextGaussian() * 0.02D;
      ParticleSpawner.spawnParticle(particleType, this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(), d0, d1, d2, r, g, b);
   }
   @Override
   public IPacket<?> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }
   @Override
   public boolean fireImmune() {
      return true;
   }
}