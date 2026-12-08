package com.example.scapeandrunparasites.world;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import java.util.ArrayList;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.DimensionSavedDataManager;
import net.minecraft.world.storage.WorldSavedData;

public class SRPSaveData extends WorldSavedData {
    private ArrayList<Integer> dimEPid = new ArrayList<>();
    private ArrayList<Integer> dimEPtotalKills = new ArrayList<>();
    private ArrayList<Byte> dimEPevolution = new ArrayList<>();
    private ArrayList<Integer> dimEPtimeEvolution = new ArrayList<>();
    private ArrayList<Boolean> dimEPcanGainPoints = new ArrayList<>();
    private ArrayList<Boolean> dimEPcanLossPoints = new ArrayList<>();
    private static final String DATA_NAME = "srparasites_global_data";
    private static SRPSaveData instance;
    private ArrayList<Integer> lockedParasites = new ArrayList<>();
    private ArrayList<Byte> simRegId = new ArrayList<>();
    private ArrayList<Integer> simRegIdTimes = new ArrayList<>();

    public SRPSaveData() {
        super(DATA_NAME);
    }

    public SRPSaveData(String name) {
        super(name);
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

    private static void addDim(int id) {
        if (instance == null) return;
        for (int existing : instance.dimEPid) {
            if (existing == id) {
                return;
            }
        }

        instance.dimEPid.add(id);
        instance.dimEPcanGainPoints.add(true);
        instance.dimEPcanLossPoints.add(true);
        instance.dimEPevolution.add((byte) 0);
        instance.dimEPtimeEvolution.add(0);
        instance.dimEPtotalKills.add(0);
        instance.setDirty();
    }

    @Override
    public void load(CompoundNBT compound) {
        this.dimEPid.clear();
        this.dimEPtotalKills.clear();
        this.dimEPevolution.clear();
        this.dimEPtimeEvolution.clear();
        this.dimEPcanGainPoints.clear();
        this.dimEPcanLossPoints.clear();
        this.lockedParasites.clear();
        this.simRegId.clear();
        this.simRegIdTimes.clear();

        if (compound.contains("srpparasitepoints")) {
            ListNBT kills = compound.getList("srpparasitepoints", 10);
            ListNBT time = compound.getList("srpparasitetimeevoworld", 10);
            ListNBT evolution = compound.getList("srpparasiteevolution", 10);
            ListNBT gaining = compound.getList("srpevolutiongaining", 10);
            ListNBT loss = compound.getList("srpevolutionloss", 10);
            ListNBT dimid = compound.getList("srpevolutiondimid", 10);
            if (dimid.size() == evolution.size() && dimid.size() == kills.size()
                    && dimid.size() == gaining.size() && dimid.size() == loss.size() && dimid.size() == time.size()) {
                for (int i = 0; i < dimid.size(); ++i) {
                    this.dimEPtotalKills.add(i, kills.getCompound(i).getInt("kills" + i));
                    this.dimEPtimeEvolution.add(i, time.getCompound(i).getInt("time" + i));
                    this.dimEPevolution.add(i, (byte) evolution.getCompound(i).getInt("ev" + i));
                    this.dimEPcanGainPoints.add(i, gaining.getCompound(i).getBoolean("gain" + i));
                    this.dimEPcanLossPoints.add(i, loss.getCompound(i).getBoolean("loss" + i));
                    this.dimEPid.add(i, dimid.getCompound(i).getInt("dimid" + i));
                }
            } else {
                SRPMain.LOGGER.error("Problem while reading ep");
            }
        }

        if (compound.contains("srplockedparasites")) {
            ListNBT tagListX = compound.getList("srplockedparasites", 10);
            for (int i = 0; i < tagListX.size(); ++i) {
                this.lockedParasites.add(i, tagListX.getCompound(i).getInt("parasiteid" + i));
            }
        }

        if (compound.contains("srpassimilatedtotal")) {
            ListNBT tagListX = compound.getList("srpassimilatedtotal", 10);
            ListNBT tagListY = compound.getList("srpassimilatedtotaltimes", 10);
            for (int i = 0; i < tagListX.size(); ++i) {
                this.simRegId.add(i, (byte) tagListX.getCompound(i).getInt("srpassimilatedtotalid" + i));
                this.simRegIdTimes.add(i, tagListY.getCompound(i).getInt("srpassimilatedtotalidtimes" + i));
            }
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT compound) {
        if (this.dimEPid.size() == this.dimEPevolution.size() && this.dimEPid.size() == this.dimEPtotalKills.size()
                && this.dimEPid.size() == this.dimEPcanGainPoints.size() && this.dimEPid.size() == this.dimEPcanLossPoints.size()
                && this.dimEPid.size() == this.dimEPtimeEvolution.size()) {
            ListNBT kills = new ListNBT();
            ListNBT time = new ListNBT();
            ListNBT evolution = new ListNBT();
            ListNBT gaining = new ListNBT();
            ListNBT loss = new ListNBT();
            ListNBT dimid = new ListNBT();

            for (int i = 0; i < this.dimEPid.size(); ++i) {
                CompoundNBT tagA = new CompoundNBT();
                tagA.putInt("kills" + i, this.dimEPtotalKills.get(i));
                kills.add(tagA);

                CompoundNBT tagB = new CompoundNBT();
                tagB.putInt("time" + i, this.dimEPtimeEvolution.get(i));
                time.add(tagB);

                CompoundNBT tagC = new CompoundNBT();
                tagC.putInt("ev" + i, this.dimEPevolution.get(i));
                evolution.add(tagC);

                CompoundNBT tagD = new CompoundNBT();
                tagD.putBoolean("gain" + i, this.dimEPcanGainPoints.get(i));
                gaining.add(tagD);

                CompoundNBT tagE = new CompoundNBT();
                tagE.putBoolean("loss" + i, this.dimEPcanLossPoints.get(i));
                loss.add(tagE);

                CompoundNBT tagF = new CompoundNBT();
                tagF.putInt("dimid" + i, this.dimEPid.get(i));
                dimid.add(tagF);
            }

            compound.put("srpparasitepoints", kills);
            compound.put("srpparasitetimeevoworld", time);
            compound.put("srpparasiteevolution", evolution);
            compound.put("srpevolutiongaining", gaining);
            compound.put("srpevolutionloss", loss);
            compound.put("srpevolutiondimid", dimid);
        } else {
            SRPMain.LOGGER.error("Problem while writing ep");
        }

        ListNBT tagListXX = new ListNBT();
        for (int i = 0; i < this.lockedParasites.size(); ++i) {
            CompoundNBT tagX = new CompoundNBT();
            tagX.putInt("parasiteid" + i, this.lockedParasites.get(i));
            tagListXX.add(tagX);
        }
        compound.put("srplockedparasites", tagListXX);

        ListNBT simListX = new ListNBT();
        ListNBT simListY = new ListNBT();
        for (int i = 0; i < this.simRegId.size(); ++i) {
            CompoundNBT tagX = new CompoundNBT();
            tagX.putInt("srpassimilatedtotalid" + i, this.simRegId.get(i));
            simListX.add(tagX);

            CompoundNBT tagY = new CompoundNBT();
            tagY.putInt("srpassimilatedtotalidtimes" + i, this.simRegIdTimes.get(i));
            simListY.add(tagY);
        }
        compound.put("srpassimilatedtotal", simListX);
        compound.put("srpassimilatedtotaltimes", simListY);

        return compound;
    }

    public boolean checkParasiteID(int in) {
        return this.lockedParasites.contains(in);
    }

    public ArrayList<Integer> getLockedList() {
        return this.lockedParasites;
    }
    public boolean unlockParasite(int in) {
        for (int i = 0; i < this.lockedParasites.size(); ++i) {
            if (this.lockedParasites.get(i) == in) {
                this.lockedParasites.remove(i);
                this.setDirty();
                return true;
            }
        }
        return false;
    }
    public void resetLock() {
        ArrayList aaa = new ArrayList<>();
        for (String entry : SRPConfigSystems.evolutionParasiteLock) {
            if (entry != null) {
                String[] here = entry.split(";");
                if (here.length >= 3) {
                    aaa.add(Integer.parseInt(here[2]));
                }
            }
        }
        this.lockedParasites = aaa;
        this.setDirty();
    }
    public void setGaining(boolean in, int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                this.dimEPcanGainPoints.set(i, in);
            }
        }
        this.setDirty();
    }
    public boolean getCanGain(int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                return this.dimEPcanGainPoints.get(i);
            }
        }
        return false;
    }
    public void setLoss(boolean in, int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                this.dimEPcanLossPoints.set(i, in);
            }
        }
        this.setDirty();
    }
    public boolean getCanLoss(int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                return this.dimEPcanLossPoints.get(i);
            }
        }
        return false;
    }
    public byte getEvolutionPhase(int id) {
        for (int i = 0; i < this.dimEPid.size(); ++i) {
            if (this.dimEPid.get(i) == id) {
                return this.dimEPevolution.get(i);
            }
        }
        return 0;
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
        return 0;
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
            case 1: return SRPConfigSystems.phaseDelayTicksOne;
            case 2: return SRPConfigSystems.phaseDelayTicksTwo;
            case 3: return SRPConfigSystems.phaseDelayTicksThree;
            case 4: return SRPConfigSystems.phaseDelayTicksFour;
            case 5: return SRPConfigSystems.phaseDelayTicksFive;
            case 6: return SRPConfigSystems.phaseDelayTicksSix;
            case 7: return SRPConfigSystems.phaseDelayTicksSeven;
            case 8: return SRPConfigSystems.phaseDelayTicksEight;
            default: return 0;
        }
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
    private void checkForUnlock(byte phase, int worldId, World w) {
        for (String lockEntry : SRPConfigSystems.evolutionParasiteLock) {
            if (lockEntry != null) {
                String[] here = lockEntry.split(";");
                if (here.length >= 3) {
                    int dim = Integer.parseInt(here[0]);
                    if (worldId == dim && Byte.parseByte(here[1]) == phase) {
                        int id = Integer.parseInt(here[2]);
                        if (this.unlockParasite(id)) {
ParasiteEventEntity.alertAllPlayerSer(SRPConfigSystems.evolutionParasiteLockMessage, w);
                        }
                    }
                }
            }
        }
    }
    private void checkPhase(int id, byte in, World worldIn) {
        this.setTotalKills(id, getNeededPoints(in), false, worldIn, true);
    }
    public int getNumberIDDataSpawn(int id) {
        for (int i = 0; i < this.simRegId.size(); ++i) {
            if (this.simRegId.get(i) == id) {
                return this.simRegIdTimes.get(i);
            }
        }
        return -1;
    }
    public void addNumberIDDataSpawn(int id) {
        for (int i = 0; i < this.simRegId.size(); ++i) {
            if (this.simRegId.get(i) == id) {
                this.simRegIdTimes.set(i, this.simRegIdTimes.get(i) + 1);
                this.setDirty();
                return;
            }
        }
        this.simRegId.add((byte) id);
        this.simRegIdTimes.add(1);
        this.setDirty();
    }
}