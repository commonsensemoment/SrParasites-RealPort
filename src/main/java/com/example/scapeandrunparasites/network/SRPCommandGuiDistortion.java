package com.example.scapeandrunparasites.network;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;

public class SRPCommandGuiDistortion implements ICommand {
   private final List<String> aliases = new ArrayList();

   public SRPCommandGuiDistortion() {
      this.aliases.add("srpguidist");
      this.aliases.add("srpdistortion");
   }

   public int compareTo(ICommand other) {
      return this.getName().compareTo(other.getName());
   }

   public String getName() {
      return "srpguidistortion";
   }

   public String getUsage(ICommandSender sender) {
      return "commands.srparasites.guidistortion.usage";
   }

   public List<String> func_71514_a() {
      return this.aliases;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (args.length < 1) {
         sender.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.usage.text", new Object[]{"/" + this.getName() + " <on|off|toggle|status> [player|all]"}));
      } else {
         String mode = args[0].toLowerCase();
         if (!"on".equals(mode) && !"off".equals(mode) && !"toggle".equals(mode) && !"status".equals(mode)) {
            sender.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.invalid_argument", new Object[0]));
         } else {
            List<ServerPlayerEntity> targets = this.getTargets(server, sender, args);
            if (!targets.isEmpty()) {
               for(ServerPlayerEntity target : targets) {
                  this.handleTarget(sender, target, mode, targets.size() > 1);
               }

               if (targets.size() > 1 && !"status".equals(mode)) {
                  sender.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.set_all", new Object[]{targets.size()}));
               }

            }
         }
      }
   }

   private List<ServerPlayerEntity> getTargets(MinecraftServer server, ICommandSender sender, String[] args) {
      if (args.length >= 2) {
         String targetName = args[1];
         if (!"all".equalsIgnoreCase(targetName) && !"@a".equalsIgnoreCase(targetName)) {
            ServerPlayerEntity target = server.getPlayerList().func_152612_a(targetName);
            if (target == null) {
               sender.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.player_not_found", new Object[]{targetName}));
               return Collections.emptyList();
            } else {
               List<ServerPlayerEntity> one = new ArrayList();
               one.add(target);
               return one;
            }
         } else {
            return new ArrayList(server.getPlayerList().getPlayers());
         }
      } else if (sender.func_174793_f() instanceof ServerPlayerEntity) {
         List<ServerPlayerEntity> one = new ArrayList();
         one.add((ServerPlayerEntity)sender.func_174793_f());
         return one;
      } else {
         sender.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.console_requires_player", new Object[0]));
         return Collections.emptyList();
      }
   }

   private void handleTarget(ICommandSender sender, ServerPlayerEntity target, String mode, boolean multiTarget) {
      CompoundNBT persisted = getPersistedData(target);
      boolean currentlyDisabled = persisted.getBoolean("SRPGuiDistortionDisabled");
      boolean creativeOverride = persisted.getBoolean("SRPGuiDistortionCreativeOverride");
      boolean creativeOrSpectator = isCreativeOrSpectator(target);
      boolean effectivelyDisabled = currentlyDisabled || creativeOrSpectator && !creativeOverride;
      if ("status".equals(mode)) {
         sender.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.status.detailed", new Object[]{target.getString(), currentlyDisabled ? new TranslationTextComponent("commands.srparasites.guidistortion.state.disabled", new Object[0]) : new TranslationTextComponent("commands.srparasites.guidistortion.state.enabled", new Object[0]), creativeOverride ? new TranslationTextComponent("commands.srparasites.guidistortion.creative_override.enabled", new Object[0]) : new TranslationTextComponent("commands.srparasites.guidistortion.creative_override.disabled", new Object[0]), creativeOrSpectator ? new TranslationTextComponent("commands.srparasites.guidistortion.gamemode.creative_or_spectator", new Object[0]) : new TranslationTextComponent("commands.srparasites.guidistortion.gamemode.normal", new Object[0])}));
      } else {
         boolean newCreativeOverride = creativeOverride;
         boolean newDisabled;
         if ("on".equals(mode)) {
            newDisabled = false;
            if (creativeOrSpectator) {
               newCreativeOverride = true;
            }
         } else if ("off".equals(mode)) {
            newDisabled = true;
            newCreativeOverride = false;
         } else if (effectivelyDisabled) {
            newDisabled = false;
            if (creativeOrSpectator) {
               newCreativeOverride = true;
            }
         } else {
            newDisabled = true;
            newCreativeOverride = false;
         }

         persisted.putBoolean("SRPGuiDistortionDisabled", newDisabled);
         persisted.putBoolean("SRPGuiDistortionCreativeOverride", newCreativeOverride);
         SRPMain.network.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)target), new SRPPacketGuiDistortionState(newDisabled, newCreativeOverride));
         if (!multiTarget) {
            sender.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.set_other", new Object[]{target.getString(), newDisabled ? new TranslationTextComponent("commands.srparasites.guidistortion.state.disabled", new Object[0]) : new TranslationTextComponent("commands.srparasites.guidistortion.state.enabled", new Object[0])}));
         }

         if (target != sender) {
            target.sendFailure(new TranslationTextComponent("commands.srparasites.guidistortion.set_self", new Object[]{newDisabled ? new TranslationTextComponent("commands.srparasites.guidistortion.state.disabled", new Object[0]) : new TranslationTextComponent("commands.srparasites.guidistortion.state.enabled", new Object[0])}));
         }

      }
   }

   private static CompoundNBT getPersistedData(ServerPlayerEntity player) {
      CompoundNBT entityData = player.getEntityData();
      CompoundNBT persisted;
      if (entityData.contains("PlayerPersisted", 10)) {
         persisted = entityData.getCompound("PlayerPersisted");
      } else {
         persisted = new CompoundNBT();
         entityData.put("PlayerPersisted", persisted);
      }

      return persisted;
   }

   private static boolean isCreativeOrSpectator(ServerPlayerEntity player) {
      if (player == null) {
         return false;
      } else if (player.isSpectator()) {
         return true;
      } else if (player.field_71134_c == null) {
         return false;
      } else {
         GameType type = player.field_71134_c.func_73081_b();
         return type == GameType.CREATIVE || type == GameType.SPECTATOR;
      }
   }

   public boolean func_184882_a(MinecraftServer server, ICommandSender sender) {
      return sender.hasPermission(2, this.getName());
   }

   public List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos) {
      List<String> out = new ArrayList();
      if (args.length == 1) {
         out.add("on");
         out.add("off");
         out.add("toggle");
         out.add("status");
         return CommandBase.func_175762_a(args, out);
      } else if (args.length != 2) {
         return out;
      } else {
         out.add("all");
         out.add("@a");
         String[] names = server.func_71213_z();

         for(String name : names) {
            out.add(name);
         }

         return CommandBase.func_175762_a(args, out);
      }
   }

   public boolean func_82358_a(String[] args, int index) {
      return index == 1;
   }
}
