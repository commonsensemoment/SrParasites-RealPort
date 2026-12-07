package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSpawn;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;

public class SRPSpawning {
    private static List<MobSpawnInfo.Spawners> PHASEZERO;
    private static List<MobSpawnInfo.Spawners> PHASEONE;
    private static List<MobSpawnInfo.Spawners> PHASETWO;
    private static List<MobSpawnInfo.Spawners> PHASETHREE;
    private static List<MobSpawnInfo.Spawners> PHASEFOUR;
    private static List<MobSpawnInfo.Spawners> PHASEFIVE;
    private static List<MobSpawnInfo.Spawners> PHASESIX;
    private static List<MobSpawnInfo.Spawners> PHASESEVEN;
    private static List<MobSpawnInfo.Spawners> PHASEEIGHT;
    private static List<MobSpawnInfo.Spawners> PHASENINE;
    private static List<MobSpawnInfo.Spawners> PHASETEN;

    public static void init() {
        if (SRPConfig.allowMobs) {
            if (SRPConfigSystems.useEvolution && SRPConfigSystems.phaseCustomSpawner) {
                PHASEZERO = new ArrayList<MobSpawnInfo.Spawners>();
                PHASEONE = new ArrayList<MobSpawnInfo.Spawners>();
                PHASETWO = new ArrayList<MobSpawnInfo.Spawners>();
                PHASETHREE = new ArrayList<MobSpawnInfo.Spawners>();
                PHASEFOUR = new ArrayList<MobSpawnInfo.Spawners>();
                PHASEFIVE = new ArrayList<MobSpawnInfo.Spawners>();
                PHASESIX = new ArrayList<MobSpawnInfo.Spawners>();
                PHASESEVEN = new ArrayList<MobSpawnInfo.Spawners>();
                PHASEEIGHT = new ArrayList<MobSpawnInfo.Spawners>();
                PHASENINE = new ArrayList<MobSpawnInfo.Spawners>();
                PHASETEN = new ArrayList<MobSpawnInfo.Spawners>();

                populatePhaseList(PHASEZERO, SRPConfigSystems.phaseSpawnEntryZero);
                populatePhaseList(PHASEONE, SRPConfigSystems.phaseSpawnEntryOne);
                populatePhaseList(PHASETWO, SRPConfigSystems.phaseSpawnEntryTwo);
                populatePhaseList(PHASETHREE, SRPConfigSystems.phaseSpawnEntryThree);
                populatePhaseList(PHASEFOUR, SRPConfigSystems.phaseSpawnEntryFour);
                populatePhaseList(PHASEFIVE, SRPConfigSystems.phaseSpawnEntryFive);
                populatePhaseList(PHASESIX, SRPConfigSystems.phaseSpawnEntrySix);
                populatePhaseList(PHASESEVEN, SRPConfigSystems.phaseSpawnEntrySeven);
                populatePhaseList(PHASEEIGHT, SRPConfigSystems.phaseSpawnEntryEight);
                populatePhaseList(PHASENINE, SRPConfigSystems.phaseSpawnEntryNine);
                populatePhaseList(PHASETEN, SRPConfigSystems.phaseSpawnEntryTen);
            }
        }
    }

    private static void populatePhaseList(List<MobSpawnInfo.Spawners> list, String[] entry) {
        if (entry == null) {
            return;
        }
        for (int i = 0; entry.length > i; ++i) {
            if (entry[i] != null) {
                String[] here = entry[i].split(";");
                if (here.length >= 4) {
                    EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(here[0]));
                    if (type != null) {
                        int min = Integer.parseInt(here[1]);
                        int max = Integer.parseInt(here[2]);
                        int weight = Integer.parseInt(here[3]);
                        list.add(new MobSpawnInfo.Spawners(type, weight, min, max));
                    }
                }
            }
        }
    }

    public static void onBiomeLoading(final BiomeLoadingEvent event) {
        if (!SRPConfig.allowMobs) {
            return;
        }

        if (SRPBiomes.BIOME_PARASITE_KEY.location().equals(event.getName())) {
            if (SRPConfigWorld.biomeSpawnEntry != null) {
                for (int i = 0; SRPConfigWorld.biomeSpawnEntry.length > i; ++i) {
                    if (SRPConfigWorld.biomeSpawnEntry[i] != null) {
                        String[] here = SRPConfigWorld.biomeSpawnEntry[i].split(";");
                        if (here.length >= 5) {
                            EntityType<?> entityType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(here[0]));
                            if (entityType != null) {
                                int min = Integer.parseInt(here[1]);
                                int max = Integer.parseInt(here[2]);
                                int weight = Integer.parseInt(here[3]);
                                int type = Integer.parseInt(here[4]);
                                addSpawn(type, entityType, min, max, event, weight, true);
                            }
                        }
                    }
                }
            }
        }

        if (!SRPConfigSystems.useEvolution || !SRPConfigSystems.phaseCustomSpawner) {
            addSpawnById(0, "shyco", 1, 1, event, SRPConfigMobs.shycoSpawnRate, SRPConfigMobs.shycoEnabled);
            addSpawnById(0, "shyco_adapted", 1, 1, event, SRPConfigMobs.shycoASpawnRate, SRPConfigMobs.shycoEnabled);
            addSpawnById(0, "emana", 2, 3, event, SRPConfigMobs.emanaSpawnRate, SRPConfigMobs.emanaEnabled);
            addSpawnById(0, "emana_adapted", 2, 3, event, SRPConfigMobs.emanaASpawnRate, SRPConfigMobs.emanaEnabled);
            addSpawnById(0, "hull", 4, 6, event, SRPConfigMobs.hullSpawnRate, SRPConfigMobs.hullEnabled);
            addSpawnById(0, "hull_adapted", 4, 6, event, SRPConfigMobs.hullASpawnRate, SRPConfigMobs.hullEnabled);
            addSpawnById(0, "canra", 1, 1, event, SRPConfigMobs.canraSpawnRate, SRPConfigMobs.canraEnabled);
            addSpawnById(0, "canra_adapted", 1, 1, event, SRPConfigMobs.canraASpawnRate, SRPConfigMobs.canraEnabled);
            addSpawnById(0, "nogla", 1, 2, event, SRPConfigMobs.noglaSpawnRate, SRPConfigMobs.noglaEnabled);
            addSpawnById(0, "nogla_adapted", 1, 2, event, SRPConfigMobs.noglaASpawnRate, SRPConfigMobs.noglaEnabled);
            addSpawnById(0, "bano", 1, 1, event, SRPConfigMobs.zetmoSpawnRate, SRPConfigMobs.zetmoEnabled);
            addSpawnById(0, "bano_adapted", 1, 1, event, SRPConfigMobs.zetmoASpawnRate, SRPConfigMobs.zetmoEnabled);
            addSpawnById(0, "ranrac", 1, 1, event, SRPConfigMobs.arachnidaSpawnRate, SRPConfigMobs.arachnidaEnabled);
            addSpawnById(0, "ranrac_adapted", 1, 1, event, SRPConfigMobs.arachnidaASpawnRate, SRPConfigMobs.arachnidaEnabled);
            addSpawnById(0, "wymo", 1, 1, event, SRPConfigMobs.wymoSpawnRate, SRPConfigMobs.wymoEnabled);
            addSpawnById(0, "iki", 1, 1, event, SRPConfigMobs.ikiSpawnRate, SRPConfigMobs.ikiEnabled);
            addSpawnById(0, "rathol", 2, 2, event, SRPConfigMobs.ratholSpawnRate, SRPConfigMobs.ratholEnabled);
            addSpawnById(0, "buthol", 1, 2, event, SRPConfigMobs.butholSpawnRate, SRPConfigMobs.butholEnabled);
            addSpawnById(0, "rupter", 3, 6, event, SRPConfigMobs.mudoSpawnRate, SRPConfigMobs.mudoEnabled);
            addSpawnById(0, "buglin", 2, 5, event, SRPConfigMobs.lodoSpawnRate, SRPConfigMobs.lodoEnabled);
            addSpawnById(0, "kol", 1, 1, event, SRPConfigMobs.kolSpawnRate, SRPConfigMobs.kolEnabled);
            addSpawnById(0, "nuuh", 1, 1, event, SRPConfigMobs.nuuhSpawnRate, SRPConfigMobs.nuuhEnabled);
            addSpawnById(0, "mangler", 1, 1, event, SRPConfigMobs.ataSpawnRate, SRPConfigMobs.ataEnabled);
            addSpawnById(0, "sim_bear", 1, 1, event, SRPConfigMobs.infbearSpawnRate, SRPConfigMobs.infbearEnabled);
            addSpawnById(0, "dorpa", 1, 1, event, SRPConfigMobs.dorpaSpawnRate, SRPConfigMobs.dorpaEnabled);
            addSpawnById(0, "sim_enderman", 1, 1, event, SRPConfigMobs.infendermanSpawnRate, SRPConfigMobs.infendermanEnabled);
            addSpawnById(0, "sim_human", 3, 5, event, SRPConfigMobs.infhumanSpawnRate, SRPConfigMobs.infhumanEnabled);
            addSpawnById(0, "sim_cow", 1, 3, event, SRPConfigMobs.infcowSpawnRate, SRPConfigMobs.infcowEnabled);
            addSpawnById(0, "sim_sheep", 1, 3, event, SRPConfigMobs.infsheepSpawnRate, SRPConfigMobs.infsheepEnabled);
            addSpawnById(0, "sim_wolf", 3, 6, event, SRPConfigMobs.infwolfSpawnRate, SRPConfigMobs.infwolfEnabled);
            addSpawnById(0, "sim_pig", 3, 6, event, SRPConfigMobs.infpigSpawnRate, SRPConfigMobs.infpigEnabled);
            addSpawnById(0, "sim_villager", 3, 6, event, SRPConfigMobs.infvillagerSpawnRate, SRPConfigMobs.infvillagerEnabled);
            addSpawnById(0, "sim_horse", 3, 6, event, SRPConfigMobs.infhorseSpawnRate, SRPConfigMobs.infhorseEnabled);
            addSpawnById(0, "sim_adventurer", 3, 6, event, SRPConfigMobs.infadventurerSpawnRate, SRPConfigMobs.infadventurerEnabled);
            addSpawnById(0, "sim_dragone", 3, 6, event, SRPConfigMobs.infdragoneSpawnRate, SRPConfigMobs.infdragoneEnabled);
            addSpawnById(0, "fer_enderman", 1, 1, event, SRPConfigMobs.ferendermanSpawnRate, SRPConfigMobs.ferendermanEnabled);
            addSpawnById(0, "fer_human", 3, 5, event, SRPConfigMobs.ferhumanSpawnRate, SRPConfigMobs.ferhumanEnabled);
            addSpawnById(0, "fer_cow", 1, 3, event, SRPConfigMobs.fercowSpawnRate, SRPConfigMobs.fercowEnabled);
            addSpawnById(0, "fer_sheep", 1, 3, event, SRPConfigMobs.fersheepSpawnRate, SRPConfigMobs.fersheepEnabled);
            addSpawnById(0, "fer_wolf", 3, 6, event, SRPConfigMobs.ferwolfSpawnRate, SRPConfigMobs.ferwolfEnabled);
            addSpawnById(0, "fer_pig", 3, 6, event, SRPConfigMobs.ferpigSpawnRate, SRPConfigMobs.ferpigEnabled);
            addSpawnById(0, "fer_villager", 3, 6, event, SRPConfigMobs.fervillagerSpawnRate, SRPConfigMobs.fervillagerEnabled);
            addSpawnById(0, "fer_horse", 3, 6, event, SRPConfigMobs.ferhorseSpawnRate, SRPConfigMobs.ferhorseEnabled);
            addSpawnById(0, "hi_golem", 1, 1, event, SRPConfigMobs.higolemSpawnRate, SRPConfigMobs.higolemEnabled);
            addSpawnById(0, "host", 1, 1, event, SRPConfigMobs.hostSpawnRate, SRPConfigMobs.hostEnabled);
            addSpawnById(0, "herd", 1, 1, event, SRPConfigMobs.herdSpawnRate, SRPConfigMobs.herdEnabled);
            addSpawnById(0, "heed", 1, 1, event, SRPConfigMobs.heedSpawnRate, SRPConfigMobs.heedEnabled);
            addSpawnById(0, "cruxa", 1, 1, event, SRPConfigMobs.cruxaSpawnRate, SRPConfigMobs.cruxaEnabled);
            addSpawnById(0, "inhoos", 2, 5, event, SRPConfigMobs.inhooSSpawnRate, SRPConfigMobs.inhooSEnabled);
            addSpawnById(0, "inhoom", 2, 5, event, SRPConfigMobs.inhooMSpawnRate, SRPConfigMobs.inhooMEnabled);
            addSpawnById(0, "alafha", 1, 1, event, SRPConfigMobs.alafhaSpawnRate, SRPConfigMobs.alafhaEnabled);
            addSpawnById(0, "ganro", 1, 1, event, SRPConfigMobs.ganroSpawnRate, SRPConfigMobs.ganroEnabled);
            addSpawnById(0, "anged", 2, 2, event, SRPConfigMobs.angedSpawnRate, SRPConfigMobs.angedEnabled);
            addSpawnById(0, "esor", 1, 1, event, SRPConfigMobs.esorSpawnRate, SRPConfigMobs.esorEnabled);
            addSpawnById(0, "omboo", 2, 2, event, SRPConfigMobs.ombooSpawnRate, SRPConfigMobs.ombooEnabled);
            addSpawnById(0, "flog", 3, 6, event, SRPConfigMobs.flogSpawnRate, SRPConfigMobs.flogEnabled);
            addSpawnById(0, "jinjo", 3, 6, event, SRPConfigMobs.jinjoSpawnRate, SRPConfigMobs.jinjoEnabled);
            addSpawnById(0, "elvia", 3, 6, event, SRPConfigMobs.elviaSpawnRate, SRPConfigMobs.elviaEnabled);
            addSpawnById(0, "lencia", 3, 6, event, SRPConfigMobs.lenciaSpawnRate, SRPConfigMobs.lenciaEnabled);
            addSpawnById(0, "pheon", 3, 6, event, SRPConfigMobs.pheonSpawnRate, SRPConfigMobs.pheonEnabled);
            addSpawnById(0, "vesta", 3, 6, event, SRPConfigMobs.vestaSpawnRate, SRPConfigMobs.vestaEnabled);
            addSpawnById(0, "heblu", 1, 1, event, SRPConfigMobs.hebluSpawnRate, SRPConfigMobs.hebluEnabled);
            addSpawnById(0, "oronco", 1, 1, event, SRPConfigMobs.oroncoSpawnRate, SRPConfigMobs.oroncoEnabled);
            addSpawnById(0, "terla", 1, 1, event, SRPConfigMobs.terlaSpawnRate, SRPConfigMobs.terlaEnabled);
            addSpawnById(1, "venkrol", 1, 1, event, SRPConfigMobs.venkrolSpawnrate, SRPConfigSystems.rsEnabled);
        }
    }
    private static void addSpawnById(int type, String path, int groupMin, int groupMax, BiomeLoadingEvent event, int weight, boolean addSpawn) {
        if (weight > 0 && addSpawn) {
            EntityType<?> entityType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, path));
            if (entityType != null) {
                addSpawn(type, entityType, groupMin, groupMax, event, weight, addSpawn);
            }
        }
    }
    public static void addSpawn(int type, EntityType<?> entity, int groupMin, int groupMax, BiomeLoadingEvent event, int weight, boolean addSpawn) {
        if (weight > 0 && addSpawn && type == 0) {
            event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(entity, weight, groupMin, groupMax));
        } else if (weight > 0 && addSpawn && type == 1) {
            event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(entity, weight, groupMin, groupMax));
        }
    }
    public static List<MobSpawnInfo.Spawners> getSpawns(byte phase) {
        switch (phase) {
            case 0:
                return PHASEZERO;
            case 1:
                return PHASEONE;
            case 2:
                return PHASETWO;
            case 3:
                return PHASETHREE;
            case 4:
                return PHASEFOUR;
            case 5:
                return PHASEFIVE;
            case 6:
                return PHASESIX;
            case 7:
                return PHASESEVEN;
            case 8:
                return PHASEEIGHT;
            case 9:
                return PHASENINE;
            case 10:
                return PHASETEN;
            default:
                return null;
        }
    }
    @EventBusSubscriber(modid = SRPMain.MOD_ID)
    public static class DimensionHandler {
        @SubscribeEvent
        public static void onSpawn(LivingSpawnEvent.CheckSpawn event) {
            if (!(event.getEntity().level instanceof World)) {
                return;
            }
            World world = event.getEntity().level;
            int dimId = SRPSaveData.getDimId(world);
            if (!(event.getEntity() instanceof EntityParasiteBase)) {
                if (event.getEntity() instanceof LivingEntity && SRPConfigSystems.useEvolution && SRPSaveData.get(world).getEvolutionPhase(dimId) >= SRPConfigSystems.evolutionNoParasiteSpawnDenied) {
                    event.setResult(Result.DENY);
                    return;
                }
            } else {
                int count = 0;
                int gnatCount = 0;
                if (world instanceof ServerWorld) {
                    for (Entity entity : ((ServerWorld) world).getAllEntities()) {
                        if (entity instanceof EntityParasiteBase) {
                            ++count;
                        }
                        ResourceLocation reg = entity.getType().getRegistryName();
                        if (reg != null && reg.getNamespace().equals(SRPMain.MOD_ID) && reg.getPath().equals("mangler")) {
                            ++gnatCount;
                        }
                    }
                }
                int players = world.players().size() * SRPConfig.worldMobCapPlusPlayer;
                ResourceLocation selfReg = event.getEntity().getType().getRegistryName();
                boolean isMangler = selfReg != null && selfReg.getNamespace().equals(SRPMain.MOD_ID) && selfReg.getPath().equals("mangler");
                if (isMangler && gnatCount > SRPConfig.worldGnatCap) {
                    event.setResult(Result.DENY);
                    return;
                }
                if (count > SRPConfig.worldMobCap + players) {
                    event.setResult(Result.DENY);
                    return;
                }
                if (!SRPConfigSystems.useEvolution) {
                    boolean inv = SRPConfig.blackListedDimensionsWhite;
                    boolean flagI = false;
                    for (int i : SRPConfig.blackListedDimensions) {
                        if (!SRPConfig.blackListedDimensionsWhite) {
                            if (i == dimId) {
                                event.setResult(Result.DENY);
                                return;
                            }
                        } else if (i == dimId) {
                            flagI = true;
                        }
                    }
                    if (inv && !flagI) {
                        event.setResult(Result.DENY);
                        return;
                    }
                }
                if (SRPConfigSystems.useEvolution || SRPConfigWorld.coloniesActivated) {
                    EntityParasiteBase parasite = (EntityParasiteBase) event.getEntity();
                    if (!parasite.canSpawnSpawn) {
                        event.setResult(Result.DENY);
                        return;
                    }
                    SRPWorldData data = SRPWorldData.get(world);
                    byte evoPhase = SRPSaveData.get(world).getEvolutionPhase(dimId);
                    parasite.setCreatedPhase(evoPhase);
                    if (-1 >= evoPhase) {
                        event.setResult(Result.DENY);
                        return;
                    }
                    if (parasite.getParasiteIDRegister() == 90) {
                        if (!SRPConfigWorld.coloniesActivated) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        BlockPos origin = data.nearestColonyPosition(parasite.blockPosition(), false);
                        if (origin != null) {
                            return;
                        }
                        event.setResult(Result.DENY);
                        return;
                    }
                    if (SRPConfigSystems.useEvolution && !SRPConfigSystems.phaseCustomSpawner && !canSpawninPhase(evoPhase, parasite)) {
                        event.setResult(Result.DENY);
                        return;
                    }
                    if (checkEvoLock(parasite.getParasiteIDRegister(), SRPSaveData.get(world)) || checkColoLock(parasite.getParasiteIDRegister(), data, parasite)) {
                        event.setResult(Result.DENY);
                        return;
                    }
                    if (parasite instanceof EntityCanSpawn) {
                        EntityCanSpawn parasiteSus = (EntityCanSpawn) parasite;
                        if (parasiteSus.canSpawnByIDData() > SRPSaveData.get(world).getNumberIDDataSpawn(parasiteSus.getIDSpawn())) {
                            event.setResult(Result.DENY);
                            return;
                        }
                    }
                }
            }
        }
        private static boolean canSpawninPhase(byte evPhase, EntityParasiteBase parasite) {
            byte type = parasite.getParasiteType();
            switch (evPhase) {
                case -1:
                    return false;
                case 0:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDZero || SRPConfigSystems.phaseCancelParasiteIDZero >= type) {
                        return false;
                    }
                    break;
                case 1:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDOne || SRPConfigSystems.phaseCancelParasiteIDOne >= type) {
                        return false;
                    }
                    break;
                case 2:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDTwo || SRPConfigSystems.phaseCancelParasiteIDTwo >= type) {
                        return false;
                    }
                    break;
                case 3:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDThree || SRPConfigSystems.phaseCancelParasiteIDThree >= type) {
                        return false;
                    }
                    break;
                case 4:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDFour || SRPConfigSystems.phaseCancelParasiteIDFour >= type) {
                        return false;
                    }
                    break;
                case 5:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDFive || SRPConfigSystems.phaseCancelParasiteIDFive >= type) {
                        return false;
                    }
                    break;
                case 6:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDSix || SRPConfigSystems.phaseCancelParasiteIDSix >= type) {
                        return false;
                    }
                    break;
                case 7:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDSeven || SRPConfigSystems.phaseCancelParasiteIDSeven >= type) {
                        return false;
                    }
                    break;
                case 8:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDEight || SRPConfigSystems.phaseCancelParasiteIDEight >= type) {
                        return false;
                    }
                    break;
                case 9:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDNine || SRPConfigSystems.phaseCancelParasiteIDNine >= type) {
                        return false;
                    }
                    break;
                case 10:
                    if (type >= SRPConfigSystems.phaseMaxParasiteIDTen || SRPConfigSystems.phaseCancelParasiteIDTen >= type) {
                        return false;
                    }
            }
            parasite.setCreatedPhase(evPhase);
            return true;
        }
        private static boolean checkEvoLock(int in, SRPSaveData data) {
            return data.checkParasiteID(in);
        }
        private static boolean checkColoLock(int in, SRPWorldData data, EntityParasiteBase para) {
            int points = data.totalColonyPoints(0);
            for (int i = 0; SRPConfigWorld.preeValues.length > i; ++i) {
                String[] here = SRPConfigWorld.preeValues[i].split(";");
                int id = Integer.parseInt(here[0]);
                if (id == in) {
                    if (SRPBiomes.BIOME_PARASITE_KEY.location().equals(para.level.getBiome(para.blockPosition()).getRegistryName())) {
                        return SRPConfigWorld.preeValuesBiome;
                    }
                    int req = Integer.parseInt(here[1]);
                    return req > points;
                }
            }
            return false;
        }
    }
}