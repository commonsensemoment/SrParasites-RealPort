package com.example.scapeandrunparasites.bestiary.net;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.client.gui.CelestialEventsPage;
import com.example.scapeandrunparasites.client.FieldGuideClientSettings;
import com.example.scapeandrunparasites.client.celestial.CelestialSkyRenderer;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.Direction;

public class PacketBestiarySync {
   private static int pendingUnlockMask = 0;
   private static final int PEND_BLOCK = 1;
   private static final int PEND_MOB = 2;
   private static final int PEND_CEL = 4;
   private static long nextAllowedUnlockSoundMs = 0L;
   private static final long UNLOCK_SOUND_COOLDOWN_MS = 650L;
   private static long worldJoinTimeMs = -1L;
   private static boolean initialSyncDone = false;
   private static int lastDimension = Integer.MIN_VALUE;
   private static long soundArmedUntilMs = 0L;
   private static final long HARD_JOIN_MUTE_MS = 2500L;
   private CompoundNBT nbt;

   private static boolean tryConsumeUnlockSoundSlot() {
      long now = System.currentTimeMillis();
      if (now < nextAllowedUnlockSoundMs) {
         return false;
      } else {
         nextAllowedUnlockSoundMs = now + 650L;
         return true;
      }
   }

   public static boolean tryConsumeUnlockSoundSlotPublic() {
      return tryConsumeUnlockSoundSlot();
   }

   public static void armUnlockSounds(int ms) {
      soundArmedUntilMs = System.currentTimeMillis() + (long)Math.max(0, ms);
   }

   public static boolean isUnlockSoundArmed() {
      return System.currentTimeMillis() <= soundArmedUntilMs;
   }

   public static boolean isTriggerActive(Minecraft mc) {
      if (mc != null && mc.player != null) {
         if (isUnlockSoundArmed()) {
            return true;
         } else {
            Screen s = mc.field_71462_r;
            if (s == null) {
               return false;
            } else {
               String n = s.getClass().getName().toLowerCase();
               return n.contains("bestiary") || n.contains("fieldguide") || n.contains("compendium");
            }
         }
      } else {
         return false;
      }
   }

   public PacketBestiarySync() {
      this.nbt = new CompoundNBT();
   }

   public PacketBestiarySync(IBestiaryProgress prog) {
      this.nbt = prog != null ? prog.serializeNBT() : new CompoundNBT();
   }

   public static void encode(PacketBestiarySync msg, PacketBuffer buf) {
      buf.writeNbt(msg.nbt == null ? new CompoundNBT() : msg.nbt);
   }

   public static PacketBestiarySync decode(PacketBuffer buf) {
      PacketBestiarySync msg = new PacketBestiarySync();
      CompoundNBT read = buf.readNbt();
      msg.nbt = read == null ? new CompoundNBT() : read;
      return msg;
   }

   private static boolean hasFieldGuide(PlayerEntity p) {
      if (p == null) {
         return false;
      } else {
         Item guide = SRPItems.SRP_FIELD_GUIDE.get();

         for(ItemStack st : p.inventory.items) {
            if (!st.isEmpty() && st.getItem() == guide) {
               return true;
            }
         }

         for(ItemStack st : p.inventory.field_184439_c) {
            if (!st.isEmpty() && st.getItem() == guide) {
               return true;
            }
         }

         return false;
      }
   }

   private static Set<String> readStringSet(CompoundNBT tag, String key) {
      Set<String> out = new HashSet();
      if (tag != null && key != null) {
         ListNBT list = tag.getList(key, 8);

         for(int i = 0; i < list.size(); ++i) {
            out.add(list.getString(i));
         }

         return out;
      } else {
         return out;
      }
   }

   public static void handle(PacketBestiarySync msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         if (ctx.side.isClient()) {
            PacketBestiarySync.Handler.ClientHandler.handleClient(msg);
         }
      });
      ctx.setPacketHandled(true);
   }
}
