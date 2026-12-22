package com.example.scapeandrunparasites.network.msg;

import com.example.scapeandrunparasites.client.EscapeClientState;
import com.example.scapeandrunparasites.client.gui.GuiGameOverEscape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CSetEscapeOffer {
    private final boolean offer;

    public S2CSetEscapeOffer(boolean offer) {
        this.offer = offer;
    }

    public static void encode(S2CSetEscapeOffer msg, PacketBuffer buf) {
        buf.writeBoolean(msg.offer);
    }

    public static S2CSetEscapeOffer decode(PacketBuffer buf) {
        return new S2CSetEscapeOffer(buf.readBoolean());
    }

    public static void handle(S2CSetEscapeOffer msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg)));
        ctx.get().setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleClient(S2CSetEscapeOffer msg) {
        Minecraft mc = Minecraft.getInstance();
        EscapeClientState.OFFER = msg.offer;
        if (mc.screen instanceof DeathScreen) {
            mc.setScreen(new GuiGameOverEscape());
        }
    }
}
