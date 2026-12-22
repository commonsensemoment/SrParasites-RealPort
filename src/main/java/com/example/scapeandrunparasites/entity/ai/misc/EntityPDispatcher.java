package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteNexusProtection1;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public abstract class EntityPDispatcher extends EntityPStationaryArchitect {
    protected ArrayList<String> mobNameId = new ArrayList<String>();
    protected int crude;
    protected int inf;
    protected int mangler;
    protected int flesh;

    public EntityPDispatcher(EntityType<? extends EntityPDispatcher> type, World worldIn) {
        super(type, worldIn);
    }

   public void aiStep() {
      super.aiStep();
      this.setScentHPMultiplier(0.5F);
   }

    public boolean storeLodo(EntityParasiteBase in, boolean upgrade) {
        if (in.getParasiteIDRegister() == 5 && upgrade) {
            this.mobNameId.add("srparasites:rupter");
            in.particleStatus((byte) 7);
            in.remove();
            return true;
        } else if (in.getParasiteIDRegister() == 23 && upgrade) {
            in.particleStatus((byte) 7);
            in.remove();
            ++this.flesh;
            if (this.flesh >= 2) {
                this.flesh -= 2;
                this.addPrim();
                return true;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    protected boolean storeInf(EntityParasiteBase in, boolean upgrade) {
        if ((in instanceof EntityPInfected || in.getParasiteIDRegister() == 23) && upgrade) {
            ++this.inf;
            this.mobNameId.add(((ResourceLocation) Objects.requireNonNull(in.getType().getRegistryName())).toString());
            in.particleStatus((byte) 7);
            in.remove();
            if (this.inf >= 4 && this.mobNameId != null) {
                this.inf -= 4;
                int current = 0;

                for (int i = 0; this.mobNameId.size() > i; ++i) {
                    if (this.mobNameId.get(i) == null) {
                        this.mobNameId.remove(i);
                        --i;
                    } else if (this.mobNameId.get(i).contains("sim_")) {
                        this.mobNameId.remove(i);
                        i = -1;
                        ++current;
                        if (current >= 4) {
                            this.addPrim();
                            return true;
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean storeCrude(EntityParasiteBase in, boolean upgrade) {
        if ((in.getParasiteIDRegister() == 43 || in.getParasiteIDRegister() == 39) && upgrade) {
            if (in.getParasiteIDRegister() == 39) {
                ++this.crude;
            } else {
                this.crude += 2;
            }

            this.mobNameId.add(((ResourceLocation) Objects.requireNonNull(in.getType().getRegistryName())).toString());
            in.particleStatus((byte) 7);
            in.remove();
            if (this.crude >= 6 && this.mobNameId != null) {
                this.crude -= 6;
                int current = 0;

                for (int i = 0; this.mobNameId.size() > i; ++i) {
                    if (this.mobNameId.get(i) == null) {
                        this.mobNameId.remove(i);
                        --i;
                    } else if (this.mobNameId.get(i).contains("incompleteform")) {
                        this.mobNameId.remove(i);
                        i = -1;
                        ++current;
                        if (current >= 6) {
                            this.mobNameId.add("srparasites:heed");
                            break;
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean storeMudo(EntityParasiteBase in, boolean upgrade) {
        if (in.getParasiteIDRegister() == 12 && upgrade) {
            this.mobNameId.add("srparasites:mangler");
            in.particleStatus((byte) 7);
            in.remove();
            return true;
        } else {
            return false;
        }
    }

    protected boolean storeMangler(EntityParasiteBase in, boolean upgrade) {
        if (in.getParasiteIDRegister() == 76 && upgrade) {
            ++this.mangler;
            this.mobNameId.add(((ResourceLocation) Objects.requireNonNull(in.getType().getRegistryName())).toString());
            in.particleStatus((byte) 7);
            in.remove();
            return true;
        } else {
            return false;
        }
    }

    protected boolean storeAll(EntityParasiteBase in) {
        this.mobNameId.add(((ResourceLocation) Objects.requireNonNull(in.getType().getRegistryName())).toString());
        in.particleStatus((byte) 7);
        in.remove();
        return true;
    }

    public boolean storeParasite(EntityParasiteBase in) {
        if (!in.isAlive()) {
            return true;
        } else if (in.getParasiteIDRegister() == 36) {
            return true;
        } else {
            float bHard = 0.0F;
            for (int depth = 1; 3 >= depth; ++depth) {
                BlockState state2 = this.level.getBlockState(this.blockPosition().below(depth));
                float atm = state2.getDestroySpeed(this.level, this.blockPosition().below(depth));
                if (0.0F >= atm) {
                    return true;
                }
                bHard += atm;
            }
            return bHard >= 10.0F;
        }
    }

    private void addPrim() {
        int prim = this.random.nextInt(7);
        boolean canAdd = true;

        for (int safe = 0; canAdd && 10 > safe; ++safe) {
            switch (prim) {
                case 0:
                    if (SRPConfigMobs.emanaEnabled) {
                        this.mobNameId.add("srparasites:pri_yelloweye");
                        canAdd = false;
                    }
                    break;
                case 1:
                    if (SRPConfigMobs.canraEnabled) {
                        this.mobNameId.add("srparasites:pri_summoner");
                        canAdd = false;
                    }
                    break;
                case 2:
                    if (SRPConfigMobs.zetmoEnabled) {
                        this.mobNameId.add("srparasites:pri_bolster");
                        canAdd = false;
                    }
                    break;
                case 3:
                    if (SRPConfigMobs.shycoEnabled) {
                        this.mobNameId.add("srparasites:pri_longarms");
                        canAdd = false;
                    }
                    break;
                case 4:
                    if (SRPConfigMobs.arachnidaEnabled) {
                        this.mobNameId.add("srparasites:pri_arachnida");
                        canAdd = false;
                    }
                    break;
                case 5:
                    if (SRPConfigMobs.noglaEnabled) {
                        this.mobNameId.add("srparasites:pri_reeker");
                        canAdd = false;
                    }
                    break;
                case 6:
                    if (SRPConfigMobs.hullEnabled) {
                        this.mobNameId.add("srparasites:pri_manducater");
                        canAdd = false;
                    }
                    break;
            }

            ++prim;
            if (prim >= 7) {
                prim = 0;
            }
        }
    }

    public String getParasiteStored() {
        if (this.mobNameId.isEmpty()) {
            return null;
        } else {
            int j = this.random.nextInt(this.mobNameId.size());
            String name = this.mobNameId.get(j);
            if (name == null) {
                return null;
            } else {
                if (name.contains("sim_")) {
                    --this.inf;
                } else if (name.contains("incompleteform_small")) {
                    --this.crude;
                } else if (name.contains("incompleteform_medium")) {
                    this.crude -= 2;
                } else if (name.contains("mangler")) {
                    --this.mangler;
                }

                this.mobNameId.remove(j);
                return name;
            }
        }
    }

    public void addParaBack(String id) {
        this.mobNameId.add(id);
    }

    public ArrayList<String> getMobList() {
        return this.mobNameId;
    }

   public void generateStructure() {
      if (SRPConfig.nexusStructures) {
         WorldGenParasiteNexusProtection1 p1 = new WorldGenParasiteNexusProtection1(false, 1);
         p1.generate(this.level, new Random(), this.blockPosition().below());
      }

   }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("dodcrude", this.crude);
        compound.putInt("dodinf", this.inf);
        compound.putInt("dodflesh", this.flesh);
        ListNBT allResS = new ListNBT();

        for (int i = 0; this.mobNameId.size() > i; ++i) {
            String res = this.mobNameId.get(i);
            if (res != null) {
                CompoundNBT resT = new CompoundNBT();
                resT.putString("mobs" + i, res);
                allResS.add(resT);
            }
        }

        compound.put("dodmobs", allResS);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("dodcrude", 99)) {
            this.crude = compound.getInt("dodcrude");
        }
        if (compound.contains("dodinf", 99)) {
            this.inf = compound.getInt("dodinf");
        }
        if (compound.contains("dodflesh", 99)) {
            this.flesh = compound.getInt("dodflesh");
        }
        if (compound.contains("dodmobs")) {
            ListNBT allResS = compound.getList("dodmobs", 10);
            for (int i = 0; allResS.size() > i; ++i) {
                CompoundNBT resT = allResS.getCompound(i);
                String res = resT.getString("mobs" + i);
                this.mobNameId.add(i, res);
            }
        }
    }
}