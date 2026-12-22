package com.example.scapeandrunparasites.network;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import com.example.scapeandrunparasites.network.msg.C2SRequestEscape;
import com.example.scapeandrunparasites.network.msg.S2CSetEscapeOffer;
import com.example.scapeandrunparasites.world.celestial.PacketCelestialNightState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.network.NetworkRegistry;

public final class SRPNetwork {
   public static final SimpleChannel CHANNEL;

   private SRPNetwork() {
   }

   public static void register() {
      int id = 0;
      CHANNEL.registerMessage(id++, MsgRequestScan.class, MsgRequestScan::encode, MsgRequestScan::decode, MsgRequestScan::handle);
      CHANNEL.registerMessage(id++, MsgScanCooldown.class, MsgScanCooldown::encode, MsgScanCooldown::decode, MsgScanCooldown::handle);
      CHANNEL.registerMessage(id++, MsgQlipShake.class, MsgQlipShake::encode, MsgQlipShake::decode, MsgQlipShake::handle);
      CHANNEL.registerMessage(id++, MsgSpawnPureParticles.class, MsgSpawnPureParticles::encode, MsgSpawnPureParticles::decode, MsgSpawnPureParticles::handle);
      CHANNEL.registerMessage(id++, MsgSyncCelestialPhase.class, MsgSyncCelestialPhase::encode, MsgSyncCelestialPhase::decode, MsgSyncCelestialPhase::handle);
      CHANNEL.registerMessage(id++, PacketCelestialNightState.class, PacketCelestialNightState::encode, PacketCelestialNightState::decode, PacketCelestialNightState::handle);
      CHANNEL.registerMessage(id++, MsgSyncBlizzardReverse.class, MsgSyncBlizzardReverse::encode, MsgSyncBlizzardReverse::decode, MsgSyncBlizzardReverse::handle);
      CHANNEL.registerMessage(id++, S2CSetEscapeOffer.class, S2CSetEscapeOffer::encode, S2CSetEscapeOffer::decode, S2CSetEscapeOffer::handle);
      CHANNEL.registerMessage(id++, C2SRequestEscape.class, C2SRequestEscape::encode, C2SRequestEscape::decode, C2SRequestEscape::handle);
      CHANNEL.registerMessage(id++, MsgRequestProgressSnapshot.class, MsgRequestProgressSnapshot::encode, MsgRequestProgressSnapshot::decode, MsgRequestProgressSnapshot::handle);
      CHANNEL.registerMessage(id++, MsgSyncStarType.class, MsgSyncStarType::encode, MsgSyncStarType::decode, MsgSyncStarType::handle);
      CHANNEL.registerMessage(id++, MsgReconfigureProgressUnlock.class, MsgReconfigureProgressUnlock::encode, MsgReconfigureProgressUnlock::decode, MsgReconfigureProgressUnlock::handle);
      CHANNEL.registerMessage(id++, MsgSyncProgressSnapshot.class, MsgSyncProgressSnapshot::encode, MsgSyncProgressSnapshot::decode, MsgSyncProgressSnapshot::handle);
      CHANNEL.registerMessage(id++, HitboxHit.class, HitboxHit::encode, HitboxHit::decode, HitboxHit::handle);
   }

   static {
      CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("srparasites", ("srparasites").toLowerCase()), () -> "1", "1"::equals, "1"::equals);
   }
}
