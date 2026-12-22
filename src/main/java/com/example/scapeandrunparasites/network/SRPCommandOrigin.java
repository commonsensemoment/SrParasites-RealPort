package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class SRPCommandOrigin implements ICommand {
   private final List aliases = new ArrayList();

   public SRPCommandOrigin() {
      this.aliases.add("srpvectors");
   }

   public int compareTo(ICommand arg0) {
      return 0;
   }

   public String getName() {
      return "srpvectors";
   }

   public String getUsage(ICommandSender sender) {
      return "srpvectors <text>";
   }

   public List<String> func_71514_a() {
      return this.aliases;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] argString) throws CommandException {
      World world = sender.getLevel();
      if (!world.isClientSide) {
         if (!SRPConfigWorld.originActivated) {
            sender.sendFailure(new StringTextComponent("Emerging Infestation Vector are not activated"));
            return;
         }

         if (argString.length == 0) {
            sender.sendFailure(new StringTextComponent("Invalid argument"));
            return;
         }

         if (argString[0].equals("viewall")) {
            SRPWorldData data = SRPWorldData.get(world);
            ArrayList<Integer> coloniessX = data.getorigins("x");
            ArrayList<Integer> coloniessY = data.getorigins("y");
            ArrayList<Integer> coloniessZ = data.getorigins("z");
            ArrayList<Integer> coloniessA = data.getorigins("a");
            ArrayList<Integer> coloniessH = data.getorigins("h");
            String out = "Current Emerging Infestation Vectors in the world (x, y, z, health, radius): \n";

            for(int i = 0; i < coloniessX.size(); ++i) {
               out = out + "-> [" + coloniessX.get(i) + ", " + coloniessY.get(i) + ", " + coloniessZ.get(i) + ", " + coloniessH.get(i) + ", " + coloniessA.get(i) + "] \n";
            }

            sender.sendFailure(new StringTextComponent(out));
            return;
         }

         if (argString[0].equals("clearworld")) {
            SRPWorldData data = SRPWorldData.get(world);
            data.clearOriginList();
            sender.sendFailure(new StringTextComponent("There are no longer Emerging Infestation Vectors in this world"));
            return;
         }

         if (argString.length != 6) {
            sender.sendFailure(new StringTextComponent("Invalid argument."));
            sender.sendFailure(new StringTextComponent("To set an Emerging Infestation Vector type [x y z health radius]."));
            return;
         }

         int x;
         int y;
         int z;
         int h;
         int a;
         try {
            x = Integer.parseInt(argString[1]);
            y = Integer.parseInt(argString[2]);
            z = Integer.parseInt(argString[3]);
            h = Integer.parseInt(argString[4]);
            a = Integer.parseInt(argString[5]);
         } catch (NumberFormatException var13) {
            sender.sendFailure(new StringTextComponent("Invalid arguments"));
            return;
         }

         if (argString[0].equals("setvector")) {
            switch (ParasiteEventWorld.placeOriginInWorld(world, new BlockPos(x, y, z), h, a)) {
               case 1:
                  sender.sendFailure(new StringTextComponent("Emerging Infestation Vector placed at " + x + " " + y + " " + z + " with " + h + " health and " + a + " radius"));
                  break;
               case 2:
                  sender.sendFailure(new StringTextComponent("Emerging Infestation Vector type Outbreak placed at " + x + " " + y + " " + z + " with " + h + " health and " + a + " radius"));
                  break;
               case 3:
                  sender.sendFailure(new StringTextComponent("Emerging Infestation Vectors are not activated"));
                  break;
               case 4:
               case 5:
               default:
                  sender.sendFailure(new StringTextComponent("Unknown - EIV "));
                  break;
               case 6:
                  sender.sendFailure(new StringTextComponent("Emerging Infestation Vector too close to another EIV "));
                  break;
               case 7:
                  sender.sendFailure(new StringTextComponent("Maximum number of Emerging Infestation Vector reached "));
            }

            return;
         }

         if (argString[0].equals("removevector")) {
            if (ParasiteEventWorld.removeOriginInWorld(world, new BlockPos(x, y, z))) {
               sender.sendFailure(new StringTextComponent("Emerging Infestation Vector removed at " + x + " " + y + " " + z));
            } else {
               sender.sendFailure(new StringTextComponent("Emerging Infestation Vector cannot be removed at " + x + " " + y + " " + z));
            }

            return;
         }
      }

   }

   public boolean func_184882_a(MinecraftServer server, ICommandSender sender) {
      return sender.hasPermission(2, this.getName());
   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      List<String> atm = new ArrayList();
      if (args.length == 1) {
         atm.add("viewall");
         atm.add("clearworld");
         atm.add("setvector");
         atm.add("removevector");
      }

      if ((args[0].equals("setvector") || args[0].equals("removevector")) && args.length == 2) {
         atm.add("" + sender.blockPosition().getX());
      }

      if (args.length == 3) {
         atm.add("" + sender.blockPosition().getY());
      }

      if (args.length == 4) {
         atm.add("" + sender.blockPosition().getZ());
      }

      return args.length == 1 ? CommandBase.func_175762_a(args, atm) : atm;
   }

   public boolean func_82358_a(String[] args, int index) {
      return false;
   }
}
