package com.example.scapeandrunparasites.network;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.bestiary.ParasiteTier;
import com.example.scapeandrunparasites.bestiary.SRPBestiaryRegistry;
import com.example.scapeandrunparasites.bestiary.blocks.BlockBestiaryEntry;
import com.example.scapeandrunparasites.bestiary.blocks.SRPBlockCompendiumRegistry;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.effects.SRPStatusEffectRegistry;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.bestiary.net.PacketBestiarySync;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectDefinition;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectRegistry;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Direction;
import net.minecraft.util.text.TranslationTextComponent;

public class CommandSRPGuide extends CommandBase {
   private static final ConcurrentHashMap<UUID, CompoundNBT> SNAPSHOTS = new ConcurrentHashMap();

   public String getName() {
      return "srpguide";
   }

   private static void sync(ServerPlayerEntity p, IBestiaryProgress prog) {
      BestiaryNetwork.CH.sendTo(new PacketBestiarySync(prog), p);
      SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)p), new MsgSyncProgressSnapshot(SRPProgressSnapshot.collect(p.level, p)));
   }

   public String getUsage(ICommandSender sender) {
      return this.getUsageKey();
   }

   private String getUsageKey() {
      return "command.srpguide.usage";
   }

   public int func_82362_a() {
      return 2;
   }

   public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
      if (!(sender instanceof ServerPlayerEntity)) {
         sender.sendFailure(new TranslationTextComponent("command.srpguide.players_only", new Object[0]));
      } else {
         ServerPlayerEntity p = (ServerPlayerEntity)sender;
         if (args.length == 0) {
            sender.sendFailure(new TranslationTextComponent(this.getUsageKey(), new Object[0]));
         } else {
            switch (args[0].toLowerCase(Locale.ROOT)) {
               case "unlockall":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  SNAPSHOTS.put(p.getUUID(), prog.serializeNBT());
                  int mobCount = 0;
                  int blockCount = 0;
                  int celestialCount = 0;
                  int effectCount = 0;

                  for(ParasiteTier t : ParasiteTier.values()) {
                     prog.markTierSeen(t);
                  }

                  for(Object be : SRPBestiaryRegistry.all()) {
                     try {
                        Field fMobId = be.getClass().getField("mobId");
                        Field fTier = be.getClass().getField("tier");
                        Object idObj = fMobId.get(be);
                        if (idObj instanceof String) {
                           String mobId = (String)idObj;
                           prog.markMobSeen(mobId);
                           int have = prog.getKills(mobId);
                           if (have < 999) {
                              prog.addKill(mobId, 999 - have);
                           }

                           Object tierObj = fTier.get(be);
                           if (tierObj instanceof ParasiteTier) {
                              prog.markTierSeen((ParasiteTier)tierObj);
                           }

                           ++mobCount;
                        }
                     } catch (Throwable var21) {
                     }
                  }

                  for(BlockBestiaryEntry entry : SRPBlockCompendiumRegistry.all()) {
                     if (!prog.hasSeenBlock(entry.id)) {
                        prog.markBlockSeen(entry.id);
                        ++blockCount;
                     }
                  }

                  for(CelestialObjectDefinition def : CelestialObjectRegistry.getObjects()) {
                     if (!prog.hasSeenCelestial(def.id)) {
                        prog.markCelestialSeen(def.id);
                        ++celestialCount;
                     }
                  }

                  for(SRPStatusEffectRegistry.Entry e : SRPStatusEffectRegistry.all()) {
                     if (e != null && e.id != null) {
                        try {
                           if (!prog.hasSeenEffect(e.id)) {
                              prog.markEffectSeen(e.id);
                              ++effectCount;
                           }
                        } catch (Throwable var28) {
                           try {
                              Method has = prog.getClass().getMethod("hasSeenEffect", String.class);
                              Method mark = prog.getClass().getMethod("markEffectSeen", String.class);
                              Object ok = has.invoke(prog, e.id);
                              if (!(ok instanceof Boolean) || !(Boolean)ok) {
                                 mark.invoke(prog, e.id);
                                 ++effectCount;
                              }
                           } catch (Throwable var27) {
                           }
                        }
                     }
                  }

                  sender.sendFailure(new TranslationTextComponent("command.srpguide.unlockall_ok", new Object[]{mobCount}));
                  sender.sendFailure(new TranslationTextComponent("command.srpguide.unlockblocks_ok", new Object[]{blockCount}));
                  sender.sendFailure(new TranslationTextComponent("command.srpguide.unlockcelestial_ok", new Object[]{celestialCount}));
                  sender.sendFailure(new TranslationTextComponent("command.srpguide.unlockeffects_ok", new Object[]{effectCount}));
                  sync(p, prog);
                  break;
               case "unlockblocks":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  int blockCount = 0;

                  for(BlockBestiaryEntry entry : SRPBlockCompendiumRegistry.all()) {
                     if (!prog.hasSeenBlock(entry.id)) {
                        prog.markBlockSeen(entry.id);
                        ++blockCount;
                     }
                  }

                  sender.sendFailure(new TranslationTextComponent("command.srpguide.unlockblocks_ok", new Object[]{blockCount}));
                  sync(p, prog);
                  break;
               case "unlockcelestial":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  int count = 0;

                  for(CelestialObjectDefinition def : CelestialObjectRegistry.getObjects()) {
                     if (!prog.hasSeenCelestial(def.id)) {
                        prog.markCelestialSeen(def.id);
                        ++count;
                     }
                  }

                  sender.sendFailure(new TranslationTextComponent("command.srpguide.unlockcelestial_ok", new Object[]{count}));
                  sync(p, prog);
                  break;
               case "unlockeffects":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  int count = 0;

                  for(SRPStatusEffectRegistry.Entry e : SRPStatusEffectRegistry.all()) {
                     if (e != null && e.id != null) {
                        try {
                           if (!prog.hasSeenEffect(e.id)) {
                              prog.markEffectSeen(e.id);
                              ++count;
                           }
                        } catch (Throwable var26) {
                           try {
                              Method has = prog.getClass().getMethod("hasSeenEffect", String.class);
                              Method mark = prog.getClass().getMethod("markEffectSeen", String.class);
                              Object ok = has.invoke(prog, e.id);
                              if (!(ok instanceof Boolean) || !(Boolean)ok) {
                                 mark.invoke(prog, e.id);
                                 ++count;
                              }
                           } catch (Throwable var25) {
                           }
                        }
                     }
                  }

                  sender.sendFailure(new TranslationTextComponent("command.srpguide.unlockeffects_ok", new Object[]{count}));
                  sync(p, prog);
                  break;
               case "clear":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  CompoundNBT snap = (CompoundNBT)SNAPSHOTS.get(p.getUUID());
                  if (snap != null) {
                     prog.deserializeNBT(snap.func_74737_b());
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.clear_restore_ok", new Object[0]));
                  } else {
                     prog.deserializeNBT(new CompoundNBT());
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.clear_no_snapshot", new Object[0]));
                  }

                  sync(p, prog);
                  break;
               case "clearall":
               case "reset":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  prog.deserializeNBT(new CompoundNBT());
                  sender.sendFailure(new TranslationTextComponent("command.srpguide.clearall_ok", new Object[0]));
                  sync(p, prog);
                  break;
               case "clearblocks":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  prog.getSeenBlocks().clear();
                  sender.sendFailure(new TranslationTextComponent("command.srpguide.clearblocks_ok", new Object[0]));
                  sync(p, prog);
                  break;
               case "clearcelestial":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  try {
                     Method m = prog.getClass().getMethod("getSeenCelestials");
                     Object o = m.invoke(prog);
                     if (o instanceof Set) {
                        ((Set)o).clear();
                        sender.sendFailure(new TranslationTextComponent("command.srpguide.clearcelestial_ok", new Object[0]));
                        sync(p, prog);
                        break;
                     }
                  } catch (Throwable var24) {
                  }

                  sender.sendFailure(new TranslationTextComponent("command.srpguide.clearcelestial_need_getter", new Object[0]));
                  break;
               case "cleareffects":
                  IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog == null) {
                     sender.sendFailure(new TranslationTextComponent("command.srpguide.cap_missing", new Object[0]));
                     return;
                  }

                  try {
                     Method m = prog.getClass().getMethod("getSeenEffects");
                     Object o = m.invoke(prog);
                     if (o instanceof Set) {
                        ((Set)o).clear();
                        sender.sendFailure(new TranslationTextComponent("command.srpguide.cleareffects_ok", new Object[0]));
                        sync(p, prog);
                        break;
                     }
                  } catch (Throwable var23) {
                  }

                  try {
                     CompoundNBT tag = prog.serializeNBT();
                     if (tag.contains("seenEffects")) {
                        tag.remove("seenEffects");
                        prog.deserializeNBT(tag);
                        sender.sendFailure(new TranslationTextComponent("command.srpguide.cleareffects_ok", new Object[0]));
                        sync(p, prog);
                        break;
                     }
                  } catch (Throwable var22) {
                  }

                  sender.sendFailure(new TranslationTextComponent("command.srpguide.cleareffects_need_getter", new Object[0]));
                  break;
               default:
                  sender.sendFailure(new TranslationTextComponent(this.getUsageKey(), new Object[0]));
            }

         }
      }
   }
}
