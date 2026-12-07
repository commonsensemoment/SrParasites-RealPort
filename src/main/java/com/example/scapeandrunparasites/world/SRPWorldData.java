package com.example.scapeandrunparasites.world;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.ArrayList;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.DimensionSavedDataManager;
import net.minecraft.world.storage.WorldSavedData;

public class SRPWorldData extends WorldSavedData {
    private static final String DATA_NAME = "srparasites_data";
    private static SRPWorldData instance;
    private int currentVenkrol;
    private ArrayList<Integer> nodeX = new ArrayList<>();
    private ArrayList<Integer> nodeY = new ArrayList<>();
    private ArrayList<Integer> nodeZ = new ArrayList<>();
    private ArrayList<Integer> nodeA = new ArrayList<>();
    private ArrayList<Integer> colonyX = new ArrayList<>();
    private ArrayList<Integer> colonyY = new ArrayList<>();
    private ArrayList<Integer> colonyZ = new ArrayList<>();
    private ArrayList<Integer> colonyA = new ArrayList<>();
    private ArrayList<Integer> resistanceI = new ArrayList<>();
    private ArrayList<String> resistanceS = new ArrayList<>();

    public SRPWorldData() {
        super(DATA_NAME);
    }

    public SRPWorldData(String name) {
        super(name);
    }

    public static SRPWorldData get(World world) {
        if (!(world instanceof ServerWorld)) {
            if (instance == null) {
                instance = new SRPWorldData();
            }
            return instance;
        }
        DimensionSavedDataManager storage = ((ServerWorld) world).getDataStorage();
        instance = storage.computeIfAbsent(SRPWorldData::new, DATA_NAME);
        return instance;
    }

    public void resetInstance(World world) {
        if (world instanceof ServerWorld) {
            DimensionSavedDataManager storage = ((ServerWorld) world).getDataStorage();
            instance = new SRPWorldData();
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

        if (compound.contains("srpcurrentbeckons")) {
            this.currentVenkrol = compound.getInt("srpcurrentbeckons");
        }

        if (compound.contains("srpnodescoordsx")) {
            ListNBT tagListX = compound.getList("srpnodescoordsx", 10);
            ListNBT tagListY = compound.getList("srpnodescoordsy", 10);
            ListNBT tagListZ = compound.getList("srpnodescoordsz", 10);
            ListNBT tagListA = compound.getList("srpnodesages", 10);
            if (tagListX.size() == tagListY.size() && tagListX.size() == tagListZ.size() && tagListX.size() == tagListA.size()) {
                for (int i = 0; i < tagListX.size(); ++i) {
                    this.nodeX.add(i, tagListX.getCompound(i).getInt("nodex" + i));
                    this.nodeY.add(i, tagListY.getCompound(i).getInt("nodey" + i));
                    this.nodeZ.add(i, tagListZ.getCompound(i).getInt("nodez" + i));
                    this.nodeA.add(i, tagListA.getCompound(i).getInt("nodea" + i));
                }
            } else {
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
        compound.putInt("srpcurrentbeckons", this.currentVenkrol);

        if (this.nodeX.size() == this.nodeY.size() && this.nodeX.size() == this.nodeZ.size() && this.nodeX.size() == this.nodeA.size()) {
            ListNBT tagListX = new ListNBT();
            ListNBT tagListY = new ListNBT();
            ListNBT tagListZ = new ListNBT();
            ListNBT tagListA = new ListNBT();

            for (int i = 0; i < this.nodeX.size(); ++i) {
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
            }

            compound.put("srpnodescoordsx", tagListX);
            compound.put("srpnodescoordsy", tagListY);
            compound.put("srpnodescoordsz", tagListZ);
            compound.put("srpnodesages", tagListA);
        } else {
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

    public void setCurrentV(int in) {
        this.currentVenkrol += in;
        this.setDirty();
    }

    public int getCurrentV() {
        return this.currentVenkrol;
    }

    private double getDistanceSQ(double rootx, double rooty, double rootz, double standingx, double standingy, double standingz) {
        double d0 = rootx - standingx;
        double d1 = rooty - standingy;
        double d2 = rootz - standingz;
        return d0 * d0 + d1 * d1 + d2 * d2;
    }

    public void clearNodeList() {
        this.nodeX = new ArrayList<>();
        this.nodeY = new ArrayList<>();
        this.nodeZ = new ArrayList<>();
        this.nodeA = new ArrayList<>();
        this.setDirty();
    }

    public ArrayList<Integer> getNodes(String i) {
        if (i.equals("x")) return this.nodeX;
        if (i.equals("y")) return this.nodeY;
        if (i.equals("z")) return this.nodeZ;
        if (i.equals("a")) return this.nodeA;
        return null;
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
            double distanceSQ = this.getDistanceSQ(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i), pos.getX(), pos.getY(), pos.getZ());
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
                this.setDirty();
                return true;
            }
        }
        return false;
    }
    public int isInRangeOfHeart(BlockPos pos, double distance) {
        ++distance;
        for (int i = 0; i < this.nodeX.size(); ++i) {
            double distanceSQ = this.getDistanceSQ(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i), pos.getX(), pos.getY(), pos.getZ());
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
            double distanceSQ = this.getDistanceSQ(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i), pos.getX(), pos.getY(), pos.getZ());
            int ageDistance = this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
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
    public BlockPos nearestHeartAgePosition(BlockPos pos, int currentDay) {
        BlockPos heart = null;
        double distance = -1.0D;
        for (int i = 0; i < this.nodeX.size(); ++i) {
            double distanceSQ = this.getDistanceSQ(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i), pos.getX(), pos.getY(), pos.getZ());
            int ageDistance = this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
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
        for (int i = 0; i < this.nodeX.size(); ++i) {
            BlockPos pos = new BlockPos(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
            if (worldIn.isAreaLoaded(pos, 3)) {
                if (worldIn.getBlockState(pos).getBlock() != SRPBlocks.BiomeHeart.get()) {
                    this.removeNode(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i));
                } else {
                    this.nodeA.set(i, this.nodeA.get(i) + 1);
                }
            }
        }
    }
    public int getHeartPocition(BlockPos pos, int currentDay) {
        for (int i = 0; i < this.nodeX.size(); ++i) {
            if (this.nodeX.get(i) == pos.getX() && this.nodeY.get(i) == pos.getY() && this.nodeZ.get(i) == pos.getZ()) {
                return this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
            }
        }
        return -1;
    }
    public int totalNodePoints(int currentDay) {
        int points = 0;
        for (int i = 0; i < this.nodeX.size(); ++i) {
            points += this.convertDayToAgeNode(currentDay, this.nodeA.get(i));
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
            double distanceSQ = this.getDistanceSQ(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i), pos.getX(), pos.getY(), pos.getZ());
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
            double distanceSQ = this.getDistanceSQ(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i), pos.getX(), pos.getY(), pos.getZ());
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
            double distanceSQ = this.getDistanceSQ(this.nodeX.get(i), this.nodeY.get(i), this.nodeZ.get(i), pos.getX(), pos.getY(), pos.getZ());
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
        for (int i = 0; i < this.colonyX.size(); ++i) {
            BlockPos pos = new BlockPos(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
            if (worldIn.isAreaLoaded(pos, 3)) {
                if (worldIn.getBlockState(pos).getBlock() != SRPBlocks.ColonyHeart.get()) {
                    this.removeColony(this.colonyX.get(i), this.colonyY.get(i), this.colonyZ.get(i));
                } else {
                    this.colonyA.set(i, this.colonyA.get(i) + 1);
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
}