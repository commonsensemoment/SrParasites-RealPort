package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import net.minecraft.client.Minecraft;

public class SRPPacketGuiDistortionState {
   private boolean disabled;
   private boolean creativeOverride;

   public SRPPacketGuiDistortionState() {
   }

   public SRPPacketGuiDistortionState(boolean disabled) {
      this(disabled, false);
   }

   public SRPPacketGuiDistortionState(boolean disabled, boolean creativeOverride) {
      this.disabled = disabled;
      this.creativeOverride = creativeOverride;
   }

   public static SRPPacketGuiDistortionState decode(PacketBuffer buf) {
      SRPPacketGuiDistortionState msg = new SRPPacketGuiDistortionState();
      msg.disabled = buf.readBoolean();
      msg.creativeOverride = buf.isReadable() && buf.readBoolean();
      return msg;
   }

   public static void encode(SRPPacketGuiDistortionState msg, PacketBuffer buf) {
      buf.writeBoolean(msg.disabled);
      buf.writeBoolean(msg.creativeOverride);
   }

   public static void handle(SRPPacketGuiDistortionState message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               GuiDistortionHelper.clientDistortionDisabled = message.disabled;
               GuiDistortionHelper.clientCreativeOverride = message.creativeOverride;
      });
      ctx.setPacketHandled(true);
   }
}
