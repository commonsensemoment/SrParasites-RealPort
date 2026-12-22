package com.example.scapeandrunparasites.gui;

import com.example.scapeandrunparasites.client.gui.ContainerConsumedWorkbench;
import com.example.scapeandrunparasites.client.gui.GuiConsumedWorkbench;
import com.example.scapeandrunparasites.client.gui.GuiInfuserFurnace;
import com.example.scapeandrunparasites.container.ContainerInfuserFurnace;
import com.example.scapeandrunparasites.container.ContainerParasiteLoot;
import com.example.scapeandrunparasites.container.ScannerContainer;
import com.example.scapeandrunparasites.entity.tile.TileEntityInfuserFurnace;
import com.example.scapeandrunparasites.entity.tile.TileEntityParasiteLoot;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SRPGuiHandler implements IGuiHandler {
   public static final int SCANNER_GUI_ID = 0;
   public static final int PARASITE_LOOT_GUI_ID = 101;
   public static final int CONSUMED_WORKBENCH_GUI_ID = 102;
   public static final int INFUSER_FURNACE_GUI_ID = 7;

   public Object getServerGuiElement(int id, PlayerEntity player, World world, int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      if (id == 102) {
         return new ContainerConsumedWorkbench(player.inventory, world, pos);
      } else {
         TileEntity te = world.getBlockEntity(pos);
         if (te == null) {
            return null;
         } else {
            switch (id) {
               case 0:
                  if (te instanceof TileEntityRelayController) {
                     return new ScannerContainer(player.inventory, (TileEntityRelayController)te);
                  }

                  return null;
               case 7:
                  if (te instanceof TileEntityInfuserFurnace) {
                     return new ContainerInfuserFurnace(player.inventory, (TileEntityInfuserFurnace)te, player);
                  }

                  return null;
               case 101:
                  if (te instanceof TileEntityParasiteLoot) {
                     return new ContainerParasiteLoot(player.inventory, (TileEntityParasiteLoot)te, player);
                  }

                  return null;
               default:
                  return null;
            }
         }
      }
   }

   public Object getClientGuiElement(int id, PlayerEntity player, World world, int x, int y, int z) {
      BlockPos pos = new BlockPos(x, y, z);
      if (id == 102) {
         return new GuiConsumedWorkbench(player.inventory, world, pos);
      } else {
         TileEntity te = world.getBlockEntity(pos);
         if (te == null) {
            return null;
         } else {
            switch (id) {
               case 0:
                  if (te instanceof TileEntityRelayController) {
                     return new ScannerGui(player.inventory, (TileEntityRelayController)te);
                  }

                  return null;
               case 7:
                  if (te instanceof TileEntityInfuserFurnace) {
                     return new GuiInfuserFurnace(player.inventory, (TileEntityInfuserFurnace)te);
                  }

                  return null;
               case 101:
                  if (te instanceof TileEntityParasiteLoot) {
                     return new GuiParasiteLoot(player.inventory, (TileEntityParasiteLoot)te);
                  }

                  return null;
               default:
                  return null;
            }
         }
      }
   }
}
