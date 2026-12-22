package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.Iterator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.GameRules;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class PearlEvents {
   private static final ResourceLocation SIM = new ResourceLocation("srparasites", "sim_enderman");
   private static final ResourceLocation FERAL = new ResourceLocation("srparasites", "fer_enderman");
   private static final ResourceLocation ASSIMARA = new ResourceLocation("srparasites", "mar_enderman");
   private static final ResourceLocation SIM_HEAD = new ResourceLocation("srparasites", "sim_endermanhead");

   @SubscribeEvent
   public static void onLivingDrops(LivingDropsEvent e) {
      if (!e.getEntity().level.isClientSide) {
         ResourceLocation id = EntityList.getType(e.getEntity());
         if (id != null) {
            float chance = 0.0F;
            if (id.equals(SIM)) {
               chance = 0.1F;
            } else if (id.equals(FERAL)) {
               chance = 0.3F;
            } else if (id.equals(ASSIMARA)) {
               chance = 0.4F;
            }

            if (!(chance <= 0.0F)) {
               if (e.getEntity().level.random.nextFloat() < chance) {
                  ItemStack drop = new ItemStack(SRPItems.pearl.get());
                  e.getDrops().add(new ItemEntity(e.getEntity().level, e.getEntity().getX(), e.getEntity().getY(), e.getEntity().getZ(), drop));
               }

            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerDrops(PlayerDropsEvent e) {
      PlayerEntity player = e.getEntityPlayer();
      GameRules rules = player.level.getGameRules();
      if (SRPConfigMobs.pearlDestroyedOnBeholderKill) {
         if (!rules.getBoolean("keepInventory")) {
            DamageSource src = e.getSource();
            if (src != null) {
               Entity killer = src.getEntity();
               if (killer instanceof LivingEntity) {
                  ResourceLocation killerId = EntityList.getType(killer);
                  if (killerId != null) {
                     boolean isBeholder = killerId.equals(SIM) || killerId.equals(SIM_HEAD) || killerId.equals(FERAL) || killerId.equals(ASSIMARA);
                     if (isBeholder) {
                        Iterator<ItemEntity> it = e.getDrops().iterator();

                        while(it.hasNext()) {
                           ItemEntity ent = (ItemEntity)it.next();
                           ItemStack s = ent.func_92059_d();
                           if (s != null && s.getItem() == SRPItems.pearl.get()) {
                              it.remove();
                           }
                        }

                     }
                  }
               }
            }
         }
      }
   }
}
