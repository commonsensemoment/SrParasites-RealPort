package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.DamageSource;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketEntityBodyHit {
    private final int targetId;
    private final int partId;

    public SRPPacketEntityBodyHit(int target, int part) {
        this.targetId = target;
        this.partId = part;
    }

    public static void encode(SRPPacketEntityBodyHit msg, PacketBuffer buf) {
        buf.writeVarInt(msg.targetId);
        buf.writeVarInt(msg.partId);
    }

    public static SRPPacketEntityBodyHit decode(PacketBuffer buf) {
        return new SRPPacketEntityBodyHit(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SRPPacketEntityBodyHit msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity thePlayer = ctx.get().getSender();
            if (thePlayer != null) {
                Entity target = thePlayer.level.getEntity(msg.targetId);
                if (target instanceof com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts) {
                    ModifiableAttributeInstance attr = thePlayer.getAttribute(Attributes.ATTACK_DAMAGE);
                    float dmg = attr != null ? (float) attr.getValue() : 1.0F;
                    float f3 = thePlayer.getAttackStrengthScale(0.0F) * dmg;
                    ((com.example.scapeandrunparasites.entity.ai.misc.EntityBodyParts) target).attackEntityBodyFrom(
                            DamageSource.playerAttack(thePlayer), f3, msg.partId, true
                    );
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
