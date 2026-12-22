package com.example.scapeandrunparasites.container;

import com.example.scapeandrunparasites.entity.tile.TileEntityParasiteLoot;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;

public class ContainerParasiteLoot extends Container {
   private final TileEntityParasiteLoot te;
   private int interactionPulse = 0;
   public int clientPulse = 0;
   private static final float MIN_DAMAGE = 0.5F;
   private static final float MAX_DAMAGE = 8.0F;
   private static final DamageSource PARASITIC;

   public ContainerParasiteLoot(InventoryPlayer playerInv, final TileEntityParasiteLoot te, PlayerEntity player) {
      this.te = te;
      int idx = 0;

      for(int r = 0; r < 3; ++r) {
         for(int c = 0; c < 9; ++c) {
            this.addSlot(new Slot(te, idx++, 8 + c * 18, 30 + r * 18) {
               public boolean func_75214_a(ItemStack stack) {
                  return TileEntityParasiteLoot.isValidParasiteLootItem(stack);
               }

               public ItemStack func_190901_a(PlayerEntity p, ItemStack stack) {
                  float f = te.getFullness();
                  float dmg = 0.5F + 7.5F * (1.0F - f);
                  if (!p.level.isClientSide) {
                     ContainerParasiteLoot.this.interactionPulse = ContainerParasiteLoot.this.interactionPulse + 1 & 32767;
                     if (SRPConfigWorld.parasiteLootDamageOnTake && dmg > 0.0F) {
                        p.hurt(ContainerParasiteLoot.PARASITIC, dmg);
                     }

                     ContainerParasiteLoot.this.applyParasiteEffects(p, f);
                  }

                  return super.func_190901_a(p, stack);
               }
            });
         }
      }

      for(int r = 0; r < 3; ++r) {
         for(int c = 0; c < 9; ++c) {
            this.addSlot(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 88 + r * 18));
         }
      }

      for(int i = 0; i < 9; ++i) {
         this.addSlot(new Slot(playerInv, i, 8 + i * 18, 146));
      }

   }

   public boolean func_75145_c(PlayerEntity playerIn) {
      return this.te.func_70300_a(playerIn);
   }

   public ItemStack func_82846_b(PlayerEntity playerIn, int index) {
      ItemStack ret = ItemStack.EMPTY;
      Slot slot = (Slot)this.field_75151_b.get(index);
      if (slot != null && slot.func_75216_d()) {
         ItemStack in = slot.func_75211_c();
         ret = in.copy();
         int teStart = 0;
         int teEnd = 27;
         int invStart = 27;
         int invEnd = 54;
         int hotStart = 54;
         int hotEnd = 63;
         if (index < 27) {
            float fBefore = this.te.getFullness();
            if (!this.moveItemStackTo(in, 27, 63, true)) {
               return ItemStack.EMPTY;
            }

            if (!playerIn.level.isClientSide) {
               if (SRPConfigWorld.parasiteLootDamageOnTake) {
                  float dmg = 0.5F + 7.5F * (1.0F - fBefore);
                  if (dmg > 0.0F) {
                     playerIn.hurt(PARASITIC, dmg);
                  }
               }

               if (fBefore < 1.0F) {
                  int corrosDur;
                  int viralAmp;
                  int viralDur;
                  int corrosAmp;
                  if (fBefore < 0.25F) {
                     corrosAmp = 1;
                     corrosDur = 400;
                     viralAmp = 3;
                     viralDur = 600;
                  } else if (fBefore < 0.5F) {
                     corrosAmp = 1;
                     corrosDur = 200;
                     viralAmp = 2;
                     viralDur = 400;
                  } else if (fBefore < 0.75F) {
                     corrosAmp = 0;
                     corrosDur = 200;
                     viralAmp = 1;
                     viralDur = 200;
                  } else {
                     corrosAmp = 0;
                     corrosDur = 100;
                     viralAmp = 1;
                     viralDur = 100;
                  }

                  playerIn.addEffect(new EffectInstance(SRPPotions.CORRO_E.get(), corrosDur, corrosAmp, false, false));
                  SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), playerIn, viralDur, viralAmp);
               }

               this.interactionPulse = this.interactionPulse + 1 & 32767;
            }
         } else if (index < 54) {
            if (!this.moveItemStackTo(in, 0, 27, false)) {
               if (!this.moveItemStackTo(in, 54, 63, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!playerIn.level.isClientSide) {
               this.interactionPulse = this.interactionPulse + 1 & 32767;
            }
         } else if (index < 63) {
            if (!this.moveItemStackTo(in, 0, 27, false)) {
               if (!this.moveItemStackTo(in, 27, 54, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!playerIn.level.isClientSide) {
               this.interactionPulse = this.interactionPulse + 1 & 32767;
            }
         }

         if (in.isEmpty()) {
            slot.func_75215_d(ItemStack.EMPTY);
         } else {
            slot.func_75218_e();
         }

         if (in.getCount() == ret.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.func_190901_a(playerIn, in);
      }

      return ret;
   }

   private void applyParasiteEffects(PlayerEntity p, float fullness) {
      if (!p.level.isClientSide) {
         int corrosAmp;
         int corrosDur;
         int viralAmp;
         int viralDur;
         if (fullness < 0.25F) {
            corrosAmp = 1;
            corrosDur = 400;
            viralAmp = 3;
            viralDur = 600;
         } else if (fullness < 0.5F) {
            corrosAmp = 1;
            corrosDur = 200;
            viralAmp = 2;
            viralDur = 400;
         } else if (fullness < 0.75F) {
            corrosAmp = 0;
            corrosDur = 200;
            viralAmp = 1;
            viralDur = 200;
         } else {
            if (!(fullness < 1.0F)) {
               return;
            }

            corrosAmp = 0;
            corrosDur = 100;
            viralAmp = 1;
            viralDur = 100;
         }

         p.addEffect(new EffectInstance(SRPPotions.CORRO_E.get(), corrosDur, corrosAmp, false, false));
         SRPPotions.applyStackPotion(SRPPotions.VIRA_E.get(), p, viralDur, viralAmp);
      }
   }

   public void func_75142_b() {
      super.func_75142_b();

      for(IContainerListener l : this.field_75149_d) {
         l.setContainerData(this, 0, this.te.getFullnessField());
         l.setContainerData(this, 1, this.interactionPulse);
      }

   }

   public void func_75137_b(int id, int data) {
      if (id == 1) {
         this.clientPulse = data;
      }

   }

   public void func_75132_a(IContainerListener l) {
      super.func_75132_a(l);
      l.setContainerData(this, 0, this.te.getFullnessField());
      l.setContainerData(this, 1, this.interactionPulse);
   }

   static {
      PARASITIC = DamageSource.MAGIC;
   }
}
