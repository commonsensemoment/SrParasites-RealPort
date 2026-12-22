package com.example.scapeandrunparasites.world;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockBiomeCore;
import com.example.scapeandrunparasites.block.BlockColonyCore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.DimensionSavedDataManager;
import net.minecraft.world.storage.WorldSavedData;
import org.apache.logging.log4j.Level;

public class SRPWorldData extends WorldSavedData {
    private static final String DATA_NAME = "srparasites_data";
    private ArrayList<Integer> nodeX = new ArrayList<>();
    private ArrayList<Integer> nodeY = new ArrayList<>();
    private ArrayList<Integer> nodeZ = new ArrayList<>();
    private ArrayList<Integer> nodeA = new ArrayList<>();
   private ArrayList<Byte> nodeT = new ArrayList();
   private ArrayList<Integer> originX = new ArrayList();
   private ArrayList<Integer> originY = new ArrayList();
   private ArrayList<Integer> originZ = new ArrayList();
   private ArrayList<Integer> originA = new ArrayList();
   private ArrayList<Integer> originH = new ArrayList();
    private ArrayList<Integer> colonyX = new ArrayList<>();
    private ArrayList<Integer> colonyY = new ArrayList<>();
    private ArrayList<Integer> colonyZ = new ArrayList<>();
    private ArrayList<Integer> colonyA = new ArrayList<>();
    private ArrayList<Integer> resistanceI = new ArrayList<>();
    private ArrayList<String> resistanceS = new ArrayList<>();
   private boolean dimMeteor;

   public SRPWorldData(World world) {
      super("srparasites_data");
      this.create(world);
   }

    public SRPWorldData() {
        super(DATA_NAME);
    }

    public SRPWorldData(String name) {
        super(name);
    }

   public static SRPWorldData get(World world) {
      if (world == null) {
         return null;
      } else {
         MapStorage storage = world.getPerWorldStorage();
         SRPWorldData instance = (SRPWorldData)storage.func_75742_a(SRPWorldData.class, "srparasites_data");
         if (instance == null) {
            instance = new SRPWorldData(world);
            storage.getDataStorage("srparasites_data", instance);
         } else {
            instance.updateDays(world);
         }

         return instance;
      }
   }

   private void create(World world) {
      SRPMain.logger.debug("Creating SRPWorldData for dim {}", SRPSaveData.getDimId(world));
      boolean meteorIsEnabled = Arrays.stream(SRPConfigWorld.meteorBlacklistDims).noneMatch((dim) -> dim == SRPSaveData.getDimId(world));
      this.setTriggerMet(meteorIsEnabled && (SRPWorldEntitySpawner.triggerSPAWNING || SRPConfigWorld.meteorActive));
      this.setDirty();
   }

    public void resetInstance(World world) {
        if (world instanceof ServerWorld) {
            DimensionSavedDataManager storage = ((ServerWorld) world).getDataStorage();
      world.getPerWorldStorage().getDataStorage("srparasites_data", new SRPWorldData(world));
            storage.set(instance);
        }
    }

    @Override
    public void load(CompoundNBT compound) {
        this.nodeX.clear();
        this.nodeY.clear();
        this.nodeZ.clear();
        this.nodeA.clear();
        this.colonyX.clear();
        this.colonyY.clear();
        this.colonyZ.clear();
        this.colonyA.clear();
        this.resistanceI.clear();
        this.resistanceS.clear();

      if (compound.contains("srpmeteor")) {
         this.dimMeteor = compound.getBoolean("srpmeteor");
        }

        if (compound.contains("srpnodescoordsx")) {
            ListNBT tagListX = compound.getList("srpnodescoordsx", 10);
            ListNBT tagListY = compound.getList("srpnodescoordsy", 10);
            ListNBT tagListZ = compound.getList("srpnodescoordsz", 10);
            ListNBT tagListA = compound.getList("srpnodesages", 10);
         ListNBT tagListT = compound.getList("srpnodestypes", 10);
         if (tagListX.size() == tagListY.size() && tagListX.size() == tagListZ.size() && tagListX.size() == tagListA.size() && tagListX.size() == tagListT.size()) {
                for (int i = 0; i < tagListX.size(); ++i) {
               CompoundNBT tagT = tagListT.getCompound(i);
               int type = tagT.getInt("nodet" + i);
               this.nodeT.add(i, (byte)type);
                    this.nodeX.add(i, tagListX.getCompound(i).getInt("nodex" + i));
                    this.nodeY.add(i, tagListY.getCompound(i).getInt("nodey" + i));
                    this.nodeZ.add(i, tagListZ.getCompound(i).getInt("nodez" + i));
                    this.nodeA.add(i, tagListA.getCompound(i).getInt("nodea" + i));
                }
            } else {
         }
      }

      if (compound.contains("srporiginscoordsx")) {
         ListNBT tagListX = compound.getList("srporiginscoordsx", 10);
         ListNBT tagListY = compound.getList("srporiginscoordsy", 10);
         ListNBT tagListZ = compound.getList("srporiginscoordsz", 10);
         ListNBT tagListA = compound.getList("srporiginsareas", 10);
         ListNBT tagListT = compound.getList("srporiginshealths", 10);
         if (tagListX.size() == tagListY.size() && tagListX.size() == tagListZ.size() && tagListX.size() == tagListA.size() && tagListX.size() == tagListT.size()) {
            for(int i = 0; i < tagListX.size(); ++i) {
               CompoundNBT tagX = tagListX.getCompound(i);
               int coordx = tagX.getInt("originx" + i);
               this.originX.add(i, coordx);
               CompoundNBT tagY = tagListY.getCompound(i);
               int coordy = tagY.getInt("originy" + i);
               this.originY.add(i, coordy);
               CompoundNBT tagZ = tagListZ.getCompound(i);
               int coordz = tagZ.getInt("originz" + i);
               this.originZ.add(i, coordz);
               CompoundNBT tagA = tagListA.getCompound(i);
               int age = tagA.getInt("origina" + i);
               this.originA.add(i, age);
               CompoundNBT tagT = tagListT.getCompound(i);
               int type = tagT.getInt("originh" + i);
               this.originH.add(i, type);
            }
         } else {
            SRPMain.logger.log(Level.ERROR, "Problem while reading origins coords");
                SRPMain.LOGGER.error("Problem while reading nodes coords");
            }
        }

        if (compound.contains("srpcoloniescoordsx")) {
            ListNBT tagListX = compound.getList("srpcoloniescoordsx", 10);
            ListNBT tagListY = compound.getList("srpcoloniescoordsy", 10);
            ListNBT tagListZ = compound.getList("srpcoloniescoordsz", 10);
            ListNBT tagListA = compound.getList("srpcoloniesages", 10);
            if (tagListX.size() == tagListY.size() && tagListX.size() == tagListZ.size() && tagListX.size() == tagListA.size()) {
                for (int i = 0; i < tagListX.size(); ++i) {
                    this.colonyX.add(i, tagListX.getCompound(i).getInt("colonyx" + i));
                    this.colonyY.add(i, tagListY.getCompound(i).getInt("colonyy" + i));
                    this.colonyZ.add(i, tagListZ.getCompound(i).getInt("colonyz" + i));
                    this.colonyA.add(i, tagListA.getCompound(i).getInt("colonya" + i));
                }
            } else {
                SRPMain.LOGGER.error("Problem while reading colonies coords");
            }
        }

        if (compound.contains("srpcolonyresistances")) {
            ListNBT tagListX = compound.getList("srpcolonyresistancei", 10);
            ListNBT tagListY = compound.getList("srpcolonyresistances", 10);
            if (tagListX.size() != tagListY.size()) {
                SRPMain.LOGGER.error("Problem while reading resistance");
            } else {
                for (int i = 0; i < tagListX.size(); ++i) {
                    this.resistanceI.add(i, tagListX.getCompound(i).getInt("resistance" + i));
                    this.resistanceS.add(i, tagListY.getCompound(i).getString("resistance" + i));
                }
            }
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT compound) {
      compound.putString("srpversion", "1.10.9");
      compound.putBoolean("srpmeteor", this.dimMeteor);
      if (this.nodeX.size() == this.nodeY.size() && this.nodeX.size() == this.nodeZ.size() && this.nodeX.size() == this.nodeA.size() && this.nodeX.size() == this.nodeT.size()) {
            ListNBT tagListX = new ListNBT();
            ListNBT tagListY = new ListNBT();
            ListNBT tagListZ = new ListNBT();
            ListNBT tagListA = new ListNBT();
         ListNBT tagListT = new ListNBT();

            for (int i = 0; i < this.nodeX.size(); ++i) {
            int type = (Byte)this.nodeT.get(i);
                CompoundNBT tagX = new CompoundNBT();
                tagX.putInt("nodex" + i, this.nodeX.get(i));
                tagListX.add(tagX);

                CompoundNBT tagY = new CompoundNBT();
                tagY.putInt("nodey" + i, this.nodeY.get(i));
                tagListY.add(tagY);

                CompoundNBT tagZ = new CompoundNBT();
                tagZ.putInt("nodez" + i, this.nodeZ.get(i));
                tagListZ.add(tagZ);

                CompoundNBT tagA = new CompoundNBT();
                tagA.putInt("nodea" + i, this.nodeA.get(i));
                tagListA.add(tagA);
            CompoundNBT tagT = new CompoundNBT();
            tagT.putInt("nodet" + i, type);
            tagListT.add(tagT);
            }

            compound.put("srpnodescoordsx", tagListX);
            compound.put("srpnodescoordsy", tagListY);
            compound.put("srpnodescoordsz", tagListZ);
            compound.put("srpnodesages", tagListA);
         compound.put("srpnodestypes", tagListT);
        } else {
      }

      if (this.originX.size() == this.originY.size() && this.originX.size() == this.originZ.size() && this.originX.size() == this.originA.size() && this.originX.size() == this.originH.size()) {
         ListNBT tagListX = new ListNBT();
         ListNBT tagListY = new ListNBT();
         ListNBT tagListZ = new ListNBT();
         ListNBT tagListA = new ListNBT();
         ListNBT tagListT = new ListNBT();

         for(int i = 0; i < this.originX.size(); ++i) {
            int coordx = (Integer)this.originX.get(i);
            int coordy = (Integer)this.originY.get(i);
            int coordz = (Integer)this.originZ.get(i);
            int age = (Integer)this.originA.get(i);
            int type = (Integer)this.originH.get(i);
            CompoundNBT tagX = new CompoundNBT();
            tagX.putInt("originx" + i, coordx);
            tagListX.add(tagX);
            CompoundNBT tagY = new CompoundNBT();
            tagY.putInt("originy" + i, coordy);
            tagListY.add(tagY);
            CompoundNBT tagZ = new CompoundNBT();
            tagZ.putInt("originz" + i, coordz);
            tagListZ.add(tagZ);
            CompoundNBT tagA = new CompoundNBT();
            tagA.putInt("origina" + i, age);
            tagListA.add(tagA);
            CompoundNBT tagT = new CompoundNBT();
            tagT.putInt("originh" + i, type);
            tagListT.add(tagT);
         }

         compound.put("srporiginscoordsx", tagListX);
         compound.put("srporiginscoordsy", tagListY);
         compound.put("srporiginscoordsz", tagListZ);
         compound.put("srporiginsareas", tagListA);
         compound.put("srporiginshealths", tagListT);
      } else {
         SRPMain.logger.log(Level.ERROR, "Problem while writing origins coords");
            SRPMain.LOGGER.error("Problem while writing nodes coords");
        }

        if (this.colonyX.size() == this.colonyY.size() && this.colonyX.size() == this.colonyZ.size() && this.colonyX.size() == this.colonyA.size()) {
            ListNBT tagListX = new ListNBT();
            ListNBT tagListY = new ListNBT();
            ListNBT tagListZ = new ListNBT();
            ListNBT tagListA = new ListNBT();

            for (int i = 0; i < this.colonyX.size(); ++i) {
                CompoundNBT tagX = new CompoundNBT();
                tagX.putInt("colonyx" + i, this.colonyX.get(i));
                tagListX.add(tagX);

                CompoundNBT tagY = new CompoundNBT();
                tagY.putInt("colonyy" + i, this.colonyY.get(i));
                tagListY.add(tagY);

                CompoundNBT tagZ = new CompoundNBT();
                tagZ.putInt("colonyz" + i, this.colonyZ.get(i));
                tagListZ.add(tagZ);

                CompoundNBT tagA = new CompoundNBT();
                tagA.putInt("colonya" + i, this.colonyA.get(i));
                tagListA.add(tagA);
            }

            compound.put("srpcoloniescoordsx", tagListX);
            compound.put("srpcoloniescoordsy", tagListY);
            compound.put("srpcoloniescoordsz", tagListZ);
            compound.put("srpcoloniesages", tagListA);
        } else {
            SRPMain.LOGGER.error("Problem while writing colonies coords");
        }

        if (this.resistanceI.size() != this.resistanceS.size()) {
            SRPMain.LOGGER.error("Problem while writing resistance");
        } else {
            ListNBT tagListX = new ListNBT();
            ListNBT tagListY = new ListNBT();

            for (int i = 0; i < this.resistanceI.size(); ++i) {
                CompoundNBT tagX = new CompoundNBT();
                tagX.putInt("resistance" + i, this.resistanceI.get(i));
                tagListX.add(tagX);

                CompoundNBT tagY = new CompoundNBT();
                tagY.putString("resistance" + i, this.resistanceS.get(i));
                tagListY.add(tagY);
            }

            compound.put("srpcolonyresistancei", tagListX);
            compound.put("srpcolonyresistances", tagListY);
        }

        return compound;
    }

   public void setTriggerMet(boolean in) {
      this.dimMeteor = in;
   }

   public boolean getTriggerMet() {
      return this.dimMeteor;
   }

   private long getDistanceSQ(double rootx, double rooty, double rootz, double standingx, double standingy, double standingz) {
      double d0 = rootx - standingx;
      double d1 = rooty - standingy;
      double d2 = rootz - standingz;
      return (long)(d0 * d0 + d1 * d1 + d2 * d2);
   }

   public void clearOriginList() {
      this.originX = new ArrayList();
      this.originY = new ArrayList();
      this.originZ = new ArrayList();
      this.originA = new ArrayList();
      this.originH = new ArrayList();
      this.setDirty();
   }

   public ArrayList<Integer> getorigins(String i) {
      if (i.equals("x")) {
         return this.originX;
      } else if (i.equals("y")) {
         return this.originY;
      } else if (i.equals("z")) {
         return this.originZ;
      } else if (i.equals("a")) {
         return this.originA;
      } else {
         return i.equals("h") ? this.originH : null;
      }
   }

   public int setOrigin(World world, int x, int y, int z, int heatlh, int radius) {
      if (!this.canOriginBeMade(new BlockPos(x, y, z))) {
         return 6;
      } else {
         SRPSaveData data = SRPSaveData.get(world);
         if (this.originX.size() >= this.getOriginCap(world, data)) {
            return 7;
         } else {
            int canAdd = 1;

            for(int i = 0; i < this.originX.size(); ++i) {
               if ((Integer)this.originX.get(i) == x && (Integer)this.originY.get(i) == y && (Integer)this.originZ.get(i) == z) {
                  canAdd = 10;
               }
            }

            if (canAdd == 1) {
               this.originX.add(x);
               this.originY.add(y);
               this.originZ.add(z);
               this.originA.add(radius);
               this.originH.add(heatlh);
               this.setDirty();
               this.setEIVHealthToData(world, data);
            }

            if (data.getEvolutionPhase(SRPSaveData.getDimId(world)) == -1) {
               canAdd = 2;
            }

            return canAdd;
         }
      }
   }

   private int getOriginCap(World in, SRPSaveData data) {
      if (!SRPConfigSystems.useEvolution) {
         return SRPConfigWorld.originCap;
      } else {
         switch (data.getEvolutionPhase(SRPSaveData.getDimId(in))) {
            case -1:
               return SRPConfigSystems.phaseOriginMinusOne;
            case 0:
               return SRPConfigSystems.phaseOriginZero;
            case 1:
               return SRPConfigSystems.phaseOriginOne;
            case 2:
               return SRPConfigSystems.phaseOriginTwo;
            case 3:
               return SRPConfigSystems.phaseOriginThree;
            case 4:
               return SRPConfigSystems.phaseOriginFour;
            case 5:
               return SRPConfigSystems.phaseOriginFive;
            case 6:
               return SRPConfigSystems.phaseOriginSix;
            case 7:
               return SRPConfigSystems.phaseOriginSeven;
            case 8:
               return SRPConfigSystems.phaseOriginEight;
            case 9:
               return SRPConfigSystems.phaseOriginNine;
            case 10:
               return SRPConfigSystems.phaseOriginTen;
            default:
               return 0;
         }
      }
   }

   public boolean canOriginBeMade(BlockPos pos) {
      int distance = SRPConfigWorld.originMinimumDistance * SRPConfigWorld.originMinimumDistance;

      for(int i = 0; i < this.originX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.originX.get(i), (double)(Integer)this.originY.get(i), (double)(Integer)this.originZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         if (distanceSQ <= (double)distance) {
            return false;
         }
      }

      return true;
   }

   public boolean removeOrigin(int x, int y, int z, World worldIn) {
      for(int i = 0; i < this.originX.size(); ++i) {
         if ((Integer)this.originX.get(i) == x && (Integer)this.originY.get(i) == y && (Integer)this.originZ.get(i) == z) {
            this.originX.remove(i);
            this.originY.remove(i);
            this.originZ.remove(i);
            this.originA.remove(i);
            this.originH.remove(i);
            this.setDirty();
            this.setEIVHealthToData(worldIn, SRPSaveData.get(worldIn));
            return true;
         }
      }

      return false;
   }

   public int nearestInfectionValue(BlockPos pos, boolean health) {
      int heart = this.nearestInfectionIndex(pos);
      if (heart > -1) {
         return health ? (Integer)this.originH.get(heart) : (Integer)this.originA.get(heart);
      } else {
         return heart;
      }
   }

   public int nearestInfectionValueArea(BlockPos pos, boolean health) {
      int heart = this.nearestInfectionPositionIndex(true, pos);
      if (heart > -1) {
         return health ? (Integer)this.originH.get(heart) : (Integer)this.originA.get(heart);
      } else {
         return heart;
      }
   }

   public BlockPos nearestInfectionPosition(Boolean outside, BlockPos pos) {
      BlockPos heart = null;
      double distance = (double)-1.0F;

      for(int i = 0; i < this.originX.size(); ++i) {
         long distanceSQ = this.getDistanceSQ((double)(Integer)this.originX.get(i), (double)(Integer)this.originY.get(i), (double)(Integer)this.originZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         long ageDistance = (long)(Integer)this.originA.get(i);
         ageDistance *= ageDistance;
         if (distanceSQ <= ageDistance || outside && distance == (double)-1.0F) {
            if (distance == (double)-1.0F) {
               heart = new BlockPos((Integer)this.originX.get(i), (Integer)this.originY.get(i), (Integer)this.originZ.get(i));
               distance = (double)distanceSQ;
            } else if (distance <= (double)distanceSQ) {
               heart = new BlockPos((Integer)this.originX.get(i), (Integer)this.originY.get(i), (Integer)this.originZ.get(i));
               distance = (double)distanceSQ;
            }
         }
      }

      return heart;
   }

   public int nearestInfectionPositionIndex(Boolean outside, BlockPos pos) {
      int heart = -1;
      double distance = (double)-1.0F;

      for(int i = 0; i < this.originX.size(); ++i) {
         long distanceSQ = this.getDistanceSQ((double)(Integer)this.originX.get(i), (double)(Integer)this.originY.get(i), (double)(Integer)this.originZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         long ageDistance = (long)(Integer)this.originA.get(i);
         ageDistance *= ageDistance;
         if (distanceSQ <= ageDistance || outside && distance == (double)-1.0F) {
            if (distance == (double)-1.0F) {
               heart = i;
               distance = (double)distanceSQ;
            } else if (distance <= (double)distanceSQ) {
               heart = i;
               distance = (double)distanceSQ;
            }
         }
      }

      return heart;
   }

   public int nearestInfectionIndex(BlockPos pos) {
      int heart = -1;
      double distance = (double)-1.0F;

      for(int i = 0; i < this.originX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.originX.get(i), (double)(Integer)this.originY.get(i), (double)(Integer)this.originZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         int ageDistance = (Integer)this.originA.get(i);
         ageDistance *= ageDistance;
         if (distanceSQ <= (double)ageDistance) {
            if (distance == (double)-1.0F) {
               heart = i;
               distance = distanceSQ;
            } else if (distance <= distanceSQ) {
               heart = i;
               distance = distanceSQ;
            }
         }
      }

      return heart;
   }

   public void updateOriginValues(World world, int updates, SRPSaveData data) {
      int dim = SRPSaveData.getDimId(world);

      for(int phase = data.getEvolutionPhase(dim); updates > 0; --updates) {
         for(int i = 0; i < this.originA.size(); ++i) {
            int size = (Integer)this.originA.get(i);
            int health = (Integer)this.originH.get(i);
            size = (int)((double)size + (double)size * (SRPConfigWorld.originDailySize + getPhaseSize(phase)));
            health = (int)((double)health + (double)size * (SRPConfigWorld.originDailyHealth + getPhaseHealth(phase)));
            this.originA.set(i, Math.min(size, SRPConfigWorld.originRadiusCap));
            this.originH.set(i, Math.min(health, SRPConfigWorld.originHealthCap));
         }
      }

      this.setDirty();
      this.setEIVHealthToData(world, data);
   }

   public void setEIVHealthToData(World in, SRPSaveData data) {
      int health = 0;
      int area = 0;

      for(int i = 0; i < this.originH.size(); ++i) {
         health += (Integer)this.originH.get(i);
         area += (Integer)this.originA.get(i);
      }

      data.setEIVHealthArea(SRPSaveData.getDimId(in), health, area);
   }

   public static double getPhaseSize(int in) {
      switch (in) {
         case 1:
            return SRPConfigSystems.phaseOriginBonusSizeOne;
         case 2:
            return SRPConfigSystems.phaseOriginBonusSizeTwo;
         case 3:
            return SRPConfigSystems.phaseOriginBonusSizeThree;
         case 4:
            return SRPConfigSystems.phaseOriginBonusSizeFour;
         case 5:
            return SRPConfigSystems.phaseOriginBonusSizeFive;
         case 6:
            return SRPConfigSystems.phaseOriginBonusSizeSix;
         case 7:
            return SRPConfigSystems.phaseOriginBonusSizeSeven;
         case 8:
            return SRPConfigSystems.phaseOriginBonusSizeEight;
         case 9:
            return SRPConfigSystems.phaseOriginBonusSizeNine;
         case 10:
            return SRPConfigSystems.phaseOriginBonusSizeTen;
         default:
            return (double)0.0F;
      }
   }

   public static double getPhaseHealth(int in) {
      switch (in) {
         case 1:
            return SRPConfigSystems.phaseOriginBonusHealthOne;
         case 2:
            return SRPConfigSystems.phaseOriginBonusHealthTwo;
         case 3:
            return SRPConfigSystems.phaseOriginBonusHealthThree;
         case 4:
            return SRPConfigSystems.phaseOriginBonusHealthFour;
         case 5:
            return SRPConfigSystems.phaseOriginBonusHealthFive;
         case 6:
            return SRPConfigSystems.phaseOriginBonusHealthSix;
         case 7:
            return SRPConfigSystems.phaseOriginBonusHealthSeven;
         case 8:
            return SRPConfigSystems.phaseOriginBonusHealthEight;
         case 9:
            return SRPConfigSystems.phaseOriginBonusHealthNine;
         case 10:
            return SRPConfigSystems.phaseOriginBonusHealthTen;
         default:
            return (double)0.0F;
      }
   }

   public boolean setOriginHealth(World worldIn, BlockPos pos, int amount, boolean plus) {
      int healthID = -1;
      double distance = (double)-1.0F;

      for(int i = 0; i < this.originX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.originX.get(i), (double)(Integer)this.originY.get(i), (double)(Integer)this.originZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         int ageDistance = (Integer)this.originA.get(i);
         ageDistance *= ageDistance;
         if (distanceSQ <= (double)ageDistance) {
            if (distance == (double)-1.0F) {
               healthID = i;
               distance = distanceSQ;
            } else if (distance <= distanceSQ) {
               healthID = i;
               distance = distanceSQ;
            }
         }
      }

      if (healthID != -1) {
         SRPSaveData data = SRPSaveData.get(worldIn);
         if (plus) {
            if (data.getEvolutionPhase(SRPSaveData.getDimId(worldIn)) == -1 && amount > 0) {
               amount = (int)((double)amount * SRPConfigSystems.phaseOriginMinusOnePenalty);
            }

            int current = (Integer)this.originH.get(healthID) + amount;
            if (current <= 0) {
               this.originX.remove(healthID);
               this.originY.remove(healthID);
               this.originZ.remove(healthID);
               this.originA.remove(healthID);
               this.originH.remove(healthID);
            } else {
               this.originH.set(healthID, current);
            }
         } else if (amount <= 0) {
            this.originX.remove(healthID);
            this.originY.remove(healthID);
            this.originZ.remove(healthID);
            this.originA.remove(healthID);
            this.originH.remove(healthID);
         } else {
            this.originH.set(healthID, amount);
         }

         this.setDirty();
         this.setEIVHealthToData(worldIn, data);
         return true;
      } else {
         return false;
      }
   }

   public void clearNodeList() {
      this.nodeX = new ArrayList();
      this.nodeY = new ArrayList();
      this.nodeZ = new ArrayList();
      this.nodeA = new ArrayList();
      this.nodeT = new ArrayList();
      this.setDirty();
   }

   public ArrayList<Integer> getNodes(String i) {
      if (i.equals("x")) {
         return this.nodeX;
      } else if (i.equals("y")) {
         return this.nodeY;
      } else if (i.equals("z")) {
         return this.nodeZ;
      } else if (i.equals("a")) {
         return this.nodeA;
      } else if (!i.equals("t")) {
         return null;
      } else {
         ArrayList<Integer> eee = new ArrayList();

         for(int b : this.nodeT) {
            eee.add(b);
         }

         return eee;
      }
   }

   public int setNode(int x, int y, int z, int type) {
      if (!this.canNodeBeMade(new BlockPos(x, y, z))) {
         return 8;
      } else if (this.nodeX.size() >= SRPConfigWorld.maximumNumberNodes) {
         return 9;
      } else {
         int canAdd = 1;

         for(int i = 0; i < this.nodeX.size(); ++i) {
            if ((Integer)this.nodeX.get(i) == x && (Integer)this.nodeY.get(i) == y && (Integer)this.nodeZ.get(i) == z) {
               if ((Integer)this.nodeA.get(i) != 1) {
                  this.removeNode(x, y, z);
                  this.setNode(x, y, z, type);
               }

               canAdd = 10;
            }
         }

         if (canAdd == 1) {
            this.nodeX.add(x);
            this.nodeY.add(y);
            this.nodeZ.add(z);
            this.nodeA.add(1);
            this.nodeT.add((byte)type);
            this.setDirty();
         }

         return canAdd;
      }
   }
    public int setNode(int x, int y, int z) {
        if (!this.canNodeBeMade(new BlockPos(x, y, z))) {
            return 8;
        }
        if (this.nodeX.size() >= SRPConfigWorld.maximumNumberNodes) {
            return 9;
        }
        int canAdd = 1;
        for (int i = 0; i < this.nodeX.size(); ++i) {
            if (this.nodeX.get(i) == x && this.nodeY.get(i) == y && this.nodeZ.get(i) == z) {
                if (this.nodeA.get(i) != 1) {
                    this.removeNode(x, y, z);
                    this.setNode(x, y, z);
                }
                canAdd = 10;
            }
        }
        if (canAdd == 1) {
            this.nodeX.add(x);
            this.nodeY.add(y);
            this.nodeZ.add(z);
            this.nodeA.add(1);
            this.setDirty();
        }
        return canAdd;
    }
    public boolean canNodeBeMade(BlockPos pos) {
        int distance = SRPConfigWorld.minimumDistanceBetweenNodes * SRPConfigWorld.minimumDistanceBetweenNodes;
        for (int i = 0; i < this.nodeX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.nodeX.get(i), (double)(Integer)this.nodeY.get(i), (double)(Integer)this.nodeZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
            if (distanceSQ <= (double) distance) {
                return false;
            }
        }
        return true;
    }
    public boolean removeNode(int x, int y, int z) {
        for (int i = 0; i < this.nodeX.size(); ++i) {
            if (this.nodeX.get(i) == x && this.nodeY.get(i) == y && this.nodeZ.get(i) == z) {
                this.nodeX.remove(i);
                this.nodeY.remove(i);
                this.nodeZ.remove(i);
                this.nodeA.remove(i);
            this.nodeT.remove(i);
                this.setDirty();
                return true;
            }
        }
        return false;
    }
    public int isInRangeOfHeart(BlockPos pos, double distance) {
        ++distance;
        for (int i = 0; i < this.nodeX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.nodeX.get(i), (double)(Integer)this.nodeY.get(i), (double)(Integer)this.nodeZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
            if (distance * distance > distanceSQ) {
                return (int) distanceSQ;
            }
        }
        return -1;
    }
    public int nearestHeartAge(BlockPos pos, boolean spread, int currentDay) {
        int heart = -1;
        double distance = -1.0D;
        for (int i = 0; i < this.nodeX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.nodeX.get(i), (double)(Integer)this.nodeY.get(i), (double)(Integer)this.nodeZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         int ageDistance = this.convertDayToAgeNode((Integer)this.nodeA.get(i));
            ageDistance = spread ? this.getDistanceSpreadByAge(ageDistance, true) : this.getDistanceEffectByAge(ageDistance, true);
            if (distanceSQ <= (double) ageDistance) {
                if (distance == -1.0D || distance <= distanceSQ) {
                    heart = ageDistance;
                    distance = distanceSQ;
                }
            }
        }
        return heart;
    }

   public int nearestHeartType(BlockPos pos, boolean spread, int currentDay) {
      int type = -1;
      double distance = (double)-1.0F;

      for(int i = 0; i < this.nodeX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.nodeX.get(i), (double)(Integer)this.nodeY.get(i), (double)(Integer)this.nodeZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         int ageDistance = this.convertDayToAgeNode((Integer)this.nodeA.get(i));
         if (spread) {
            ageDistance = this.getDistanceSpreadByAge(ageDistance, true);
         } else {
            ageDistance = this.getDistanceEffectByAge(ageDistance, true);
         }

         if (distanceSQ <= (double)ageDistance) {
            if (distance == (double)-1.0F) {
               type = (Byte)this.nodeT.get(i);
               distance = distanceSQ;
            } else if (distance <= distanceSQ) {
               type = (Byte)this.nodeT.get(i);
               distance = distanceSQ;
            }
         }
      }

      return type;
   }
    public BlockPos nearestHeartAgePosition(BlockPos pos, int currentDay) {
        BlockPos heart = null;
        double distance = -1.0D;
        for (int i = 0; i < this.nodeX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.nodeX.get(i), (double)(Integer)this.nodeY.get(i), (double)(Integer)this.nodeZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
         int ageDistance = this.convertDayToAgeNode((Integer)this.nodeA.get(i));
            ageDistance = this.getDistanceEffectByAge(ageDistance, true);
            if (distanceSQ <= (double) ageDistance) {
                if (distance == -1.0D || distance <= distanceSQ) {
                    heart = new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
                    distance = distanceSQ;
                }
            }
        }
        return heart;
    }

   private int convertDayToAgeNode(int nodeBirthday) {
      if (nodeBirthday >= SRPConfigWorld.timeNeedeToNodeThree) {
         return 3;
      } else {
         return nodeBirthday >= SRPConfigWorld.timeNeedeToNodeTwo ? 2 : 1;
      }
   }
    private int convertDayToAgeNode(int currentDay, int nodeBirthday) {
        if (nodeBirthday >= SRPConfigWorld.timeNeedeToNodeThree) return 3;
        return nodeBirthday >= SRPConfigWorld.timeNeedeToNodeTwo ? 2 : 1;
    }
    public int getDistanceSpreadByAge(int age, boolean sq) {
        switch (age) {
            case 1: return sq ? SRPConfigWorld.nodeRangeSpreadOne * SRPConfigWorld.nodeRangeSpreadOne : SRPConfigWorld.nodeRangeSpreadOne;
            case 2: return sq ? SRPConfigWorld.nodeRangeSpreadTwo * SRPConfigWorld.nodeRangeSpreadTwo : SRPConfigWorld.nodeRangeSpreadTwo;
            case 3: return sq ? SRPConfigWorld.nodeRangeSpreadThree * SRPConfigWorld.nodeRangeSpreadThree : SRPConfigWorld.nodeRangeSpreadThree;
            default: return -1;
        }
    }
    public int getDistanceEffectByAge(int age, boolean sq) {
        switch (age) {
            case 1: return sq ? SRPConfigWorld.nodeRangeEffectsOne * SRPConfigWorld.nodeRangeEffectsOne : SRPConfigWorld.nodeRangeEffectsOne;
            case 2: return sq ? SRPConfigWorld.nodeRangeEffectsTwo * SRPConfigWorld.nodeRangeEffectsTwo : SRPConfigWorld.nodeRangeEffectsTwo;
            case 3: return sq ? SRPConfigWorld.nodeRangeEffectsThree * SRPConfigWorld.nodeRangeEffectsThree : SRPConfigWorld.nodeRangeEffectsThree;
            default: return -1;
        }
    }
    public void checkHeartExistance(World worldIn) {
      for(int i = this.nodeX.size() - 1; i >= 0; --i) {
            BlockPos pos = new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
            if (worldIn.isAreaLoaded(pos, 3)) {
            BlockState state = worldIn.getBlockState(pos);
            if (state.getBlock() != SRPBlocks.BiomeHeart.get() || !state.getProperties().contains(BlockBiomeCore.ACTIVE) || (Integer)state.getValue(BlockBiomeCore.ACTIVE) <= 0) {
               this.nodeX.remove(i);
               this.nodeY.remove(i);
               this.nodeZ.remove(i);
               this.nodeA.remove(i);
               this.nodeT.remove(i);
               this.setDirty();
                }
            }
        }
    }
    public int getHeartPocition(BlockPos pos, int currentDay) {
        for (int i = 0; i < this.nodeX.size(); ++i) {
            if (this.nodeX.get(i) == pos.getX() && this.nodeY.get(i) == pos.getY() && this.nodeZ.get(i) == pos.getZ()) {
            return this.convertDayToAgeNode((Integer)this.nodeA.get(i));
            }
        }
        return -1;
    }
    public int totalNodePoints(int currentDay) {
        int points = 0;
        for (int i = 0; i < this.nodeX.size(); ++i) {
         int age = this.convertDayToAgeNode((Integer)this.nodeA.get(i));
        }
        return points;
    }
    public void clearColonyList() {
        this.colonyX = new ArrayList<>();
        this.colonyY = new ArrayList<>();
        this.colonyZ = new ArrayList<>();
        this.colonyA = new ArrayList<>();
        this.setDirty();
    }
    public ArrayList getColonies(String i) {
        if (i.equals("x")) return this.colonyX;
        if (i.equals("y")) return this.colonyY;
        if (i.equals("z")) return this.colonyZ;
        if (i.equals("a")) return this.colonyA;
        return null;
    }
    public int setColony(int x, int y, int z) {
        if (!this.canColonyBeMade(new BlockPos(x, y, z))) return 6;
        if (this.colonyX.size() >= SRPConfigWorld.maximumNumberColonies) return 7;
        int canAdd = 1;
        for (int i = 0; i < this.colonyX.size(); ++i) {
            if (this.colonyX.get(i) == x && this.colonyY.get(i) == y && this.colonyZ.get(i) == z) {
                if (this.colonyA.get(i) != 1) {
                    this.removeColony(x, y, z);
                    this.setColony(x, y, z);
                }
                canAdd = 10;
            }
        }
        if (canAdd == 1) {
            this.colonyX.add(x);
            this.colonyY.add(y);
            this.colonyZ.add(z);
            this.colonyA.add(1);
            this.setDirty();
        }
        return canAdd;
    }
    public boolean canColonyBeMade(BlockPos pos) {
        int distance = SRPConfigWorld.minimumDistanceBetweenColonies * SRPConfigWorld.minimumDistanceBetweenColonies;
        for (int i = 0; i < this.colonyX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.colonyX.get(i), (double)(Integer)this.colonyY.get(i), (double)(Integer)this.colonyZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
            if (distanceSQ <= (double) distance) {
                return false;
            }
        }
        return true;
    }
    public boolean removeColony(int x, int y, int z) {
        for (int i = 0; i < this.colonyX.size(); ++i) {
            if (this.colonyX.get(i) == x && this.colonyY.get(i) == y && this.colonyZ.get(i) == z) {
                this.colonyX.remove(i);
                this.colonyY.remove(i);
                this.colonyZ.remove(i);
                this.colonyA.remove(i);
                this.setDirty();
                return true;
            }
        }
        return false;
    }
    public BlockPos nearestColonyPosition(BlockPos pos, boolean effect) {
        BlockPos posColony = null;
        double distance = -1.0D;
        for (int i = 0; i < this.colonyX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.colonyX.get(i), (double)(Integer)this.colonyY.get(i), (double)(Integer)this.colonyZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
            int ageDistance = this.convertDayToPointsColony(this.colonyA.get(i));
            ageDistance = this.getColonyDistanceSpreadByPoints(ageDistance, true, effect);
            if (distanceSQ <= (double) ageDistance) {
                if (distance == -1.0D || distance <= distanceSQ) {
                    posColony = new BlockPos(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
                    distance = distanceSQ;
                }
            }
        }
        return posColony;
    }
    private int convertDayToPointsColony(int nodeBirthday) {
        return Math.min(nodeBirthday, SRPConfigWorld.colonyPointCap);
    }
    public int colonunumber() {
        return this.colonyA.size();
    }
    public int getColonyDistanceSpreadByPoints(int points, boolean sq, boolean effect) {
        if (effect) {
            int baseRange = SRPConfigWorld.colonyBaseEffectRadiusValue;
            int a = points / SRPConfigWorld.colonySpreadEffectPoint;
            int b = a * SRPConfigWorld.colonySpreadEffectValue + baseRange;
            return sq ? b * b : b;
        } else {
            int baseRange = SRPConfigWorld.colonyBaseRadiusValue;
            int a = points / SRPConfigWorld.colonySpreadPoint;
            int b = a * SRPConfigWorld.colonySpreadValue + baseRange;
            return sq ? b * b : b;
        }
    }
    public int getColonyDistanceSpreadByPosition(BlockPos pos, boolean sq) {
        for (int i = 0; i < this.colonyX.size(); ++i) {
            if (this.colonyX.get(i) == pos.getX() && this.colonyY.get(i) == pos.getY() && this.colonyZ.get(i) == pos.getZ()) {
                int ageDistance = this.convertDayToPointsColony(this.colonyA.get(i));
                return this.getColonyDistanceSpreadByPoints(ageDistance, sq, false);
            }
        }
        return 0;
    }
    public BlockPos isInRangeOfColony(BlockPos pos, double distance) {
        ++distance;
        for (int i = 0; i < this.nodeX.size(); ++i) {
         double distanceSQ = (double)this.getDistanceSQ((double)(Integer)this.nodeX.get(i), (double)(Integer)this.nodeY.get(i), (double)(Integer)this.nodeZ.get(i), (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
            if (distance * distance > distanceSQ) {
                return new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
            }
        }
        return null;
    }
    public int totalColonyPoints(int currentDay) {
        int points = 0;
        for (int i = 0; i < this.colonyX.size(); ++i) {
            points += this.convertDayToPointsColony(this.colonyA.get(i));
        }
        return Math.min(points, SRPConfigWorld.colonyTotalPointCap);
    }
    public void checkColonyExistance(World worldIn) {
      for(int i = this.colonyX.size() - 1; i >= 0; --i) {
            BlockPos pos = new BlockPos(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
            if (worldIn.isAreaLoaded(pos, 3)) {
            BlockState state = worldIn.getBlockState(pos);
            if (state.getBlock() != SRPBlocks.ColonyHeart.get() && state.getBlock() != SRPBlocks.ColonyOutpost.get() || !state.getProperties().contains(BlockColonyCore.ACTIVE) || (Integer)state.getValue(BlockColonyCore.ACTIVE) <= 0) {
               this.colonyX.remove(i);
               this.colonyY.remove(i);
               this.colonyZ.remove(i);
               this.colonyA.remove(i);
               this.setDirty();
                }
            }
        }
    }
    public void addGlobalResistance(String damage) {
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (this.resistanceS.get(i).equals(damage)) {
                this.resistanceI.set(i, this.resistanceI.get(i) + 1);
                this.setDirty();
                return;
            }
        }
        this.resistanceS.add(damage);
        this.resistanceI.add(1);
        this.setDirty();
    }
    public String getMostCommonDamageS() {
        String atm = null;
        int times = 0;
        for (int i = 0; i < this.resistanceI.size(); ++i) {
            if (this.resistanceI.get(i) > times) {
                times = this.resistanceI.get(i);
                atm = this.resistanceS.get(i);
            }
        }
        return atm;
    }
    public int getMostCommonDamageI() {
        int times = 0;
        for (int val : this.resistanceI) {
            if (val > times) {
                times = val;
            }
        }
        return times;
    }
    public void resetGlobalAdaptation() {
        this.resistanceI = new ArrayList<>();
        this.resistanceS = new ArrayList<>();
        this.setDirty();
    }
    public ArrayList getAdaptationS() {
        return this.resistanceS;
    }
    public ArrayList getAdaptationI() {
        return this.resistanceI;
    }

   public void updateDays(World world) {
      SRPSaveData data = SRPSaveData.get(world);
      int count = data.getUpdateNumber(SRPSaveData.getDimId(world));
      if (count != 0) {
         for(int i = 0; i < this.nodeA.size(); ++i) {
            int atm = (Integer)this.nodeA.get(i) + count;
            this.nodeA.set(i, atm);
         }

         for(int i = 0; i < this.colonyA.size(); ++i) {
            int atm = (Integer)this.colonyA.get(i) + count;
            this.colonyA.set(i, atm);
         }

         this.setDirty();
         this.updateOriginValues(world, count, data);
      }
   }
}