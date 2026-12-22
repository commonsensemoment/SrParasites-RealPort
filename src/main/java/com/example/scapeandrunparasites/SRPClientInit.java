package com.example.scapeandrunparasites;

import com.example.scapeandrunparasites.client.renderer.entity.pure.RenderRond;
import com.example.scapeandrunparasites.client.renderer.entity.projectile.RenderKirinSlash;
import com.example.scapeandrunparasites.client.renderer.entity.projectile.RenderHebluLight;
import com.example.scapeandrunparasites.client.renderer.entity.primitive.RenderZaa;
import com.example.scapeandrunparasites.client.renderer.entity.primitive.RenderGim;
import com.example.scapeandrunparasites.client.renderer.entity.misc.RenderOrbVoid;
import com.example.scapeandrunparasites.client.renderer.entity.misc.RenderOrbBoom;
import com.example.scapeandrunparasites.client.renderer.entity.misc.RenderMeteor;
import com.example.scapeandrunparasites.client.renderer.entity.infected.special.RenderSpeVillager;
import com.example.scapeandrunparasites.client.renderer.entity.infected.special.RenderSpeSheep;
import com.example.scapeandrunparasites.client.renderer.entity.infected.special.RenderSpeHuman;
import com.example.scapeandrunparasites.client.renderer.entity.infected.special.RenderSpeEnderman;
import com.example.scapeandrunparasites.client.renderer.entity.infected.special.RenderSpeCow;
import com.example.scapeandrunparasites.client.renderer.entity.infected.special.RenderSpeBear;
import com.example.scapeandrunparasites.client.renderer.entity.inborn.RenderViin;
import com.example.scapeandrunparasites.client.renderer.entity.crude.RenderLeer;
import com.example.scapeandrunparasites.client.renderer.entity.crude.RenderDone;
import com.example.scapeandrunparasites.client.renderer.entity.crude.RenderCruxB;
import com.example.scapeandrunparasites.client.renderer.entity.adapted.RenderZaaAdapted;
import com.example.scapeandrunparasites.client.renderer.entity.adapted.RenderWymoAdapted;
import com.example.scapeandrunparasites.client.renderer.entity.adapted.RenderLumAdapted;
import com.example.scapeandrunparasites.client.renderer.entity.adapted.RenderIkiAdapted;
import com.example.scapeandrunparasites.client.renderer.entity.adapted.RenderGimAdapted;
import com.example.scapeandrunparasites.client.renderer.entity.abomination.RenderAboFaces;
import com.example.scapeandrunparasites.client.SRPProjectile;
import com.example.scapeandrunparasites.client.renderer.entity.RenderDamage;
import com.example.scapeandrunparasites.client.renderer.entity.RenderProjectileHomming;
import com.example.scapeandrunparasites.client.renderer.entity.RenderScent;
import com.example.scapeandrunparasites.client.renderer.entity.RenderSource;
import com.example.scapeandrunparasites.client.renderer.entity.RenderTCloud;
import com.example.scapeandrunparasites.client.renderer.entity.adapted.*;
import com.example.scapeandrunparasites.client.renderer.entity.ancient.*;
import com.example.scapeandrunparasites.client.renderer.entity.awakened.*;
import com.example.scapeandrunparasites.client.renderer.entity.crude.*;
import com.example.scapeandrunparasites.client.renderer.entity.derived.*;
import com.example.scapeandrunparasites.client.renderer.entity.deterrent.*;
import com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus.*;
import com.example.scapeandrunparasites.client.renderer.entity.feral.*;
import com.example.scapeandrunparasites.client.renderer.entity.hijacked.*;
import com.example.scapeandrunparasites.client.renderer.entity.inborn.*;
import com.example.scapeandrunparasites.client.renderer.entity.infected.*;
import com.example.scapeandrunparasites.client.renderer.entity.infected.head.*;
import com.example.scapeandrunparasites.client.renderer.entity.misc.*;
import com.example.scapeandrunparasites.client.renderer.entity.primitive.*;
import com.example.scapeandrunparasites.client.renderer.entity.pure.*;
import com.example.scapeandrunparasites.client.renderer.entity.pure.preeminent.*;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPItems;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class SRPClientInit {
    public static void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SRPItems.registerClientProperties();
            SRPBlocks.registerRenderLayers();
        });

        // --- Inborn ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VIIN.get(), RenderViin::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ABOBODIES.get(), RenderAboFaces::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEER.get(), RenderLeer::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DONE.get(), RenderDone::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SPEVILLAGER.get(), RenderSpeVillager::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SPEHUMAN.get(), RenderSpeHuman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SPECOW.get(), RenderSpeCow::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SPEENDERMAN.get(), RenderSpeEnderman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SPESHEEP.get(), RenderSpeSheep::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SPEBEAR.get(), RenderSpeBear::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LUMADAPTED.get(), RenderLumAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.WYMOADAPTED.get(), RenderWymoAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.IKIADAPTED.get(), RenderIkiAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ZAA.get(), RenderZaa::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ZAAADAPTED.get(), RenderZaaAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GIM.get(), RenderGim::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GIMADAPTED.get(), RenderGimAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ROND.get(), RenderRond::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.CRUXB.get(), RenderCruxB::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.PROJECTILEHEBLULIGHT.get(), RenderHebluLight::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.PROJECTILEEFFECTS.get(), SRPProjectile::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.PROJECTILEKIRINSLASH.get(), RenderKirinSlash::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORBVOID.get(), RenderOrbVoid::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORBBOOM.get(), RenderOrbBoom::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.METEOR.get(), RenderMeteor::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BUGLIN.get(), RenderLodo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RUPTER.get(), RenderMudo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ATA.get(), RenderAta::new);
        registerEmptyRenderer(SRPEntities.BUTHOL.get());
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GOTHOL.get(), RenderGothol::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.KOL.get(), RenderKol::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.MOR.get(), RenderMor::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NUUH.get(), RenderNuuh::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RATHOL.get(), RenderRathol::new);

        // --- Infected ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DORPA.get(), RenderDorpa::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_BEAR.get(), RenderInfBear::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_COW.get(), RenderInfCow::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_DRAGONE.get(), RenderInfDragonE::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_ENDERMAN.get(), RenderInfEnderman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HORSE.get(), RenderInfHorse::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HUMAN.get(), RenderInfHuman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PIG.get(), RenderInfPig::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PLAYER.get(), RenderInfPlayer::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_SHEEP.get(), RenderInfSheep::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_SQUID.get(), RenderInfSquid::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_VILLAGER.get(), RenderInfVillager::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_WOLF.get(), RenderInfWolf::new);

        // --- Infected Heads ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_COW_HEAD.get(), RenderInfCowHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_DRAGONE_HEAD.get(), RenderInfDragonEHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_ENDERMAN_HEAD.get(), RenderInfEndermanHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HORSE_HEAD.get(), RenderInfHorseHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_HUMAN_HEAD.get(), RenderInfHumanHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PIG_HEAD.get(), RenderInfPigHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_PLAYER_HEAD.get(), RenderInfPlayerHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_SHEEP_HEAD.get(), RenderInfSheepHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_VILLAGER_HEAD.get(), RenderInfVillagerHead::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INF_WOLF_HEAD.get(), RenderInfWolfHead::new);

        // --- Hijacked ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HI_GOLEM.get(), RenderHiGolem::new);
        registerEmptyRenderer(SRPEntities.HI_BLAZE.get());
        registerEmptyRenderer(SRPEntities.HI_SKELETON.get());

        // --- Feral ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_BEAR.get(), RenderFerBear::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_COW.get(), RenderFerCow::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_ENDERMAN.get(), RenderFerEnderman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_HORSE.get(), RenderFerHorse::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_HUMAN.get(), RenderFerHuman::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_PIG.get(), RenderFerPig::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_SHEEP.get(), RenderFerSheep::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FER_VILLAGER.get(), RenderFerVillager::new);
        registerEmptyRenderer(SRPEntities.FER_WOLF.get());

        // --- Crude & Derived ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.CRUXA.get(), RenderCruxA::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HEED.get(), RenderHeed::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HOST.get(), RenderHost::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HOST_II.get(), RenderHostII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INHOO_M.get(), RenderInhooM::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.INHOO_S.get(), RenderInhooS::new);
        registerEmptyRenderer(SRPEntities.LESH.get());
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.MES.get(), RenderMes::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HEBLU.get(), RenderHeblu::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.KIRIN.get(), RenderKirin::new);

        // --- Primitive ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BANO.get(), RenderBano::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.CANRA.get(), RenderCanra::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.EMANA.get(), RenderEmana::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HULL.get(), RenderHull::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.IKI.get(), RenderIki::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LUM.get(), RenderLum::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NOGLA.get(), RenderNogla::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RANRAC.get(), RenderRanrac::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SHYCO.get(), RenderShyco::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.WYMO.get(), RenderWymo::new);

        // --- Adapted & Focused ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BANO_ADAPTED.get(), RenderBanoAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.CANRA_ADAPTED.get(), RenderCanraAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.EMANA_ADAPTED.get(), RenderEmanaAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HULL_ADAPTED.get(), RenderHullAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NOGLA_ADAPTED.get(), RenderNoglaAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.RANRAC_ADAPTED.get(), RenderRanracAdapted::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SHYCO_ADAPTED.get(), RenderShycoAdapted::new);
        registerEmptyRenderer(SRPEntities.SHYCO_FOCUSED.get());
// --- Pure & Preeminent ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ALAFHA.get(), RenderAlafha::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ANGED.get(), RenderAnged::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ESOR.get(), RenderEsor::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FLOG.get(), RenderFlog::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GANRO.get(), RenderGanro::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.OMBOO.get(), RenderOmboo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORCH.get(), RenderOrch::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ELVIA.get(), RenderElvia::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.FLAM.get(), RenderFlam::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.JINJO.get(), RenderJinjo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LENCIA.get(), RenderLencia::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.PHEON.get(), RenderPheon::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VESTA.get(), RenderVesta::new);
        registerEmptyRenderer(SRPEntities.SOO.get());
        registerEmptyRenderer(SRPEntities.TENN.get());
// --- Ancient & Awakened ---
        registerEmptyRenderer(SRPEntities.DHARMA.get());
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORONCO.get(), RenderOronco::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORONCO_AW.get(), RenderOroncoAW::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORONCO_TEN.get(), RenderOroncoTen::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TERLA.get(), RenderTerla::new);
// --- Deterrents & Nexus ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DOD.get(), RenderDod::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODT.get(), RenderDodT::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODSII.get(), RenderDodSII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODSIII.get(), RenderDodSIII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DODSIV.get(), RenderDodSIV::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEM.get(), RenderLeem::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMB.get(), RenderLeemB::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMSII.get(), RenderLeemSII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMSIII.get(), RenderLeemSIII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.LEEMSIV.get(), RenderLeemSIV::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NAK.get(), RenderNak::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ROF.get(), RenderRof::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TONRO.get(), RenderTonro::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.UNVO.get(), RenderUnvo::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROL.get(), RenderVenkrol::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSII.get(), RenderVenkrolSII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSIII.get(), RenderVenkrolSIII::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSIV.get(), RenderVenkrolSIV::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.VENKROLSV.get(), RenderVenkrolSV::new);
// --- Special / Biome / Utility / Non-Living ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BIOMASS.get(), RenderBiomass::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TENDRIL.get(), RenderTendril::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.WAVE.get(), RenderWave::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.WAVE_SHOCK.get(), RenderWaveShock::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_DAMAGE.get(), RenderDamage::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_SCENT.get(), RenderScent::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.SOURCE.get(), RenderSource::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.TOXIC_CLOUD.get(), RenderTCloud::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_BODY.get(), RenderEntityBody::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_BODY_MODEL.get(), RenderEntityBodyModel::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ENTITY_REMAIN.get(), RenderRemain::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.ORBSCARY.get(), RenderScaryOrb::new);
// --- Projectiles ---
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.HOMMING.get(), RenderProjectileHomming::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.GORE.get(), RenderGore::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.BOMB.get(), RenderBomb::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.NADE.get(), RenderNade::new);
        RenderingRegistry.registerEntityRenderingHandler(SRPEntities.DROP_POD.get(), RenderAncientPod::new);
        registerEmptyRenderer(SRPEntities.ALAFHA_BALL.get());
        registerEmptyRenderer(SRPEntities.ANCIENT_BALL.get());
        registerEmptyRenderer(SRPEntities.ANGED_BALL.get());
        registerEmptyRenderer(SRPEntities.BIOMASS_PROJ.get());
        registerEmptyRenderer(SRPEntities.DRAGON_E_BALL.get());
        registerEmptyRenderer(SRPEntities.ELVIA_BALL.get());
        registerEmptyRenderer(SRPEntities.LENCIA_BALL.get());
        registerEmptyRenderer(SRPEntities.NADE_BALL.get());
        registerEmptyRenderer(SRPEntities.PULLING_BALL.get());
        registerEmptyRenderer(SRPEntities.SPINE_BALL.get());
        registerEmptyRenderer(SRPEntities.WEB_BALL.get());
        registerEmptyRenderer(SRPEntities.ANTI_INFESTED.get());
    }
    private static <T extends Entity> void registerEmptyRenderer(EntityType<T> type) {
        RenderingRegistry.registerEntityRenderingHandler(type, manager -> new EntityRenderer<T>(manager) {
            @Override
            public ResourceLocation getTextureLocation(T entity) {
                return null;
            }
        });
    }
}