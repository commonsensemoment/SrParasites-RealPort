package com.example.scapeandrunparasites.client.shader;

import com.example.scapeandrunparasites.client.fog.SRPFogManager;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BreatheShaderCommand extends CommandBase implements IClientCommand {
   public String getName() {
      return "srp_breathe";
   }

   public String getUsage(ICommandSender sender) {
      return "/srp_breathe <on|off|toggle>";
   }

   public int func_82362_a() {
      return 0;
   }

   public boolean allowUsageWithoutPrefix(ICommandSender sender, String message) {
      return false;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
      boolean enable;
      switch (args.length == 0 ? "toggle" : args[0].toLowerCase()) {
         case "on":
            enable = true;
            break;
         case "off":
            enable = false;
            break;
         case "toggle":
         default:
            enable = Minecraft.getInstance().gameRenderer.currentEffect() == null;
      }

      if (enable) {
         BreatheShaderManager.get().enable();
         SRPFogManager.get().enable();
         sender.sendFailure(new StringTextComponent("[SRP] Breathe shader: ON"));
      } else {
         BreatheShaderManager.get().disable();
         SRPFogManager.get().disable();
         sender.sendFailure(new StringTextComponent("[SRP] Breathe shader: OFF"));
      }

   }

   public static void register() {
      ClientCommandHandler.instance.func_71560_a(new BreatheShaderCommand());
   }
}
