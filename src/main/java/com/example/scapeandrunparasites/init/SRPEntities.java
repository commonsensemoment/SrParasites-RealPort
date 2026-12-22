package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.entity.monster.abomination.EntityAboBodies;
import com.example.scapeandrunparasites.entity.monster.abomination.EntityAboHead;
import com.example.scapeandrunparasites.entity.monster.crude.EntityCruxB;
import com.example.scapeandrunparasites.entity.monster.crude.EntityDone;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityGim;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityGimAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityIkiAdapted;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLeer;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityLumAdapted;
import com.example.scapeandrunparasites.entity.projectile.EntityMeteor;
import com.example.scapeandrunparasites.entity.EntityOrbBoom;
import com.example.scapeandrunparasites.entity.monster.pure.EntityRond;
import com.example.scapeandrunparasites.entity.monster.focused.EntityBanoFocused;
import com.example.scapeandrunparasites.entity.EntityOrbScary;
import com.example.scapeandrunparasites.entity.EntityOrbVoid;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileEffects;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHebluLight;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileKirinSlash;
import com.example.scapeandrunparasites.entity.monster.crude.EntityQuac;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeBear;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeCow;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeEnderman;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeHuman;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeSheep;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeVillager;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityViin;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityWymoAdapted;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityZaa;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityZaaAdapted;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.EntityBody;
import com.example.scapeandrunparasites.entity.EntityBodyModel;
import com.example.scapeandrunparasites.entity.EntityDamage;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.EntitySource;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.monster.EntityBiomass;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.example.scapeandrunparasites.entity.monster.EntityWave;
import com.example.scapeandrunparasites.entity.monster.EntityWaveShock;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityBanoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityCanraAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityEmanaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityNoglaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityShycoAdapted;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityDharma;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOronco;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOroncoTen;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityTerla;
import com.example.scapeandrunparasites.entity.monster.awakened.EntityOroncoAW;
import com.example.scapeandrunparasites.entity.monster.crude.EntityCruxA;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHeed;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHost;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHostII;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooS;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.crude.EntityMes;
import com.example.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import com.example.scapeandrunparasites.entity.monster.derived.EntityKirin;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDodT;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityLeemB;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityRof;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityTonro;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityUnvo;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDod;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeem;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSV;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerBear;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerCow;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHorse;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHuman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerPig;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerSheep;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerVillager;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerWolf;
import com.example.scapeandrunparasites.entity.monster.focused.EntityShycoFocused;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiBlaze;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiGolem;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiSkeleton;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityButhol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityGothol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMor;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityNuuh;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityRathol;
import com.example.scapeandrunparasites.entity.monster.infected.EntityDorpa;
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
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfCowHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfDragonEHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHorseHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHumanHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfPigHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfPlayerHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfSheepHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfVillagerHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfWolfHead;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityBano;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityCanra;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityEmana;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityIki;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityLum;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityShyco;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityWymo;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAlafha;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAnged;
import com.example.scapeandrunparasites.entity.monster.pure.EntityEsor;
import com.example.scapeandrunparasites.entity.monster.pure.EntityFlog;
import com.example.scapeandrunparasites.entity.monster.pure.EntityGanro;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOmboo;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOrch;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityElvia;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityJinjo;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityLencia;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityPheon;
import com.example.scapeandrunparasites.entity.monster.pure.EntitySoo;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityTenn;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityVesta;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.entity.projectile.EntityDropPod;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.entity.projectile.EntityNade;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAncientball;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileAngedball;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileBiomass;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileDragonE;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileElviaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHomming;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileLenciaBall;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileNade;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileWebball;
import com.example.scapeandrunparasites.entity.projectile.EntityThrowableAntiInfestedBlock;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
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

    private static <T extends Entity> RegistryObject<EntityType<T>> registerMob(String id, EntityType.IFactory<T> factory, float width, float height, int trackingRange) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(factory, EntityClassification.MONSTER)
                .sized(width, height)
                .clientTrackingRange(trackingRange)
                .build(new ResourceLocation(SRPMain.MOD_ID, id).toString()));
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> registerMisc(String id, EntityType.IFactory<T> factory, float width, float height, int trackingRange, int updateInterval, boolean fireImmune) {
        EntityType.Builder<T> builder = EntityType.Builder.of(factory, EntityClassification.MISC)
                .sized(width, height)
                .clientTrackingRange(trackingRange)
                .updateInterval(updateInterval);
        if (fireImmune) {
            builder.fireImmune();
        }
        return ENTITIES.register(id, () -> builder.build(new ResourceLocation(SRPMain.MOD_ID, id).toString()));
    }

    // --- Inborn Parasites ---
    public static final RegistryObject<EntityType<EntityLodo>> BUGLIN = registerMob("buglin", EntityLodo::new, 0.5F, 0.3F, 8);
    public static final RegistryObject<EntityType<EntityMudo>> RUPTER = registerMob("rupter", EntityMudo::new, 0.85F, 1.0F, 8);
    public static final RegistryObject<EntityType<EntityAta>> ATA = registerMob("gnat", EntityAta::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityButhol>> BUTHOL = registerMob("carrier_flying", EntityButhol::new, 0.9F, 1.2F, 8);
    public static final RegistryObject<EntityType<EntityGothol>> GOTHOL = registerMob("carrier_light", EntityGothol::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityKol>> KOL = registerMob("worker", EntityKol::new, 0.9F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityMor>> MOR = registerMob("mor", EntityMor::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityNuuh>> NUUH = registerMob("mangler", EntityNuuh::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityRathol>> RATHOL = registerMob("carrier_heavy", EntityRathol::new, 0.9F, 1.5F, 8);

    // --- Infected Parasites ---
    public static final RegistryObject<EntityType<EntityDorpa>> DORPA = registerMob("sim_bigspider", EntityDorpa::new, 1.4F, 0.9F, 8);
    public static final RegistryObject<EntityType<EntityInfBear>> INF_BEAR = registerMob("sim_bear", EntityInfBear::new, 1.4F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityInfCow>> INF_COW = registerMob("sim_cow", EntityInfCow::new, 0.9F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityInfDragonE>> INF_DRAGONE = registerMob("sim_dragone", EntityInfDragonE::new, 3.0F, 3.0F, 10);
    public static final RegistryObject<EntityType<EntityInfEnderman>> INF_ENDERMAN = registerMob("sim_enderman", EntityInfEnderman::new, 0.6F, 2.9F, 8);
    public static final RegistryObject<EntityType<EntityInfHorse>> INF_HORSE = registerMob("sim_horse", EntityInfHorse::new, 1.3965F, 1.6F, 8);
    public static final RegistryObject<EntityType<EntityInfHuman>> INF_HUMAN = registerMob("sim_human", EntityInfHuman::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType<EntityInfPig>> INF_PIG = registerMob("sim_pig", EntityInfPig::new, 0.9F, 0.9F, 8);
    public static final RegistryObject<EntityType<EntityInfPlayer>> INF_PLAYER = registerMob("sim_adventurer", EntityInfPlayer::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType<EntityInfSheep>> INF_SHEEP = registerMob("sim_sheep", EntityInfSheep::new, 0.9F, 1.3F, 8);
    public static final RegistryObject<EntityType<EntityInfSquid>> INF_SQUID = registerMob("sim_squid", EntityInfSquid::new, 0.8F, 0.8F, 8);
    public static final RegistryObject<EntityType<EntityInfVillager>> INF_VILLAGER = registerMob("sim_villager", EntityInfVillager::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType<EntityInfWolf>> INF_WOLF = registerMob("sim_wolf", EntityInfWolf::new, 0.6F, 0.85F, 8);

    // --- Infected Heads ---
    public static final RegistryObject<EntityType<EntityInfCowHead>> INF_COW_HEAD = registerMob("sim_cowhead", EntityInfCowHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfDragonEHead>> INF_DRAGONE_HEAD = registerMob("sim_dragonehead", EntityInfDragonEHead::new, 1.2F, 1.2F, 8);
    public static final RegistryObject<EntityType<EntityInfEndermanHead>> INF_ENDERMAN_HEAD = registerMob("sim_endermanhead", EntityInfEndermanHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfHorseHead>> INF_HORSE_HEAD = registerMob("sim_horsehead", EntityInfHorseHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfHumanHead>> INF_HUMAN_HEAD = registerMob("sim_humanhead", EntityInfHumanHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfPigHead>> INF_PIG_HEAD = registerMob("sim_pighead", EntityInfPigHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfPlayerHead>> INF_PLAYER_HEAD = registerMob("sim_adventurerhead", EntityInfPlayerHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfSheepHead>> INF_SHEEP_HEAD = registerMob("sim_sheephead", EntityInfSheepHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfVillagerHead>> INF_VILLAGER_HEAD = registerMob("sim_villagerhead", EntityInfVillagerHead::new, 0.6F, 0.6F, 8);
    public static final RegistryObject<EntityType<EntityInfWolfHead>> INF_WOLF_HEAD = registerMob("sim_wolfhead", EntityInfWolfHead::new, 0.5F, 0.5F, 8);

    // --- Hijacked Parasites ---
    public static final RegistryObject<EntityType<EntityHiBlaze>> HI_BLAZE = registerMob("hi_blaze", EntityHiBlaze::new, 0.6F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityHiGolem>> HI_GOLEM = registerMob("hi_golem", EntityHiGolem::new, 1.4F, 2.7F, 8);
    public static final RegistryObject<EntityType<EntityHiSkeleton>> HI_SKELETON = registerMob("hi_skeleton", EntityHiSkeleton::new, 0.6F, 1.99F, 8);

    // --- Feral Parasites ---
    public static final RegistryObject<EntityType<EntityFerBear>> FER_BEAR = registerMob("fer_bear", EntityFerBear::new, 1.4F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityFerCow>> FER_COW = registerMob("fer_cow", EntityFerCow::new, 0.9F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityFerEnderman>> FER_ENDERMAN = registerMob("fer_enderman", EntityFerEnderman::new, 0.6F, 2.9F, 8);
    public static final RegistryObject<EntityType<EntityFerHorse>> FER_HORSE = registerMob("fer_horse", EntityFerHorse::new, 1.3965F, 1.6F, 8);
    public static final RegistryObject<EntityType<EntityFerHuman>> FER_HUMAN = registerMob("fer_human", EntityFerHuman::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType<EntityFerPig>> FER_PIG = registerMob("fer_pig", EntityFerPig::new, 0.9F, 0.9F, 8);
    public static final RegistryObject<EntityType<EntityFerSheep>> FER_SHEEP = registerMob("fer_sheep", EntityFerSheep::new, 0.9F, 1.3F, 8);
    public static final RegistryObject<EntityType<EntityFerVillager>> FER_VILLAGER = registerMob("fer_villager", EntityFerVillager::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType<EntityFerWolf>> FER_WOLF = registerMob("fer_wolf", EntityFerWolf::new, 0.6F, 0.85F, 8);

    // --- Crude & Derived Parasites ---
    public static final RegistryObject<EntityType<EntityCruxA>> CRUXA = registerMob("crux", EntityCruxA::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityHeed>> HEED = registerMob("heed", EntityHeed::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityHost>> HOST = registerMob("host", EntityHost::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityHostII>> HOST_II = registerMob("hostii", EntityHostII::new, 1.2F, 2.2F, 8);
    public static final RegistryObject<EntityType<EntityInhooM>> INHOO_M = registerMob("incompleteform_medium", EntityInhooM::new, 0.8F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityInhooS>> INHOO_S = registerMob("incompleteform_small", EntityInhooS::new, 0.6F, 1.2F, 8);
    public static final RegistryObject<EntityType<EntityLesh>> LESH = registerMob("movingflesh", EntityLesh::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityMes>> MES = registerMob("thrall", EntityMes::new, 0.9F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityHeblu>> HEBLU = registerMob("heblu", EntityHeblu::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityKirin>> KIRIN = registerMob("kirin", EntityKirin::new, 1.2F, 2.0F, 8);

    // --- Primitive Parasites ---
    public static final RegistryObject<EntityType<EntityBano>> BANO = registerMob("pri_bolster", EntityBano::new, 1.1F, 2.9F, 8);
    public static final RegistryObject<EntityType<EntityCanra>> CANRA = registerMob("pri_summoner", EntityCanra::new, 0.9F, 2.4F, 8);
    public static final RegistryObject<EntityType<EntityEmana>> EMANA = registerMob("pri_yelloweye", EntityEmana::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityHull>> HULL = registerMob("pri_manducater", EntityHull::new, 1.1F, 2.5F, 8);
    public static final RegistryObject<EntityType<EntityIki>> IKI = registerMob("pri_vermin", EntityIki::new, 0.8F, 0.8F, 8);
    public static final RegistryObject<EntityType<EntityLum>> LUM = registerMob("pri_devourer", EntityLum::new, 0.9F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityNogla>> NOGLA = registerMob("pri_reeker", EntityNogla::new, 1.0F, 2.4F, 8);
    public static final RegistryObject<EntityType<EntityRanrac>> RANRAC = registerMob("pri_arachnida", EntityRanrac::new, 1.6F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityShyco>> SHYCO = registerMob("pri_longarms", EntityShyco::new, 0.9F, 1.9F, 8);
    public static final RegistryObject<EntityType<EntityWymo>> WYMO = registerMob("pri_tozoon", EntityWymo::new, 1.0F, 1.8F, 8);

    // --- Adapted & Focused Parasites ---
    public static final RegistryObject<EntityType<EntityBanoAdapted>> BANO_ADAPTED = registerMob("ada_bolster", EntityBanoAdapted::new, 1.4F, 3.8F, 8);
    public static final RegistryObject<EntityType<EntityCanraAdapted>> CANRA_ADAPTED = registerMob("ada_summoner", EntityCanraAdapted::new, 1.2F, 3.2F, 8);
    public static final RegistryObject<EntityType<EntityEmanaAdapted>> EMANA_ADAPTED = registerMob("ada_yelloweye", EntityEmanaAdapted::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityHullAdapted>> HULL_ADAPTED = registerMob("ada_manducater", EntityHullAdapted::new, 1.4F, 3.2F, 8);
    public static final RegistryObject<EntityType<EntityNoglaAdapted>> NOGLA_ADAPTED = registerMob("ada_reeker", EntityNoglaAdapted::new, 1.3F, 3.2F, 8);
    public static final RegistryObject<EntityType<EntityRanracAdapted>> RANRAC_ADAPTED = registerMob("ada_arachnida", EntityRanracAdapted::new, 2.2F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityShycoAdapted>> SHYCO_ADAPTED = registerMob("ada_longarms", EntityShycoAdapted::new, 1.2F, 2.5F, 8);
    public static final RegistryObject<EntityType<EntityShycoFocused>> SHYCO_FOCUSED = registerMob("foc_manducater", EntityShycoFocused::new, 1.2F, 2.5F, 8);

    // --- Pure & Preeminent Parasites ---
    public static final RegistryObject<EntityType<EntityAlafha>> ALAFHA = registerMob("overseer", EntityAlafha::new, 1.4F, 2.5F, 8);
    public static final RegistryObject<EntityType<EntityAnged>> ANGED = registerMob("vigilante", EntityAnged::new, 1.4F, 2.9F, 8);
    public static final RegistryObject<EntityType<EntityEsor>> ESOR = registerMob("marauder", EntityEsor::new, 1.6F, 3.5F, 8);
    public static final RegistryObject<EntityType<EntityFlog>> FLOG = registerMob("grunt", EntityFlog::new, 1.2F, 2.2F, 8);
    public static final RegistryObject<EntityType<EntityGanro>> GANRO = registerMob("warden", EntityGanro::new, 1.6F, 3.8F, 8);
    public static final RegistryObject<EntityType<EntityOmboo>> OMBOO = registerMob("bomber_light", EntityOmboo::new, 1.4F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityOrch>> ORCH = registerMob("monarch", EntityOrch::new, 1.8F, 4.0F, 8);
    public static final RegistryObject<EntityType<EntityElvia>> ELVIA = registerMob("wraith", EntityElvia::new, 2.0F, 4.2F, 10);
    public static final RegistryObject<EntityType<EntityFlam>> FLAM = registerMob("succor", EntityFlam::new, 1.6F, 2.2F, 10);
    public static final RegistryObject<EntityType<EntityJinjo>> JINJO = registerMob("bomber_heavy", EntityJinjo::new, 2.4F, 3.2F, 10);
    public static final RegistryObject<EntityType<EntityLencia>> LENCIA = registerMob("bogle", EntityLencia::new, 2.0F, 4.0F, 10);
    public static final RegistryObject<EntityType<EntityPheon>> PHEON = registerMob("haunter", EntityPheon::new, 2.0F, 4.0F, 10);
    public static final RegistryObject<EntityType<EntitySoo>> SOO = registerMob("seeker", EntitySoo::new, 1.6F, 2.5F, 10);
    public static final RegistryObject<EntityType<EntityTenn>> TENN = registerMob("architect", EntityTenn::new, 1.6F, 2.5F, 10);
    public static final RegistryObject<EntityType<EntityVesta>> VESTA = registerMob("carrier_colony", EntityVesta::new, 2.4F, 3.5F, 10);

    // --- Ancient & Awakened Parasites ---
    public static final RegistryObject<EntityType<EntityDharma>> DHARMA = registerMob("anc_dharma", EntityDharma::new, 3.0F, 4.5F, 10);
    public static final RegistryObject<EntityType<EntityOronco>> ORONCO = registerMob("anc_dreadnaut", EntityOronco::new, 4.5F, 5.5F, 10);
    public static final RegistryObject<EntityType<EntityOroncoAW>> ORONCO_AW = registerMob("anc_overlordaw", EntityOroncoAW::new, 3.0F, 4.5F, 10);
    public static final RegistryObject<EntityType<EntityOroncoTen>> ORONCO_TEN = registerMob("anc_dreadnaut_ten", EntityOroncoTen::new, 1.5F, 3.0F, 10);
    public static final RegistryObject<EntityType<EntityTerla>> TERLA = registerMob("anc_overlord", EntityTerla::new, 4.0F, 6.0F, 10);

    // --- Deterrents & Nexus ---
    public static final RegistryObject<EntityType<EntityDod>> DOD = registerMob("dispatcher_si", EntityDod::new, 1.0F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityDodT>> DODT = registerMob("dispatcherten", EntityDodT::new, 1.0F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityDodSII>> DODSII = registerMob("dispatcher_sii", EntityDodSII::new, 1.2F, 1.8F, 8);
    public static final RegistryObject<EntityType<EntityDodSIII>> DODSIII = registerMob("dispatcher_siii", EntityDodSIII::new, 1.4F, 2.2F, 8);
    public static final RegistryObject<EntityType<EntityDodSIV>> DODSIV = registerMob("dispatcher_siv", EntityDodSIV::new, 1.6F, 2.6F, 8);
    public static final RegistryObject<EntityType<EntityLeem>> LEEM = registerMob("seizer_si", EntityLeem::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityLeemB>> LEEMB = registerMob("seizer_b", EntityLeemB::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityLeemSII>> LEEMSII = registerMob("seizer_sii", EntityLeemSII::new, 1.4F, 2.2F, 8);
    public static final RegistryObject<EntityType<EntityLeemSIII>> LEEMSIII = registerMob("seizer_siii", EntityLeemSIII::new, 1.6F, 2.6F, 8);
    public static final RegistryObject<EntityType<EntityLeemSIV>> LEEMSIV = registerMob("seizer_siv", EntityLeemSIV::new, 1.8F, 3.0F, 8);
    public static final RegistryObject<EntityType<EntityNak>> NAK = registerMob("seizer", EntityNak::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityRof>> ROF = registerMob("worm", EntityRof::new, 1.2F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityTonro>> TONRO = registerMob("kyphosis", EntityTonro::new, 1.4F, 2.4F, 8);
    public static final RegistryObject<EntityType<EntityUnvo>> UNVO = registerMob("sentry", EntityUnvo::new, 1.4F, 2.6F, 8);
    public static final RegistryObject<EntityType<EntityVenkrol>> VENKROL = registerMob("beckon_si", EntityVenkrol::new, 1.0F, 1.5F, 8);
    public static final RegistryObject<EntityType<EntityVenkrolSII>> VENKROLSII = registerMob("beckon_sii", EntityVenkrolSII::new, 1.4F, 2.0F, 8);
    public static final RegistryObject<EntityType<EntityVenkrolSIII>> VENKROLSIII = registerMob("beckon_siii", EntityVenkrolSIII::new, 1.8F, 2.6F, 8);
    public static final RegistryObject<EntityType<EntityVenkrolSIV>> VENKROLSIV = registerMob("beckon_siv", EntityVenkrolSIV::new, 2.2F, 3.2F, 8);
    public static final RegistryObject<EntityType<EntityVenkrolSV>> VENKROLSV = registerMob("beckon_sv", EntityVenkrolSV::new, 2.6F, 3.8F, 8);

    // --- Special / Biome Entities ---
    public static final RegistryObject<EntityType<EntityBiomass>> BIOMASS = registerMob("biomass", EntityBiomass::new, 1.0F, 1.0F, 8);
    public static final RegistryObject<EntityType<EntityTendril>> TENDRIL = registerMisc("tendril", EntityTendril::new, 0.8F, 2.0F, 8, 10, false);
    public static final RegistryObject<EntityType<EntityWave>> WAVE = registerMisc("wave", EntityWave::new, 1.0F, 0.5F, 8, 10, true);
    public static final RegistryObject<EntityType<EntityWaveShock>> WAVE_SHOCK = registerMisc("waveshock", EntityWaveShock::new, 1.0F, 0.5F, 8, 10, true);

    // --- Utility / Non-Living Entities ---
    public static final RegistryObject<EntityType<EntityDamage>> ENTITY_DAMAGE = registerMisc("entitydamage", EntityDamage::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType<EntityParasiticScent>> ENTITY_SCENT = registerMisc("entityscent", EntityParasiticScent::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntitySource>> SOURCE = registerMisc("source", EntitySource::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityToxicCloud>> TOXIC_CLOUD = registerMisc("toxiccloud", EntityToxicCloud::new, 6.0F, 0.5F, 10, Integer.MAX_VALUE, true);
    public static final RegistryObject<EntityType<EntityBody>> ENTITY_BODY = registerMisc("entitybody", EntityBody::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType<EntityBodyModel>> ENTITY_BODY_MODEL = registerMisc("entitybodymodel", EntityBodyModel::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType<EntityRemain>> ENTITY_REMAIN = registerMisc("entityremain", EntityRemain::new, 0.5F, 0.5F, 4, 10, true);

    // --- Projectiles ---
    public static final RegistryObject<EntityType<EntityProjectileHomming>> HOMMING = registerMisc("homming", EntityProjectileHomming::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityGore>> GORE = registerMisc("gore", EntityGore::new, 0.5F, 0.5F, 4, 10, true);
    public static final RegistryObject<EntityType<EntityBomb>> BOMB = registerMisc("bomb", EntityBomb::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityDropPod>> DROP_POD = registerMisc("droppod", EntityDropPod::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityNade>> NADE = registerMisc("nade", EntityNade::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileAlafhaBall>> ALAFHA_BALL = registerMisc("alafhaball", EntityProjectileAlafhaBall::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileAncientball>> ANCIENT_BALL = registerMisc("ancientball", EntityProjectileAncientball::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileAngedball>> ANGED_BALL = registerMisc("angedball", EntityProjectileAngedball::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileBiomass>> BIOMASS_PROJ = registerMisc("biomassproj", EntityProjectileBiomass::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileDragonE>> DRAGON_E_BALL = registerMisc("dragoneball", EntityProjectileDragonE::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileElviaBall>> ELVIA_BALL = registerMisc("elviaball", EntityProjectileElviaBall::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileLenciaBall>> LENCIA_BALL = registerMisc("lenciaball", EntityProjectileLenciaBall::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileNade>> NADE_BALL = registerMisc("nadeball", EntityProjectileNade::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectilePullball>> PULLING_BALL = registerMisc("pullingball", EntityProjectilePullball::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileSpineball>> SPINE_BALL = registerMisc("spineball", EntityProjectileSpineball::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityProjectileWebball>> WEB_BALL = registerMisc("webball", EntityProjectileWebball::new, 0.5F, 0.5F, 4, 10, false);
    public static final RegistryObject<EntityType<EntityThrowableAntiInfestedBlock>> ANTI_INFESTED = registerMisc("antiinfested", EntityThrowableAntiInfestedBlock::new, 0.5F, 0.5F, 4, 10, false);

    // --- Added in SRP 1.10.9 ---
    public static final RegistryObject<EntityType<EntityRond>> ROND = registerMob("rond", EntityRond::new, 1.0F, 1.0F, 8);
    public static final RegistryObject<EntityType<EntityBanoFocused>> BANOFOCUSED = registerMob("bano_focused", EntityBanoFocused::new, 1.0F, 1.0F, 8);
    public static final RegistryObject<EntityType<EntitySpeEnderman>> SPEENDERMAN = registerMob("mar_enderman", EntitySpeEnderman::new, 0.6F, 2.9F, 8);
    public static final RegistryObject<EntityType<EntitySpeCow>> SPECOW = registerMob("mar_cow", EntitySpeCow::new, 0.9F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntitySpeVillager>> SPEVILLAGER = registerMob("mar_villager", EntitySpeVillager::new, 0.6F, 2.75F, 8);
    public static final RegistryObject<EntityType<EntitySpeHuman>> SPEHUMAN = registerMob("mar_human", EntitySpeHuman::new, 0.6F, 1.95F, 8);
    public static final RegistryObject<EntityType<EntitySpeSheep>> SPESHEEP = registerMob("mar_sheep", EntitySpeSheep::new, 0.7566F, 2.85F, 8);
    public static final RegistryObject<EntityType<EntitySpeBear>> SPEBEAR = registerMob("mar_bear", EntitySpeBear::new, 1.3F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityAboBodies>> ABOBODIES = registerMob("abo_bodies", EntityAboBodies::new, 1.95154F, 2.95F, 8);
    public static final RegistryObject<EntityType<EntityAboHead>> ABOHEAD = registerMob("abo_head", EntityAboHead::new, 1.954F, 2.73F, 8);
    public static final RegistryObject<EntityType<EntityViin>> VIIN = registerMob("lice", EntityViin::new, 0.85F, 1.0F, 8);
    public static final RegistryObject<EntityType<EntityCruxB>> CRUXB = registerMob("crux_incomplete", EntityCruxB::new, 1.31F, 1.1F, 8);
    public static final RegistryObject<EntityType<EntityDone>> DONE = registerMob("dredge", EntityDone::new, 0.8F, 3.4F, 8);
    public static final RegistryObject<EntityType<EntityLeer>> LEER = registerMob("airscrew", EntityLeer::new, 2.1F, 7.1F, 8);
    public static final RegistryObject<EntityType<EntityQuac>> QUAC = registerMob("carrier_worm", EntityQuac::new, 1.321F, 1.2F, 8);
    public static final RegistryObject<EntityType<EntityGim>> GIM = registerMob("pri_viscera", EntityGim::new, 1.211F, 2.351F, 8);
    public static final RegistryObject<EntityType<EntityZaa>> ZAA = registerMob("pri_burrower", EntityZaa::new, 1.0F, 0.25F, 8);
    public static final RegistryObject<EntityType<EntityWymoAdapted>> WYMOADAPTED = registerMob("ada_tozoon", EntityWymoAdapted::new, 1.321F, 1.2F, 8);
    public static final RegistryObject<EntityType<EntityLumAdapted>> LUMADAPTED = registerMob("ada_devourer", EntityLumAdapted::new, 0.901F, 3.5F, 8);
    public static final RegistryObject<EntityType<EntityIkiAdapted>> IKIADAPTED = registerMob("ada_vermin", EntityIkiAdapted::new, 1.1F, 1.4F, 8);
    public static final RegistryObject<EntityType<EntityGimAdapted>> GIMADAPTED = registerMob("ada_viscera", EntityGimAdapted::new, 1.511F, 3.655F, 8);
    public static final RegistryObject<EntityType<EntityZaaAdapted>> ZAAADAPTED = registerMob("ada_burrower", EntityZaaAdapted::new, 1.321F, 1.2F, 8);
    public static final RegistryObject<EntityType<EntityProjectileEffects>> PROJECTILEEFFECTS = registerMisc("salivaeff", EntityProjectileEffects::new, 0.3F, 0.3F, 8, 10, true);
    public static final RegistryObject<EntityType<EntityProjectileHebluLight>> PROJECTILEHEBLULIGHT = registerMisc("heblu_light", EntityProjectileHebluLight::new, 0.65F, 0.65F, 8, 10, true);
    public static final RegistryObject<EntityType<EntityProjectileKirinSlash>> PROJECTILEKIRINSLASH = registerMisc("kirin_slash", EntityProjectileKirinSlash::new, 0.25F, 0.25F, 8, 10, true);
    public static final RegistryObject<EntityType<EntityOrbScary>> ORBSCARY = registerMisc("orbscary", EntityOrbScary::new, 0.5F, 0.5F, 8, 10, true);
    public static final RegistryObject<EntityType<EntityOrbVoid>> ORBVOID = registerMisc("orbvoid", EntityOrbVoid::new, 0.5F, 0.5F, 8, 10, true);
    public static final RegistryObject<EntityType<EntityOrbBoom>> ORBBOOM = registerMisc("orbboom", EntityOrbBoom::new, 0.5F, 0.5F, 8, 10, true);
    public static final RegistryObject<EntityType<EntityMeteor>> METEOR = registerMisc("meteor", EntityMeteor::new, 4.5F, 4.5F, 8, 10, true);

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ROND.get(), EntityRond.createAttributes().build());
        event.put(BANOFOCUSED.get(), EntityBanoFocused.createAttributes().build());
        event.put(SPEENDERMAN.get(), EntitySpeEnderman.createAttributes().build());
        event.put(SPECOW.get(), EntitySpeCow.createAttributes().build());
        event.put(SPEVILLAGER.get(), EntitySpeVillager.createAttributes().build());
        event.put(SPEHUMAN.get(), EntitySpeHuman.createAttributes().build());
        event.put(SPESHEEP.get(), EntitySpeSheep.createAttributes().build());
        event.put(SPEBEAR.get(), EntitySpeBear.createAttributes().build());
        event.put(ABOBODIES.get(), EntityAboBodies.createAttributes().build());
        event.put(ABOHEAD.get(), EntityAboHead.createAttributes().build());
        event.put(VIIN.get(), EntityViin.createAttributes().build());
        event.put(CRUXB.get(), EntityCruxB.createAttributes().build());
        event.put(DONE.get(), EntityDone.createAttributes().build());
        event.put(LEER.get(), EntityLeer.createAttributes().build());
        event.put(QUAC.get(), EntityQuac.createAttributes().build());
        event.put(GIM.get(), EntityGim.createAttributes().build());
        event.put(ZAA.get(), EntityZaa.createAttributes().build());
        event.put(WYMOADAPTED.get(), EntityWymoAdapted.createAttributes().build());
        event.put(LUMADAPTED.get(), EntityLumAdapted.createAttributes().build());
        event.put(IKIADAPTED.get(), EntityIkiAdapted.createAttributes().build());
        event.put(GIMADAPTED.get(), EntityGimAdapted.createAttributes().build());
        event.put(ZAAADAPTED.get(), EntityZaaAdapted.createAttributes().build());
        event.put(BIOMASS.get(), EntityBiomass.createAttributes().build());
        event.put(WAVE.get(), EntityWave.createAttributes().build());
        event.put(WAVE_SHOCK.get(), EntityWaveShock.createAttributes().build());
        event.put(DROP_POD.get(), EntityDropPod.createAttributes().build());
        event.put(HOMMING.get(), EntityProjectileHomming.createAttributes().build());
        event.put(TENDRIL.get(), EntityParasiteBase.createDefaultParasiteAttributes().build());

        event.put(BUGLIN.get(), EntityLodo.createAttributes().build());
        event.put(RUPTER.get(), EntityMudo.createAttributes().build());
        event.put(ATA.get(), EntityAta.createAttributes().build());
        event.put(BUTHOL.get(), EntityButhol.createAttributes().build());
        event.put(GOTHOL.get(), EntityGothol.createAttributes().build());
        event.put(KOL.get(), EntityKol.createAttributes().build());
        event.put(MOR.get(), EntityMor.createAttributes().build());
        event.put(NUUH.get(), EntityNuuh.createAttributes().build());
        event.put(RATHOL.get(), EntityRathol.createAttributes().build());

        event.put(DORPA.get(), EntityDorpa.createAttributes().build());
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

        event.put(INF_COW_HEAD.get(), EntityInfCowHead.createAttributes().build());
        event.put(INF_DRAGONE_HEAD.get(), EntityInfDragonEHead.createAttributes().build());
        event.put(INF_ENDERMAN_HEAD.get(), EntityInfEndermanHead.createAttributes().build());
        event.put(INF_HORSE_HEAD.get(), EntityInfHorseHead.createAttributes().build());
        event.put(INF_HUMAN_HEAD.get(), EntityInfHumanHead.createAttributes().build());
        event.put(INF_PIG_HEAD.get(), EntityInfPigHead.createAttributes().build());
        event.put(INF_PLAYER_HEAD.get(), EntityInfPlayerHead.createAttributes().build());
        event.put(INF_SHEEP_HEAD.get(), EntityInfSheepHead.createAttributes().build());
        event.put(INF_VILLAGER_HEAD.get(), EntityInfVillagerHead.createAttributes().build());
        event.put(INF_WOLF_HEAD.get(), EntityInfWolfHead.createAttributes().build());

        event.put(HI_BLAZE.get(), EntityHiBlaze.createAttributes().build());
        event.put(HI_GOLEM.get(), EntityHiGolem.createAttributes().build());
        event.put(HI_SKELETON.get(), EntityHiSkeleton.createAttributes().build());

        event.put(FER_BEAR.get(), EntityFerBear.createAttributes().build());
        event.put(FER_COW.get(), EntityFerCow.createAttributes().build());
        event.put(FER_ENDERMAN.get(), EntityFerEnderman.createAttributes().build());
        event.put(FER_HORSE.get(), EntityFerHorse.createAttributes().build());
        event.put(FER_HUMAN.get(), EntityFerHuman.createAttributes().build());
        event.put(FER_PIG.get(), EntityFerPig.createAttributes().build());
        event.put(FER_SHEEP.get(), EntityFerSheep.createAttributes().build());
        event.put(FER_VILLAGER.get(), EntityFerVillager.createAttributes().build());
        event.put(FER_WOLF.get(), EntityFerWolf.createAttributes().build());

        event.put(CRUXA.get(), EntityCruxA.createAttributes().build());
        event.put(HEED.get(), EntityHeed.createAttributes().build());
        event.put(HOST.get(), EntityHost.createAttributes().build());
        event.put(HOST_II.get(), EntityHostII.createAttributes().build());
        event.put(INHOO_M.get(), EntityInhooM.createAttributes().build());
        event.put(INHOO_S.get(), EntityInhooS.createAttributes().build());
        event.put(LESH.get(), EntityLesh.createAttributes().build());
        event.put(MES.get(), EntityMes.createAttributes().build());
        event.put(HEBLU.get(), EntityHeblu.createAttributes().build());
        event.put(KIRIN.get(), EntityKirin.createAttributes().build());

        event.put(BANO.get(), EntityBano.createAttributes().build());
        event.put(CANRA.get(), EntityCanra.createAttributes().build());
        event.put(EMANA.get(), EntityEmana.createAttributes().build());
        event.put(HULL.get(), EntityHull.createAttributes().build());
        event.put(IKI.get(), EntityIki.createAttributes().build());
        event.put(LUM.get(), EntityLum.createAttributes().build());
        event.put(NOGLA.get(), EntityNogla.createAttributes().build());
        event.put(RANRAC.get(), EntityRanrac.createAttributes().build());
        event.put(SHYCO.get(), EntityShyco.createAttributes().build());
        event.put(WYMO.get(), EntityWymo.createAttributes().build());

        event.put(BANO_ADAPTED.get(), EntityBanoAdapted.createAttributes().build());
        event.put(CANRA_ADAPTED.get(), EntityCanraAdapted.createAttributes().build());
        event.put(EMANA_ADAPTED.get(), EntityEmanaAdapted.createAttributes().build());
        event.put(HULL_ADAPTED.get(), EntityHullAdapted.createAttributes().build());
        event.put(NOGLA_ADAPTED.get(), EntityNoglaAdapted.createAttributes().build());
        event.put(RANRAC_ADAPTED.get(), EntityRanracAdapted.createAttributes().build());
        event.put(SHYCO_ADAPTED.get(), EntityShycoAdapted.createAttributes().build());
        event.put(SHYCO_FOCUSED.get(), EntityShycoFocused.createAttributes().build());

        event.put(ALAFHA.get(), EntityAlafha.createAttributes().build());
        event.put(ANGED.get(), EntityAnged.createAttributes().build());
        event.put(ESOR.get(), EntityEsor.createAttributes().build());
        event.put(FLOG.get(), EntityFlog.createAttributes().build());
        event.put(GANRO.get(), EntityGanro.createAttributes().build());
        event.put(OMBOO.get(), EntityOmboo.createAttributes().build());
        event.put(ORCH.get(), EntityOrch.createAttributes().build());
        event.put(ELVIA.get(), EntityElvia.createAttributes().build());
        event.put(FLAM.get(), EntityFlam.createAttributes().build());
        event.put(JINJO.get(), EntityJinjo.createAttributes().build());
        event.put(LENCIA.get(), EntityLencia.createAttributes().build());
        event.put(PHEON.get(), EntityPheon.createAttributes().build());
        event.put(SOO.get(), EntitySoo.createAttributes().build());
        event.put(TENN.get(), EntityTenn.createAttributes().build());
        event.put(VESTA.get(), EntityVesta.createAttributes().build());

        event.put(DHARMA.get(), EntityDharma.createAttributes().build());
        event.put(ORONCO.get(), EntityOronco.createAttributes().build());
        event.put(ORONCO_AW.get(), EntityOroncoAW.createAttributes().build());
        event.put(ORONCO_TEN.get(), EntityOroncoTen.createAttributes().build());
        event.put(TERLA.get(), EntityTerla.createAttributes().build());

        event.put(DOD.get(), EntityDod.createAttributes().build());
        event.put(DODT.get(), EntityDodT.createAttributes().build());
        event.put(DODSII.get(), EntityDodSII.createAttributes().build());
        event.put(DODSIII.get(), EntityDodSIII.createAttributes().build());
        event.put(DODSIV.get(), EntityDodSIV.createAttributes().build());
        event.put(LEEM.get(), EntityLeem.createAttributes().build());
        event.put(LEEMB.get(), EntityLeemB.createAttributes().build());
        event.put(LEEMSII.get(), EntityLeemSII.createAttributes().build());
        event.put(LEEMSIII.get(), EntityLeemSIII.createAttributes().build());
        event.put(LEEMSIV.get(), EntityLeemSIV.createAttributes().build());
        event.put(NAK.get(), EntityNak.createAttributes().build());
        event.put(ROF.get(), EntityRof.createAttributes().build());
        event.put(TONRO.get(), EntityTonro.createAttributes().build());
        event.put(UNVO.get(), EntityUnvo.createAttributes().build());
        event.put(VENKROL.get(), EntityVenkrol.createAttributes().build());
        event.put(VENKROLSII.get(), EntityVenkrolSII.createAttributes().build());
        event.put(VENKROLSIII.get(), EntityVenkrolSIII.createAttributes().build());
        event.put(VENKROLSIV.get(), EntityVenkrolSIV.createAttributes().build());
        event.put(VENKROLSV.get(), EntityVenkrolSV.createAttributes().build());
    }
}
