package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.ClientQlipShake;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class MsgQlipShake {
   private int duration;
   private int delay;
   private boolean dark;
   private boolean shake;
   private float shakeValue;

   public MsgQlipShake() {
   }

   public MsgQlipShake(int durationTicks, int delayTicks, boolean darkScreen, boolean shakeScreen, float value) {
      this.duration = durationTicks;
      this.delay = delayTicks;
      this.dark = darkScreen;
      this.shake = shakeScreen;
      this.shakeValue = value;
   }

   public static MsgQlipShake decode(PacketBuffer buf) {
      MsgQlipShake msg = new MsgQlipShake();
      msg.duration = buf.readInt();
      msg.delay = buf.readInt();
      msg.dark = buf.readBoolean();
      msg.shake = buf.readBoolean();
      msg.shakeValue = buf.readFloat();
      return msg;
   }

   public static void encode(MsgQlipShake msg, PacketBuffer buf) {
      buf.writeInt(msg.duration);
      buf.writeInt(msg.delay);
      buf.writeBoolean(msg.dark);
      buf.writeBoolean(msg.shake);
      buf.writeFloat(msg.shakeValue);
   }

   public static void handle(MsgQlipShake msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         Minecraft.getInstance().enqueueWork(() -> ClientQlipShake.INSTANCE.triggerDelayed(msg.duration, msg.delay, msg.dark, msg.shake, msg.shakeValue));
      });
      ctx.setPacketHandled(true);
   }
}
