package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

public class SRPArmorSetBase extends ArmorItem {
   public static final int BOOTS_SAVE_COOLDOWN_TICKS = 2400;
   public static final int DEBUFF_TICKS = 200;
   public static final int BOOTS_MIN_FALL_DIST = 6;
   private static final String NBT_ROOT = "SRPArmorCD";
   private static final String NBT_BOOT_CD = "bootsCD";
   private static final String NBT_SET_CD = "setCD";
   private static final String NBT_BOOT_READY = "bootsReadyPlayed";
   private static final String NBT_SET_READY = "setReadyPlayed";
   private final String setKey;
   public static final ArmorItem.ArmorMaterial HIJACKED_MAT;

   public SRPArmorSetBase(String registryName, ArmorItem.ArmorMaterial material, EquipmentSlotType slot, String setKey) {
      super(material, 1, slot);
      this.setKey = setKey;
      this.setRegistryName(new ResourceLocation("srparasites", registryName));
      this.stacksTo("srparasites." + registryName);
      this;
   }

   public SRPArmorSetBase(String registryName) {
      this(registryName, inferMaterial(registryName), inferSlot(registryName), inferSetKey(registryName));
   }

   public String getSetKey() {
      return this.setKey;
   }

   public void onArmorTick(World world, PlayerEntity player, ItemStack stack) {
      if (!world.isClientSide) {
         if (isWearingFullSet(player, this.setKey) && player.hasEffect(SRPPotions.BLEED_E.get())) {
            player.removeEffect(SRPPotions.BLEED_E.get());
         }

      }
   }

   public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
      String layer = slot == EquipmentSlotType.LEGS ? "2" : "1";
      return "srparasites:textures/models/armor/" + this.setKey + "_layer_" + layer + ".png";
   }

   public static boolean isWearingFullSet(PlayerEntity player, String setKey) {
      if (player != null && setKey != null && !setKey.isEmpty()) {
         NonNullList<ItemStack> armor = player.inventory.armor;
         if (armor.size() < 4) {
            return false;
         } else {
            for(ItemStack st : armor) {
               if (st.isEmpty() || !(st.getItem() instanceof SRPArmorSetBase)) {
                  return false;
               }

               if (!((SRPArmorSetBase)st.getItem()).setKey.equals(setKey)) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static String getAnySetKey(PlayerEntity p) {
      if (p == null) {
         return "";
      } else {
         ItemStack head = p.getItemBySlot(EquipmentSlotType.HEAD);
         if (!head.isEmpty() && head.getItem() instanceof SRPArmorSetBase) {
            return ((SRPArmorSetBase)head.getItem()).getSetKey();
         } else {
            ItemStack chest = p.getItemBySlot(EquipmentSlotType.CHEST);
            if (!chest.isEmpty() && chest.getItem() instanceof SRPArmorSetBase) {
               return ((SRPArmorSetBase)chest.getItem()).getSetKey();
            } else {
               ItemStack legs = p.getItemBySlot(EquipmentSlotType.LEGS);
               if (!legs.isEmpty() && legs.getItem() instanceof SRPArmorSetBase) {
                  return ((SRPArmorSetBase)legs.getItem()).getSetKey();
               } else {
                  ItemStack feet = p.getItemBySlot(EquipmentSlotType.FEET);
                  return !feet.isEmpty() && feet.getItem() instanceof SRPArmorSetBase ? ((SRPArmorSetBase)feet.getItem()).getSetKey() : "";
               }
            }
         }
      }
   }

   private static ArmorItem.ArmorMaterial inferMaterial(String regName) {
      String s = regName.toLowerCase(Locale.ROOT);
      if (s.startsWith("hijacked_")) {
         return HIJACKED_MAT;
      } else if (s.contains("leather")) {
         return ArmorMaterial.LEATHER;
      } else if (s.contains("chain")) {
         return ArmorMaterial.CHAIN;
      } else if (s.contains("gold")) {
         return ArmorMaterial.GOLD;
      } else {
         return s.contains("diamond") ? ArmorMaterial.DIAMOND : ArmorMaterial.IRON;
      }
   }

   private static EquipmentSlotType inferSlot(String regName) {
      String s = regName.toLowerCase(Locale.ROOT);
      if (!s.endsWith("_helmet") && !s.endsWith("_helm")) {
         if (!s.endsWith("_chestpiece") && !s.endsWith("_chestplate") && !s.endsWith("_chest")) {
            if (!s.endsWith("_leggings") && !s.endsWith("_legs")) {
               if (s.endsWith("_boots")) {
                  return EquipmentSlotType.FEET;
               } else {
                  throw new IllegalArgumentException("Cannot infer armor slot from registry name: " + regName);
               }
            } else {
               return EquipmentSlotType.LEGS;
            }
         } else {
            return EquipmentSlotType.CHEST;
         }
      } else {
         return EquipmentSlotType.HEAD;
      }
   }

   private static String inferSetKey(String regName) {
      int i = regName.lastIndexOf(95);
      return i > 0 ? regName.substring(0, i) : regName;
   }

   private static CompoundNBT getCDTag(PlayerEntity p) {
      CompoundNBT root = p.getEntityData();
      if (!root.contains("SRPArmorCD")) {
         root.put("SRPArmorCD", new CompoundNBT());
      }

      return root.getCompound("SRPArmorCD");
   }

   private static int getBootsCD(PlayerEntity p) {
      return getCDTag(p).getInt("bootsCD");
   }

   private static int getSetCD(PlayerEntity p) {
      return getCDTag(p).getInt("setCD");
   }

   private static void setBootsCD(PlayerEntity p, int v) {
      CompoundNBT t = getCDTag(p);
      t.putInt("bootsCD", v);
      t.putBoolean("bootsReadyPlayed", false);
   }

   private static void setSetCD(PlayerEntity p, int v) {
      CompoundNBT t = getCDTag(p);
      t.putInt("setCD", v);
      t.putBoolean("setReadyPlayed", false);
   }

   private static void bloodImpact(World w, Entity e) {
      if (w instanceof ServerWorld) {
         ServerWorld ws = (ServerWorld)w;
         double x = e.getX();
         double y = e.getY() + (double)e.height * (double)0.5F;
         double z = e.getZ();
         ws.sendParticles(ParticleTypes.REDSTONE, x, y, z, 0, 0.9, 0.05, 0.05, 1.3, new int[0]);
         ws.sendParticles(ParticleTypes.DAMAGE_INDICATOR, x, y, z, 24, 0.45, 0.35, 0.45, 0.2, new int[0]);
      }
   }

   private static void applyCrashDebuffs(LivingEntity ent) {
      ent.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 200, 1, false, true));
      ent.addEffect(new EffectInstance(Effects.WEAKNESS, 200, 1, false, true));
   }

   @SubscribeEvent
   public static void onLivingHurt(LivingHurtEvent e) {
      if (e.getEntityLiving() instanceof PlayerEntity) {
         PlayerEntity p = (PlayerEntity)e.getEntityLiving();
         String key = getAnySetKey(p);
         if (isHijackedSetKey(key) && isWearingFullSet(p, key)) {
            if (isFireDamage(e.getSource())) {
               float mult = (float)Math.max((double)0.0F, SRPConfigSystems.hijackedArmorFireMult);
               if (mult != 1.0F) {
                  e.setAmount(e.getAmount() * mult);
               }
            }

         }
      }
   }

   private static boolean isFireDamage(DamageSource src) {
      if (src == null) {
         return false;
      } else {
         return src.func_76347_k() || src == DamageSource.field_76371_c || src == DamageSource.field_190095_e || "inFire".equals(src.getMsgId()) || "onFire".equals(src.getMsgId()) || "lava".equals(src.getMsgId());
      }
   }

   private static boolean isHijackedSetKey(String key) {
      if (key != null && !key.isEmpty()) {
         String s = key.toLowerCase(Locale.ROOT);
         return s.startsWith("hijacked_");
      } else {
         return false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      Minecraft mc = Minecraft.getInstance();
      PlayerEntity client = mc.player;
      if (isHijackedSetKey(this.getSetKey())) {
         tooltip.add(TextFormatting.AQUA + I18n.get("tooltip.srparasites.hijacked.fullset_bleed", new Object[0]));
         tooltip.add(TextFormatting.RED + I18n.get("tooltip.srparasites.hijacked.fire_penalty", new Object[]{String.format(Locale.ROOT, "%.2f", SRPConfigSystems.hijackedArmorFireMult)}));
         tooltip.add(TextFormatting.BLUE + I18n.get("tooltip.srparasites.hijacked.boots_save", new Object[0]));
      }

      if (client != null) {
         ItemStack feet = client.getItemBySlot(EquipmentSlotType.FEET);
         if (!feet.isEmpty() && feet.getItem() instanceof SRPArmorSetBase) {
            SRPArmorSetBase bootsItem = (SRPArmorSetBase)feet.getItem();
            if (isHijackedSetKey(bootsItem.getSetKey()) && bootsItem.getSetKey().equals(this.getSetKey())) {
               int bootCd = getBootsCD(client);
               if (bootCd > 0) {
                  tooltip.add(TextFormatting.BLUE + I18n.get("tooltip.srparasites.hijacked.boots_cd", new Object[]{formatTicks(bootCd)}));
               } else {
                  tooltip.add(TextFormatting.BLUE + I18n.get("tooltip.srparasites.ready", new Object[0]));
               }
            }
         }

      }
   }

   @OnlyIn(Dist.CLIENT)
   private static String formatTicks(int ticks) {
      if (ticks <= 0) {
         return "0:00";
      } else {
         int s = (ticks + 19) / 20;
         int m = s / 60;
         int ss = s % 60;
         return String.format(Locale.ROOT, "%d:%02d", m, ss);
      }
   }

   static {
      HIJACKED_MAT = EnumHelper.addArmorMaterial("HIJACKED", "srparasites:hijacked_iron", 40, new int[]{4, 7, 9, 4}, 15, SRPSounds.FLESH_GROW.get(), 3.0F);
   }

   @EventBusSubscriber(
      modid = "srparasites"
   )
   public static class Events {
      @SubscribeEvent
      public static void onLivingUpdate(LivingEvent.LivingUpdateEvent e) {
         if (e.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity)e.getEntityLiving();
            CompoundNBT cd = SRPArmorSetBase.getCDTag(p);
            int boot = cd.getInt("bootsCD");
            int set = cd.getInt("setCD");
            if (boot > 0) {
               cd.putInt("bootsCD", boot - 1);
            }

            if (set > 0) {
               cd.putInt("setCD", set - 1);
            }

            boolean hasHijackedBoots = false;
            boolean hasFullHijackedSet = false;
            ItemStack feet = p.getItemBySlot(EquipmentSlotType.FEET);
            if (!feet.isEmpty() && feet.getItem() instanceof SRPArmorSetBase) {
               SRPArmorSetBase bootsItem = (SRPArmorSetBase)feet.getItem();
               hasHijackedBoots = SRPArmorSetBase.isHijackedSetKey(bootsItem.getSetKey());
            }

            String key = SRPArmorSetBase.getAnySetKey(p);
            if (SRPArmorSetBase.isHijackedSetKey(key) && SRPArmorSetBase.isWearingFullSet(p, key)) {
               hasFullHijackedSet = true;
            }

            if (cd.contains("bootsCD") && cd.getInt("bootsCD") == 0 && !cd.getBoolean("bootsReadyPlayed") && hasHijackedBoots) {
               cd.putBoolean("bootsReadyPlayed", true);
               p.level.playSound((PlayerEntity)null, p.blockPosition(), SoundEvents.field_187839_fV, SoundCategory.PLAYERS, 0.5F, 1.5F);
            }

            if (cd.contains("setCD") && cd.getInt("setCD") == 0 && !cd.getBoolean("setReadyPlayed") && hasFullHijackedSet) {
               cd.putBoolean("setReadyPlayed", true);
               p.level.playSound((PlayerEntity)null, p.blockPosition(), SoundEvents.field_190021_aL, SoundCategory.PLAYERS, 0.7F, 1.0F);
            }

         }
      }

      @SubscribeEvent
      public static void onLivingFall(LivingFallEvent e) {
         if (e.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity p = (PlayerEntity)e.getEntityLiving();
            ItemStack boots = p.getItemBySlot(EquipmentSlotType.FEET);
            if (!boots.isEmpty() && boots.getItem() instanceof SRPArmorSetBase) {
               SRPArmorSetBase bootsItem = (SRPArmorSetBase)boots.getItem();
               if (SRPArmorSetBase.isHijackedSetKey(bootsItem.getSetKey())) {
                  if (!(e.getDistance() < 6.0F)) {
                     if (SRPArmorSetBase.getBootsCD(p) <= 0) {
                        e.setCanceled(true);
                        p.fallDistance = 0.0F;
                        SRPArmorSetBase.bloodImpact(p.level, p);
                        SRPArmorSetBase.applyCrashDebuffs(p);
                        SRPArmorSetBase.setBootsCD(p, 2400);
                     }
                  }
               }
            }
         }
      }
   }
}
