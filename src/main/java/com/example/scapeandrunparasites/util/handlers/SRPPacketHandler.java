package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.network.SRPPacketBiomeChange;
import com.example.scapeandrunparasites.network.SRPPacketBiomeChangeBatch;
import com.example.scapeandrunparasites.network.SRPPacketClock;
import com.example.scapeandrunparasites.network.SRPPacketCompass;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyDead;
import com.example.scapeandrunparasites.network.SRPPacketEntityBodyHit;
import com.example.scapeandrunparasites.network.SRPPacketFog;
import com.example.scapeandrunparasites.network.SRPPacketGuiDistortionState;
import com.example.scapeandrunparasites.network.SRPPacketMeleeRange;
import com.example.scapeandrunparasites.network.SRPPacketMovingSound;
import com.example.scapeandrunparasites.network.SRPPacketMusicTrackCancelUpdateClientEvoPhase;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.network.SRPPacketRequestEvoPhaseClient;
import com.example.scapeandrunparasites.network.SRPPacketUpdateEvoPhaseClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.network.NetworkRegistry;

public class SRPPacketHandler {
   private static int packetId = 0;

   public static int nextID() {
      return packetId++;
   }

   public static void init() {
      SRPMain.network = NetworkRegistry.INSTANCE.newSimpleChannel("SRParasites");
      SRPMain.network.registerMessage(nextID(), SRPPacketMeleeRange.class, SRPPacketMeleeRange::encode, SRPPacketMeleeRange::decode, SRPPacketMeleeRange::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketEntityBodyHit.class, SRPPacketEntityBodyHit::encode, SRPPacketEntityBodyHit::decode, SRPPacketEntityBodyHit::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketRequestEvoPhaseClient.class, SRPPacketRequestEvoPhaseClient::encode, SRPPacketRequestEvoPhaseClient::decode, SRPPacketRequestEvoPhaseClient::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketBiomeChange.class, SRPPacketBiomeChange::encode, SRPPacketBiomeChange::decode, SRPPacketBiomeChange::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketBiomeChangeBatch.class, SRPPacketBiomeChangeBatch::encode, SRPPacketBiomeChangeBatch::decode, SRPPacketBiomeChangeBatch::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketMovingSound.class, SRPPacketMovingSound::encode, SRPPacketMovingSound::decode, SRPPacketMovingSound::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketParticle.class, SRPPacketParticle::encode, SRPPacketParticle::decode, SRPPacketParticle::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketEntityBodyDead.class, SRPPacketEntityBodyDead::encode, SRPPacketEntityBodyDead::decode, SRPPacketEntityBodyDead::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketFog.class, SRPPacketFog::encode, SRPPacketFog::decode, SRPPacketFog::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketCompass.class, SRPPacketCompass::encode, SRPPacketCompass::decode, SRPPacketCompass::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketClock.class, SRPPacketClock::encode, SRPPacketClock::decode, SRPPacketClock::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketUpdateEvoPhaseClient.class, SRPPacketUpdateEvoPhaseClient::encode, SRPPacketUpdateEvoPhaseClient::decode, SRPPacketUpdateEvoPhaseClient::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketMusicTrackCancelUpdateClientEvoPhase.class, SRPPacketMusicTrackCancelUpdateClientEvoPhase::encode, SRPPacketMusicTrackCancelUpdateClientEvoPhase::decode, SRPPacketMusicTrackCancelUpdateClientEvoPhase::handle);
      SRPMain.network.registerMessage(nextID(), SRPPacketGuiDistortionState.class, SRPPacketGuiDistortionState::encode, SRPPacketGuiDistortionState::decode, SRPPacketGuiDistortionState::handle);
   }
}
