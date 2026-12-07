package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityBodyModel;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.EntityScaryOrb;
import com.example.scapeandrunparasites.entity.EntitySource;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityBanoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityCanraAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityEmanaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityNoglaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityShycoAdapted;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOronco;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOroncoAW;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOroncoTen;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityTerla;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityTerlaT;
import com.example.scapeandrunparasites.entity.monster.crude.EntityCruxA;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHeed;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHost;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHostII;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooS;
import com.example.scapeandrunparasites.entity.monster.crude.EntityMes;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDod;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDodSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDodSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDodSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityLeem;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityLeemB;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityTonro;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityUnvo;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIV;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerBear;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerCow;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHorse;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHuman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerPig;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerSheep;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerVillager;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerWolf;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityButhol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityGnat;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityNuuh;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityRathol;
import com.example.scapeandrunparasites.entity.monster.infected.EntityDorpa;
import com.example.scapeandrunparasites.entity.monster.infected.EntityHiGolem;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfAdventurer;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfBear;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfCow;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfDragonE;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHorse;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHuman;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfPig;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfPlayer;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfSheep;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfVillager;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfWolf;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfCowH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfDragonEH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHorseH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHumanH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfPigH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfPlayerH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfSheepH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfVillagerH;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfWolfH;
import com.example.scapeandrunparasites.entity.monster.preeminent.EntityElvia;
import com.example.scapeandrunparasites.entity.monster.preeminent.EntityFlam;
import com.example.scapeandrunparasites.entity.monster.preeminent.EntityJinjo;
import com.example.scapeandrunparasites.entity.monster.preeminent.EntityLencia;
import com.example.scapeandrunparasites.entity.monster.preeminent.EntityPheon;
import com.example.scapeandrunparasites.entity.monster.preeminent.EntityVesta;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityBano;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityCanra;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityEmana;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityIki;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityLum;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityShyco;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAlafha;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAnged;
import com.example.scapeandrunparasites.entity.monster.pure.EntityEsor;
import com.example.scapeandrunparasites.entity.monster.pure.EntityFlog;
import com.example.scapeandrunparasites.entity.monster.pure.EntityGanro;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOmboo;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOrch;
import com.example.scapeandrunparasites.entity.monster.pure.Entityzetmo;
import com.example.scapeandrunparasites.entity.projectile.EntityAncientball;
import com.example.scapeandrunparasites.entity.projectile.EntityBiomassBall;
import com.example.scapeandrunparasites.entity.projectile.EntityBone;
import com.example.scapeandrunparasites.entity.projectile.EntityElviaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.entity.projectile.EntityLenciaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityMeleeAttack;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAngedball;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileArachnidaPull;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileBogleShot;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileDragonE;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHomming;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpine;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileWebball;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class SRPEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, SRPMain.MOD_ID);
    private static  RegistryObject<EntityType> registerMob(String id, EntityType.IFactory factory, float width, float height, int trackingRange) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(factory, EntityClassification.MONSTER)
                .sized(width, height)
                .clientTrackingRange(trackingRange)
                .build(new ResourceLocation(SRPMain.MOD_ID, id).toString()));
    }
    private static  RegistryObject<EntityType> registerMisc(String id, EntityType.IFactory factory, float width, float height, int trackingRange, int updateInterval, boolean fireImmune) {
        EntityType.Builder builder = EntityType.Builder.of(factory, EntityClassification.MISC)
                .sized(width, height)
                .clientTrackingRange(trackingRange)
                .updateInterval(updateInterval);
        if (fireImmune) {
            builder.fireImmune();
        }
        return ENTITIES.register(id, () -> builder.build(new ResourceLocation(SRPMain.MOD_ID, id).toString()));
    }
    // --- Inborn Parasites ---
    public static final RegistryObject<EntityType> BUGLIN = registerMob("buglin", EntityLodo::new, 0.5F, 0.3F, 8);
    public static final RegistryObject<EntityType> RUPTER = registerMob("rupter", EntityMudo::new, 0.85F, 1.0F, 8);
    public static final RegistryObject<EntityType> MENDICANT = registerMob("ata", EntityAta::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType> BUTHOL = registerMob("buthol", EntityButhol::new, 0.9F, 1.2F, 8);
    public static final RegistryObject<EntityType> GNAT = registerMob("gnat", EntityGnat::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> KOL = registerMob("kol", EntityKol::new, 0.9F, 1.4F, 8);
    public static final RegistryObject<EntityType> NUUH = registerMob("nuuh", EntityNuuh::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType> RATHOL = registerMob("rathol", EntityRathol::new, 0.9F, 1.5F, 8);
    // --- Infected Parasites ---
    public static final RegistryObject<EntityType> DORPA = registerMob("sim_spider", EntityDorpa::new, 1.4F, 0.9F, 8);
    public static final RegistryObject<EntityType> HI_GOLEM = registerMob("hi_golem", EntityHiGolem::new, 1.4F, 2.7F, 8);
    public static final RegistryObject<EntityType> INF_ADVENTURER = registerMob("sim_adventurer", EntityInfAdventurer::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType> INF_BEAR = registerMob("sim_bear", EntityInfBear::new, 1.4F, 1.4F, 8);
    public static final RegistryObject<EntityType> INF_COW = registerMob("sim_cow", EntityInfCow::new, 0.9F, 1.4F, 8);
    public static final RegistryObject<EntityType> INF_DRAGONE = registerMob("sim_dragone", EntityInfDragonE::new, 3.0F, 3.0F, 10);
    public static final RegistryObject<EntityType> INF_ENDERMAN = registerMob("sim_enderman", EntityInfEnderman::new, 0.6F, 2.9F, 8);
    public static final RegistryObject<EntityType> INF_HORSE = registerMob("sim_horse", EntityInfHorse::new, 1.3965F, 1.6F, 8);
    public static final RegistryObject<EntityType> INF_HUMAN = registerMob("sim_human", EntityInfHuman::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType> INF_PIG = registerMob("sim_pig", EntityInfPig::new, 0.9F, 0.9F, 8);
    public static final RegistryObject<EntityType> INF_PLAYER = registerMob("sim_player", EntityInfPlayer::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType> INF_SHEEP = registerMob("sim_sheep", EntityInfSheep::new, 0.9F, 1.3F, 8);
    public static final RegistryObject<EntityType> INF_SQUID = registerMob("sim_squid", EntityInfSquid::new, 0.8F, 0.8F, 8);
    public static final RegistryObject<EntityType> INF_VILLAGER = registerMob("sim_villager", EntityInfVillager::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType> INF_WOLF = registerMob("sim_wolf", EntityInfWolf::new, 0.6F, 0.85F, 8);
    // --- Infected Heads ---
    public static final RegistryObject<EntityType> INF_COW_H = registerMob("sim_cowhead", EntityInfCowH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_DRAGONE_H = registerMob("sim_dragonehead", EntityInfDragonEH::new, 1.2F, 1.2F, 8);
    public static final RegistryObject<EntityType> INF_ENDERMAN_H = registerMob("sim_endermanhead", EntityInfEndermanH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_HORSE_H = registerMob("sim_horsehead", EntityInfHorseH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_HUMAN_H = registerMob("sim_humanhead", EntityInfHumanH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_PIG_H = registerMob("sim_pighead", EntityInfPigH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_PLAYER_H = registerMob("sim_playerhead", EntityInfPlayerH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_SHEEP_H = registerMob("sim_sheephead", EntityInfSheepH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_VILLAGER_H = registerMob("sim_villagerhead", EntityInfVillagerH::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType> INF_WOLF_H = registerMob("sim_wolfhead", EntityInfWolfH::new, 0.5F, 0.5F, 8);
    // --- Feral Parasites ---
    public static final RegistryObject<EntityType> FER_BEAR = registerMob("fer_bear", EntityFerBear::new, 1.4F, 1.4F, 8);
    public static final RegistryObject<EntityType> FER_COW = registerMob("fer_cow", EntityFerCow::new, 0.9F, 1.4F, 8);
    public static final RegistryObject<EntityType> FER_ENDERMAN = registerMob("fer_enderman", EntityFerEnderman::new, 0.6F, 2.9F, 8);
    public static final RegistryObject<EntityType> FER_HORSE = registerMob("fer_horse", EntityFerHorse::new, 1.3965F, 1.6F, 8);
    public static final RegistryObject<EntityType> FER_HUMAN = registerMob("fer_human", EntityFerHuman::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType> FER_PIG = registerMob("fer_pig", EntityFerPig::new, 0.9F, 0.9F, 8);
    public static final RegistryObject<EntityType> FER_SHEEP = registerMob("fer_sheep", EntityFerSheep::new, 0.9F, 1.3F, 8);
    public static final RegistryObject<EntityType> FER_VILLAGER = registerMob("fer_villager", EntityFerVillager::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType> FER_WOLF = registerMob("fer_wolf", EntityFerWolf::new, 0.6F, 0.85F, 8);
    // --- Crude Parasites ---
    public static final RegistryObject<EntityType> CRUX = registerMob("crux", EntityCruxA::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType> HEED = registerMob("heed", EntityHeed::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType> HOST = registerMob("host", EntityHost::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType> HOST_II = registerMob("hostii", EntityHostII::new, 1.2F, 2.2F, 8);
    public static final RegistryObject<EntityType> INHOO_M = registerMob("inhoom", EntityInhooM::new, 0.8F, 1.5F, 8);
    public static final RegistryObject<EntityType> INHOO_S = registerMob("inhoos", EntityInhooS::new, 0.6F, 1.2F, 8);
    public static final RegistryObject<EntityType> MES = registerMob("mes", EntityMes::new, 0.9F, 1.8F, 8);
    // --- Primitive Parasites ---
    public static final RegistryObject<EntityType> BANO = registerMob("pri_longarms", EntityBano::new, 1.1F, 2.9F, 8);
    public static final RegistryObject<EntityType> CANRA = registerMob("pri_summoner", EntityCanra::new, 0.9F, 2.4F, 8);
    public static final RegistryObject<EntityType> EMANA = registerMob("pri_yelloweye", EntityEmana::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType> HULL = registerMob("pri_bolster", EntityHull::new, 1.1F, 2.5F, 8);
    public static final RegistryObject<EntityType> IKI = registerMob("pri_vermin", EntityIki::new, 0.8F, 0.8F, 8);
    public static final RegistryObject<EntityType> LUM = registerMob("pri_devourer", EntityLum::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType> NOGLA = registerMob("pri_reeker", EntityNogla::new, 1.0F, 2.4F, 8);
    public static final RegistryObject<EntityType> RANRAC = registerMob("pri_arachnida", EntityRanrac::new, 1.6F, 1.4F, 8);
    public static final RegistryObject<EntityType> SHYCO = registerMob("pri_manducater", EntityShyco::new, 0.9F, 1.9F, 8);
    // --- Adapted Parasites ---
    public static final RegistryObject<EntityType> BANO_ADAPTED = registerMob("ada_longarms", EntityBanoAdapted::new, 1.4F, 3.8F, 8);
    public static final RegistryObject<EntityType> CANRA_ADAPTED = registerMob("ada_summoner", EntityCanraAdapted::new, 1.2F, 3.2F, 8);
    public static final RegistryObject<EntityType> EMANA_ADAPTED = registerMob("ada_yelloweye", EntityEmanaAdapted::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType> HULL_ADAPTED = registerMob("ada_bolster", EntityHullAdapted::new, 1.4F, 3.2F, 8);
    public static final RegistryObject<EntityType> NOGLA_ADAPTED = registerMob("ada_reeker", EntityNoglaAdapted::new, 1.3F, 3.2F, 8);
    public static final RegistryObject<EntityType> RANRAC_ADAPTED = registerMob("ada_arachnida", EntityRanracAdapted::new, 2.2F, 1.8F, 8);
    public static final RegistryObject<EntityType> SHYCO_ADAPTED = registerMob("ada_manducater", EntityShycoAdapted::new, 1.2F, 2.5F, 8);
    // --- Pure Parasites ---
    public static final RegistryObject<EntityType> ALAFHA = registerMob("overseer", EntityAlafha::new, 1.4F, 2.5F, 8);
    public static final RegistryObject<EntityType> ANGED = registerMob("vigilante", EntityAnged::new, 1.4F, 2.9F, 8);
    public static final RegistryObject<EntityType> ESOR = registerMob("warden", EntityEsor::new, 1.6F, 3.8F, 8);
    public static final RegistryObject<EntityType> FLOG = registerMob("bomber_light", EntityFlog::new, 1.4F, 2.0F, 8);
    public static final RegistryObject<EntityType> GANRO = registerMob("marauder", EntityGanro::new, 1.6F, 3.5F, 8);
    public static final RegistryObject<EntityType> OMBOO = registerMob("grunt", EntityOmboo::new, 1.2F, 2.2F, 8);
    public static final RegistryObject<EntityType> ORCH = registerMob("monarch", EntityOrch::new, 1.8F, 4.0F, 8);
    public static final RegistryObject<EntityType> ZETMO = registerMob("zetmo", Entityzetmo::new, 1.4F, 2.8F, 8);
    // --- Preeminent Parasites ---
    public static final RegistryObject<EntityType> ELVIA = registerMob("bogle", EntityElvia::new, 2.0F, 4.0F, 10);
    public static final RegistryObject<EntityType> FLAM = registerMob("carrier_colony", EntityFlam::new, 2.4F, 3.5F, 10);
    public static final RegistryObject<EntityType> JINJO = registerMob("wraith", EntityJinjo::new, 2.0F, 4.2F, 10);
    public static final RegistryObject<EntityType> LENCIA = registerMob("haunter", EntityLencia::new, 2.0F, 4.0F, 10);
    public static final RegistryObject<EntityType> PHEON = registerMob("bomber_heavy", EntityPheon::new, 2.4F, 3.2F, 10);
    public static final RegistryObject<EntityType> VESTA = registerMob("succor", EntityVesta::new, 1.6F, 2.2F, 10);
    // --- Ancient Parasites ---
    public static final RegistryObject<EntityType> ORONCO = registerMob("anc_overlord", EntityOronco::new, 4.0F, 6.0F, 10);
    public static final RegistryObject<EntityType> ORONCO_AW = registerMob("anc_overlordaw", EntityOroncoAW::new, 3.0F, 4.5F, 10);
    public static final RegistryObject<EntityType> ORONCO_TEN = registerMob("anc_overlordten", EntityOroncoTen::new, 1.5F, 3.0F, 10);
    public static final RegistryObject<EntityType> TERLA = registerMob("anc_dreadnaut", EntityTerla::new, 4.5F, 5.5F, 10);
    public static final RegistryObject<EntityType> TERLA_T = registerMob("anc_dreadnautten", EntityTerlaT::new, 1.5F, 3.0F, 10);
    // --- Deterrents & Nexus ---
    public static final RegistryObject<EntityType> DOD = registerMob("dispatcher_si", EntityDod::new, 1.0F, 1.5F, 8);
    public static final RegistryObject<EntityType> DOD_SII = registerMob("dispatcher_sii", EntityDodSII::new, 1.2F, 1.8F, 8);
    public static final RegistryObject<EntityType> DOD_SIII = registerMob("dispatcher_siii", EntityDodSIII::new, 1.4F, 2.2F, 8);
    public static final RegistryObject<EntityType> DOD_SIV = registerMob("dispatcher_siv", EntityDodSIV::new, 1.6F, 2.6F, 8);
    public static final RegistryObject<EntityType> LEEM = registerMob("seizer", EntityLeem::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType> LEEM_B = registerMob("seizerb", EntityLeemB::new, 0.8F, 1.2F, 8);
    public static final RegistryObject<EntityType> NAK = registerMob("kyphosis", EntityNak::new, 1.4F, 2.4F, 8);
    public static final RegistryObject<EntityType> TONRO = registerMob("sentry", EntityTonro::new, 1.4F, 2.6F, 8);
    public static final RegistryObject<EntityType> UNVO = registerMob("unvo", EntityUnvo::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType> VENKROL = registerMob("beckon_si", EntityVenkrol::new, 1.0F, 1.5F, 8);
    public static final RegistryObject<EntityType> VENKROLSII = registerMob("beckon_sii", EntityVenkrolSII::new, 1.4F, 2.0F, 8);
    public static final RegistryObject<EntityType> VENKROLSIII = registerMob("beckon_siii", EntityVenkrolSIII::new, 1.8F, 2.6F, 8);
    public static final RegistryObject<EntityType> VENKROLSIV = registerMob("beckon_siv", EntityVenkrolSIV::new, 2.2F, 3.2F, 8);
    // --- Utility / Non-Living Entities ---
    public static final RegistryObject<EntityType> ENTITY_DAMAGE = registerMisc("entitydamage", EntityDamage::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType> ENTITY_SCENT = registerMisc("entityscent", EntityParasiticScent::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> SOURCE = registerMisc("source", EntitySource::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> TOXIC_CLOUD = registerMisc("toxiccloud", EntityToxicCloud::new, 6.0F, 0.5F, 10, Integer.MAX_VALUE, true);
    public static final RegistryObject<EntityType> ENTITY_BODY = registerMisc("entitybody", EntityBody::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType> ENTITY_BODY_MODEL = registerMisc("entitybodymodel", EntityBodyModel::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType> ENTITY_REMAIN = registerMisc("entityremain", EntityRemain::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType> ORB = registerMisc("orb", EntityScaryOrb::new, 0.5F, 0.5F, 4, 10, true);
    // --- Projectiles ---
    public static final RegistryObject<EntityType> HOMMING = registerMisc("homming", EntityProjectileHomming::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> GORE = registerMisc("gore", EntityGore::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType> ANCIENT_BALL = registerMisc("ancientball", EntityAncientball::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> BIOMASS_BALL = registerMisc("biomassball", EntityBiomassBall::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> BONE = registerMisc("bone", EntityBone::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> ELVIA_BALL = registerMisc("elviaball", EntityElviaBall::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> LENCIA_BALL = registerMisc("lenciaball", EntityLenciaBall::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> MELEE_ATTACK = registerMisc("meleeattack", EntityMeleeAttack::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> ALAFHA_BALL = registerMisc("alafhaball", EntityProjectileAlafhaBall::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> ANGED_BALL = registerMisc("angedball", EntityProjectileAngedball::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> ARACHNIDA_PULL = registerMisc("arachnidapull", EntityProjectileArachnidaPull::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> BOGLE_SHOT = registerMisc("bogleshot", EntityProjectileBogleShot::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> DRAGONE_BALL = registerMisc("dragoneball", EntityProjectileDragonE::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> SPINE = registerMisc("spine", EntityProjectileSpine::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType> WEBBALL = registerMisc("webball", EntityProjectileWebball::new, 0.5F, 0.5F, 4, 10, false);
    public static void registerAttributes(EntityAttributeCreationEvent event) {
// Inborn
        event.put(BUGLIN.get(), EntityLodo.createAttributes().build());
        event.put(RUPTER.get(), EntityMudo.createAttributes().build());
        event.put(MENDICANT.get(), EntityAta.createAttributes().build());
        event.put(BUTHOL.get(), EntityButhol.createAttributes().build());
        event.put(GNAT.get(), EntityGnat.createAttributes().build());
        event.put(KOL.get(), EntityKol.createAttributes().build());
        event.put(NUUH.get(), EntityNuuh.createAttributes().build());
        event.put(RATHOL.get(), EntityRathol.createAttributes().build());
// Infected
        event.put(DORPA.get(), EntityDorpa.createAttributes().build());
        event.put(HI_GOLEM.get(), EntityHiGolem.createAttributes().build());
        event.put(INF_ADVENTURER.get(), EntityInfAdventurer.createAttributes().build());
        event.put(INF_BEAR.get(), EntityInfBear.createAttributes().build());
        event.put(INF_COW.get(), EntityInfCow.createAttributes().build());
        event.put(INF_DRAGONE.get(), EntityInfDragonE.createAttributes().build());
        event.put(INF_ENDERMAN.get(), EntityInfEnderman.createAttributes().build());
        event.put(INF_HORSE.get(), EntityInfHorse.createAttributes().build());
        event.put(INF_HUMAN.get(), EntityInfHuman.createAttributes().build());
        event.put(INF_PIG.get(), EntityInfPig.createAttributes().build());
        event.put(INF_PLAYER.get(), EntityInfPlayer.createAttributes().build());
        event.put(INF_SHEEP.get(), EntityInfSheep.createAttributes().build());
        event.put(INF_SQUID.get(), EntityInfSquid.createAttributes().build());
        event.put(INF_VILLAGER.get(), EntityInfVillager.createAttributes().build());
        event.put(INF_WOLF.get(), EntityInfWolf.createAttributes().build());
// Infected Heads
        event.put(INF_COW_H.get(), EntityInfCowH.createAttributes().build());
        event.put(INF_DRAGONE_H.get(), EntityInfDragonEH.createAttributes().build());
        event.put(INF_ENDERMAN_H.get(), EntityInfEndermanH.createAttributes().build());
        event.put(INF_HORSE_H.get(), EntityInfHorseH.createAttributes().build());
        event.put(INF_HUMAN_H.get(), EntityInfHumanH.createAttributes().build());
        event.put(INF_PIG_H.get(), EntityInfPigH.createAttributes().build());
        event.put(INF_PLAYER_H.get(), EntityInfPlayerH.createAttributes().build());
        event.put(INF_SHEEP_H.get(), EntityInfSheepH.createAttributes().build());
        event.put(INF_VILLAGER_H.get(), EntityInfVillagerH.createAttributes().build());
        event.put(INF_WOLF_H.get(), EntityInfWolfH.createAttributes().build());
// Feral
        event.put(FER_BEAR.get(), EntityFerBear.createAttributes().build());
        event.put(FER_COW.get(), EntityFerCow.createAttributes().build());
        event.put(FER_ENDERMAN.get(), EntityFerEnderman.createAttributes().build());
        event.put(FER_HORSE.get(), EntityFerHorse.createAttributes().build());
        event.put(FER_HUMAN.get(), EntityFerHuman.createAttributes().build());
        event.put(FER_PIG.get(), EntityFerPig.createAttributes().build());
        event.put(FER_SHEEP.get(), EntityFerSheep.createAttributes().build());
        event.put(FER_VILLAGER.get(), EntityFerVillager.createAttributes().build());
        event.put(FER_WOLF.get(), EntityFerWolf.createAttributes().build());
// Crude
        event.put(CRUX.get(), EntityCruxA.createAttributes().build());
        event.put(HEED.get(), EntityHeed.createAttributes().build());
        event.put(HOST.get(), EntityHost.createAttributes().build());
        event.put(HOST_II.get(), EntityHostII.createAttributes().build());
        event.put(INHOO_M.get(), EntityInhooM.createAttributes().build());
        event.put(INHOO_S.get(), EntityInhooS.createAttributes().build());
        event.put(MES.get(), EntityMes.createAttributes().build());
// Primitive
        event.put(BANO.get(), EntityBano.createAttributes().build());
        event.put(CANRA.get(), EntityCanra.createAttributes().build());
        event.put(EMANA.get(), EntityEmana.createAttributes().build());
        event.put(HULL.get(), EntityHull.createAttributes().build());
        event.put(IKI.get(), EntityIki.createAttributes().build());
        event.put(LUM.get(), EntityLum.createAttributes().build());
        event.put(NOGLA.get(), EntityNogla.createAttributes().build());
        event.put(RANRAC.get(), EntityRanrac.createAttributes().build());
        event.put(SHYCO.get(), EntityShyco.createAttributes().build());
// Adapted
        event.put(BANO_ADAPTED.get(), EntityBanoAdapted.createAttributes().build());
        event.put(CANRA_ADAPTED.get(), EntityCanraAdapted.createAttributes().build());
        event.put(EMANA_ADAPTED.get(), EntityEmanaAdapted.createAttributes().build());
        event.put(HULL_ADAPTED.get(), EntityHullAdapted.createAttributes().build());
        event.put(NOGLA_ADAPTED.get(), EntityNoglaAdapted.createAttributes().build());
        event.put(RANRAC_ADAPTED.get(), EntityRanracAdapted.createAttributes().build());
        event.put(SHYCO_ADAPTED.get(), EntityShycoAdapted.createAttributes().build());
// Pure
        event.put(ALAFHA.get(), EntityAlafha.createAttributes().build());
        event.put(ANGED.get(), EntityAnged.createAttributes().build());
        event.put(ESOR.get(), EntityEsor.createAttributes().build());
        event.put(FLOG.get(), EntityFlog.createAttributes().build());
        event.put(GANRO.get(), EntityGanro.createAttributes().build());
        event.put(OMBOO.get(), EntityOmboo.createAttributes().build());
        event.put(ORCH.get(), EntityOrch.createAttributes().build());
        event.put(ZETMO.get(), Entityzetmo.createAttributes().build());
// Preeminent
        event.put(ELVIA.get(), EntityElvia.createAttributes().build());
        event.put(FLAM.get(), EntityFlam.createAttributes().build());
        event.put(JINJO.get(), EntityJinjo.createAttributes().build());
        event.put(LENCIA.get(), EntityLencia.createAttributes().build());
        event.put(PHEON.get(), EntityPheon.createAttributes().build());
        event.put(VESTA.get(), EntityVesta.createAttributes().build());
// Ancient
        event.put(ORONCO.get(), EntityOronco.createAttributes().build());
        event.put(ORONCO_AW.get(), EntityOroncoAW.createAttributes().build());
        event.put(ORONCO_TEN.get(), EntityOroncoTen.createAttributes().build());
        event.put(TERLA.get(), EntityTerla.createAttributes().build());
        event.put(TERLA_T.get(), EntityTerlaT.createAttributes().build());
// Deterrents & Nexus
        event.put(DOD.get(), EntityDod.createAttributes().build());
        event.put(DOD_SII.get(), EntityDodSII.createAttributes().build());
        event.put(DOD_SIII.get(), EntityDodSIII.createAttributes().build());
        event.put(DOD_SIV.get(), EntityDodSIV.createAttributes().build());
        event.put(LEEM.get(), EntityLeem.createAttributes().build());
        event.put(LEEM_B.get(), EntityLeemB.createAttributes().build());
        event.put(NAK.get(), EntityNak.createAttributes().build());
        event.put(TONRO.get(), EntityTonro.createAttributes().build());
        event.put(UNVO.get(), EntityUnvo.createAttributes().build());
        event.put(VENKROL.get(), EntityVenkrol.createAttributes().build());
        event.put(VENKROLSII.get(), EntityVenkrolSII.createAttributes().build());
        event.put(VENKROLSIII.get(), EntityVenkrolSIII.createAttributes().build());
        event.put(VENKROLSIV.get(), EntityVenkrolSIV.createAttributes().build());
    }
}