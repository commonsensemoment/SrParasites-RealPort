package com.example.scapeandrunparasites.world;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooS;
import com.example.scapeandrunparasites.network.SRPCommandDislodgment;
import com.example.scapeandrunparasites.network.SRPCommandEvolution;
import com.example.scapeandrunparasites.network.SRPPacketMusicTrackCancelUpdateClientEvoPhase;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.google.common.collect.Multimap;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.DimensionSavedDataManager;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.TickEvent.Phase;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SRPSaveData extends WorldSavedData {
    private ArrayList<Integer> dimEPid = new ArrayList<>();
    private ArrayList<Integer> dimEPtotalKills = new ArrayList<>();
    private ArrayList<Byte> dimEPevolution = new ArrayList<>();
    private ArrayList<Integer> dimEPtimeEvolution = new ArrayList<>();
    private ArrayList<Boolean> dimEPcanGainPoints = new ArrayList<>();
    private ArrayList<Boolean> dimEPcanLossPoints = new ArrayList<>();
   private ArrayList<String> dimEPcurrentCodes = new ArrayList();
   private ArrayList<String> dimEPcurrentCodesDur = new ArrayList();
   private ArrayList<Byte> dimGeneration = new ArrayList();
   private ArrayList<Integer> dimGenerationTime = new ArrayList();
   private ArrayList<Integer> dimUpdates = new ArrayList();
   private ArrayList<Integer> dimEIVHealth = new ArrayList();
   private ArrayList<Integer> dimEIVArea = new ArrayList();
    private static final String DATA_NAME = "srparasites_global_data";
   private static final String DISLO_R = "0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0";
   private final Multimap<Integer, Tuple<Byte, Integer>> lockedParas = HashMultimap.create();
   private final Map<Integer, Integer> assimCounts = new HashMap();
   public static int falseLevel = 0;

   @Nullable
   private static ServerWorld getOverworldOrNull() {
      MinecraftServer srv = FMLCommonHandler.instance().getMinecraftServerInstance();
      return srv != null ? srv.func_71218_a(0) : null;
   }

   private static void warnNoWorldOnce(String where) {
      if (!warnedNoWorld) {
         warnedNoWorld = true;
         SRP_LOG.warn("[SRPSaveData] {} called with null world; skipping this tick until worlds are ready.", where);
      }

   }

   @Nullable
   private static ServerWorld getWorldByDim(int dimId) {
      MinecraftServer srv = FMLCommonHandler.instance().getMinecraftServerInstance();
      return srv != null ? srv.func_71218_a(dimId) : null;
   }

   private static boolean debugPointConsole() {
      return SRPConfigSystems.debugEvolutionPointsConsole;
   }

   private static boolean debugPointCsv() {
      return SRPConfigSystems.debugEvolutionPointsCsv;
   }

   private static boolean debugPointCallerTrace() {
      return SRPConfigSystems.debugEvolutionPointsCallerTrace;
   }

   private static String getPointSourceName(int srcID) {
      switch (srcID) {
         case 1:
            return "EIV_DAILY_GROWTH";
         case 2:
            return "DIM_START_DEFAULT";
         case 3:
            return "DIM_START_OUTBREAK";
         case 4:
            return "KILL";
         case 5:
            return "ASSIMILATION";
         case 6:
            return "COMMAND";
         case 7:
            return "EVENT";
         case 8:
            return "COLONY";
         case 9:
            return "PENALTY_OR_LOSS";
         case 52:
            return "COTH_DURATION_REFRESH";
         default:
            return "UNKNOWN_" + srcID;
      }
   }

   private static String[] getPointCallerInfo() {
      StackTraceElement[] stack = Thread.currentThread().getStackTrace();
      boolean foundPointMutationMethod = false;

      for(StackTraceElement element : stack) {
         String className = element.getClassName();
         String methodName = element.getMethodName();
         if (!className.endsWith("SRPSaveData") || !"setTotalKills".equals(methodName) && !"setCurrentCode".equals(methodName)) {
            if (foundPointMutationMethod && !className.endsWith("SRPSaveData")) {
               return new String[]{className, methodName, String.valueOf(element.getLineNumber())};
            }
         } else {
            foundPointMutationMethod = true;
         }
      }

      return new String[]{"unknown", "unknown", "-1"};
   }

   private static String csvSafe(String in) {
      return in == null ? "" : "\"" + in.replace("\"", "\"\"") + "\"";
   }

   private static File getPointDebugFile(World worldIn, int dimID) {
      File root = DimensionManager.getCurrentSaveRootDirectory();
      if (root == null && worldIn != null && worldIn.func_72860_G() != null) {
         root = worldIn.func_72860_G().func_75765_b();
      }

      if (root == null) {
         root = new File(".");
      }

      File folder = new File(root, "srparasites_debug");
      if (!folder.exists()) {
         folder.mkdirs();
      }

      return new File(folder, "evolution_points_dim" + dimID + ".csv");
   }

   private static void writePointCsv(World worldIn, int dimID, int srcID, String srcName, boolean plus, int requestedAmount, int processedAmount, int appliedDelta, int before, int after, int phaseBefore, int phaseAfter, boolean canChangePhase, boolean isFromSleep, String result) {
      if (debugPointCsv()) {
         File file = getPointDebugFile(worldIn, dimID);
         boolean writeHeader = !file.exists() || file.length() == 0L;
         long worldTime = worldIn != null ? worldIn.getGameTime() : -1L;
         long day = worldTime >= 0L ? worldTime / 24000L : -1L;
         String callerClass = "";
         String callerMethod = "";
         String callerLine = "";
         if (debugPointCallerTrace()) {
            String[] caller = getPointCallerInfo();
            callerClass = caller[0];
            callerMethod = caller[1];
            callerLine = caller[2];
         }

         try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(file, true));
            Throwable var25 = null;

            try {
               if (writeHeader) {
                  writer.write("real_time_ms,world_time,day,dim,src_id,src_name,caller_class,caller_method,caller_line,plus,requested_amount,processed_amount,applied_delta,before,after,phase_before,phase_after,can_change_phase,is_from_sleep,result");
                  writer.newLine();
               }

               writer.write(System.currentTimeMillis() + "," + worldTime + "," + day + "," + dimID + "," + srcID + "," + csvSafe(srcName) + "," + csvSafe(callerClass) + "," + csvSafe(callerMethod) + "," + callerLine + "," + plus + "," + requestedAmount + "," + processedAmount + "," + appliedDelta + "," + before + "," + after + "," + phaseBefore + "," + phaseAfter + "," + canChangePhase + "," + isFromSleep + "," + csvSafe(result));
               writer.newLine();
            } catch (Throwable var35) {
               var25 = var35;
               throw var35;
            } finally {
               if (writer != null) {
                  if (var25 != null) {
                     try {
                        writer.close();
                     } catch (Throwable var34) {
                        var25.addSuppressed(var34);
                     }
                  } else {
                     writer.close();
                  }
               }

            }
         } catch (IOException e) {
            SRP_LOG.warn("[SRP EP DEBUG] Failed to write point CSV for dim {} src {}.", dimID, srcName, e);
         }

      }
   }

   private static void logPointChange(World worldIn, int dimID, int srcID, boolean plus, int requestedAmount, int processedAmount, int before, int after, int phaseBefore, int phaseAfter, boolean canChangePhase, boolean isFromSleep, String result) {
      String srcName = getPointSourceName(srcID);
      int appliedDelta = after - before;
      String callerClass = "";
      String callerMethod = "";
      String callerLine = "";
      if (debugPointCallerTrace()) {
         String[] caller = getPointCallerInfo();
         callerClass = caller[0];
         callerMethod = caller[1];
         callerLine = caller[2];
      }

      if (debugPointConsole()) {
         long worldTime = worldIn != null ? worldIn.getGameTime() : -1L;
         long day = worldTime >= 0L ? worldTime / 24000L : -1L;
         SRP_LOG.debug("[SRP EP DEBUG] result={} dim={} day={} time={} src={}({}) caller={}.{}:{} plus={} requested={} processed={} appliedDelta={} before={} after={} phase={}=>{} canChangePhase={} sleepBypass={}", new Object[]{result, dimID, day, worldTime, srcID, srcName, callerClass, callerMethod, callerLine, plus, requestedAmount, processedAmount, appliedDelta, before, after, phaseBefore, phaseAfter, canChangePhase, isFromSleep});
      }

      writePointCsv(worldIn, dimID, srcID, srcName, plus, requestedAmount, processedAmount, appliedDelta, before, after, phaseBefore, phaseAfter, canChangePhase, isFromSleep, result);
   }

   private static void logPointRejected(World worldIn, int dimID, int srcID, boolean plus, int requestedAmount, int processedAmount, int before, int phaseBefore, boolean canChangePhase, boolean isFromSleep, String reason) {
      logPointChange(worldIn, dimID, srcID, plus, requestedAmount, processedAmount, before, before, phaseBefore, phaseBefore, canChangePhase, isFromSleep, "REJECTED_" + reason);
   }

   public SRPSaveData(World world, int id) {
      super("srparasites_global_data");
      this.createData(world, id);
   }
    private ArrayList<Integer> lockedParasites = new ArrayList<>();
    private ArrayList<Byte> simRegId = new ArrayList<>();
    private ArrayList<Integer> simRegIdTimes = new ArrayList<>();

    public SRPSaveData() {
        super(DATA_NAME);
    }

    public SRPSaveData(String name) {
        super(name);
    }

   public static SRPSaveData get(World world, int id) {
      if (world == null) {
         return null;
      } else {
         MapStorage storage = world.func_175693_T();
         SRPSaveData instance = (SRPSaveData)storage.func_75742_a(SRPSaveData.class, "srparasites_global_data");
         if (instance == null) {
            instance = new SRPSaveData(world, id);
            storage.getDataStorage("srparasites_global_data", instance);
         }

         return instance;
      }
   }

   public void resetInstance(World world) {
      world.func_175693_T().getDataStorage("srparasites_global_data", new SRPSaveData(world, -999));
   }

   private void createData(World world, int iddd) {
      SRPMain.logger.debug("creating SRPSaveData from call with id {}, {}", iddd, world.isClientSide ? "on client side" : "");
      this.resetLock();

      for(String line : SRPConfigSystems.evolutionDimStart) {
         String[] split = line.split(";");

         try {
            int dim = Integer.parseInt(split[0].trim());
            byte phase = Byte.parseByte(split[1].trim());
            int points = Integer.parseInt(split[2].trim());
            this.addDim(dim);
            this.setEvolutionPhase(dim, phase, true, world);
            switch (phase) {
               case -2:
                  this.setGaining(false, dim);
                  this.setLoss(false, dim);
                  break;
               case -1:
                  this.setTotalKills(dim, -points, false, world, true, 3);
                  break;
               default:
                  this.setTotalKills(dim, points, false, world, true, 2);
            }
         } catch (Exception var12) {
            SRPMain.logger.warn("Config line in \"Evolution Phases Dimension Starting Phase List\" is malformed, skipping ({})", line);
         }
      }

      for(String line : SRPConfigSystems.generationDimStart) {
         String[] split = line.split(";");

         try {
            int dim = Integer.parseInt(split[0].trim());
            byte gen = Byte.parseByte(split[1].trim());
            this.addDim(dim);
            this.setGeneration(gen, dim);
         } catch (Exception var11) {
            SRPMain.logger.warn("Config line in \"Generation Dimension Starting List\" is malformed, skipping ({})", line);
         }
      }

      this.setDirty();
   }

    public static int getDimId(World world) {
        if (world.dimension() == World.OVERWORLD) return 0;
        if (world.dimension() == World.NETHER) return -1;
        if (world.dimension() == World.END) return 1;
        return world.dimension().location().hashCode();
    }

    public static SRPSaveData get(World world) {
        if (!(world instanceof ServerWorld)) {
            if (instance == null) {
                instance = new SRPSaveData();
            }
            return instance;
        }
        ServerWorld overworld = ((ServerWorld) world).getServer().overworld();
        DimensionSavedDataManager storage = overworld.getDataStorage();
        instance = storage.computeIfAbsent(() -> createData(world), DATA_NAME);
        return instance;
    }

    private static SRPSaveData createData(World world) {
        SRPSaveData data = new SRPSaveData();
        instance = data;

        for (String lockEntry : SRPConfigSystems.evolutionParasiteLock) {
            if (lockEntry != null) {
                String[] here = lockEntry.split(";");
                if (here.length >= 3) {
                    int id = Integer.parseInt(here[2]);
                    data.lockedParasites.add(id);
                }
            }
        }

        for (String dimEntry : SRPConfigSystems.evolutionDimStart) {
            if (dimEntry != null) {
                String[] here = dimEntry.split(";");
                if (here.length >= 3) {
                    int dim = Integer.parseInt(here[0]);
                    int phase = Integer.parseInt(here[1]);
                    int points = Integer.parseInt(here[2]);
                    addDim(dim);
                    data.setEvolutionPhase(dim, (byte) phase, true, world, true);
                    if (phase == -1) {
                        data.setTotalKills(dim, -points, false, world, true);
                    } else if (phase == -2) {
                        data.setGaining(false, dim);
                        data.setLoss(true, dim);
                    } else {
                        data.setTotalKills(dim, points, false, world, true);
                    }
                }
            }
        }

        data.setDirty();
        return data;
    }

   private void addDim(int id) {
      if (!this.dimEPid.contains(id)) {
         this.dimEPid.add(id);
         this.dimEPcanGainPoints.add(SRPConfigSystems.evolutionDimGainInverted == Arrays.stream(SRPConfigSystems.evolutionDimGain).anyMatch((dim) -> dim == id));
         this.dimEPcanLossPoints.add(SRPConfigSystems.evolutionDimLossInverted == Arrays.stream(SRPConfigSystems.evolutionDimLoss).anyMatch((dim) -> dim == id));
         this.dimEPevolution.add(SRPConfigSystems.defaultEvoPhase);
         this.dimEPtimeEvolution.add(0);
         this.dimEPtotalKills.add(SRPConfigSystems.defaultEvoPoints);
         this.dimEPcurrentCodes.add("0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0");
         this.dimEPcurrentCodesDur.add("0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0");
         this.dimGeneration.add(SRPConfigSystems.generationDefa);
         this.dimGenerationTime.add(0);
         this.dimUpdates.add(0);
         this.dimEIVHealth.add(0);
         this.dimEIVArea.add(0);
         this.choice = SRPWorldEntitySpawner.choiceNUMBER;
         this.setDirty();
      }
   }

   public void load(CompoundNBT compound) {
      if (compound.contains("srpchoice")) {
         this.choice = compound.getInt("srpchoice");
      }

      if (compound.contains("srpparasitepoints")) {
         ListNBT kills = compound.getList("srpparasitepoints", 10);
         ListNBT time = compound.getList("srpparasitetimeevoworld", 10);
         ListNBT evolution = compound.getList("srpparasiteevolution", 10);
         ListNBT gaining = compound.getList("srpevolutiongaining", 10);
         ListNBT loss = compound.getList("srpevolutionloss", 10);
         ListNBT dimid = compound.getList("srpevolutiondimid", 10);
         ListNBT currentC = compound.getList("srpevolutioncodes", 10);
         ListNBT currentCDur = compound.getList("srpevolutioncodesdur", 10);
         ListNBT gene = compound.getList("srpgeneration", 10);
         ListNBT genetime = compound.getList("srpgenerationtime", 10);
         ListNBT updates = compound.getList("srpworldupdates", 10);
         ListNBT eivH = compound.getList("srpeivhealth", 10);
         ListNBT eivA = compound.getList("srpeivarea", 10);
         if (dimid.size() == evolution.size() && dimid.size() == kills.size() && dimid.size() == gaining.size() && dimid.size() == loss.size() && dimid.size() == time.size() && dimid.size() == currentC.size() && dimid.size() == currentCDur.size() && dimid.size() == gene.size() && dimid.size() == genetime.size() && dimid.size() == updates.size() && dimid.size() == eivH.size() && dimid.size() == eivA.size()) {
            for(int i = 0; i < dimid.size(); ++i) {
               CompoundNBT tagA = kills.getCompound(i);
               int k = tagA.getInt("kills" + i);
               this.dimEPtotalKills.add(i, k);
               CompoundNBT tagB = time.getCompound(i);
               int t = tagB.getInt("time" + i);
               this.dimEPtimeEvolution.add(i, t);
               CompoundNBT tagC = evolution.getCompound(i);
               int e = tagC.getInt("ev" + i);
               this.dimEPevolution.add(i, (byte)e);
               CompoundNBT tagD = gaining.getCompound(i);
               boolean g = tagD.getBoolean("gain" + i);
               this.dimEPcanGainPoints.add(i, g);
               CompoundNBT tagE = loss.getCompound(i);
               boolean l = tagE.getBoolean("canLose" + i);
               this.dimEPcanLossPoints.add(i, l);
               CompoundNBT tagF = dimid.getCompound(i);
               int d = tagF.getInt("dimid" + i);
               this.dimEPid.add(i, d);
               CompoundNBT tagG = currentC.getCompound(i);
               String h = tagG.getString("code" + i);
               this.dimEPcurrentCodes.add(i, h);
               CompoundNBT tagH = currentCDur.getCompound(i);
               String j = tagH.getString("codedur" + i);
               this.dimEPcurrentCodesDur.add(i, j);
               CompoundNBT tagX = gene.getCompound(i);
               byte ix = tagX.getByte("generation" + i);
               this.dimGeneration.add(i, ix);
               CompoundNBT tagY = genetime.getCompound(i);
               int iy = tagY.getInt("generationtime" + i);
               this.dimGenerationTime.add(i, iy);
               CompoundNBT tagZ = updates.getCompound(i);
               int iz = tagZ.getInt("update" + i);
               this.dimUpdates.add(i, iz);
               CompoundNBT tagEIVH = eivH.getCompound(i);
               int eivh = tagEIVH.getInt("eivh" + i);
               this.dimEIVHealth.add(i, eivh);
               CompoundNBT tagEIVA = eivA.getCompound(i);
               int eiva = tagEIVA.getInt("eiva" + i);
               this.dimEIVArea.add(i, eiva);
            }
         } else {
            SRPMain.logger.log(Level.ERROR, "Problem while reading Evolution Phases from the World NBT");
         }
      }

      if (compound.contains("lockedParasites")) {
         for(INBT b : compound.getList("lockedParasites", 10)) {
            CompoundNBT tag = (CompoundNBT)b;
            int dimId = tag.getInt("dimId");
            byte phase = tag.getByte("phase");
            int id = tag.getInt("parasiteId");
            this.lockedParas.put(dimId, new Tuple(phase, id));
         }
      }

      if (compound.contains("srplockedparasites")) {
         ListNBT lockedParasTagList = compound.getList("srplockedparasites", 10);

         for(int i = 0; i < lockedParasTagList.size(); ++i) {
            CompoundNBT tag = lockedParasTagList.getCompound(i);
            int paraId = tag.getInt("parasiteid" + i);
            boolean found = false;

            for(String line : SRPConfigSystems.evolutionParasiteLock) {
               String[] split = line.split(";");

               try {
                  int configParaId = Integer.parseInt(split[2].trim());
                  if (configParaId == paraId) {
                     int dimId = Integer.parseInt(split[0].trim());
                     byte phase = Byte.parseByte(split[1].trim());
                     this.lockedParas.put(dimId, new Tuple(phase, paraId));
                     found = true;
                     break;
                  }
               } catch (NumberFormatException var42) {
                  SRPMain.logger.warn("Config line in \"Evolution Parasite Lock List\" is malformed, skipping ({})", line);
               }
            }

            if (!found) {
               SRPMain.logger.warn("Error when parsing old SRPSaveData from file: Could not find matching unlocking rule for parasite with id {}, unlocking unconditionally", paraId);
            }
         }
      }

      if (compound.contains("srpassimilatedtotal")) {
         ListNBT tagListX = compound.getList("srpassimilatedtotal", 10);
         ListNBT tagListY = compound.getList("srpassimilatedtotaltimes", 10);

         for(int i = 0; i < tagListX.size(); ++i) {
            CompoundNBT tagX = tagListX.getCompound(i);
            int ix = tagX.getInt("srpassimilatedtotalid" + i);
            CompoundNBT tagY = tagListY.getCompound(i);
            int iy = tagY.getInt("srpassimilatedtotalidtimes" + i);
            this.assimCounts.put(ix, iy);
         }
      }

   }

   public CompoundNBT save(CompoundNBT compound) {
      compound.putInt("srpchoice", this.choice);
      compound.putString("srpversion", "1.10.9");
      if (this.dimEPid.size() == this.dimEPevolution.size() && this.dimEPid.size() == this.dimEPtotalKills.size() && this.dimEPid.size() == this.dimEPcanGainPoints.size() && this.dimEPid.size() == this.dimEPcanLossPoints.size() && this.dimEPid.size() == this.dimEPtimeEvolution.size() && this.dimEPid.size() == this.dimEPcurrentCodes.size() && this.dimEPid.size() == this.dimEPcurrentCodesDur.size() && this.dimEPid.size() == this.dimEIVHealth.size() && this.dimEPid.size() == this.dimEIVArea.size()) {
         ListNBT kills = new ListNBT();
         ListNBT time = new ListNBT();
         ListNBT evolution = new ListNBT();
         ListNBT gaining = new ListNBT();
         ListNBT loss = new ListNBT();
         ListNBT dimid = new ListNBT();
         ListNBT currentC = new ListNBT();
         ListNBT currentCDur = new ListNBT();
         ListNBT tagListXX = new ListNBT();
         ListNBT tagListXY = new ListNBT();
         ListNBT tagListXZ = new ListNBT();
         ListNBT tagListEIVH = new ListNBT();
         ListNBT tagListEIVA = new ListNBT();

         for(int i = 0; i < this.dimEPid.size(); ++i) {
            CompoundNBT tagA = new CompoundNBT();
            tagA.putInt("kills" + i, (Integer)this.dimEPtotalKills.get(i));
            kills.add(tagA);
            CompoundNBT tagB = new CompoundNBT();
            tagB.putInt("time" + i, (Integer)this.dimEPtimeEvolution.get(i));
            time.add(tagB);
            CompoundNBT tagC = new CompoundNBT();
            tagC.putInt("ev" + i, (Byte)this.dimEPevolution.get(i));
            evolution.add(tagC);
            CompoundNBT tagD = new CompoundNBT();
            tagD.putBoolean("gain" + i, (Boolean)this.dimEPcanGainPoints.get(i));
            gaining.add(tagD);
            CompoundNBT tagE = new CompoundNBT();
            tagE.putBoolean("canLose" + i, (Boolean)this.dimEPcanLossPoints.get(i));
            loss.add(tagE);
            CompoundNBT tagF = new CompoundNBT();
            tagF.putInt("dimid" + i, (Integer)this.dimEPid.get(i));
            dimid.add(tagF);
            CompoundNBT tagG = new CompoundNBT();
            tagG.putString("code" + i, (String)this.dimEPcurrentCodes.get(i));
            currentC.add(tagG);
            CompoundNBT tagH = new CompoundNBT();
            tagH.putString("codedur" + i, (String)this.dimEPcurrentCodesDur.get(i));
            currentCDur.add(tagH);
            CompoundNBT tagX = new CompoundNBT();
            tagX.putByte("generation" + i, (Byte)this.dimGeneration.get(i));
            tagListXX.add(tagX);
            CompoundNBT tagY = new CompoundNBT();
            tagY.putInt("generationtime" + i, (Integer)this.dimGenerationTime.get(i));
            tagListXY.add(tagY);
            CompoundNBT tagZ = new CompoundNBT();
            tagZ.putInt("update" + i, (Integer)this.dimUpdates.get(i));
            tagListXZ.add(tagZ);
            CompoundNBT tagEIVH = new CompoundNBT();
            tagEIVH.putInt("eivh" + i, (Integer)this.dimEIVHealth.get(i));
            tagListEIVH.add(tagEIVH);
            CompoundNBT tagEIVA = new CompoundNBT();
            tagEIVA.putInt("eiva" + i, (Integer)this.dimEIVArea.get(i));
            tagListEIVA.add(tagEIVA);
         }

         compound.put("srpparasitepoints", kills);
         compound.put("srpparasitetimeevoworld", time);
         compound.put("srpparasiteevolution", evolution);
         compound.put("srpevolutiongaining", gaining);
         compound.put("srpevolutionloss", loss);
         compound.put("srpevolutiondimid", dimid);
         compound.put("srpevolutioncodes", currentC);
         compound.put("srpevolutioncodesdur", currentCDur);
         compound.put("srpgeneration", tagListXX);
         compound.put("srpgenerationtime", tagListXY);
         compound.put("srpworldupdates", tagListXZ);
         compound.put("srpeivhealth", tagListEIVH);
         compound.put("srpeivarea", tagListEIVA);
      } else {
         SRPMain.logger.log(Level.ERROR, "Problem while writing Evolution Phases in the World NBT");
      }

      ListNBT lockedParasTagList = new ListNBT();

      for(Map.Entry<Integer, Tuple<Byte, Integer>> entry : this.lockedParas.entries()) {
         CompoundNBT tag = new CompoundNBT();
         tag.putInt("dimensionId", (Integer)entry.getKey());
         tag.putByte("phase", (Byte)((Tuple)entry.getValue()).func_76341_a());
         tag.putInt("parasiteId", (Integer)((Tuple)entry.getValue()).func_76340_b());
         lockedParasTagList.add(tag);
      }

      compound.put("lockedParasites", lockedParasTagList);
      ListNBT tagListXX = new ListNBT();
      ListNBT tagListYY = new ListNBT();
      int i = 0;

      for(Map.Entry<Integer, Integer> entry : this.assimCounts.entrySet()) {
         CompoundNBT tagX = new CompoundNBT();
         tagX.putInt("srpassimilatedtotalid" + i, (Integer)entry.getKey());
         tagListXX.add(tagX);
         CompoundNBT tagY = new CompoundNBT();
         tagY.putInt("srpassimilatedtotalidtimes" + i, (Integer)entry.getValue());
         tagListYY.add(tagY);
         ++i;
      }

      compound.put("srpassimilatedtotal", tagListXX);
      compound.put("srpassimilatedtotaltimes", tagListYY);
      return compound;
   }

   public int getChoice() {
      return this.choice;
   }

   public boolean checkParasiteID(int paraId) {
      return this.lockedParas.values().stream().anyMatch((pair) -> (Integer)pair.func_76340_b() == paraId);
   }

   public List<Integer> getLockedList() {
      return (List)this.lockedParas.values().stream().map(Tuple::func_76340_b).collect(Collectors.toList());
   }

   public boolean unlockParasite(int paraId) {
      boolean wasRemoved = this.lockedParas.values().removeIf((pair) -> (Integer)pair.func_76340_b() == paraId);
      this.setDirty();
      return wasRemoved;
   }

   public void unlockAllParasite() {
      this.lockedParas.clear();
      this.setDirty();
   }

   public void resetLock() {
      this.lockedParas.clear();

      for(String line : SRPConfigSystems.evolutionParasiteLock) {
         String[] split = line.split(";");

         try {
            int dim = Integer.parseInt(split[0].trim());
            byte phase = Byte.parseByte(split[1].trim());
            int paraId = Integer.parseInt(split[2].trim());
            this.lockedParas.put(dim, new Tuple(phase, paraId));
         } catch (Exception var9) {
            SRPMain.logger.warn("Config line in \"Evolution Parasite Lock List\" is malformed, skipping ({})", line);
         }
      }

      this.setDirty();
   }

   public int getEIVHealth(int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            return (Integer)this.dimEIVHealth.get(i);
         }
      }

      return 0;
   }

   public int getEIVArea(int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            return (Integer)this.dimEIVArea.get(i);
         }
      }

      return 0;
   }

   public void setEIVHealthArea(int id, int health, int area) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            this.dimEIVHealth.set(i, health);
            this.dimEIVArea.set(i, area);
            this.setDirty();
         }
      }

   }

   public void addUpdateNumber(int in) {
      if (SRPConfigWorld.originActivated) {
         for(int i = 0; i < this.dimEPid.size(); ++i) {
            int current = (Integer)this.dimUpdates.get(i) + in;
            if (current <= 0) {
               current = 0;
            }

            this.dimUpdates.set(i, current);
            int health = (Integer)this.dimEIVHealth.get(i);
            int size = (Integer)this.dimEIVArea.get(i);
            long newHealth = (long)health;
            long newSize = (long)size;
            newHealth = (long)((double)newHealth + (double)size * (SRPConfigWorld.originDailyHealth + SRPWorldData.getPhaseHealth((Byte)this.dimEPevolution.get(i))));
            newSize = (long)((double)newSize + (double)size * (SRPConfigWorld.originDailySize + SRPWorldData.getPhaseSize((Byte)this.dimEPevolution.get(i))));
            health = newHealth > 2147483647L ? Integer.MAX_VALUE : (int)newHealth;
            size = newSize > 2147483647L ? Integer.MAX_VALUE : (int)newSize;
            this.dimEIVHealth.set(i, Math.min(health, SRPConfigWorld.originHealthCap));
            this.dimEIVArea.set(i, Math.min(size, SRPConfigWorld.originRadiusCap));
            if (!debugPointCsv()) {
               SRP_LOG.debug("[SRP EP DEBUG] VECTOR_DAY dim={} phase={} eivHealth={} eivArea={}", this.dimEPid.get(i), this.dimEPevolution.get(i), this.dimEIVHealth.get(i), this.dimEIVArea.get(i));
            }

            long points = (Byte)this.dimEPevolution.get(i) == -1 ? (long)((int)((double)(Integer)this.dimEIVHealth.get(i) * SRPConfigWorld.originDailyEPPointsOutBreak)) : (long)((int)((double)(Integer)this.dimEIVHealth.get(i) * SRPConfigWorld.originDailyEPPoints));
            int pointToAdd = points > 2147483647L ? Integer.MAX_VALUE : (int)points;
            pointToAdd = Math.min(pointToAdd, SRPCommandEvolution.getVectorPointCap((Byte)this.dimEPevolution.get(i)));
            this.setTotalKills((Integer)this.dimEPid.get(i), pointToAdd, true, DimensionManager.getWorld((Integer)this.dimEPid.get(i)), true, true, 1);
         }
      }

      this.setDirty();
   }

   public int getUpdateNumber(int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            int u = (Integer)this.dimUpdates.get(i);
            this.dimUpdates.set(i, 0);
            this.setDirty();
            return u;
         }
      }

      this.addDim(id);
      return this.getGeneration(id);
   }

   public void setGaining(boolean in, int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            this.dimEPcanGainPoints.set(i, in);
            this.setDirty();
         }
      }

   }
    public boolean getCanGain(int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                return this.dimEPcanGainPoints.get(i);
            }
        }
      this.addDim(id);
      return this.getCanGain(id);
    }

   public void setLoss(boolean in, int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            this.dimEPcanLossPoints.set(i, in);
            this.setDirty();
         }
      }

   }
    public boolean getCanLoss(int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                return this.dimEPcanLossPoints.get(i);
            }
        }
      this.addDim(id);
      return this.getCanLoss(id);
    }
    public byte getEvolutionPhase(int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                return this.dimEPevolution.get(i);
            }
        }
      this.addDim(id);
      return this.getEvolutionPhase(id);
    }

   public void setCooldown(int in, World worldIn, int id, boolean adding) {
      int currentWT = (int)worldIn.getGameTime();

      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            int timer = (Integer)this.dimEPtimeEvolution.get(i);
            timer = currentWT - this.getDelay(this.getEvolutionPhase(id)) * 20 + in * 20;
            if (adding) {
               this.dimEPtimeEvolution.set(i, timer + this.getCooldown(worldIn, id) * 20);
            } else {
               this.dimEPtimeEvolution.set(i, timer);
            }

            this.setDirty();
         }
      }

   }
    public void setCooldown(int in, World worldIn, int id) {
        int currentWT = (int) worldIn.getGameTime();
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                int timer = currentWT - this.getDelay(this.getEvolutionPhase(id)) * 20 + in * 20;
                this.dimEPtimeEvolution.set(i, timer);
            }
        }
        this.setDirty();
    }
    public int getCooldown(World worldIn, int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                if (this.dimEPtimeEvolution.get(i) == 0) {
                    return 0;
                }
                int currentWT = (int) worldIn.getGameTime();
                return Math.max((this.getDelay(this.getEvolutionPhase(id)) * 20 - (currentWT - this.dimEPtimeEvolution.get(i))) / 20, 0);
            }
        }
        return 0;
    }
    public int getTotalKills(int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                return this.dimEPtotalKills.get(i);
            }
        }
      this.addDim(id);
      return this.getTotalKills(id);
    }

   public boolean setTotalKills(int dimID, int in, boolean plus, World worldIn, boolean canChangePhase, int srcID) {
      return this.setTotalKills(dimID, in, plus, worldIn, canChangePhase, false, srcID);
   }

   public boolean setTotalKills(int dimID, int in, boolean plus, World worldIn, boolean canChangePhase, boolean isFromSleep, int srcID) {
      if (!SRPConfigSystems.useEvolution) {
         return false;
      } else {
         int requestedAmount = in;
         boolean requestedPlus = plus;
         boolean requestedCanChangePhase = canChangePhase;
         boolean change = true;
         if (in > 0) {
            switch (this.choice) {
               case 0:
                  in = (int)((double)in * (double)0.5F);
               case 1:
               default:
                  break;
               case 2:
                  in *= 3;
                  isFromSleep = true;
                  break;
               case 3:
                  in *= 10;
                  isFromSleep = true;
            }
         }

         if (worldIn != null) {
            if (SRPConfigSystems.evolutionNoPlayerMultipler && worldIn.players.isEmpty()) {
               return false;
            }

            int difficultyCap = worldIn.getDifficulty().func_151525_a() / 2 * SRPConfigSystems.evolutionPointCap;
            if (!isFromSleep && plus) {
               in = Math.min(in, difficultyCap);
            }
         }

         for(int i = 0; i < this.dimEPid.size(); ++i) {
            if ((Integer)this.dimEPid.get(i) == dimID) {
               if (!(Boolean)this.dimEPcanGainPoints.get(i) && plus && in > 0) {
                  logPointRejected(worldIn, dimID, srcID, plus, requestedAmount, in, (Integer)this.dimEPtotalKills.get(i), (Byte)this.dimEPevolution.get(i), canChangePhase, isFromSleep, "GAIN_DISABLED");
                  return false;
               }

               if (!(Boolean)this.dimEPcanLossPoints.get(i) && plus && in < 0) {
                  logPointRejected(worldIn, dimID, srcID, plus, requestedAmount, in, (Integer)this.dimEPtotalKills.get(i), (Byte)this.dimEPevolution.get(i), canChangePhase, isFromSleep, "LOSS_DISABLED");
                  return false;
               }

               if ((Byte)this.dimEPevolution.get(i) == -2) {
                  logPointRejected(worldIn, dimID, srcID, plus, requestedAmount, in, (Integer)this.dimEPtotalKills.get(i), (Byte)this.dimEPevolution.get(i), canChangePhase, isFromSleep, "PHASE_NEGATIVE_TWO");
                  return false;
               }

               if (this.getDelay((Byte)this.dimEPevolution.get(i)) != 0 && worldIn != null && this.choice != 3 && this.getCooldown(worldIn, dimID) != 0 && plus) {
                  logPointRejected(worldIn, dimID, srcID, plus, requestedAmount, in, (Integer)this.dimEPtotalKills.get(i), (Byte)this.dimEPevolution.get(i), canChangePhase, isFromSleep, "COOLDOWN");
                  return false;
               }

               change = false;
               if (worldIn != null) {
                  this.checkGeneration(dimID, worldIn);
               }

               int beforePoints = (Integer)this.dimEPtotalKills.get(i);
               int phaseBefore = (Byte)this.dimEPevolution.get(i);
               if (plus) {
                  int kills = (Integer)this.dimEPtotalKills.get(i);
                  int phase = (Byte)this.dimEPevolution.get(i);
                  boolean top = kills >= 0 && in > 0;
                  if (in < 0 && phase < 0) {
                     return false;
                  }

                  kills += in;
                  if (SRPConfigSystems.debugEvolutionPointsConsole) {
                     SRP_LOG.debug("[SRP EP DEBUG] calculated points dim={} src={} before={} change={} after={} phase={} canChangePhase={} sleepBypass={}", dimID, srcID, beforePoints, in, kills, phase, canChangePhase, isFromSleep);
                  }

                  if (top && kills < 0) {
                     kills = (Integer)this.dimEPtotalKills.get(i);
                  }

                  if (!canChangePhase && phase >= 0) {
                     int lower = SRPCommandEvolution.getNeededPoints(this.getEvolutionPhase(dimID));
                     if (kills < lower) {
                        kills = lower;
                     }
                  }

                  if (kills < 0 && phase >= 0) {
                     kills = 0;
                  }

                  if (kills > SRPConfigSystems.phaseTenTotalPoints) {
                     kills = SRPConfigSystems.phaseTenTotalPoints;
                  }

                  this.checkKills(dimID, kills, worldIn, (Byte)this.dimEPevolution.get(i));
                  this.dimEPtotalKills.set(i, kills);
                  int phaseAfter = (Byte)this.dimEPevolution.get(i);
                  logPointChange(worldIn, dimID, srcID, requestedPlus, requestedAmount, in, beforePoints, kills, phaseBefore, phaseAfter, requestedCanChangePhase, isFromSleep, "APPLIED");
               } else {
                  this.dimEPtotalKills.set(i, in);
                  int phaseAfter = (Byte)this.dimEPevolution.get(i);
                  logPointChange(worldIn, dimID, srcID, requestedPlus, requestedAmount, in, beforePoints, in, phaseBefore, phaseAfter, requestedCanChangePhase, isFromSleep, "SET_DIRECT");
               }
            }
         }

         if (change) {
            this.addDim(dimID);
         }

         this.setDirty();
         return true;
      }
   }
    public boolean setTotalKills(int id, int in, boolean plus, World worldIn, boolean canChangePhase) {
        if (SRPConfigSystems.evolutionNoPlayerMultipler && worldIn.players().isEmpty()) {
            return false;
        }
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                if (!this.getCanGain(id) && plus && in > 0) return false;
                if (this.getCanLoss(id) && plus && 0 > in) return false;
                if (!SRPConfigSystems.useEvolution) return false;
                if (this.getEvolutionPhase(id) == -2) return false;
                if (this.getDelay(this.getEvolutionPhase(id)) != 0 && this.getCooldown(worldIn, id) != 0 && plus) return false;
                if (plus) {
                    int kills = this.dimEPtotalKills.get(i) + in;
                    if (0 > kills && this.getEvolutionPhase(id) >= 0) {
                        kills = 0;
                    }
                    if (kills > SRPConfigSystems.phaseTenTotalPoints) {
                        kills = SRPConfigSystems.phaseTenTotalPoints;
                    }
                    for (boolean ttt = true; ttt; ttt = this.checkKills(id, kills, worldIn, canChangePhase)) {
                    }
                    this.dimEPtotalKills.set(i, kills);
                } else {
                    this.dimEPtotalKills.set(i, in);
                }
            }
        }
        this.setDirty();
        return true;
    }

   private int getDelay(byte in) {
      switch (in) {
         case 1:
            return SRPConfigSystems.phaseDelayTicksOne;
         case 2:
            return SRPConfigSystems.phaseDelayTicksTwo;
         case 3:
            return SRPConfigSystems.phaseDelayTicksThree;
         case 4:
            return SRPConfigSystems.phaseDelayTicksFour;
         case 5:
            return SRPConfigSystems.phaseDelayTicksFive;
         case 6:
            return SRPConfigSystems.phaseDelayTicksSix;
         case 7:
            return SRPConfigSystems.phaseDelayTicksSeven;
         case 8:
            return SRPConfigSystems.phaseDelayTicksEight;
         case 9:
            return SRPConfigSystems.phaseDelayTicksNine;
         case 10:
            return SRPConfigSystems.phaseDelayTicksTen;
         default:
            return 0;
      }
   }

   private boolean checkKills(int id, int in, World worldIn, byte evoPhase) {
      boolean flag = false;
      boolean changed = false;
      switch (evoPhase) {
         case -1:
            if (in > 0 && this.setEvolutionPhase(id, (byte)0, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningZero, 0);
               changed = true;
            }
            break;
         case 0:
            if (in > SRPConfigSystems.phaseKillsOne && this.setEvolutionPhase(id, (byte)1, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningOne, 1);
               changed = true;
            }
            break;
         case 1:
            if (in > SRPConfigSystems.phaseKillsTwo) {
               if (this.setEvolutionPhase(id, (byte)2, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningTwo, 2);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsOne && this.setEvolutionPhase(id, (byte)0, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 2:
            if (in > SRPConfigSystems.phaseKillsThree) {
               if (this.setEvolutionPhase(id, (byte)3, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningThree, 3);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsTwo && this.setEvolutionPhase(id, (byte)1, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 3:
            if (in > SRPConfigSystems.phaseKillsFour) {
               if (this.setEvolutionPhase(id, (byte)4, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningFour, 4);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsThree && this.setEvolutionPhase(id, (byte)2, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 4:
            if (in > SRPConfigSystems.phaseKillsFive) {
               if (this.setEvolutionPhase(id, (byte)5, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningFive, 5);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsFour && this.setEvolutionPhase(id, (byte)3, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 5:
            if (in > SRPConfigSystems.phaseKillsSix) {
               if (this.setEvolutionPhase(id, (byte)6, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningSix, 6);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsFive && this.setEvolutionPhase(id, (byte)4, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 6:
            if (in > SRPConfigSystems.phaseKillsSeven) {
               if (this.setEvolutionPhase(id, (byte)7, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningSeven, 7);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsSix && this.setEvolutionPhase(id, (byte)5, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 7:
            if (in > SRPConfigSystems.phaseKillsEight) {
               if (this.setEvolutionPhase(id, (byte)8, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningEight, 8);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsSeven && this.setEvolutionPhase(id, (byte)6, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 8:
            if (in > SRPConfigSystems.phaseKillsNine) {
               if (this.setEvolutionPhase(id, (byte)9, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningNine, 9);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsEight && this.setEvolutionPhase(id, (byte)7, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 9:
            if (in > SRPConfigSystems.phaseKillsTen) {
               if (this.setEvolutionPhase(id, (byte)10, false, worldIn)) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningTen, 10);
                  changed = true;
               }
            } else if (in < SRPConfigSystems.phaseKillsNine && this.setEvolutionPhase(id, (byte)8, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
            break;
         case 10:
            if (in < SRPConfigSystems.phaseKillsTen && this.setEvolutionPhase(id, (byte)9, false, worldIn)) {
               ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
            }
      }

      if (in > 0 && changed && evoPhase > -3 && evoPhase < 11) {
         return this.checkKills(id, in, worldIn, (byte)(evoPhase + 1));
      } else {
         flag = true;
         return flag;
      }
   }

   public boolean setEvolutionPhase(int id, byte in, boolean override, World worldIn) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            SRPMain.network.sendToDimension(new SRPPacketMusicTrackCancelUpdateClientEvoPhase(in), id);
            if (override) {
               this.dimEPevolution.set(i, in);
               this.checkPhase(id, in, worldIn);
            } else {
               this.dimEPevolution.set(i, in);
            }

            if (worldIn != null) {
               this.dimEPtimeEvolution.set(i, (int)worldIn.getGameTime());
            }

            this.checkForUnlock(this.getEvolutionPhase(id), id, worldIn);
         }
      }

      this.setDirty();
      return true;
   }
    private boolean checkKills(int id, int in, World worldIn, boolean canChangePhase) {
        boolean flag = false;
        switch (this.getEvolutionPhase(id)) {
            case -1:
                if (in > 0 && this.setEvolutionPhase(id, (byte) 0, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningZero, 0);
                }
                break;
            case 0:
                if (in > SRPConfigSystems.phaseKillsOne && this.setEvolutionPhase(id, (byte) 1, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningOne, 1);
                }
                break;
            case 1:
                if (in > SRPConfigSystems.phaseKillsTwo && this.setEvolutionPhase(id, (byte) 2, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningTwo, 2);
                }
                if (SRPConfigSystems.phaseKillsOne > in && this.setEvolutionPhase(id, (byte) 0, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 2:
                if (in > SRPConfigSystems.phaseKillsThree && this.setEvolutionPhase(id, (byte) 3, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningThree, 3);
                }
                if (SRPConfigSystems.phaseKillsTwo > in && this.setEvolutionPhase(id, (byte) 1, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 3:
                if (in > SRPConfigSystems.phaseKillsFour) {
                    if (this.setEvolutionPhase(id, (byte) 4, false, worldIn, canChangePhase)) {
                        ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningFour, 4);
                    }
                } else if (SRPConfigSystems.phaseKillsThree > in && this.setEvolutionPhase(id, (byte) 2, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 4:
                if (in > SRPConfigSystems.phaseKillsFive && this.setEvolutionPhase(id, (byte) 5, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningFive, 5);
                }
                if (SRPConfigSystems.phaseKillsFour > in && this.setEvolutionPhase(id, (byte) 3, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 5:
                if (in > SRPConfigSystems.phaseKillsSix && this.setEvolutionPhase(id, (byte) 6, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningSix, 6);
                }
                if (SRPConfigSystems.phaseKillsFive > in && this.setEvolutionPhase(id, (byte) 4, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 6:
                if (in > SRPConfigSystems.phaseKillsSeven && this.setEvolutionPhase(id, (byte) 7, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningSeven, 7);
                }
                if (SRPConfigSystems.phaseKillsSix > in && this.setEvolutionPhase(id, (byte) 5, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 7:
                if (in > SRPConfigSystems.phaseKillsEight && this.setEvolutionPhase(id, (byte) 8, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningEight, 8);
                }
                if (SRPConfigSystems.phaseKillsSeven > in && this.setEvolutionPhase(id, (byte) 6, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 8:
                if (in > SRPConfigSystems.phaseKillsNine && this.setEvolutionPhase(id, (byte) 9, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningNine, 9);
                }
                if (SRPConfigSystems.phaseKillsEight > in && this.setEvolutionPhase(id, (byte) 7, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 9:
                if (in > SRPConfigSystems.phaseKillsTen && this.setEvolutionPhase(id, (byte) 10, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigSystems.phaseWarningTen, 10);
                }
                if (SRPConfigSystems.phaseKillsNine > in && this.setEvolutionPhase(id, (byte) 8, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
            case 10:
                if (SRPConfigSystems.phaseKillsTen > in && this.setEvolutionPhase(id, (byte) 9, false, worldIn, canChangePhase)) {
                    ParasiteEventEntity.alertAllPlayerDim(worldIn, "Phase decreased", -7);
                    flag = true;
                }
                break;
        }
        return flag;
    }
    public static int getNeededPoints(byte phase) {
        switch (phase) {
            case -1: return -10;
            case 1: return SRPConfigSystems.phaseKillsOne;
            case 2: return SRPConfigSystems.phaseKillsTwo;
            case 3: return SRPConfigSystems.phaseKillsThree;
            case 4: return SRPConfigSystems.phaseKillsFour;
            case 5: return SRPConfigSystems.phaseKillsFive;
            case 6: return SRPConfigSystems.phaseKillsSix;
            case 7: return SRPConfigSystems.phaseKillsSeven;
            case 8: return SRPConfigSystems.phaseKillsEight;
            case 9: return SRPConfigSystems.phaseKillsNine;
            case 10: return SRPConfigSystems.phaseKillsTen;
            default: return 0;
        }
    }
    public boolean setEvolutionPhase(int id, byte in, boolean override, World worldIn, boolean canChangePhase) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                if (!canChangePhase) {
                    this.dimEPtotalKills.set(i, getNeededPoints(this.getEvolutionPhase(id)));
                    this.setDirty();
                    return false;
                }
                this.dimEPevolution.set(i, in);
                if (override) {
                    this.checkPhase(id, in, worldIn);
                }
                this.dimEPtimeEvolution.set(i, (int) worldIn.getGameTime());
                this.checkForUnlock(this.getEvolutionPhase(id), id, worldIn);
            }
        }
        this.setDirty();
        return true;
    }

   private void checkForUnlock(byte phase, int dimId, World world) {
      Collection<Tuple<Byte, Integer>> pairs = this.lockedParas.get(dimId);
      Iterator<Tuple<Byte, Integer>> it = pairs.iterator();

      while(it.hasNext()) {
         Tuple<Byte, Integer> pair = (Tuple)it.next();
         if (phase == (Byte)pair.func_76341_a()) {
            it.remove();
            ParasiteEventEntity.alertAllPlayerSer(world, SRPConfigSystems.evolutionParasiteLockMessage);
         }
      }

      this.setDirty();
   }

   private void checkPhase(int id, byte in, World worldIn) {
      switch (in) {
         case -1:
            this.setTotalKills(id, -10, false, worldIn, true, 4);
            break;
         case 0:
            this.setTotalKills(id, 0, false, worldIn, true, 5);
            break;
         case 1:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsOne, false, worldIn, true, 6);
            break;
         case 2:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsTwo, false, worldIn, true, 7);
            break;
         case 3:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsThree, false, worldIn, true, 8);
            break;
         case 4:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsFour, false, worldIn, true, 9);
            break;
         case 5:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsFive, false, worldIn, true, 10);
            break;
         case 6:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsSix, false, worldIn, true, 11);
            break;
         case 7:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsSeven, false, worldIn, true, 12);
            break;
         case 8:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsEight, false, worldIn, true, 13);
            break;
         case 9:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsNine, false, worldIn, true, 14);
            break;
         case 10:
            this.setTotalKills(id, SRPConfigSystems.phaseKillsTen, false, worldIn, true, 15);
      }

   }
    public int getNumberIDDataSpawn(int id) {
      return (Integer)this.assimCounts.getOrDefault(id, 0);
            }

   public void addNumberIDDataSpawn(int id) {
      int count = (Integer)this.assimCounts.getOrDefault(id, 0);
      ++count;
      this.assimCounts.put(id, count);
   }

   public String getCurrentCodeU(int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            return (String)this.dimEPcurrentCodes.get(i);
         }
      }

      this.addDim(id);
      return "0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0";
   }

   public String getCurrentCodeUD(int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            return (String)this.dimEPcurrentCodesDur.get(i);
         }
      }

      this.addDim(id);
      return "0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0;0";
   }

   public int getCurrentCode(int id, int position) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            String[] here = new String[30];
            here = ((String)this.dimEPcurrentCodes.get(i)).split(";");
            return Integer.parseInt(here[position]);
         }
      }

      this.addDim(id);
      return 0;
   }

   public int[] getDisloValues(int id) {
      int[] values = new int[30];

      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            String[] here = new String[30];
            here = ((String)this.dimEPcurrentCodes.get(i)).split(";");

            for(int k = 0; k < here.length; ++k) {
               values[k] = Integer.parseInt(here[k]);
            }
         }
      }

      return values;
   }

   public int getCurrentCodeDuration(int id, int position) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            String[] here = new String[30];
            here = ((String)this.dimEPcurrentCodesDur.get(i)).split(";");
            return Integer.parseInt(here[position]);
         }
      }

      this.addDim(id);
      return 0;
   }

   public boolean setCurrentCode(int id, int position, int code, int time, World worldIn, boolean start, int pointCost) {
      if (position <= 29 && position >= 0) {
         if (code >= 0 && time >= 0 && pointCost >= 0) {
            if (code == 0) {
               time = 0;
            }

            for(int i = 0; i < this.dimEPid.size(); ++i) {
               if ((Integer)this.dimEPid.get(i) == id) {
                  if (this.getCurrentCodeDuration(id, position) != 0) {
                     return false;
                  }

                  if (pointCost > 0 && SRPConfigSystems.useEvolution) {
                     int beforePoints = (Integer)this.dimEPtotalKills.get(i);
                     int point = beforePoints - pointCost;
                     if (point < SRPCommandEvolution.getNeededPoints((Byte)this.dimEPevolution.get(i))) {
                        return false;
                     }

                     byte phaseBefore = (Byte)this.dimEPevolution.get(i);
                     this.dimEPtotalKills.set(i, point);
                     byte phaseAfter = (Byte)this.dimEPevolution.get(i);
                     logPointChange(worldIn, id, 70 + position, true, -pointCost, -pointCost, beforePoints, point, phaseBefore, phaseAfter, false, false, "DISLODGEMENT_COST");
                  }

                  String[] here = new String[30];
                  here = ((String)this.dimEPcurrentCodes.get(i)).split(";");
                  here[position] = String.valueOf(code);
                  this.dimEPcurrentCodes.set(i, this.fixArray(here));
                  here = ((String)this.dimEPcurrentCodesDur.get(i)).split(";");
                  here[position] = String.valueOf(time);
                  this.dimEPcurrentCodesDur.set(i, this.fixArray(here));
                  if (worldIn != null) {
                     ParasiteEventEntity.alertAllPlayerDim(worldIn, this.getMessageStartEnd(position, start), 200 + position);
                     if (start) {
                        this.startDislo(i, position, code, time, worldIn);
                     }
                  }
               }
            }

            this.setDirty();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void reduceCodesCooldown(int id, int amount, World worldIn) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            String[] here = new String[30];
            here = ((String)this.dimEPcurrentCodesDur.get(i)).split(";");

            for(int k = 0; k < here.length; ++k) {
               int cool = Integer.parseInt(here[k]);
               if (cool != 0) {
                  boolean positivee = cool > 0;
                  if (positivee) {
                     this.midDislo(id, k, this.getCurrentCode(id, k), worldIn);
                     cool = Math.max(cool - amount, 0);
                  } else {
                     cool = Math.min(cool + amount, 0);
                  }

                  here[k] = String.valueOf(cool);
                  if (cool == 0 && positivee) {
                     int cooldown = -SRPCommandDislodgment.getDisloCooldown(k);
                     cooldown *= (int)SRPCommandDislodgment.getDisloPhaseCooldown((Byte)this.dimEPevolution.get(i));
                     here[k] = String.valueOf(cooldown);
                     String[] nohere = new String[30];
                     nohere = ((String)this.dimEPcurrentCodes.get(i)).split(";");
                     nohere[k] = String.valueOf(0);
                     this.dimEPcurrentCodes.set(i, this.fixArray(nohere));
                     if (worldIn != null) {
                        ParasiteEventEntity.alertAllPlayerDim(worldIn, this.getMessageStartEnd(k, false), 200 + k);
                        this.endDislo(k, worldIn);
                     }
                  }
               }
            }

            this.dimEPcurrentCodesDur.set(i, this.fixArray(here));
         }
      }

      this.setDirty();
   }

   private String fixArray(String[] list) {
      String atm = "";

      for(int k = 0; k < list.length; ++k) {
         if (k == list.length - 1) {
            atm = atm + list[k];
         } else {
            atm = atm + list[k] + ";";
         }
      }

      return atm;
   }

   private String getMessageStartEnd(int code, boolean start) {
      switch (code) {
         case 0:
            if (start) {
               return SRPConfigSystems.disloCOTHIgnoreAmpStartMess;
            }

            return SRPConfigSystems.disloCOTHIgnoreAmpEndMess;
         case 1:
            if (start) {
               return SRPConfigSystems.disloCOTHTiersStartMess;
            }

            return SRPConfigSystems.disloCOTHTiersEndMess;
         case 2:
            if (start) {
               return SRPConfigSystems.disloSummonByDeathStartMess;
            }

            return SRPConfigSystems.disloSummonByDeathEndMess;
         case 3:
            if (start) {
               return SRPConfigSystems.disloPotiEffStartMess;
            }

            return SRPConfigSystems.disloPotiEffEndMess;
         case 4:
            if (start) {
               return SRPConfigSystems.disloStatsStartMess;
            }

            return SRPConfigSystems.disloStatsEndMess;
         case 5:
            if (start) {
               return SRPConfigSystems.disloDeathRaidS;
            }

            return SRPConfigSystems.disloDeathRaidE;
         case 6:
            if (start) {
               return SRPConfigSystems.disloItemDuraS;
            }

            return SRPConfigSystems.disloItemDuraE;
         case 7:
            if (start) {
               return SRPConfigSystems.disloHealingDeathS;
            }

            return SRPConfigSystems.disloHealingDeathE;
         case 8:
            if (start) {
               return SRPConfigSystems.disloDamageDeathS;
            }

            return SRPConfigSystems.disloDamageDeathE;
         case 9:
            if (start) {
               return SRPConfigSystems.disloFoodDeathS;
            }

            return SRPConfigSystems.disloFoodDeathE;
         case 10:
            if (start) {
               return SRPConfigSystems.disloDeathHighVerionsS;
            }

            return SRPConfigSystems.disloDeathHighVerionsE;
         case 11:
            if (start) {
               return SRPConfigSystems.disloParasiteNoPotionS;
            }

            return SRPConfigSystems.disloParasiteNoPotionE;
         case 12:
            if (start) {
               return SRPConfigSystems.disloHealthDrainingS;
            }

            return SRPConfigSystems.disloHealthDrainingE;
         case 13:
            if (start) {
               return SRPConfigSystems.disloFoodDrainingS;
            }

            return SRPConfigSystems.disloFoodDrainingE;
         case 14:
            if (start) {
               return SRPConfigSystems.disloNextPhaseLS;
            }

            return SRPConfigSystems.disloNextPhaseLE;
         case 15:
            if (start) {
               return SRPConfigSystems.disloGrowlNoiseS;
            }

            return SRPConfigSystems.disloGrowlNoiseE;
         case 16:
            if (start) {
               return SRPConfigSystems.disloWalkNoiseS;
            }

            return SRPConfigSystems.disloWalkNoiseE;
         case 17:
            if (start) {
               return SRPConfigSystems.disloShieldFoodS;
            }

            return SRPConfigSystems.disloShieldFoodE;
         case 18:
            if (start) {
               return SRPConfigSystems.disloLootXpCancS;
            }

            return SRPConfigSystems.disloLootXpCancE;
         case 19:
            if (start) {
               return SRPConfigSystems.disloKillcountIncS;
            }

            return SRPConfigSystems.disloKillcountIncE;
         case 20:
            if (start) {
               return SRPConfigSystems.disloGiveBodiesS;
            }

            return SRPConfigSystems.disloGiveBodiesE;
         case 21:
            if (start) {
               return SRPConfigSystems.disloBurningDeathS;
            }

            return SRPConfigSystems.disloBurningDeathE;
         case 22:
            if (start) {
               return SRPConfigSystems.disloSameVersionDyeingS;
            }

            return SRPConfigSystems.disloSameVersionDyeingE;
         case 23:
            if (start) {
               return SRPConfigSystems.disloColonyNoLimitS;
            }

            return SRPConfigSystems.disloColonyNoLimitE;
         case 24:
            if (start) {
               return SRPConfigSystems.disloNexusGrowthS;
            }

            return SRPConfigSystems.disloNexusGrowthE;
         case 25:
            if (start) {
               return SRPConfigSystems.disloParasiteBlockS;
            }

            return SRPConfigSystems.disloParasiteBlockE;
         default:
            return "missing dislo message";
      }
   }

   private void startDislo(int id, int position, int code, int time, World world) {
      List<Entity> serverList = world.field_72996_f;

      for(int x = 0; x < serverList.size(); ++x) {
         boolean flag = serverList.get(x) instanceof EntityParasiteBase;
         switch (position) {
            case 2:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberTwo = true;
               }
               break;
            case 3:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberThree = true;
               }
               break;
            case 4:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberFour = true;
               }
               break;
            case 5:
               if (flag) {
                  ((Entity)serverList.get(x)).hurt(DamageSource.OUT_OF_WORLD, 10000.0F);
               }
               break;
            case 6:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSix = true;
               }
               break;
            case 7:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSeven = true;
               }
               break;
            case 8:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberEight = true;
               }
               break;
            case 9:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberNine = true;
               }
               break;
            case 10:
            case 12:
            case 13:
            case 14:
            default:
               return;
            case 11:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberEleven = time * 20 + 50;
               }
               break;
            case 15:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberFifteen = time * 20 + 50;
                  ((EntityParasiteBase)serverList.get(x)).setDislo15(true);
               }
               break;
            case 16:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSixteen = time * 20 + 50;
                  ((EntityParasiteBase)serverList.get(x)).distanceWalkedOnStepModifiedDislo = ((Entity)serverList.get(x)).field_82151_R;
               }
               break;
            case 17:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSeventeen = time * 20 + 50;
               }
               break;
            case 18:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberEighteen = true;
               }
               break;
            case 19:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberNineteen = time * 20 + 50;
               }
               break;
            case 20:
               if (flag) {
                  if (serverList.get(x) instanceof EntityInhooM) {
                     ((EntityInhooM)serverList.get(x)).disloNumberTwenty = true;
                  }

                  if (serverList.get(x) instanceof EntityInhooS) {
                     ((EntityInhooS)serverList.get(x)).disloNumberTwenty = true;
                  }
               }
               break;
            case 21:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberTwentyone = true;
               }
               break;
            case 22:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberTwentytwo = true;
               }
         }
      }

   }

   private void midDislo(int id, int position, int code, World world) {
      switch (position) {
         case 12:
            List<Entity> serverList39 = world.field_72996_f;

            for(int x = 0; x < serverList39.size(); ++x) {
               if (serverList39.get(x) instanceof LivingEntity && !(serverList39.get(x) instanceof EntityParasiteBase)) {
                  ((Entity)serverList39.get(x)).hurt(DamageSource.MAGIC, (float)code * (float)SRPConfigSystems.disloSeconds);
               }
            }
            break;
         case 13:
            for(PlayerEntity pla : world.players) {
               pla.causeFoodExhaustion((float)code * (float)SRPConfigSystems.disloSeconds);
            }
      }

   }

   private void endDislo(int position, World world) {
      List<Entity> serverList = world.field_72996_f;

      for(int x = 0; x < serverList.size(); ++x) {
         boolean flag = serverList.get(x) instanceof EntityParasiteBase;
         switch (position) {
            case 2:
               ParasiteEventEntity.disloNumber2(world);
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberTwo = false;
               }
               break;
            case 3:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberThree = false;
               }
               break;
            case 4:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberFour = false;
               }
               break;
            case 5:
               ParasiteEventEntity.disloNumber5((LivingEntity)null, world);
               break;
            case 6:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSix = false;
               }
               break;
            case 7:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSeven = false;
               }
               break;
            case 8:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberEight = false;
               }
               break;
            case 9:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberNine = false;
               }
               break;
            case 10:
            case 12:
            case 13:
            case 14:
            default:
               return;
            case 11:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberEleven = 0;
               }
               break;
            case 15:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberFifteen = 0;
                  ((EntityParasiteBase)serverList.get(x)).setDislo15(false);
               }
               break;
            case 16:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSixteen = 0;
               }
               break;
            case 17:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberSeventeen = 0;
               }
               break;
            case 18:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberEighteen = false;
               }
               break;
            case 19:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberNineteen = 0;
               }
               break;
            case 20:
               if (flag) {
                  if (serverList.get(x) instanceof EntityInhooM) {
                     ((EntityInhooM)serverList.get(x)).disloNumberTwenty = false;
                  }

                  if (serverList.get(x) instanceof EntityInhooS) {
                     ((EntityInhooS)serverList.get(x)).disloNumberTwenty = false;
                  }
               }
               break;
            case 21:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberTwentyone = false;
               }
               break;
            case 22:
               if (flag) {
                  ((EntityParasiteBase)serverList.get(x)).disloNumberTwentytwo = false;
               }
         }
      }

   }

   public void setGeneration(byte in, int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            this.dimGeneration.set(i, in);
         }
      }

      this.setDirty();
   }

   public byte getGeneration(int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            return (Byte)this.dimGeneration.get(i);
         }
      }

      this.addDim(id);
      return this.getGeneration(id);
   }

   public void setGenerationTime(int in, int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            this.dimGenerationTime.set(i, in);
         }
      }

      this.setDirty();
   }

   public int getGenerationTime(int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            return (Integer)this.dimGenerationTime.get(i);
         }
      }

      this.addDim(id);
      return this.getGenerationTime(id);
   }

   public int getGenerationNeededTime(World worldIn, int id) {
      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            int currentWT = (int)worldIn.getGameTime();
            int timer = currentWT - (Integer)this.dimGenerationTime.get(i);
            int needed = this.getGenerationNeededTime((Byte)this.dimGeneration.get(i));
            if (!this.generationPhaseNeeded((Byte)this.dimGeneration.get(i), i)) {
               needed = (int)((float)needed * SRPConfigSystems.generationPhasePenalty);
            }

            return Math.max(needed - timer, 0);
         }
      }

      return 0;
   }

   public boolean checkGeneration(int id, World worldIn) {
      boolean change = true;

      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            change = false;
            if ((Byte)this.dimGeneration.get(i) == 5) {
               return false;
            }

            int currentWT = (int)worldIn.getGameTime();
            int timer = currentWT - (Integer)this.dimGenerationTime.get(i);
            int needed = this.getGenerationNeededTime((Byte)this.dimGeneration.get(i));
            if (!this.generationPhaseNeeded((Byte)this.dimGeneration.get(i), i)) {
               needed = (int)((float)needed * SRPConfigSystems.generationPhasePenalty);
            }

            if (timer > needed) {
               byte gene = (byte)((Byte)this.dimGeneration.get(i) + 1);
               this.dimGeneration.set(i, gene);
               this.dimGenerationTime.set(i, currentWT);
            }
         }
      }

      if (change) {
         this.addDim(id);
      }

      this.setDirty();
      return true;
   }

   private boolean generationPhaseNeeded(byte gene, int id) {
      switch (gene) {
         case 0:
            for(int i = 0; i < SRPConfigSystems.generationPhases1.length; ++i) {
               if (SRPConfigSystems.generationPhases1[i] == (Byte)this.dimEPevolution.get(id)) {
                  return true;
               }
            }
            break;
         case 1:
            for(int i = 0; i < SRPConfigSystems.generationPhases2.length; ++i) {
               if (SRPConfigSystems.generationPhases2[i] == (Byte)this.dimEPevolution.get(id)) {
                  return true;
               }
            }
            break;
         case 2:
            for(int i = 0; i < SRPConfigSystems.generationPhases3.length; ++i) {
               if (SRPConfigSystems.generationPhases3[i] == (Byte)this.dimEPevolution.get(id)) {
                  return true;
               }
            }
            break;
         case 3:
            for(int i = 0; i < SRPConfigSystems.generationPhases4.length; ++i) {
               if (SRPConfigSystems.generationPhases4[i] == (Byte)this.dimEPevolution.get(id)) {
                  return true;
               }
            }
            break;
         case 4:
            for(int i = 0; i < SRPConfigSystems.generationPhases5.length; ++i) {
               if (SRPConfigSystems.generationPhases5[i] == (Byte)this.dimEPevolution.get(id)) {
                  return true;
               }
            }
      }

      return false;
   }

   private int getGenerationNeededTime(byte in) {
      double bonus = (double)1.0F;
      switch (this.choice) {
         case 0:
            bonus *= (double)0.5F;
         case 1:
         default:
            break;
         case 2:
            bonus *= (double)3.0F;
            break;
         case 3:
            bonus *= (double)10.0F;
      }

      if (bonus <= (double)0.0F) {
         bonus = (double)1.0F;
      }

      switch (in) {
         case 0:
            return (int)Math.max(1L, Math.round((double)SRPConfigSystems.generationTime1 / bonus));
         case 1:
            return (int)Math.max(1L, Math.round((double)SRPConfigSystems.generationTime2 / bonus));
         case 2:
            return (int)Math.max(1L, Math.round((double)SRPConfigSystems.generationTime3 / bonus));
         case 3:
            return (int)Math.max(1L, Math.round((double)SRPConfigSystems.generationTime4 / bonus));
         case 4:
            return (int)Math.max(1L, Math.round((double)SRPConfigSystems.generationTime5 / bonus));
         default:
            return 0;
      }
   }

   public boolean[] getGeneModi(int id) {
      boolean[] loot = new boolean[]{true};

      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            switch ((Byte)this.dimGeneration.get(i)) {
               case 0:
                  return new boolean[]{SRPConfigSystems.generationMiniDamage0, SRPConfigSystems.generationDamageCap0, SRPConfigSystems.generationLookWalls0, SRPConfigSystems.generationSprinting0, SRPConfigSystems.generationWaterLeap0, SRPConfigSystems.generationSpecialM0, SRPConfigSystems.generationAdaptation0, SRPConfigSystems.generationBlockSearch0, SRPConfigSystems.generationResidue0, SRPConfigSystems.generationOrbbox0};
               case 1:
                  return new boolean[]{SRPConfigSystems.generationMiniDamage1, SRPConfigSystems.generationDamageCap1, SRPConfigSystems.generationLookWalls1, SRPConfigSystems.generationSprinting1, SRPConfigSystems.generationWaterLeap1, SRPConfigSystems.generationSpecialM1, SRPConfigSystems.generationAdaptation1, SRPConfigSystems.generationBlockSearch1, SRPConfigSystems.generationResidue1, SRPConfigSystems.generationOrbbox1};
               case 2:
                  return new boolean[]{SRPConfigSystems.generationMiniDamage2, SRPConfigSystems.generationDamageCap2, SRPConfigSystems.generationLookWalls2, SRPConfigSystems.generationSprinting2, SRPConfigSystems.generationWaterLeap2, SRPConfigSystems.generationSpecialM2, SRPConfigSystems.generationAdaptation2, SRPConfigSystems.generationBlockSearch2, SRPConfigSystems.generationResidue2, SRPConfigSystems.generationOrbbox2};
               case 3:
                  return new boolean[]{SRPConfigSystems.generationMiniDamage3, SRPConfigSystems.generationDamageCap3, SRPConfigSystems.generationLookWalls3, SRPConfigSystems.generationSprinting3, SRPConfigSystems.generationWaterLeap3, SRPConfigSystems.generationSpecialM3, SRPConfigSystems.generationAdaptation3, SRPConfigSystems.generationBlockSearch3, SRPConfigSystems.generationResidue3, SRPConfigSystems.generationOrbbox3};
               case 4:
                  return new boolean[]{SRPConfigSystems.generationMiniDamage4, SRPConfigSystems.generationDamageCap4, SRPConfigSystems.generationLookWalls4, SRPConfigSystems.generationSprinting4, SRPConfigSystems.generationWaterLeap4, SRPConfigSystems.generationSpecialM4, SRPConfigSystems.generationAdaptation4, SRPConfigSystems.generationBlockSearch4, SRPConfigSystems.generationResidue4, SRPConfigSystems.generationOrbbox4};
               case 5:
                  return new boolean[]{SRPConfigSystems.generationMiniDamage5, SRPConfigSystems.generationDamageCap5, SRPConfigSystems.generationLookWalls5, SRPConfigSystems.generationSprinting5, SRPConfigSystems.generationWaterLeap5, SRPConfigSystems.generationSpecialM5, SRPConfigSystems.generationAdaptation5, SRPConfigSystems.generationBlockSearch5, SRPConfigSystems.generationResidue5, SRPConfigSystems.generationOrbbox5};
               default:
                  return new boolean[]{true, true, true, true, true, true, true, true, true, true};
            }
         }
      }

      return loot;
   }

   public float[] getGeneModi2(int id) {
      float[] loot = new float[]{0.0F};

      for(int i = 0; i < this.dimEPid.size(); ++i) {
         if ((Integer)this.dimEPid.get(i) == id) {
            switch ((Byte)this.dimGeneration.get(i)) {
               case 0:
                  return new float[]{SRPConfigSystems.generationPoisonHeal0, SRPConfigSystems.generationMobHealing0, SRPConfigSystems.generationAttackSpeed0};
               case 1:
                  return new float[]{SRPConfigSystems.generationPoisonHeal1, SRPConfigSystems.generationMobHealing1, SRPConfigSystems.generationAttackSpeed1};
               case 2:
                  return new float[]{SRPConfigSystems.generationPoisonHeal2, SRPConfigSystems.generationMobHealing2, SRPConfigSystems.generationAttackSpeed2};
               case 3:
                  return new float[]{SRPConfigSystems.generationPoisonHeal3, SRPConfigSystems.generationMobHealing3, SRPConfigSystems.generationAttackSpeed3};
               case 4:
                  return new float[]{SRPConfigSystems.generationPoisonHeal4, SRPConfigSystems.generationMobHealing4, SRPConfigSystems.generationAttackSpeed4};
               case 5:
                  return new float[]{SRPConfigSystems.generationPoisonHeal5, SRPConfigSystems.generationMobHealing5, SRPConfigSystems.generationAttackSpeed5};
               default:
                  return new float[]{2.5F, 3.0F, 0.5F};
            }
         }
      }

      return loot;
   }

   public int[] getDeveDimsPhases() {
      int points = 0;
      int dims = 0;

      for(int i = 0; i < this.dimEPevolution.size(); ++i) {
         if ((Byte)this.dimEPevolution.get(i) > 0) {
            points += (Byte)this.dimEPevolution.get(i);
            ++dims;
         }
      }

      return new int[]{points, dims};
   }

   public int getDeveLevel() {
      if (falseLevel != 0) {
         return falseLevel;
      } else {
         int[] check = this.getDeveDimsPhases();
         int value = check[0];
         int dims = check[1];
         if (value >= SRPConfigSystems.devePointsFour && dims >= SRPConfigSystems.deveMiniDimsFour) {
            return 4;
         } else if (value >= SRPConfigSystems.devePointsThree && dims >= SRPConfigSystems.deveMiniDimsThree) {
            return 3;
         } else if (value >= SRPConfigSystems.devePointsTwo && dims >= SRPConfigSystems.deveMiniDimsTwo) {
            return 2;
         } else {
            return value >= SRPConfigSystems.devePointsOne && dims >= SRPConfigSystems.deveMiniDimsOne ? 1 : 0;
         }
      }
   }

   public ArrayList<Integer> getColonies(String i) {
      if (i.equals("d")) {
         return this.dimEPid;
      } else if (i.equals("k")) {
         return this.dimEPtotalKills;
      } else if (i.equals("p")) {
         ArrayList<Integer> eee = new ArrayList();

         for(int b : this.dimEPevolution) {
            eee.add(b);
         }

         return eee;
      } else if (!i.equals("g")) {
         return null;
      } else {
         ArrayList<Integer> eee = new ArrayList();

         for(int b : this.dimGeneration) {
            eee.add(b);
         }

         return eee;
      }
   }
   private static final Logger SRP_LOG = LogManager.getLogger("srparasites");
   private static boolean warnedNoWorld = false;
   private int choice;
}