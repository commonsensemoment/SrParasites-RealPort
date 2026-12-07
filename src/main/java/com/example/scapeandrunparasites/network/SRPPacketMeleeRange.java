package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.item.tool.IHaveReach;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketMeleeRange {
    private final int entityId;

    public SRPPacketMeleeRange(int parEntityId) {
        this.entityId = parEntityId;
    }

    public static void encode(SRPPacketMeleeRange msg, PacketBuffer buf) {
        buf.writeVarInt(msg.entityId);
    }

    public static SRPPacketMeleeRange decode(PacketBuffer buf) {
        return new SRPPacketMeleeRange(buf.readVarInt());
    }

    public static void handle(SRPPacketMeleeRange msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity thePlayer = ctx.get().getSender();
            if (thePlayer != null) {
                Entity theEntity = thePlayer.level.getEntity(msg.entityId);
                if (theEntity != null && thePlayer.getMainHandItem().getItem() instanceof IHaveReach) {
                    IHaveReach theExtendedReachWeapon = (IHaveReach) thePlayer.getMainHandItem().getItem();
                    double distanceSq = thePlayer.distanceToSqr(theEntity);
                    double reachSq = (double) (theExtendedReachWeapon.getReach() * theExtendedReachWeapon.getReach());
                    if (reachSq >= distanceSq) {
                        thePlayer.attack(theEntity);
                        thePlayer.level.playSound((PlayerEntity) null, thePlayer.getX(), thePlayer.getY(), thePlayer.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, thePlayer.getSoundSource(), 1.0F, 1.0F);
                        thePlayer.resetAttackStrengthTicker();
                    }
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
