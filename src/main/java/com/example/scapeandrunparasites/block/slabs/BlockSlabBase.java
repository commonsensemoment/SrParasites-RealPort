package com.example.scapeandrunparasites.block.slabs;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.IMetaName;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.material.Material;

public abstract class BlockSlabBase extends SlabBlock implements IMetaName {
   public BlockSlabBase(Material materialIn, String name, float hardness, boolean creative, boolean tickRandom, SlabBlock half) {
      super(materialIn);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(hardness);
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      this.field_149783_u = !this.func_176552_j();
   }

   public abstract SlabBlock getHalfBlock();

   public abstract SlabBlock getDoubleBlock();
}
