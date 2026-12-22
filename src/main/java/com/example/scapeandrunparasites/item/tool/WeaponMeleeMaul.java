package com.example.scapeandrunparasites.item.tool;

import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WeaponMeleeMaul extends WeaponToolMeleeBase {
    public WeaponMeleeMaul(IItemTier tier, String name, double attackSpeed, float range, float attackDamage, boolean fear, byte id) {
        super(tier, name, attackSpeed, range, attackDamage, fear, id);
    }

    @Override
    @Nullable
    public Item getNext() {
        return this == SRPItems.weapon_maul.get() ? SRPItems.weapon_maulSentient.get() : null;
    }

   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      boolean flag = super.hurtEnemy(stack, target, attacker);
      if (flag && this.calling && attacker instanceof PlayerEntity && target.getHealth() <= 0.0F) {
         PlayerEntity player = (PlayerEntity)attacker;
         if (!player.getEntityData().getBoolean("srp_maul_charged_aoe")) {
            return flag;
         }

         int times = 2;
         if (this.calling) {
            times = 5;
         }

         for(int i = 0; i <= times; ++i) {
            this.hitTarget(stack, target, player);
         }

         if (target.getHealth() <= 0.0F) {
            CompoundNBT compound = stack.getTag();
            if (compound == null) {
               compound = new CompoundNBT();
            }

            if (compound.contains("srpkills")) {
               int key = (int)((float)compound.getInt("srpkills") + target.getMaxHealth());
               compound.putInt("srpkills", key);
            } else {
               compound.putInt("srpkills", (int)target.getMaxHealth());
            }
         }
      }

      return flag;
   }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + this.idTool).withStyle(TextFormatting.YELLOW));
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + (this.idTool * 10)).withStyle(TextFormatting.RED));
        if (this.calling && SRPConfigSystems.useScent) {
            tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + (this.idTool * 100)).withStyle(TextFormatting.BLACK));
        }
    }

   public UseAction getUseAnimation(ItemStack stack) {
      return this.calling ? UseAction.BOW : UseAction.NONE;
   }

   public int getUseDuration(ItemStack stack) {
      return this.calling ? 72000 : 0;
   }

   private void doMaulSlam(World world, PlayerEntity player, ItemStack stack) {
      AxisAlignedBB bb = player.getBoundingBox().inflate((double)4.0F, (double)1.5F, (double)4.0F);
      List<LivingEntity> list = world.getEntitiesOfClass(LivingEntity.class, bb);
      ItemStack held = player.getMainHandItem();
      float base = (float)player.getAttribute(Attributes.ATTACK_DAMAGE).getValue();

      for(LivingEntity e : list) {
         if (e != player && e.isAlive() && !e.isAlliedTo(player) && !player.isAlliedTo(e) && (!(e instanceof IEntityOwnable) || ((IEntityOwnable)e).func_184753_b() == null)) {
            float bonus = 0.0F;
            if (!held.isEmpty()) {
               bonus = EnchantmentHelper.getDamageBonus(held, e.getMobType());
            }

            float slamDamage = (base + bonus) * 2.0F;
            e.hurt(DamageSource.playerAttack(player), slamDamage);
            double dx = e.getX() - player.getX();
            double dz = e.getZ() - player.getZ();
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1.0E-4) {
               dx = (double)0.0F;
               dz = (double)0.0F;
               len = (double)1.0F;
            }

            double nx = dx / len;
            double nz = dz / len;
            e.yd = Math.max(e.yd, 0.85);
            e.xd += nx * (double)1.25F;
            e.zd += nz * (double)1.25F;
            e.hurtMarked = true;
            e.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 200, 0));
            e.addEffect(new EffectInstance(Effects.WEAKNESS, 200, 0));
         }
      }

      if (world instanceof ServerWorld) {
         ((ServerWorld)world).sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + (double)1.0F, player.getZ(), 16, 1.4, (double)0.25F, 1.4, (double)0.0F, new int[0]);
      }

      if (!world.isClientSide) {
         player.getEntityData().putBoolean("srp_maul_charged_aoe", false);
      }

      this.spawnGroundShake(world, player);
      world.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SRPSounds.VENGEANCE_ROCK.get(), SoundCategory.PLAYERS, 0.9F, 0.9F);
      stack.hurtAndBreak(1, player);
   }

   private void armPendingSlam(CompoundNBT ptag, int maxTicks) {
      ptag.putBoolean("srp_maul_slam_pending", true);
      ptag.putInt("srp_maul_slam_pending_t", maxTicks);
      ptag.putInt("srp_maul_slam_delay", 1);
   }

   public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (this.calling) {
         if (!world.isClientSide) {
            CompoundNBT ptag = player.getEntityData();
            if (player.isShiftKeyDown() && ptag.getBoolean("srp_maul_slam_pending") && !player.onGround) {
               this.forceDrop(player);
               return new ActionResult(ActionResultType.SUCCESS, stack);
            }
         }

         if (player.getCooldowns().isOnCooldown(this)) {
            return new ActionResult(ActionResultType.PASS, stack);
         } else {
            player.startUsingItem(hand);
            return new ActionResult(ActionResultType.SUCCESS, stack);
         }
      } else if (player.getCooldowns().isOnCooldown(this)) {
         return new ActionResult(ActionResultType.PASS, stack);
      } else {
         player.swing(hand);
         if (!world.isClientSide) {
            this.doMaulSlam(world, player, stack);
            player.getCooldowns().addCooldown(this, 200);
         }

         return new ActionResult(ActionResultType.SUCCESS, stack);
      }
   }

   private void forceDrop(PlayerEntity player) {
      player.yd = (double)-3.5F;
      player.hurtMarked = true;
      player.fallDistance = 0.0F;
   }

   public boolean func_111207_a(ItemStack stack, PlayerEntity player, LivingEntity target, Hand hand) {
      if (this.calling) {
         return false;
      } else if (player.getCooldowns().isOnCooldown(this)) {
         return false;
      } else {
         player.swing(hand);
         if (!player.level.isClientSide) {
            this.doMaulSlam(player.level, player, stack);
            player.getCooldowns().addCooldown(this, 200);
         }

         return true;
      }
   }

   public boolean onLeftClickEntity(ItemStack stack, PlayerEntity player, Entity entity) {
      return this.calling ? false : false;
   }

   private void spawnGroundShake(World world, PlayerEntity player) {
      if (world instanceof ServerWorld) {
         ServerWorld ws = (ServerWorld)world;
         int r = (int)Math.ceil((double)4.0F);
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

         for(int dx = -r; dx <= r; ++dx) {
            for(int dz = -r; dz <= r; ++dz) {
               double dist2 = (double)(dx * dx + dz * dz);
               if (!(dist2 > (double)16.0F)) {
                  int x = (int)Math.floor(player.getX()) + dx;
                  int z = (int)Math.floor(player.getZ()) + dz;
                  int baseY = (int)Math.floor(player.getBoundingBox().minY);
                  int groundY = -1;

                  for(int dy = 2; dy >= -6; --dy) {
                     int y = baseY + dy;
                     pos.set(x, y, z);
                     BlockState state = world.getBlockState(pos);
                     if (state.getMaterial() != Material.AIR && state.getMaterial() != Material.WATER && state.getMaterial() != Material.LAVA) {
                        groundY = y;
                        break;
                     }
                  }

                  if (groundY >= 0) {
                     pos.set(x, groundY, z);
                     BlockState ground = world.getBlockState(pos);
                     if (ground.getMaterial() != Material.AIR) {
                        int stateId = Block.getId(ground);
                        ws.sendParticles(ParticleTypes.BLOCK_CRACK, (double)x + (double)0.5F, (double)groundY + 1.02, (double)z + (double)0.5F, 6, 0.35, 0.06, 0.35, 0.15, new int[]{stateId});
                     }
                  }
               }
            }
         }

      }
   }

   public void releaseUsing(ItemStack stack, World world, LivingEntity entityLiving, int timeLeft) {
      if (this.calling) {
         if (entityLiving instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)entityLiving;
            if (!player.getCooldowns().isOnCooldown(this)) {
               int used = this.getUseDuration(stack) - timeLeft;
               if (used >= 6) {
                  float charge = this.getBowCharge(used);
                  if (!(charge <= 0.0F)) {
                     Vector3d look = player.func_70040_Z();
                     if (!(look.length() < 0.001)) {
                        double y = look.y;
                        if (y > 0.95) {
                           y = 0.95;
                        }

                        if (y < (double)-0.25F) {
                           y = (double)-0.25F;
                        }

                        Vector3d dir = new Vector3d(look.x, y, look.z);
                        if (!(dir.length() < 0.001)) {
                           dir = dir.normalize();
                           double totalDist = (double)16.0F * (double)charge;
                           int dashTicks = Math.max(3, (int)Math.ceil((double)(4.0F * charge)));
                           if (!world.isClientSide) {
                              CompoundNBT ptag = player.getEntityData();
                              ptag.putBoolean("srp_maul_dash", true);
                              ptag.putInt("srp_maul_dash_t", dashTicks);
                              ptag.putInt("srp_maul_dash_orig", dashTicks);
                              ptag.putBoolean("srp_maul_charged_aoe", true);
                              ptag.putDouble("srp_maul_dash_dx", dir.x);
                              ptag.putDouble("srp_maul_dash_dy", dir.y);
                              ptag.putDouble("srp_maul_dash_dz", dir.z);
                              ptag.putDouble("srp_maul_dash_total", totalDist);
                              ptag.putString("srp_maul_dash_item", this.getRegistryName().toString());
                              ptag.putBoolean("srp_maul_slam_pending", false);
                              ptag.putInt("srp_maul_slam_pending_t", 0);
                              ptag.putInt("srp_maul_slam_delay", 0);
                              player.getCooldowns().addCooldown(this, 500);
                           }

                        }
                     }
                  }
               }
            }
         }
      }
   }

   private float getBowCharge(int chargeTicks) {
      float f = (float)chargeTicks / 20.0F;
      f = (f * f + f * 2.0F) / 3.0F;
      if (f > 1.0F) {
         f = 1.0F;
      }

      return f;
   }

   private RayTraceResult rayTraceEntities(World world, PlayerEntity player, Vector3d start, Vector3d end) {
      Entity closest = null;
      Vector3d closestHit = null;
      double closestDist = start.func_72436_e(end);
      AxisAlignedBB box = player.getBoundingBox().expandTowards(end.x - start.x, end.y - start.y, end.z - start.z).inflate((double)1.0F);

      for(Entity e : world.getEntities(player, box)) {
         if (e.isPickable()) {
            AxisAlignedBB eb = e.getBoundingBox().inflate(0.3);
            RayTraceResult r = eb.func_72327_a(start, end);
            if (r != null) {
               double d = start.func_72436_e(r.field_72307_f);
               if (d < closestDist) {
                  closestDist = d;
                  closest = e;
                  closestHit = r.field_72307_f;
               }
            }
         }
      }

      if (closest == null) {
         return null;
      } else {
         RayTraceResult out = new RayTraceResult(closest, closestHit);
         out.getType() = Type.ENTITY;
         return out;
      }
   }

   public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, world, entity, slot, selected);
      if (this.calling) {
         if (entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)entity;
            CompoundNBT ptag = player.getEntityData();
            ItemStack held = player.getMainHandItem();
            ItemStack slamStack = !held.isEmpty() && held.getItem() == this ? held : stack;
            if (!world.isClientSide && ptag.getBoolean("srp_maul_slam_pending")) {
               int delay = ptag.getInt("srp_maul_slam_delay");
               if (delay > 0) {
                  ptag.putInt("srp_maul_slam_delay", delay - 1);
                  player.fallDistance = 0.0F;
                  return;
               }

               int t = ptag.getInt("srp_maul_slam_pending_t");
               boolean landed = player.onGround || player.field_70124_G && player.yd <= (double)0.0F || player.isInLava() || player.isInWater();
               if (landed) {
                  this.doMaulSlam(world, player, slamStack);
                  ptag.putBoolean("srp_maul_slam_pending", false);
                  ptag.putInt("srp_maul_slam_pending_t", 0);
                  ptag.putInt("srp_maul_slam_delay", 0);
               } else if (t <= 0) {
                  ptag.putBoolean("srp_maul_slam_pending", false);
                  ptag.putInt("srp_maul_slam_pending_t", 0);
                  ptag.putInt("srp_maul_slam_delay", 0);
               } else {
                  ptag.putInt("srp_maul_slam_pending_t", t - 1);
                  player.fallDistance = 0.0F;
               }
            }

            if (ptag.getBoolean("srp_maul_dash")) {
               ItemStack heldMain = player.getMainHandItem();
               if (selected && !heldMain.isEmpty() && heldMain.getItem() == this) {
                  if (!ptag.getString("srp_maul_dash_item").equals(this.getRegistryName().toString())) {
                     ptag.putBoolean("srp_maul_dash", false);
                     if (!world.isClientSide) {
                        this.armPendingSlam(ptag, 200);
                     }

                  } else {
                     int ticksLeft = ptag.getInt("srp_maul_dash_t");
                     int origTicks = ptag.getInt("srp_maul_dash_orig");
                     if (ticksLeft > 0 && origTicks > 0) {
                        double dx = ptag.getDouble("srp_maul_dash_dx");
                        double dy = ptag.getDouble("srp_maul_dash_dy");
                        double dz = ptag.getDouble("srp_maul_dash_dz");
                        double totalDist = ptag.getDouble("srp_maul_dash_total");
                        double step = totalDist / (double)origTicks;
                        player.fallDistance = 0.0F;
                        if (!world.isClientSide) {
                           Vector3d start = new Vector3d(player.getX(), player.getY() + (double)player.getStandingEyeHeight(), player.getZ());
                           Vector3d end = start.add(dx * step, dy * step, dz * step);
                           RayTraceResult hitE = this.rayTraceEntities(world, player, start, end);
                           if (hitE != null && hitE.getType() == Type.ENTITY && hitE.Type instanceof LivingEntity) {
                              this.doMaulSlam(world, player, slamStack);
                              LivingEntity t = (LivingEntity)hitE.Type;
                              float base = (float)player.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
                              t.hurt(DamageSource.playerAttack(player), base * 2.0F);
                              ptag.putBoolean("srp_maul_dash", false);
                              return;
                           }

                           RayTraceResult hitB = world.func_147447_a(start, end, false, true, false);
                           if (hitB != null && hitB.getType() == Type.BLOCK) {
                              this.armPendingSlam(ptag, 200);
                              ptag.putBoolean("srp_maul_dash", false);
                              return;
                           }

                           player.xd = dx * step;
                           player.zd = dz * step;
                           player.yd = dy * step;
                           if (player.yd < (double)-1.25F) {
                              player.yd = (double)-1.25F;
                           }

                           if (player.yd > (double)1.25F) {
                              player.yd = (double)1.25F;
                           }

                           player.hurtMarked = true;
                           ptag.putInt("srp_maul_dash_t", ticksLeft - 1);
                        }

                     } else {
                        if (!world.isClientSide) {
                           this.armPendingSlam(ptag, 200);
                        }

                        ptag.putBoolean("srp_maul_dash", false);
                     }
                  }
               } else {
                  ptag.putBoolean("srp_maul_dash", false);
                  if (!world.isClientSide) {
                     this.armPendingSlam(ptag, 200);
                  }

               }
            }
         }
      }
   }
   private static final int MAUL_COOLDOWN_TICKS = 200;
   private static final int DEBUFF_TICKS = 200;
   private static final double SLAM_RADIUS = (double)4.0F;
   private static final double KNOCKUP = 0.85;
   private static final double PUSH = (double)1.25F;
   private static final String NBT_DASH = "srp_maul_dash";
   private static final String NBT_DASH_TICKS = "srp_maul_dash_t";
   private static final String NBT_DASH_DX = "srp_maul_dash_dx";
   private static final String NBT_DASH_DZ = "srp_maul_dash_dz";
   private static final String NBT_DASH_ITEM = "srp_maul_dash_item";
   private static final String NBT_DASH_DY = "srp_maul_dash_dy";
   private static final String NBT_DASH_TOTAL = "srp_maul_dash_total";
   private static final String NBT_DASH_ORIG = "srp_maul_dash_orig";
   private static final String NBT_SLAM_PENDING = "srp_maul_slam_pending";
   private static final String NBT_SLAM_PENDING_T = "srp_maul_slam_pending_t";
   private static final String NBT_SLAM_DELAY = "srp_maul_slam_delay";
   private static final String NBT_CHARGED_AOE = "srp_maul_charged_aoe";
   private static final double DASH_MAX_UP = 0.95;
   private static final double DASH_MAX_DOWN = (double)-0.25F;
   private static final int SLAM_WAIT_MAX_TICKS = 200;
   private static final int SENTIENT_DASH_TICKS = 4;
   private static final double SENTIENT_DASH_DIST = (double)16.0F;
   private static final int SENTIENT_COOLDOWN_TICKS = 500;
   private static final int SENTIENT_MIN_CHARGE_TICKS = 6;
}
