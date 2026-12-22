package com.example.scapeandrunparasites.util.handlers;

import net.minecraft.client.audio.BackgroundMusicSelector;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockDiseasedSponge;
import com.example.scapeandrunparasites.block.BlockParasiteSpreading;
import com.example.scapeandrunparasites.client.particle.ParticleBiomass;
import com.example.scapeandrunparasites.client.particle.ParticleBlood;
import com.example.scapeandrunparasites.client.particle.ParticleCoolerFog;
import com.example.scapeandrunparasites.client.particle.ParticleDot;
import com.example.scapeandrunparasites.client.particle.ParticleEen;
import com.example.scapeandrunparasites.client.particle.ParticleFlash;
import com.example.scapeandrunparasites.client.particle.ParticleFog;
import com.example.scapeandrunparasites.client.particle.ParticleMultipleGore;
import com.example.scapeandrunparasites.client.particle.ParticleRHappy;
import com.example.scapeandrunparasites.client.particle.ParticleRage;
import com.example.scapeandrunparasites.client.particle.ParticleSpore;
import com.example.scapeandrunparasites.client.particle.ParticleWind;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooS;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiGolem;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfPlayer;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPMusic;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.item.tool.IHaveReach;
import com.example.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.example.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import com.example.scapeandrunparasites.network.SRPPacketFog;
import com.example.scapeandrunparasites.network.SRPPacketMeleeRange;
import com.example.scapeandrunparasites.network.SRPPacketMovingSound;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.network.SRPPacketRequestEvoPhaseClient;
import com.example.scapeandrunparasites.util.EIVUtil;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPReference;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.util.convert.BeckonBlockInfestation;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.world.SRPWorldParasiteSpawner;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.fluid.Fluid;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.Level;
import org.lwjgl.glfw.GLFW;

public class SRPEventHandlerBus {
    public static float fog = 0.0F;
   public static float fogRed = 0.0F;
   public static float fogGreen = 0.0F;
   public static float fogBlue = 0.0F;
   private static final Map<Integer, Long> RICARDO_DEATH_RULE_RESTORE = new HashMap();
   private static boolean srpSoakGuard = false;
    private boolean closeG = false;
    private int counerW = 0;
    private int blockInfestedCountCooldown;
    private int blockParasiteCountCooldown;
   private int moo = 0;
   private ArrayList<Integer> worldsChecked = new ArrayList();
   private int meteor;
    private int heart;

   @SubscribeEvent
   @OnlyIn(Dist.CLIENT)
   public void onClientTick(TickEvent.ClientTickEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         if (mc.player.hasEffect(SRPPotions.INDEAF_E)) {
            int i = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
            KeyBinding var10000 = mc.options.keyUp;
            KeyBinding.set(i, false);
            var10000 = mc.options.keyDown;
            KeyBinding.set(i, false);
            var10000 = mc.options.keyLeft;
            KeyBinding.set(i, false);
            var10000 = mc.options.keyRight;
            KeyBinding.set(i, false);
            var10000 = mc.options.keyJump;
            KeyBinding.set(i, false);
         }

      }
   }

   @SubscribeEvent
   @OnlyIn(Dist.CLIENT)
   public void soundTwo(PlayStreamingSourceEvent event) {
      SRPMain.logger.debug("phase: {} s: {} ticks: {}", clientCurrentEvoPhase, event.getName(), musicTimer);
      if (SRPConfig.musicTrue) {
         if (!event.getName().contains("srparasites") && (clientCurrentEvoPhase > 0 || clientScent > 0)) {
            if (SRPConfigWorld.originActivated && clientScent <= 0 && clientVector <= 0) {
               return;
            }

            this.musicToRemove.add(event.getSound());
            SRPMain.logger.debug("added {}", event.getName());
         }

      }
   }

   public static void resetSouncTicker(int in) {
      if (in > 0) {
         if (musicTimer >= in) {
            musicTimer = in;
         }
      } else {
         Random rand = new Random();
         int atm2 = SRPConfig.musicMax - SRPConfig.musicMin + 1;
         if (atm2 <= 0 || SRPConfig.musicMax <= SRPConfig.musicMin) {
            int var2 = SRPConfig.musicMax + 1000;
         }

         int goo = rand.nextInt(atm2) + SRPConfig.musicMin;
         if (musicTimer >= goo || musicTimer <= 0) {
            musicTimer = goo;
         }
      }
   }

   @SubscribeEvent
   @OnlyIn(Dist.CLIENT)
   public void soundThree(TickEvent.PlayerTickEvent event) {
      if (SRPConfig.musicTrue) {
         if (event.phase != Phase.END) {
            if (event.side == Dist.CLIENT) {
               if (Minecraft.getInstance() != null) {
                  if (event.player.tickCount % 20 == 0) {
                     SRPMain.network.sendToServer(new SRPPacketRequestEvoPhaseClient());
                  }

                  int prev = clientVector;
                  if (clientVector > -10) {
                     --clientVector;
                  }

                  if (SRPConfigWorld.originActivated && clientVector <= 0) {
                     if (prev > 0) {
                        Minecraft.getInstance().getSoundManager().func_189520_a("", SoundCategory.MUSIC);
                     }

                  } else {
                     if (!this.musicToRemove.isEmpty()) {
                        for(int i = 0; i < this.musicToRemove.size(); ++i) {
                           if (Minecraft.getInstance().getSoundManager().func_147692_c((ISound)this.musicToRemove.get(i))) {
                              Minecraft.getInstance().getSoundManager().func_147683_b((ISound)this.musicToRemove.get(i));
                              this.musicToRemove.remove(i);
                              --i;
                           } else {
                              ++this.lockedMu;
                           }
                        }

                        if (this.lockedMu >= 100) {
                           this.musicToRemove = new ArrayList();
                        }
                     }

                     if (musicTimer >= 0) {
                        --musicTimer;
                     }

                     if (clientScent >= 0) {
                        --clientScent;
                     }

                     if (clientScent == -1) {
                        Minecraft.getInstance().getSoundManager().func_189520_a("", SoundCategory.MUSIC);
                        clientScent = -10;
                     }

                     if (musicTimer <= 0 && this.musicToRemove.isEmpty() && clientCurrentEvoPhase > 0) {
                        resetSouncTicker(0);
                        BackgroundMusicSelector evoPhaseMusic = this.getMusicPhase();
                        if (evoPhaseMusic == null) {
                           return;
                        }

                        if (clientScent <= 0) {
                           Minecraft.getInstance().getSoundManager().func_189520_a("", SoundCategory.MUSIC);
                           Minecraft.getInstance().getSoundManager().func_147682_a(PositionedSoundRecord.func_184370_a(evoPhaseMusic.func_188768_a()));
                        }
                     } else {
                        resetSouncTicker(0);
                     }

                  }
               }
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   private BackgroundMusicSelector getMusicPhase() {
      EntityPlayerSP player = Minecraft.getInstance().player;
      if (player.level.getBiome(player.blockPosition()) instanceof BiomeParasiteBase) {
         return SRPMusic.BIOME_MUSIC;
      } else {
         switch (clientCurrentEvoPhase) {
            case 1:
               return SRPMusic.EVPHASE_1_MUSIC;
            case 2:
               return SRPMusic.EVPHASE_2_MUSIC;
            case 3:
               return SRPMusic.EVPHASE_3_MUSIC;
            case 4:
               return SRPMusic.EVPHASE_4_MUSIC;
            case 5:
               return SRPMusic.EVPHASE_5_MUSIC;
            case 6:
               return SRPMusic.EVPHASE_6_MUSIC;
            case 7:
               return SRPMusic.EVPHASE_7_MUSIC;
            case 8:
               return SRPMusic.EVPHASE_8_MUSIC;
            case 9:
               return SRPMusic.EVPHASE_9_MUSIC;
            case 10:
               return SRPMusic.EVPHASE_10_MUSIC;
            default:
               return null;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent(
      priority = EventPriority.NORMAL,
      receiveCanceled = true
   )
   public void onWorldLoad(WorldEvent.Unload event) {
      clientCurrentEvoPhase = 0;
      clientScent = 0;
      fog = 0.0F;
      musicTimer = 1000;
      SRPSaveData.falseLevel = 0;
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent(
      priority = EventPriority.NORMAL,
      receiveCanceled = true
   )
   public void onEvent(EntityViewRenderEvent.FogDensity event) {
      Entity entity = event.getEntity();
      if (entity.func_70055_a(SRPBlocks.PARASITEBLOOD.get())) {
         RenderSystem.func_187430_a(FogMode.EXP);
         event.setDensity(1.0F);
         event.setCanceled(true);
      } else {
         if (fog > 0.0F && !Minecraft.getInstance().player.hasEffect(Effects.BLINDNESS)) {
            RenderSystem.func_187430_a(FogMode.EXP);
            event.setDensity(fog);
            event.setCanceled(true);
         }

      }
   }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent(
      priority = EventPriority.NORMAL,
      receiveCanceled = true
   )
   public void onEvent(EntityViewRenderEvent.FogColors event) {
      Entity entity = event.getEntity();
      if (entity.func_70055_a(SRPBlocks.PARASITEBLOOD.get())) {
         event.setRed(0.1F);
         event.setGreen(0.6F);
         event.setBlue(0.2F);
      } else {
         if ((double)fog > (double)SRPConfigWorld.biomeFogDensity * 0.2 && !Minecraft.getInstance().player.hasEffect(Effects.BLINDNESS)) {
            event.setRed(fogRed);
            event.setGreen(fogGreen);
            event.setBlue(fogBlue);
         }

      }
   }

    private static boolean isParasiteBiome(World world, BlockPos pos) {
        return SRPBiomes.BIOME_PARASITE_KEY.location().equals(world.getBiome(pos).getRegistryName());
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void onWorldLoad(WorldEvent.Load event) {
        fog = 0.0F;
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        Minecraft mc = Minecraft.getInstance();
        if (fog > 0.0F && mc.player != null && !mc.player.hasEffect(Effects.BLINDNESS)) {
            RenderSystem.fogMode(GlStateManager.FogMode.EXP);
            event.setDensity(fog);
            event.setCanceled(true);
        }
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        Minecraft mc = Minecraft.getInstance();
        if ((double) fog > (double) SRPConfigWorld.biomeFogDensity * 0.2D && mc.player != null && !mc.player.hasEffect(Effects.BLINDNESS)) {
            event.setRed(SRPConfigWorld.biomeFogRed / 255.0F);
            event.setGreen(SRPConfigWorld.biomeFogGreen / 255.0F);
            event.setBlue(SRPConfigWorld.biomeFogBlue / 255.0F);
        }
    }

   @SubscribeEvent
   public void cropGrow(BlockEvent.CropGrowEvent.Pre event) {
      if (event.getResult() != Result.DENY) {
         if (SRPConfigWorld.nodesActivated || SRPConfigSystems.useEvolution) {
            SRPWorldData data = SRPWorldData.get(event.getWorld());
            int nodeAge = data.nearestHeartAge(event.getPos(), false, 0);
            double[] nodeChance = new double[]{(double)0.0F, (double)SRPConfigWorld.nodeCropStopNodeOne, (double)SRPConfigWorld.nodeCropStopNodeTwo, (double)SRPConfigWorld.nodeCropStopNodeThree};
            if (nodeAge >= 1 && nodeAge <= 3 && event.getWorld().random.nextDouble() < nodeChance[nodeAge]) {
               event.setResult(Result.DENY);
            } else {
               int phase = SRPSaveData.get(event.getWorld()).getEvolutionPhase(SRPSaveData.getDimId(event.getWorld()));
               double[] phaseChance = new double[]{(double)0.0F, SRPConfigSystems.cropGrowStunnedOne, SRPConfigSystems.cropGrowStunnedTwo, SRPConfigSystems.cropGrowStunnedThree, SRPConfigSystems.cropGrowStunnedFour, SRPConfigSystems.cropGrowStunnedFive, SRPConfigSystems.cropGrowStunnedSix, SRPConfigSystems.cropGrowStunnedSeven, SRPConfigSystems.cropGrowStunnedEight};
               if (phase >= 1 && phase < phaseChance.length && event.getWorld().random.nextDouble() < phaseChance[phase]) {
                  event.setResult(Result.DENY);
               }

            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof PlayerEntity) {
         Entity src = event.getSource().getEntity();
         if (src instanceof EntityNogla) {
            EntityNogla nogla = (EntityNogla)src;
            if (nogla.isRicardoVariant()) {
               PlayerEntity player = (PlayerEntity)event.getEntity();
               MinecraftServer server = player.getServer();
               if (server != null) {
                  ServerWorld ws = (ServerWorld)player.level;
                  GameRules rules = ws.getGameRules();
                  boolean wasShowing = rules.getBoolean("showDeathMessages");
                  if (wasShowing) {
                     rules.func_82764_b("showDeathMessages", "false");
                     RICARDO_DEATH_RULE_RESTORE.put(SRPSaveData.getDimId(ws), ws.getGameTime() + 1L);
                  }

                  server.getPlayerList().func_148539_a(new TranslationTextComponent("death.attack.srparasites.ricardo", new Object[]{player.getDisplayName()}));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onWorldTick(TickEvent.WorldTickEvent e) {
      if (e.phase == Phase.END && !e.world.isClientSide) {
         Integer dim = SRPSaveData.getDimId(e.world);
         Long when = (Long)RICARDO_DEATH_RULE_RESTORE.get(dim);
         if (when != null && e.world.getGameTime() >= when) {
            ((ServerWorld)e.world).getGameRules().func_82764_b("showDeathMessages", "true");
            RICARDO_DEATH_RULE_RESTORE.remove(dim);
         }

      }
   }

   private static Block getDeadBloodBlock() {
      Fluid f = FluidRegistry.getFluid("deadblood");
      if (f == null) {
         return Blocks.AIR;
      } else {
         Block b = f.getBlock();
         return b == null ? Blocks.AIR : b;
      }
   }

   private static Block getDiseasedSpongeBlock() {
      return SRPBlocks.diseasedSponge.get();
   }

   private static boolean isSponge(Block b) {
      return b == Blocks.SPONGE;
   }

   @SubscribeEvent
   public void onBlockPlaced(BlockEvent.PlaceEvent e) {
      if (!e.getWorld().isClientSide) {
         tryConvertSponge(e.getWorld(), e.getPos(), e.getPlacedBlock());
      }
   }

   @SubscribeEvent
   public void onNeighborNotify(BlockEvent.NeighborNotifyEvent e) {
      if (!e.getWorld().isClientSide) {
         World world = e.getWorld();
         BlockPos pos = e.getPos();
         Block deadBlood = getDeadBloodBlock();
         Block changed = e.getState().getBlock();
         BlockState changedState = e.getState();
         if (isSponge(changed) || changed == deadBlood || isWater(changedState) || isLava(changedState)) {
            if (!srpSoakGuard) {
               srpSoakGuard = true;

               try {
                  if (changed != deadBlood) {
                     if (!isWater(changedState) && !isLava(changedState)) {
                        if (!isSponge(changed)) {
                           return;
                        }

                        for(Direction f : Direction.values()) {
                           if (world.getBlockState(pos.getCollisionShape(f)).getBlock() == deadBlood) {
                              tryConvertSponge(world, pos, changedState);
                              return;
                           }
                        }

                        return;
                     }

                     boolean touchesDeadBlood = false;

                     for(Direction f : Direction.values()) {
                        if (world.getBlockState(pos.getCollisionShape(f)).getBlock() == deadBlood) {
                           touchesDeadBlood = true;
                           break;
                        }
                     }

                     if (touchesDeadBlood) {
                        if (isWater(changedState)) {
                           BlockState stain = getParasiteStainState();
                           if (stain.getBlock() != Blocks.AIR) {
                              world.setBlock(pos, stain, 2);
                              return;
                           }
                        } else {
                           BlockState rubble = getParasiteRubbleState();
                           if (rubble.getBlock() != Blocks.AIR) {
                              world.setBlock(pos, rubble, 2);
                              return;
                           }
                        }

                        return;
                     }

                     return;
                  }

                  for(Direction f : Direction.values()) {
                     BlockPos n = pos.getCollisionShape(f);
                     BlockState st = world.getBlockState(n);
                     if (isSponge(st.getBlock())) {
                        tryConvertSponge(world, n, st);
                     } else if (isWater(st)) {
                        BlockState stain = getParasiteStainState();
                        if (stain.getBlock() != Blocks.AIR) {
                           world.setBlock(n, stain, 2);
                        }
                     } else if (isLava(st)) {
                        BlockState rubble = getParasiteRubbleState();
                        if (rubble.getBlock() != Blocks.AIR) {
                           world.setBlock(n, rubble, 2);
                        }
                     }
                  }
               } finally {
                  srpSoakGuard = false;
               }

            }
         }
      }
   }

   private static void tryConvertSponge(World world, BlockPos spongePos, BlockState spongeState) {
      if (!srpSoakGuard) {
         if (isSponge(spongeState.getBlock())) {
            Block deadBlood = getDeadBloodBlock();
            Block diseased = getDiseasedSpongeBlock();
            if (deadBlood != Blocks.AIR && diseased != Blocks.AIR) {
               boolean touching = false;

               for(Direction f : Direction.values()) {
                  if (world.getBlockState(spongePos.getCollisionShape(f)).getBlock() == deadBlood) {
                     touching = true;
                     break;
                  }
               }

               if (touching) {
                  srpSoakGuard = true;

                  try {
                     boolean absorbed = BlockDiseasedSponge.absorbDeadBlood(world, spongePos, deadBlood);
                     if (absorbed) {
                        world.setBlock(spongePos, diseased.defaultBlockState(), 2);
                     }
                  } finally {
                     srpSoakGuard = false;
                  }

               }
            }
         }
      }
   }

   private static BlockState getParasiteStainState() {
      Block b = (Block)ForgeRegistries.BLOCKS.getValue(new ResourceLocation("srparasites", "parasitestain"));
      return b != null && b != Blocks.AIR ? b.func_176203_a(1) : Blocks.AIR.defaultBlockState();
   }

   private static BlockState getParasiteRubbleState() {
      Block b = (Block)ForgeRegistries.BLOCKS.getValue(new ResourceLocation("srparasites", "parasiterubble"));
      return b != null && b != Blocks.AIR ? b.func_176203_a(7) : Blocks.AIR.defaultBlockState();
   }

   private static boolean isWater(BlockState st) {
      Material m = st.getMaterial();
      return m == Material.WATER;
   }

   private static boolean isLava(BlockState st) {
      Material m = st.getMaterial();
      return m == Material.LAVA;
   }
    @SubscribeEvent
    public void entityHeal(LivingHealEvent event) {
        if (!event.isCanceled()) {
            LivingEntity entity = event.getEntityLiving();
            if (entity != null && !entity.level.isClientSide) {
            if (entity.level.getBiome(entity.blockPosition()) instanceof BiomeParasiteBase) {
               float penaltyH;
               switch (ParasiteEventWorld.canBiomeStillExistType(entity.level, entity.blockPosition(), true)) {
                  case 2:
                     penaltyH = SRPConfigWorld.biomeTwoHealPenalty;
                     break;
                  case 3:
                     penaltyH = SRPConfigWorld.biomeThreeHealPenalty;
                     break;
                  case 4:
                     penaltyH = SRPConfigWorld.biomeFourHealPenalty;
                     break;
                  default:
                     penaltyH = SRPConfigWorld.biomeOneHealPenalty;
               }
                    if (entity instanceof EntityParasiteBase) {
                        return;
                    }
                    if (entity instanceof PlayerEntity) {
                  event.setAmount(event.getAmount() * penaltyH);
                    } else {
                        ResourceLocation regName = entity.getType().getRegistryName();
                        boolean flag = regName != null && ParasiteEventEntity.checkName(regName.toString(), SRPConfigWorld.biomeHealPenaltyBlackList, SRPConfigWorld.biomeHealPenaltyBlackListWhite);
                        if (flag) {
                            return;
                        }
                  event.setAmount(event.getAmount() * penaltyH);
                    }
                }
                if (SRPConfigSystems.useEvolution && SRPSaveData.get(entity.level).getEvolutionPhase(SRPSaveData.getDimId(entity.level)) >= SRPConfigSystems.evolutionNoParasiteHealing) {
                    event.setAmount(event.getAmount() * SRPConfigSystems.evolutionNoParasiteHealingValue);
                }
            }
        }
    }

   @SubscribeEvent
   public void entityHurt(LivingHurtEvent event) {
      LivingEntity entity = event.getEntityLiving();
      if (entity != null && !entity.level.isClientSide) {
         if (entity.hasEffect(SRPPotions.VIRA_E.get()) && SRPConfigSystems.viralEnable) {
            float amp = (float)(entity.getEffect(SRPPotions.VIRA_E.get()).getAmplifier() + 1);
            float damage = event.getAmount();
            event.setAmount(damage + damage * amp * SRPConfigSystems.viralAmount);
         }

         if (entity.hasEffect(SRPPotions.OVERHEATING_E) && (event.getSource() == DamageSource.ON_FIRE || event.getSource() == DamageSource.IN_FIRE)) {
            float amp = (float)(entity.getEffect(SRPPotions.OVERHEATING_E).getAmplifier() + 1);
            float damage = event.getAmount();
            event.getSource().bypassMagic();
            event.setAmount(damage + damage * amp * 1.0F);
         }

         if (event.getSource().getEntity() instanceof LivingEntity) {
            LivingEntity mob = (LivingEntity)event.getSource().getEntity();
            if (mob.hasEffect(SRPPotions.MUSCLEOUT_E)) {
               float amp = (float)mob.getEffect(SRPPotions.MUSCLEOUT_E).getAmplifier() + 1.0F;
               event.setAmount(event.getAmount() * SRPConfigSystems.muscleoutDamageOut * amp);
            }
         }

         if (entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)entity;
            event.setAmount(this.playerArmor(player, event.getAmount(), event.getSource()));
         }

      }
   }

   private float playerArmor(PlayerEntity player, float damageV, DamageSource source) {
      float red = 0.0F;
      String damage = "";
      byte type = 0;
      boolean needCheckP = true;
      boolean paraA = false;

      for(ItemStack itemstack : player.inventory.armor) {
         if (itemstack.getItem() instanceof WeaponToolArmorBase) {
            paraA = true;
            if (needCheckP && source.getEntity() != null) {
               if (source == DamageSource.IN_FIRE || source == DamageSource.ON_FIRE || player.isOnFire()) {
                  return damageV * SRPConfig.firemultyplier;
               }

               if (source.getEntity() instanceof PlayerEntity) {
                  damage = source.getEntity().getString();
               } else if (source.getEntity() instanceof LivingEntity) {
                  damage = EntityList.getType(source.getEntity()).toString();
               } else {
                  damage = source.msgId;
                  type = 2;
               }

               needCheckP = false;
            }

            ArrayList<String> resistanceS = new ArrayList();
            ArrayList<Integer> resistanceI = new ArrayList();
            CompoundNBT compound = itemstack.getTag();
            boolean lag = ((WeaponToolArmorBase)itemstack.getItem()).canCall();
            if (compound == null) {
               compound = new CompoundNBT();
            }

            if (compound.contains("sprresistanceb", 99)) {
               lag = compound.getBoolean("sprresistanceb");
            }

            if (compound.contains("sprresistances")) {
               ListNBT allResS = compound.getList("sprresistances", 10);
               ListNBT allResI = compound.getList("sprresistancei", 10);
               if (allResS.size() != allResI.size()) {
                  return damageV;
               }

               for(int i = 0; i < allResS.size(); ++i) {
                  CompoundNBT resT = allResS.getCompound(i);
                  String res = resT.getString("resistance" + i);
                  resistanceS.add(i, res);
                  CompoundNBT resU = allResI.getCompound(i);
                  int resi = resU.getInt("resistance" + i);
                  resistanceI.add(i, resi);
               }
            }

            red += (float)this.hasResistance(damage, resistanceS, resistanceI, lag, player.level.random, type) * (lag ? SRPConfig.sentientPointReduction : SRPConfig.livingPointReduction);
            if (resistanceS.size() != resistanceI.size()) {
               return damageV;
            }

            ListNBT allResS = new ListNBT();
            ListNBT allResI = new ListNBT();

            for(int i = 0; i < resistanceS.size(); ++i) {
               String res = (String)resistanceS.get(i);
               CompoundNBT resT = new CompoundNBT();
               resT.putString("resistance" + i, res);
               allResS.add(resT);
               int resi = (Integer)resistanceI.get(i);
               CompoundNBT resU = new CompoundNBT();
               resU.putInt("resistance" + i, resi);
               allResI.add(resU);
            }

            compound.put("sprresistances", allResS);
            compound.put("sprresistancei", allResI);
            compound.putBoolean("sprresistanceb", lag);
            if (compound.contains("srphits")) {
               int key = (int)((float)compound.getInt("srphits") + damageV);
               compound.putInt("srphits", key);
            } else {
               compound.putInt("srphits", (int)damageV);
            }

            itemstack.setTag(compound);
         }
      }

      red *= damageV;
      damageV = Math.max(damageV - red, 0.0F);
      if (source.getEntity() instanceof LivingEntity && paraA && SRPConfig.armorCoth) {
         SRPPotions.applyStackPotion(SRPPotions.COTH_E.get(), (LivingEntity)source.getEntity(), 400, 2);
      }

      return damageV;
   }
    private int hasResistance(String damage, ArrayList<String> resistanceS, ArrayList<Integer> resistanceI, boolean stage, Random rand, byte type) {
        if (this.checkList(damage, type)) {
            return 0;
        } else {
            double getChanceLearn = stage ? SRPConfig.sentientChanceLe : SRPConfig.livingChanceLe;
            if (getChanceLearn > rand.nextDouble()) {
                this.addResistance(damage, resistanceS, resistanceI, stage);
            }
            for (int i = 0; resistanceS.size() > i; ++i) {
                if (resistanceS.get(i).equals(damage)) {
                    int tage = SRPConfig.livingPointCap;
                    if (stage) {
                        tage = SRPConfig.sentientPointCap;
                    }
                    return Math.min(resistanceI.get(i), tage);
                }
            }
            return 0;
        }
    }
    private void addResistance(String damage, ArrayList<String> resistanceS, ArrayList<Integer> resistanceI, boolean stage) {
        boolean flag = true;
        for (int i = 0; resistanceS.size() > i; ++i) {
            if (resistanceS.get(i).equals(damage)) {
                int iiii = resistanceI.get(i) + 1;
                resistanceI.set(i, iiii);
                flag = false;
                break;
            }
        }
        if (flag) {
            int lim = SRPConfig.livingDamageCap;
            if (stage) {
                lim = SRPConfig.sentientDamageCap;
            }
            if (resistanceS.size() >= lim) {
                return;
            }
            resistanceS.add(damage);
            resistanceI.add(1);
        }
    }
    private boolean checkList(String damage, byte type) {
        switch (type) {
            case 0:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.armorDamageTypeBlackListMob, SRPConfig.armorDamageTypeBlackListWhite)) {
                    return true;
                }
                break;
            case 2:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.armorDamageTypeBlackListElse, SRPConfig.armorDamageTypeBlackListWhite)) {
                    return true;
                }
                break;
            default:
                return false;
        }
        return false;
    }
    @OnlyIn(Dist.CLIENT)
    // @SubscribeEvent
    public static void stitchEventPre(TextureStitchEvent.Pre event) { // public void stitchEventPre(TextureStitchEvent.Pre event) {
        if (event.getMap().location().equals(net.minecraft.client.renderer.texture.AtlasTexture.LOCATION_PARTICLES)) {
      event.getMap().addSprite(ParticleEen.RED);
      event.getMap().addSprite(ParticleDot.DOT);
      event.getMap().addSprite(ParticleRHappy.REDHAPPY);
      event.getMap().addSprite(ParticleFlash.FLASH);
      event.getMap().addSprite(ParticleBlood.BLOOD1);
      event.getMap().addSprite(ParticleBlood.BLOOD2);
      event.getMap().addSprite(ParticleBlood.BLOOD_LAND);
      event.getMap().addSprite(ParticleSpore.WHITE1);
      event.getMap().addSprite(ParticleSpore.WHITE2);
      event.getMap().addSprite(ParticleSpore.WHITE3);
      event.getMap().addSprite(ParticleSpore.WHITE4);
      event.getMap().addSprite(ParticleMultipleGore.ASSIMILATED1);
      event.getMap().addSprite(ParticleMultipleGore.ASSIMILATED2);
      event.getMap().addSprite(ParticleMultipleGore.ASSIMILATED3);
      event.getMap().addSprite(ParticleMultipleGore.PURE1);
      event.getMap().addSprite(ParticleMultipleGore.PURE2);
      event.getMap().addSprite(ParticleMultipleGore.PURE3);
      event.getMap().addSprite(ParticleMultipleGore.PRIMITIVE1);
      event.getMap().addSprite(ParticleMultipleGore.PRIMITIVE2);
      event.getMap().addSprite(ParticleMultipleGore.PRIMITIVE3);
      event.getMap().addSprite(ParticleMultipleGore.ADAPTED1);
      event.getMap().addSprite(ParticleMultipleGore.ADAPTED2);
      event.getMap().addSprite(ParticleMultipleGore.ADAPTED3);
      event.getMap().addSprite(ParticleMultipleGore.VOMIT1);
      event.getMap().addSprite(ParticleMultipleGore.VOMIT2);
      event.getMap().addSprite(ParticleMultipleGore.VOMIT3);
      event.getMap().addSprite(ParticleMultipleGore.VOMIT4);
      event.getMap().addSprite(ParticleMultipleGore.VOMIT5);
      event.getMap().addSprite(ParticleMultipleGore.VOMIT6);
      event.getMap().addSprite(ParticleBiomass.BIOMASS1);
      event.getMap().addSprite(ParticleBiomass.BIOMASS2);
      event.getMap().addSprite(ParticleBiomass.BIOMASS3);
      event.getMap().addSprite(ParticleBiomass.BIOMASS4);
      event.getMap().addSprite(ParticleWind.WIND1);
      event.getMap().addSprite(ParticleWind.WIND2);
      event.getMap().addSprite(ParticleWind.WIND3);
      event.getMap().addSprite(ParticleWind.WIND4);
      event.getMap().addSprite(ParticleWind.WIND5);
      event.getMap().addSprite(ParticleWind.WIND6);
      event.getMap().addSprite(ParticleWind.WIND7);
      event.getMap().addSprite(ParticleWind.WIND8);
      event.getMap().addSprite(ParticleWind.WIND9);
      event.getMap().addSprite(ParticleWind.WIND10);
      event.getMap().addSprite(ParticleWind.WIND11);
      event.getMap().addSprite(ParticleWind.WIND12);
      event.getMap().addSprite(ParticleWind.WIND13);
      event.getMap().addSprite(ParticleCoolerFog.FOG_INTRO1);
      event.getMap().addSprite(ParticleCoolerFog.FOG_INTRO2);
      event.getMap().addSprite(ParticleCoolerFog.FOG_INTRO3);
      event.getMap().addSprite(ParticleCoolerFog.FOG_INTRO4);
      event.getMap().addSprite(ParticleCoolerFog.FOG_INTRO5);
      event.getMap().addSprite(ParticleCoolerFog.FOG1);
      event.getMap().addSprite(ParticleCoolerFog.FOG2);
      event.getMap().addSprite(ParticleCoolerFog.FOG3);
      event.getMap().addSprite(ParticleCoolerFog.FOG4);
      event.getMap().addSprite(ParticleRage.RAGE1);
      event.getMap().addSprite(ParticleRage.RAGE2);
      event.getMap().addSprite(ParticleRage.RAGE3);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleFog.PARTICLES_TEXTURE);
        }
    }

    @SubscribeEvent
    public void playerFishing(ItemFishedEvent event) {
        if (!event.getEntity().level.isClientSide && SRPConfigSystems.useEvolution) {
            if (SRPSaveData.get(event.getEntity().level).getEvolutionPhase(SRPSaveData.getDimId(event.getEntity().level)) >= SRPConfigSystems.evolutionStopFishing) {
                event.setCanceled(true);
            }
        }
    }
    @SubscribeEvent
    public void itemEntity(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof LivingEntity && !event.getWorld().isClientSide) {
            ItemStack stack = event.getItemStack();
            ResourceLocation regName = stack.getItem().getRegistryName();
            if (regName == null) {
                return;
            }
            String item = regName.toString();
            for (int i = 0; SRPConfigSystems.COTHItemPrevent.length > i; ++i) {
                String[] atm = SRPConfigSystems.COTHItemPrevent[i].split(";");
                if (atm[0].equals(item)) {
                    int dur = Integer.parseInt(atm[2]);
                    LivingEntity target = (LivingEntity) event.getTarget();
                    if (!event.getPlayer().abilities.instabuild) {
                        stack.shrink(1);
                        double chance = Double.parseDouble(atm[1]);
                        if (chance > event.getWorld().random.nextDouble()) {
                            target.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), dur * 20, 0));
                            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(target.getX(), target.getY(), target.getZ(), target.getBbWidth(), target.getBbHeight(), (byte) 3));
                        }
                    } else {
                        target.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), dur * 20, 0));
                        SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(target.getX(), target.getY(), target.getZ(), target.getBbWidth(), target.getBbHeight(), (byte) 3));
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void itemPlayer(LivingEntityUseItemEvent.Start event) {
        if (event.getEntityLiving() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) event.getEntityLiving();
            if (player.hasEffect(SRPPotions.FEAR_E.get()) && SRPConfigSystems.fearActive) {
                EffectInstance fear = player.getEffect(SRPPotions.FEAR_E.get());
                ResourceLocation heldReg = player.getItemBySlot(EquipmentSlotType.MAINHAND).getItem().getRegistryName();
                String heldName = heldReg != null ? heldReg.toString() : "";
                if (fear != null && fear.getAmplifier() >= 1 && (double) SRPConfigSystems.fearItemChance > player.level.random.nextDouble() && !ParasiteEventEntity.checkName(heldName, SRPConfigSystems.fearItemBlackList, SRPConfigSystems.fearItemBlackListWhite)) {
                    player.displayClientMessage(new TranslationTextComponent("message.srparasites.fearitem").withStyle(Style.EMPTY.withColor(TextFormatting.RED)), true);
                    event.setDuration(-1);
                    event.setCanceled(true);
                    return;
                }
                if (event.getItem().getItem() instanceof BlockItem) {
                }
            }
        }
    }
    @SubscribeEvent
    public void blockPlayer(PlayerInteractEvent.RightClickBlock event) {
        PlayerEntity player = event.getPlayer();
        if (player != null) {
            if (player.hasEffect(SRPPotions.FEAR_E.get()) && SRPConfigSystems.fearActive) {
                EffectInstance fear = player.getEffect(SRPPotions.FEAR_E.get());
                if (fear != null && fear.getAmplifier() >= 2 && (double) SRPConfigSystems.fearBlockChance > player.level.random.nextDouble()) {
                    player.displayClientMessage(new TranslationTextComponent("message.srparasites.fearblock").withStyle(Style.EMPTY.withColor(TextFormatting.RED)), true);
                    event.setUseBlock(Result.DENY);
                } else if (fear != null && fear.getAmplifier() >= 1 && (double) SRPConfigSystems.fearItemChance > player.level.random.nextDouble()) {
                    player.displayClientMessage(new TranslationTextComponent("message.srparasites.fearitem").withStyle(Style.EMPTY.withColor(TextFormatting.RED)), true);
                    event.setUseItem(Result.DENY);
                }
            }
        }
    }

   @SubscribeEvent
   public void entityPlayer(PlayerInteractEvent.EntityInteractSpecific event) {
   }
    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void guiPlayer(GuiOpenEvent event) {
        Minecraft mc = Minecraft.getInstance();
        PlayerEntity player = mc.player;
        if (player != null && event.getGui() != null) {
            if (!player.isSpectator() && !event.getGui().isPauseScreen()) {
                EffectInstance fear = player.getEffect(SRPPotions.FEAR_E.get());
                if (fear != null && SRPConfigSystems.fearActive && !player.abilities.invulnerable && fear.getAmplifier() >= 3 && (double) SRPConfigSystems.fearInvChance > player.level.random.nextDouble()) {
                    player.displayClientMessage(new TranslationTextComponent("message.srparasites.feargui"), true);
                    this.closeG = true;
                }
            }
        }
    }
    @SubscribeEvent
    public void mobFear(LivingDamageEvent event) {
        LivingEntity in = event.getEntityLiving();
      if (in != null && SRPConfigSystems.fearActive) {
         if (in.hasEffect(SRPPotions.FEAR_E.get())) {
            int amp = in.getEffect(SRPPotions.FEAR_E.get()).getAmplifier() + 1;
                EffectInstance fear = in.getEffect(SRPPotions.FEAR_E.get());
                int amp = fear != null ? fear.getAmplifier() : 0;
                if (event.getSource() == DamageSource.FALL && SRPConfigSystems.fearFallDamage != 0.0F) {
               event.setAmount(event.getAmount() * SRPConfigSystems.fearFallDamage * (float)amp);
                }
            if (SRPConfigSystems.fearAirDamage != 0.0F) {
               if (SRPConfigSystems.fearUnfair) {
                  if (!in.onGround) {
                     event.setAmount(event.getAmount() * SRPConfigSystems.fearAirDamage * (float)amp);
                }
               } else {
                  boolean inFluidOrSupport = in.isInWater() || in.isInLava() || in.onClimbable() || in.isPassenger();
                  if (!inFluidOrSupport) {
                     boolean creativeFlying = false;
                     boolean elytraFlying = false;
                     if (in instanceof PlayerEntity) {
                        PlayerEntity p = (PlayerEntity)in;
                        creativeFlying = p.abilities.flying;
                        elytraFlying = p.func_184613_cA();
                     }

                     float MIN_FALL_DISTANCE = 2.0F;
                     boolean descending = in.yd < (double)0.0F;
                     boolean trueAirborne = creativeFlying || elytraFlying || !in.onGround && descending && in.fallDistance >= 2.0F;
                     if (trueAirborne) {
                        event.setAmount(event.getAmount() * SRPConfigSystems.fearAirDamage * (float)amp);
                    }
                }
            }
        }
    }
      }
   }

   @SubscribeEvent
   public void onEntitySpawn(EntityJoinWorldEvent event) {
      if (event.getEntity() != null) {
         if (event.getEntity() instanceof LivingEntity && !event.getEntity().level.isClientSide) {
            if (event.getEntity() instanceof PlayerEntity) {
               return;
            }

            String mobname;
            try {
               mobname = EntityList.getType(event.getEntity()).toString();
            } catch (Exception var7) {
               SRPMain.logger.log(Level.ERROR, "Problem with spawning entity");
               return;
            }

            CompoundNBT tags = event.getEntity().getEntityData();
            boolean parasite = event.getEntity() instanceof EntityParasiteBase;
            boolean flagNC = SRPConfigWorld.nodesActivated || SRPConfigWorld.coloniesActivated || SRPConfigSystems.useEvolution;
            SRPWorldData data = null;
            if (flagNC) {
               data = SRPWorldData.get(event.getWorld());
            }

            if (SRPConfigWorld.nodesActivated && SRPConfigSystems.cothActive && data.nearestHeartAge(event.getEntity().blockPosition(), false, 0) != -1) {
               ((LivingEntity)event.getEntity()).addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
            }

            if (!tags.contains("srpcothimmunity") && SRPConfigSystems.cothActive && !parasite) {
               this.writeCOTHTag((LivingEntity)event.getEntity(), mobname, tags);
            }

            if (parasite) {
               this.setNewParasiteTask((EntityParasiteBase)event.getEntity(), mobname, flagNC, data);
            } else if (event.getEntity() instanceof CreatureEntity) {
               this.setNewCreatureTask((CreatureEntity)event.getEntity(), mobname);
            }
         }

      }
   }
    private void writeCOTHTag(LivingEntity in, String mobname, CompoundNBT tags) {
        if (in instanceof ArmorStandEntity) {
            tags.putInt("srpcothimmunity", 0);
        } else if (ParasiteEventEntity.checkName(mobname, SRPConfigSystems.COTHImmuneList, SRPConfigSystems.COTHImmuneListWhite)) {
            tags.putInt("srpcothimmunity", 0);
        } else {
            tags.putInt("srpcothimmunity", 1);
        }
        this.setCOTH(in, SRPSaveData.get(in.level).getEvolutionPhase(SRPSaveData.getDimId(in.level)));
    }

   private void setNewParasiteTask(EntityParasiteBase entity, String mobname, boolean flagNC, SRPWorldData data) {
      SRPSaveData dataS = SRPSaveData.get(entity.level);
      if (!entity.spawnedByColo) {
         entity.spawnedByColo = true;
         switch (dataS.getChoice()) {
            case 2:
               this.changeAttribute(entity, Attributes.MAX_HEALTH, (double)3.0F);
               this.changeAttribute(entity, Attributes.ARMOR, (double)3.0F);
               this.changeAttribute(entity, Attributes.ATTACK_DAMAGE, (double)3.0F);
               this.changeAttribute(entity, Attributes.field_111266_c, (double)3.0F);
               break;
            case 3:
               this.changeAttribute(entity, Attributes.MAX_HEALTH, (double)10.0F);
               this.changeAttribute(entity, Attributes.ARMOR, (double)10.0F);
               this.changeAttribute(entity, Attributes.ATTACK_DAMAGE, (double)10.0F);
               this.changeAttribute(entity, Attributes.field_111266_c, (double)10.0F);
         }

         entity.applyBonuses(dataS, entity.level);
         this.applyDislo(entity, dataS, SRPSaveData.getDimId(entity.level));
         this.applyColony(entity, data.totalColonyPoints(0));
         this.applyNode(entity, data.totalNodePoints(0));
         if (entity instanceof EntityPMalleable) {
            EntityPMalleable uwu = (EntityPMalleable)entity;
            String damage = data.getMostCommonDamageS();
            if (damage != null) {
               int times = data.getMostCommonDamageI();

               while(times > 0) {
                  --times;
                  uwu.addResistance(damage);
               }

               uwu.increaseDamageCap(1);
               uwu.colonySpawned = true;
            }
         }

         if (entity instanceof EntityCanHaveBodies) {
            EntityCanHaveBodies head = (EntityCanHaveBodies)entity;
            if (head.getCanF()) {
               int len = head.getBodyLength();
               EntityCanHaveBodies current = head;

               for(int i = 0; i < len; ++i) {
                  EntityCanHaveBodies entityWithBodies = head.getAnotherBody(entity.level);
                  entityWithBodies.setCanF(false);
                  entityWithBodies.setFollowing(current);
                  entityWithBodies.copyCopy(current);
                  entityWithBodies.onSpawn(entity.level.finalizeSpawn(new BlockPos(entity)), (ILivingEntityData)null);
                  entity.level.addFreshEntity(entityWithBodies.getEntity());
                  entityWithBodies.setBodyNumber(i + 1);
                  if (len - 1 == i) {
                     entityWithBodies.setBodyTail(true);
                  }

                  current = entityWithBodies;
               }
            }
         }
      }

      if (SRPConfig.parasiteGriefing.length != 0) {
         String[] task = new String[4];

         for(int i = 0; i < SRPConfig.parasiteGriefing.length; ++i) {
            if (SRPConfig.parasiteGriefing[i] != null) {
               task = SRPConfig.parasiteGriefing[i].split(";");
               if (task[0].equals(mobname)) {
                  if (entity instanceof EntityPStationary) {
                     entity.setSkillBreakBlocksValues(Float.parseFloat(task[1]), MathHelper.ceil(entity.height), Integer.parseInt(task[3]));
                  } else {
                     entity.setSkillBreakBlocksValues(Float.parseFloat(task[1]), MathHelper.ceil(entity.height), Integer.parseInt(task[3]));
                     entity.goalSelector.addGoal(9, new EntityAISkill(entity, Integer.parseInt(task[2]), 64, false, 13));
                  }
                  break;
               }
            }
         }
      }

      if (entity instanceof EntityPInfected && SRPConfigSystems.generationUse) {
         entity.setHealth(entity.getHealth() * this.getSimCOTHMod(SRPSaveData.get(entity.level), entity.level));
      }

   }

   private void applyDislo(EntityParasiteBase in, SRPSaveData dataTwo, int id) {
      int[] killa = dataTwo.getDisloValues(id);
      if (SRPConfigSystems.disloSummonByDeath && !in.disloNumberTwo && killa[2] > 0) {
         in.disloNumberTwo = true;
      }

      if (SRPConfigSystems.disloPotiEff && !in.disloNumberThree && killa[3] > 0) {
         in.disloNumberThree = true;
         int amp = dataTwo.getCurrentCode(id, 3);
         String here = SRPConfigSystems.disloPotiEffEffects[in.level.random.nextInt(SRPConfigSystems.disloPotiEffEffects.length)];
         Effect potion = Effect.func_180142_b(here);
         if (potion != null) {
            in.addEffect(new EffectInstance(potion, dataTwo.getCurrentCodeDuration(id, 3) * 20 + 50, amp));
         }
      }

      if (SRPConfigSystems.dislostats && !in.disloNumberFour && killa[4] > 0) {
         in.disloNumberFour = true;
         int multip = dataTwo.getCurrentCode(id, 4);
         in.getAttribute(Attributes.MAX_HEALTH).setBaseValue(in.getAttribute(Attributes.MAX_HEALTH).getBaseValue() * (double)(1 + multip));
         in.getAttribute(Attributes.ARMOR).setBaseValue(in.getAttribute(Attributes.ARMOR).getBaseValue() * (double)(1 + multip));
         in.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(in.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * (double)(1 + multip));
      }

      if (SRPConfigSystems.disloItemDura && !in.disloNumberSix && killa[6] > 0) {
         in.disloNumberSix = true;
      }

      if (SRPConfigSystems.disloHealingDeath && !in.disloNumberSeven && killa[7] > 0) {
         in.disloNumberSeven = true;
      }

      if (SRPConfigSystems.disloDamageDeath && !in.disloNumberEight && killa[8] > 0) {
         in.disloNumberEight = true;
      }

      if (SRPConfigSystems.disloFoodDeath && !in.disloNumberNine && killa[9] > 0) {
         in.disloNumberNine = true;
      }

      if (SRPConfigSystems.disloParasiteNoPotion && in.disloNumberEleven <= 0 && killa[11] > 0) {
         in.disloNumberEleven = dataTwo.getCurrentCodeDuration(id, 11) * 20 + 50;
      }

      if (SRPConfigSystems.disloGrowlNoise && in.disloNumberFifteen <= 0 && killa[15] > 0) {
         in.disloNumberFifteen = dataTwo.getCurrentCodeDuration(id, 15) * 20 + 50;
         in.getEntityData().set(EntityParasiteBase.DISLO15, true);
      }

      if (SRPConfigSystems.disloWalkNoise && in.disloNumberSixteen <= 0 && killa[16] > 0) {
         in.disloNumberSixteen = dataTwo.getCurrentCodeDuration(id, 16) * 20 + 50;
      }

      if (SRPConfigSystems.disloShieldFood && in.disloNumberSeventeen <= 0 && killa[17] > 0) {
         in.disloNumberSeventeen = dataTwo.getCurrentCodeDuration(id, 17) * 20 + 50;
      }

      if (SRPConfigSystems.disloLootXpCanc && !in.disloNumberEighteen && killa[18] > 0) {
         in.disloNumberEighteen = true;
      }

      if (SRPConfigSystems.disloKillcountInc && in.disloNumberNineteen <= 0 && killa[19] > 0) {
         in.disloNumberNineteen = dataTwo.getCurrentCodeDuration(id, 19) * 20 + 50;
         in.disloNumberNineteenValue = (double)killa[19];
      }

      if (SRPConfigSystems.disloGiveBodies && killa[20] > 0) {
         if (in instanceof EntityInhooM) {
            ((EntityInhooM)in).disloNumberTwenty = true;
         }

         if (in instanceof EntityInhooS) {
            ((EntityInhooS)in).disloNumberTwenty = true;
         }
      }

      if (SRPConfigSystems.disloBurningDeath && !in.disloNumberTwentyone && killa[21] > 0) {
         in.disloNumberTwentyone = true;
      }

      if (SRPConfigSystems.disloSameVersionDyeing && !in.disloNumberTwentytwo && killa[22] > 0) {
         in.disloNumberTwentytwo = true;
      }

   }

   private void applyColony(EntityParasiteBase in, int totalColonyPoints) {
      if (totalColonyPoints != 0) {
         double bonus = (double)((float)totalColonyPoints / SRPConfigWorld.colonyExtraHealthPoint * SRPConfigWorld.colonyExtraHealthValue);
         this.changeAttribute(in, Attributes.MAX_HEALTH, bonus);
         in.setHealth((float)in.getAttribute(Attributes.MAX_HEALTH).getBaseValue());
         bonus = (double)((float)totalColonyPoints / SRPConfigWorld.colonyExtraArmorPoint * SRPConfigWorld.colonyExtraArmorValue);
         this.changeAttribute(in, Attributes.ARMOR, bonus);
         bonus = (double)((float)totalColonyPoints / SRPConfigWorld.colonyExtraDamagePoint * SRPConfigWorld.colonyExtraDamageValue);
         this.changeAttribute(in, Attributes.ATTACK_DAMAGE, bonus);
         bonus = (double)((float)totalColonyPoints / SRPConfigWorld.colonyExtraKDResPoint * SRPConfigWorld.colonyExtraKDResValue);
         this.changeAttribute(in, Attributes.field_111266_c, bonus);
         bonus = (double)((float)totalColonyPoints / SRPConfigWorld.colonyDamageCapPoint * SRPConfigWorld.colonyDamageCapValue);
         in.damageCap = (int)((double)in.damageCap + (double)in.damageCap * bonus);
      }
   }

   private void changeAttribute(EntityParasiteBase in, Attribute stat, double bonus) {
      double base = in.getAttribute(stat).getBaseValue();
      in.getAttribute(stat).setBaseValue(base + base * bonus);
   }

   private void applyNode(EntityParasiteBase in, int totalPoints) {
      if (totalPoints != 0) {
         String[] here = new String[3];

         for(String i : SRPConfigWorld.potionEffectForNodes) {
            here = i.split(";");
            int level = Integer.parseInt(here[0]);
            if (totalPoints >= level) {
               int amp = Integer.parseInt(here[2]);
               Effect potion = Effect.func_180142_b(here[1]);
               if (potion != null) {
                  in.addEffect(new EffectInstance(potion, 7777, amp));
               }
            }
         }

      }
   }

   private float getSimCOTHMod(SRPSaveData data, World world) {
      switch (data.getGeneration(SRPSaveData.getDimId(world))) {
         case 0:
            return SRPConfigSystems.generationCOTH0;
         case 1:
            return SRPConfigSystems.generationCOTH1;
         case 2:
            return SRPConfigSystems.generationCOTH2;
         case 3:
            return SRPConfigSystems.generationCOTH3;
         case 4:
            return SRPConfigSystems.generationCOTH4;
         case 5:
            return SRPConfigSystems.generationCOTH5;
         default:
            return 1.0F;
      }
   }

   @SubscribeEvent
   public void onEntityMount(EntityMountEvent event) {
      if (event.getEntityBeingMounted() != null && event.getEntityMounting() != null) {
         if (event.getEntityBeingMounted().isAlive()) {
            if (event.getEntityMounting() instanceof PlayerEntity && event.getEntityBeingMounted() instanceof EntityHiGolem) {
               PlayerEntity player = (PlayerEntity)event.getEntityMounting();
               if (!player.abilities.invulnerable && player.getHealth() > 0.0F && event.isDismounting()) {
                  event.setCanceled(true);
               }
            }

         }
      }
   }
    private void setNewCreatureTask(CreatureEntity entity, String mobname) {
        if (ParasiteEventEntity.checkName(mobname, SRPConfig.entitiesWillAttack, SRPConfig.entitiesWillAttackWhite)) {
            entity.targetSelector.addGoal(5, new NearestAttackableTargetGoal(entity, EntityParasiteBase.class, true));
        } else if (ParasiteEventEntity.checkName(mobname, SRPConfig.entitiesWillAvoid, SRPConfig.entitiesWillAvoidWhite)) {
            entity.goalSelector.addGoal(5, new AvoidEntityGoal(entity, EntityParasiteBase.class, 12.0F, 0.8D, 0.8D));
        }
    }
    private void setCOTH(LivingEntity target, byte evo) {
        if (!target.isBaby()) {
            Random rand = new Random();
            switch (evo) {
                case 1:
                    if (SRPConfigSystems.mobSpawningCOTHChanceOne > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
                case 2:
                    if (SRPConfigSystems.mobSpawningCOTHChanceTwo > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
                case 3:
                    if (SRPConfigSystems.mobSpawningCOTHChanceThree > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
                case 4:
                    if (SRPConfigSystems.mobSpawningCOTHChanceFour > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
                case 5:
                    if (SRPConfigSystems.mobSpawningCOTHChanceFive > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
                case 6:
                    if (SRPConfigSystems.mobSpawningCOTHChanceSix > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
                case 7:
                    if (SRPConfigSystems.mobSpawningCOTHChanceSeven > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
                case 8:
                    if (SRPConfigSystems.mobSpawningCOTHChanceEight > rand.nextDouble()) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                    break;
            }
        }
    }

   @SubscribeEvent(
      priority = EventPriority.NORMAL,
      receiveCanceled = true
   )
   public void serverTick(TickEvent.ServerTickEvent event) {
      if (event.phase != Phase.END) {
         if (BeckonBlockInfestation.blockInfestedCount > SRPConfig.BlockInfestedLimit) {
            ++this.blockInfestedCountCooldown;
            if (this.blockInfestedCountCooldown > SRPConfig.BlockInfestedLimitCD) {
               this.blockInfestedCountCooldown = 0;
               BeckonBlockInfestation.blockInfestedCount = 0;
            }
         }

         if (BlockParasiteSpreading.blockParasiteCount > SRPConfig.BlockParasiteLimit) {
            ++this.blockParasiteCountCooldown;
            if (this.blockParasiteCountCooldown > SRPConfig.BlockParasiteLimitCD) {
               this.blockParasiteCountCooldown = 0;
               BlockParasiteSpreading.blockParasiteCount = 0;
            }
         }

         ++this.counerW;
         if (SRPConfigWorld.originWorldCheckDebugSpeed > 0) {
            this.counerW += SRPConfigWorld.originWorldCheckDebugSpeed;
         }

         --ParasiteEventWorld.disloCool;
         if (this.counerW > SRPConfig.dayTickValue && (SRPConfigWorld.nodesActivated || SRPConfigWorld.coloniesActivated || SRPConfigSystems.useEvolution || SRPConfigWorld.originActivated)) {
            MinecraftServer ser = FMLCommonHandler.instance().getMinecraftServerInstance();
            if (ser.field_71305_c.length > 0) {
               SRPSaveData dat = SRPSaveData.get(ser.field_71305_c[0], 89);
               dat.addUpdateNumber(1);
            }

            this.worldsChecked = new ArrayList();
            this.counerW = -150;
         }

      }
   }

   @SubscribeEvent
   public void setLoot(LivingDropsEvent event) {
      if (event.getEntityLiving() instanceof EntityParasiteBase) {
         if (!event.getEntityLiving().level.getGameRules().getBoolean("doMobLoot")) {
            return;
         }

         if (event.getEntityLiving().hasEffect(SRPPotions.DEBAR_E.get())) {
            return;
         }

         EntityParasiteBase mob = (EntityParasiteBase)event.getEntityLiving();
         if (mob.disloNumberEighteen && SRPSaveData.get(event.getEntityLiving().level).getCurrentCode(SRPSaveData.getDimId(event.getEntityLiving().level), 18) > 0) {
            return;
         }

         switch (mob.getParasiteIDRegister()) {
            case 1:
               this.loot(event, SRPConfigMobs.shycoLoot);
               return;
            case 2:
               this.loot(event, SRPConfigMobs.dorpaLoot);
               return;
            case 3:
               this.loot(event, SRPConfigMobs.ratholLoot);
               return;
            case 4:
               this.loot(event, SRPConfigMobs.emanaLoot);
               return;
            case 5:
               this.loot(event, SRPConfigMobs.LodoLoot);
               return;
            case 6:
               this.loot(event, SRPConfigMobs.infhumanLoot);
               return;
            case 7:
               this.loot(event, SRPConfigMobs.hullLoot);
               return;
            case 8:
               this.loot(event, SRPConfigMobs.canraLoot);
               return;
            case 9:
               this.loot(event, SRPConfigMobs.alafhaLoot);
               return;
            case 10:
               this.loot(event, SRPConfigMobs.noglaLoot);
               return;
            case 11:
               this.loot(event, SRPConfigMobs.butholLoot);
               return;
            case 12:
               this.loot(event, SRPConfigMobs.mudoLoot);
               return;
            case 13:
               this.loot(event, SRPConfigMobs.infcowLoot);
               return;
            case 14:
               this.loot(event, SRPConfigMobs.infsheepLoot);
               return;
            case 15:
               this.loot(event, SRPConfigMobs.infwolfLoot);
               return;
            case 16:
               this.loot(event, SRPConfigMobs.venkrolLoot);
               return;
            case 17:
               this.loot(event, SRPConfigMobs.zetmoLoot);
               return;
            case 18:
               this.loot(event, SRPConfigMobs.venkrolsiiLoot);
               return;
            case 19:
               this.loot(event, SRPConfigMobs.venkrolsiiiLoot);
               return;
            case 20:
               this.loot(event, SRPConfigMobs.terlaLoot);
               return;
            case 21:
               this.loot(event, SRPConfigMobs.infwolfheadLoot);
               return;
            case 22:
               this.loot(event, SRPConfigMobs.infsheepheadLoot);
               return;
            case 23:
               this.loot(event, SRPConfigMobs.kolLoot);
               return;
            case 24:
               this.loot(event, SRPConfigMobs.oroncoLoot);
               return;
            case 25:
               this.loot(event, SRPConfigMobs.angedLoot);
               return;
            case 26:
               this.loot(event, SRPConfigMobs.infpigLoot);
               return;
            case 27:
               this.loot(event, SRPConfigMobs.infvillagerLoot);
               return;
            case 28:
               this.loot(event, SRPConfigMobs.infcowheadLoot);
               return;
            case 29:
               this.loot(event, SRPConfigMobs.tonroLoot);
               return;
            case 30:
               this.loot(event, SRPConfigMobs.unvoLoot);
               return;
            case 31:
               this.loot(event, SRPConfigMobs.infpigheadLoot);
               return;
            case 32:
               this.loot(event, SRPConfigMobs.infvillagerheadLoot);
               return;
            case 33:
               this.loot(event, SRPConfigMobs.ganroLoot);
               return;
            case 34:
               this.loot(event, SRPConfigMobs.pod1Loot);
            case 35:
            case 42:
            case 61:
            case 68:
            case 83:
            case 84:
            case 89:
            case 90:
            case 92:
            case 100:
            case 101:
            case 102:
            case 103:
            case 104:
            case 105:
            case 106:
            case 107:
            case 108:
            case 109:
            case 110:
            case 111:
            case 112:
            case 113:
            case 114:
            case 115:
            case 116:
            case 117:
            case 118:
            case 119:
            case 120:
            case 121:
            case 122:
            case 123:
            case 124:
            case 125:
            case 126:
            case 127:
            case 128:
            case 129:
            case 130:
            case 131:
            case 132:
            case 133:
            case 134:
            case 135:
            case 136:
            case 137:
            case 138:
            case 139:
            case 140:
            case 141:
            case 142:
            case 143:
            case 144:
            case 145:
            case 146:
            case 147:
            case 148:
            case 149:
            case 150:
            case 151:
            case 152:
            case 153:
            case 154:
            case 155:
            case 156:
            case 157:
            case 158:
            case 159:
            case 160:
            case 161:
            case 162:
            case 163:
            case 164:
            case 165:
            case 166:
            case 167:
            case 168:
            case 169:
            case 170:
            case 171:
            case 172:
            case 173:
            case 174:
            case 175:
            case 176:
            case 177:
            case 178:
            case 179:
            case 180:
            case 181:
            case 182:
            case 183:
            case 184:
            case 185:
            case 186:
            case 187:
            case 188:
            case 189:
            case 190:
            case 191:
            case 192:
            case 193:
            case 194:
            case 195:
            case 196:
            case 197:
            case 198:
            case 199:
            case 200:
            case 201:
            case 202:
            case 203:
            case 204:
            case 205:
            case 206:
            case 207:
            case 208:
            case 209:
            case 210:
            case 211:
            case 212:
            case 213:
            case 214:
            case 215:
            case 216:
            case 217:
            case 218:
            case 219:
            case 220:
            case 221:
            case 222:
            case 223:
            case 224:
            case 225:
            case 226:
            case 227:
            case 228:
            case 229:
            case 230:
            case 231:
            case 232:
            case 233:
            case 234:
            case 235:
            case 236:
            case 237:
            case 238:
            case 239:
            case 240:
            case 241:
            case 242:
            case 243:
            case 244:
            case 245:
            case 246:
            case 247:
            case 248:
            case 249:
            case 250:
            case 251:
            case 252:
            case 253:
            case 254:
            case 255:
            case 256:
            case 257:
            case 258:
            case 259:
            case 260:
            case 261:
            case 262:
            case 263:
            case 264:
            case 265:
            case 266:
            case 267:
            case 268:
            case 269:
            case 270:
            case 271:
            case 272:
            case 273:
            case 274:
            case 275:
            case 276:
            case 277:
            case 278:
            case 279:
            case 280:
            case 281:
            case 282:
            case 283:
            case 284:
            case 285:
            case 286:
            case 287:
            case 288:
            case 289:
            case 290:
            case 291:
            case 292:
            case 293:
            case 294:
            case 295:
            case 296:
            case 297:
            case 298:
            case 299:
            case 304:
            case 305:
            case 307:
            case 308:
            case 310:
            case 311:
            case 312:
            case 313:
            case 314:
            case 315:
            case 316:
            case 317:
            case 318:
            case 319:
            case 320:
            case 325:
            case 326:
            case 327:
            case 328:
            case 331:
            case 332:
            case 333:
            default:
               break;
            case 36:
               this.loot(event, SRPConfigMobs.kolLoot);
               return;
            case 37:
               this.loot(event, SRPConfigMobs.shycoLoot);
               return;
            case 38:
               this.loot(event, SRPConfigMobs.arachnidaLoot);
               return;
            case 39:
               this.loot(event, SRPConfigMobs.inhooSLoot);
               return;
            case 40:
               this.loot(event, SRPConfigMobs.infadventurerLoot);
               return;
            case 41:
               this.loot(event, SRPConfigMobs.venkrolsivLoot);
               return;
            case 43:
               this.loot(event, SRPConfigMobs.inhooMLoot);
               return;
            case 44:
               this.loot(event, SRPConfigMobs.infhorseLoot);
               return;
            case 45:
               this.loot(event, SRPConfigMobs.infhorseheadLoot);
               return;
            case 46:
               this.loot(event, SRPConfigMobs.infhumanheadLoot);
               return;
            case 47:
               this.loot(event, SRPConfigMobs.ombooLoot);
               return;
            case 48:
               this.loot(event, SRPConfigMobs.hostLoot);
               return;
            case 49:
               this.loot(event, SRPConfigMobs.infbearLoot);
               return;
            case 50:
               this.loot(event, SRPConfigMobs.esorLoot);
               return;
            case 51:
               this.loot(event, SRPConfigMobs.shycoadaptedloot);
               return;
            case 52:
               this.loot(event, SRPConfigMobs.hulladaptedloot);
               return;
            case 53:
               this.loot(event, SRPConfigMobs.canraadaptedloot);
               return;
            case 54:
               this.loot(event, SRPConfigMobs.noglaadaptedloot);
               return;
            case 55:
               this.loot(event, SRPConfigMobs.emanaadaptedloot);
               return;
            case 56:
               this.loot(event, SRPConfigMobs.zetmoadaptedloot);
               return;
            case 57:
               this.loot(event, SRPConfigMobs.shycoLoot);
               return;
            case 58:
               this.loot(event, SRPConfigMobs.arachnidaadaptedloot);
               return;
            case 59:
               this.loot(event, SRPConfigMobs.infendermanLoot);
               return;
            case 60:
               this.loot(event, SRPConfigMobs.flogLoot);
               return;
            case 62:
               this.loot(event, SRPConfigMobs.cruxaLoot);
               return;
            case 63:
               this.loot(event, SRPConfigMobs.heedLoot);
               return;
            case 64:
               this.loot(event, SRPConfigMobs.infdragoneLoot);
               return;
            case 65:
               this.loot(event, SRPConfigMobs.jinjoLoot);
               return;
            case 66:
               this.loot(event, SRPConfigMobs.lumLoot);
               return;
            case 67:
               this.loot(event, SRPConfigMobs.kirinLoot);
               return;
            case 69:
               this.loot(event, SRPConfigMobs.infendermanheadLoot);
               return;
            case 70:
               this.loot(event, SRPConfigMobs.infdragoneheadLoot);
               return;
            case 71:
               this.loot(event, SRPConfigMobs.infadventurerheadLoot);
               return;
            case 72:
               this.loot(event, SRPConfigMobs.nakLoot);
               return;
            case 73:
               this.loot(event, SRPConfigMobs.dodsiLoot);
               return;
            case 74:
               this.loot(event, SRPConfigMobs.ratholLoot);
               return;
            case 75:
               this.loot(event, SRPConfigMobs.herdLoot);
               return;
            case 76:
               this.loot(event, SRPConfigMobs.nuuhLoot);
               return;
            case 77:
               this.loot(event, SRPConfigMobs.dodsiiLoot);
               return;
            case 78:
               this.loot(event, SRPConfigMobs.dodsiiiLoot);
               return;
            case 79:
               this.loot(event, SRPConfigMobs.dodsivLoot);
               return;
            case 80:
               this.loot(event, SRPConfigMobs.thrallLoot);
               return;
            case 81:
               this.loot(event, SRPConfigMobs.lumadaptedloot);
               return;
            case 82:
               this.loot(event, SRPConfigMobs.ombooLoot);
               return;
            case 85:
               this.loot(event, SRPConfigMobs.elviaLoot);
               return;
            case 86:
               this.loot(event, SRPConfigMobs.lenciaLoot);
               return;
            case 87:
               this.loot(event, SRPConfigMobs.pheonLoot);
               return;
            case 88:
               this.loot(event, SRPConfigMobs.vestaLoot);
               return;
            case 91:
               this.loot(event, SRPConfigMobs.ataLoot);
               return;
            case 93:
               this.loot(event, SRPConfigMobs.fercowLoot);
               return;
            case 94:
               this.loot(event, SRPConfigMobs.ferendermanLoot);
               return;
            case 95:
               this.loot(event, SRPConfigMobs.ferhorseLoot);
               return;
            case 96:
               this.loot(event, SRPConfigMobs.ferhumanLoot);
               return;
            case 97:
               this.loot(event, SRPConfigMobs.ferpigLoot);
               return;
            case 98:
               this.loot(event, SRPConfigMobs.fersheepLoot);
               return;
            case 99:
               this.loot(event, SRPConfigMobs.fervillagerLoot);
               return;
            case 300:
               this.loot(event, SRPConfigMobs.ferwolfLoot);
               return;
            case 301:
               this.loot(event, SRPConfigMobs.higolemLoot);
               return;
            case 302:
               this.loot(event, SRPConfigMobs.hiblazeLoot);
               return;
            case 303:
               this.loot(event, SRPConfigMobs.hiskeletonLoot);
               return;
            case 306:
               this.loot(event, SRPConfigMobs.ferbearLoot);
               return;
            case 309:
               this.loot(event, SRPConfigMobs.hebluLoot);
               return;
            case 321:
               this.loot(event, SRPConfigMobs.marendermanLoot);
               return;
            case 322:
               this.loot(event, SRPConfigMobs.marcowLoot);
               return;
            case 323:
               this.loot(event, SRPConfigMobs.marvillagerLoot);
               return;
            case 324:
               this.loot(event, SRPConfigMobs.marhumanLoot);
               return;
            case 329:
               this.loot(event, SRPConfigMobs.marsheepLoot);
               return;
            case 330:
               this.loot(event, SRPConfigMobs.marbearLoot);
               return;
            case 334:
               this.loot(event, SRPConfigMobs.viinLoot);
               return;
         }
      } else if (event.getEntity() instanceof LivingEntity && !(event.getEntity() instanceof PlayerEntity) && SRPConfigSystems.cothActive) {
         if (event.getSource().getEntity() instanceof EntityParasiteBase && SRPConfig.mobsKilledDropLoot) {
            event.setCanceled(true);
            return;
         }

         if (((LivingEntity)event.getEntity()).hasEffect(SRPPotions.COTH_E.get())) {
            if (SRPConfigSystems.useEvolution) {
               if (SRPSaveData.get(event.getEntity().level).getEvolutionPhase(SRPSaveData.getDimId(event.getEntity().level)) >= SRPConfigSystems.evolutionCothStopLoot) {
                  CompoundNBT tags = event.getEntity().getEntityData();
                  if (tags.contains("srpcothimmunity")) {
                     int key = tags.getInt("srpcothimmunity");
                     if (key != 0) {
                        event.setCanceled(true);
                     }
                  }
               }
            } else if (SRPConfigSystems.cothLootDisable) {
               CompoundNBT tags = event.getEntity().getEntityData();
               if (tags.contains("srpcothimmunity")) {
                  int key = tags.getInt("srpcothimmunity");
                  if (key != 0) {
                     event.setCanceled(true);
                  }
               }
            }
         }
      }

   }
    private void loot(LivingDropsEvent event, String[] drop) {
        try {
            if (drop.length != 0) {
                String[] dropped = new String[drop.length];
                Random rand = new Random();
                int totalFalse = 0;
                for (String s : drop) {
                    String[] dropping = s.split(";");
                    boolean always = Boolean.parseBoolean(dropping[3]);
                    int quantity = Integer.parseInt(dropping[2]);
                    int chance = Integer.parseInt(dropping[1]);
                    if (always) {
                        int rng = rand.nextInt(100);
                        if (chance - 1 >= rng) {
                            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(dropping[0]));
                            int realquantity = rand.nextInt(quantity);
                            for (int j = 0; realquantity >= j && item != null && item != Items.AIR; ++j) {
                                BlockPos pos = event.getEntity().blockPosition();
                                event.getDrops().add(new ItemEntity(event.getEntity().level, (double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), new ItemStack(item)));
                            }
                        }
                    } else {
                        dropped[totalFalse] = s;
                        ++totalFalse;
                    }
                }
                if (totalFalse != 0) {
                    int n = rand.nextInt(totalFalse);
                    String[] stringItem = dropped[n].split(";");
                    int quantity = Integer.parseInt(stringItem[2]);
                    int chance = Integer.parseInt(stringItem[1]);
                    int rng = rand.nextInt(100);
                    if (chance - 1 >= rng) {
                        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(stringItem[0]));
                        int realquantity = rand.nextInt(quantity);
                        for (int j = 0; realquantity >= j && item != null && item != Items.AIR; ++j) {
                            BlockPos pos = event.getEntity().blockPosition();
                            event.getDrops().add(new ItemEntity(event.getEntity().level, (double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), new ItemStack(item)));
                        }
                    }
                }
            }
        } catch (Exception e) {
            SRPMain.LOGGER.log(Level.ERROR, "Problem with loot event", e);
        }
    }

   @SubscribeEvent(
      priority = EventPriority.NORMAL,
      receiveCanceled = true
   )
   public void playerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase == Phase.START) {
         PlayerEntity thePlayer = event.player;
         if (thePlayer.level.isClientSide) {
            if (this.closeG) {
               if (thePlayer.containerMenu != null) {
                  thePlayer.func_71053_j();
               }

               this.closeG = false;
            }
         } else {
            boolean isParaBiome = thePlayer.level.getBiome(thePlayer.blockPosition()) instanceof BiomeParasiteBase;
            if (ParasiteEventWorld.canBiomeStillExist(thePlayer.level, thePlayer.blockPosition(), false) < 1 && !isParaBiome) {
               if (fog > 0.0F) {
                  fog = Math.max(fog - 8.0E-4F, 0.0F);
                  fogRed = 0.0F;
                  fogGreen = 0.0F;
                  fogBlue = 0.0F;
                  SRPMain.network.sendTo(new SRPPacketFog(fog, fogRed, fogGreen, fogBlue), (ServerPlayerEntity)thePlayer);
               }
            } else {
               BiomeParasiteBase biomeChecked;
               if (isParaBiome) {
                  biomeChecked = (BiomeParasiteBase)thePlayer.level.getBiome(thePlayer.blockPosition());
               } else {
                  biomeChecked = SRPReference.getBiomeFromInt(ParasiteEventWorld.canBiomeStillExistType(thePlayer.level, thePlayer.blockPosition(), false));
               }

               fog = Math.min(fog + 4.5E-4F, SRPConfigWorld.biomeFogDensity);
               fogRed = biomeChecked.getRedValue();
               fogGreen = biomeChecked.getGreenValue();
               fogBlue = biomeChecked.getBlueValue();
               if (fog < SRPConfigWorld.biomeFogDensity) {
                  SRPMain.network.sendTo(new SRPPacketFog(fog, fogRed, fogGreen, fogBlue), (ServerPlayerEntity)thePlayer);
               }
            }

            ++this.heart;
            if (this.heart < SRPConfigWorld.biomeHeartFreq) {
               return;
            }

            this.heart = 0;
            if (isParaBiome) {
               SRPWorldData data = SRPWorldData.get(thePlayer.level);
               int age = data.nearestHeartAge(thePlayer.blockPosition(), true, 0);
               if (age > 0) {
                  int totalS = data.getDistanceSpreadByAge(age, true);
                  float vol = ((float)data.isInRangeOfHeart(thePlayer.blockPosition(), (double)totalS) / (float)totalS - 1.0F) * -1.0F;
                  SRPMain.network.sendTo(new SRPPacketMovingSound(-1, vol), (ServerPlayerEntity)thePlayer);
               }
            }
         }
      }

   }
    @SubscribeEvent
    public void playerDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) event.getEntity();
         if (SRPConfigSystems.cothActive && SRPConfigMobs.infadventurerEnabled && SRPConfigMobs.infadventurerSpawnBy && player.hasEffect(SRPPotions.COTH_E.get())) {
            int amp = player.getEffect(SRPPotions.COTH_E.get()).getAmplifier();
            if (amp >= 2) {
               EntityInfPlayer out = new EntityInfPlayer(player.level);
                com.example.scapeandrunparasites.entity.monster.infected.EntityInfPlayer created = new com.example.scapeandrunparasites.entity.monster.infected.EntityInfPlayer(world);
                if (created instanceof MobEntity) {
                    MobEntity out = (MobEntity) created;
                    ItemStack head = new ItemStack(player.getItemBySlot(EquipmentSlotType.HEAD).getItem());
                    ItemStack legs = new ItemStack(player.getItemBySlot(EquipmentSlotType.LEGS).getItem());
                    ItemStack feet = new ItemStack(player.getItemBySlot(EquipmentSlotType.FEET).getItem());
                    if (head.getItem() != Items.AIR) {
                        out.setItemSlot(EquipmentSlotType.HEAD, head);
                    }
                    out.setItemSlot(EquipmentSlotType.LEGS, legs);
                    out.setItemSlot(EquipmentSlotType.FEET, feet);
                    out.copyPosition(player);
                    out.finalizeSpawn(world, world.getCurrentDifficultyAt(out.blockPosition()), SpawnReason.CONVERSION, (ILivingEntityData) null, (CompoundNBT) null);
               out.finalizeSpawn(player.level.finalizeSpawn(new BlockPos(out)), (ILivingEntityData)null);
               player.level.addFreshEntity(out);
               player.level.levelEvent((PlayerEntity)null, 1026, new BlockPos(out), 0);
               out.setCustomName(player.getString());
               out.setCustomNameVisible(true);
               out.particleStatus((byte)7);
               out.cannotDespawn(false);
            } else if (amp == 1) {
               EntityInhooM out = new EntityInhooM(player.level);
               out.copyPosition(player);
               out.finalizeSpawn(player.level.finalizeSpawn(new BlockPos(out)), (ILivingEntityData)null);
               player.level.addFreshEntity(out);
               player.level.levelEvent((PlayerEntity)null, 1026, new BlockPos(out), 0);
                    out.setCustomName(player.getName());
                    out.setCustomNameVisible(true);
                    if (out instanceof EntityParasiteBase) {
                        ((EntityParasiteBase) out).particleStatus((byte) 7);
                        ((EntityParasiteBase) out).cannotDespawn(false);
                    }
                }
            }
   }
        }
    }
    @SubscribeEvent
    public void playerUp(PlayerWakeUpEvent event) {
        if (SRPConfigSystems.useEvolution && !event.getEntity().level.isClientSide) {
            World world = event.getPlayer().level;
            SRPSaveData data = SRPSaveData.get(world);
            if (13000L > world.getDayTime() % (long) SRPConfig.dayTickValue) {
                int bonus = 1;
                if (data.getEvolutionPhase(SRPSaveData.getDimId(world)) >= SRPConfigSystems.evolutionSleepDenied) {
                    bonus = 5;
                }
            data.setTotalKills(SRPSaveData.getDimId(world), this.getSleepPointP(data.getEvolutionPhase(SRPSaveData.getDimId(world))) * bonus, true, world, true, true, 55);
            }
        }
    }
    private int getSleepPointP(byte phase) {
        switch (phase) {
            case 0:
                return SRPConfigSystems.sleepPenaltyZero;
            case 1:
                return SRPConfigSystems.sleepPenaltyOne;
            case 2:
                return SRPConfigSystems.sleepPenaltyTwo;
            case 3:
                return SRPConfigSystems.sleepPenaltyThree;
            case 4:
                return SRPConfigSystems.sleepPenaltyFour;
            case 5:
                return SRPConfigSystems.sleepPenaltyFive;
            case 6:
                return SRPConfigSystems.sleepPenaltySix;
            case 7:
                return SRPConfigSystems.sleepPenaltySeven;
            case 8:
                return SRPConfigSystems.sleepPenaltyEight;
            case 9:
                return SRPConfigSystems.sleepPenaltyNine;
            case 10:
                return SRPConfigSystems.sleepPenaltyTen;
            default:
                return 0;
        }
    }
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void worldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != Phase.END) {
         if (!event.world.isClientSide) {
            ++this.moo;
            if (SRPConfigSystems.useEvolution && SRPConfigSystems.phaseCustomSpawner) {
                if (event.world instanceof ServerWorld) {
                    this.tickSpawn((ServerWorld) event.world);
                }
            if (this.moo >= 20 * SRPConfigSystems.disloSeconds) {
               this.moo = 0;
               SRPSaveData.get(event.world).reduceCodesCooldown(SRPSaveData.getDimId(event.world), SRPConfigSystems.disloSeconds, event.world);
            }

            if (!SRPConfigWorld.meteorActive) {
               this.meteor = 0;
            } else {
               ++this.meteor;
               if (this.meteor > SRPConfigWorld.meteorTick) {
                  this.meteor = 0;
                  if (event.world.random.nextDouble() < SRPConfigWorld.meteorChance && SRPConfig.spawnDays <= (int)event.world.getGameTime()) {
                     SRPWorldData data = SRPWorldData.get(event.world);
                     if (data.getTriggerMet() && SRPSaveData.get(event.world, -549).getEvolutionPhase(SRPSaveData.getDimId(event.world)) >= 0) {
                        if (SRPConfigWorld.meteorVectorless) {
                           if (data.getorigins("x").isEmpty()) {
                              this.spawningMet(event.world);
                           }
                        } else {
                           this.spawningMet(event.world);
            }
        }
                  }
               }
            }

            if (this.counerW < 0 && (SRPConfigWorld.nodesActivated || SRPConfigWorld.coloniesActivated || SRPConfigSystems.useEvolution || SRPConfigWorld.originActivated)) {
               int id = SRPSaveData.getDimId(event.world);

               for(int i : this.worldsChecked) {
                  if (i == id) {
                     return;
                  }
               }

               ParasiteEventWorld.checkColonyStatus(event.world);
               ParasiteEventWorld.checkNodeStatus(event.world);
               SRPMain.logger.debug("[EIV DEBUG] worldTick is calling createRandomOrigin. dim={} time={} counerW={} worldsChecked={} originActivated={} min={} max={}", SRPSaveData.getDimId(event.world), event.world.getGameTime(), this.counerW, this.worldsChecked, SRPConfigWorld.originActivated, SRPConfigWorld.originCreatingDistanceMin, SRPConfigWorld.originCreatingDistanceMax);
               EIVUtil.createRandomOrigin(event.world, SRPConfigWorld.originCreatingDistanceMin, SRPConfigWorld.originCreatingDistanceMax);
               this.worldsChecked.add(id);
            }
         }

      }
   }
    }

   private void spawningMet(World world) {
      List<PlayerEntity> mobs = Lists.newArrayList();
      mobs.addAll(world.players);
      boolean flag = true;
      if (mobs.size() != 0) {
         for(PlayerEntity mob : mobs) {
            if (world.func_175710_j(mob.blockPosition())) {
               ParasiteSummon.spawnMeteor(mob.blockPosition(), world.random.nextInt(SRPConfigWorld.meteorRadius), SRPConfigWorld.meteorMinRadius, world);
               flag = false;
               break;
            }
         }

         if (flag) {
            Iterator var6 = mobs.iterator();
            if (var6.hasNext()) {
               PlayerEntity mob = (PlayerEntity)var6.next();
               ParasiteSummon.spawnMeteor(mob.blockPosition(), world.random.nextInt(SRPConfigWorld.meteorRadius), SRPConfigWorld.meteorMinRadius, world);
            }
         }
      }

   }
    private void tickSpawn(ServerWorld server) {
        if (server.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) && !server.isFlat()) {
         SRPWorldParasiteSpawner.findChunksForSpawning(server, true, false, server.isFlat().func_82573_f() % 400L == 0L);
        }
    }
    @SubscribeEvent
    public void light(EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof EntityParasiteBase) {
            ((EntityParasiteBase) event.getEntity()).setKillC(1000000.0D);
        }
    }

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public void onMouse(MouseEvent event) {
      if (event.getButton() == 0 && event.isButtonstate()) {
         Minecraft mc = Minecraft.getInstance();
         PlayerEntity p = mc.player;
         if (p != null) {
            Item item = p.getMainHandItem().getItem();
            if (item instanceof WeaponToolMeleeBase) {
               if (p.getCooldowns().isOnCooldown(item)) {
                  event.setCanceled(true);
               }

            }
         }
      }
   }
    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        if (!SRPConfig.weaponCancelPacket) {
            if (event.getButton() == 0 && event.getAction() == GLFW.GLFW_PRESS) {
                Minecraft mc = Minecraft.getInstance();
                PlayerEntity thePlayer = mc.player;
                if (thePlayer != null && mc.screen == null) {
                    ItemStack itemstack = thePlayer.getMainHandItem();
                    if (!itemstack.isEmpty() && itemstack.getItem() instanceof IHaveReach) {
                        IHaveReach ieri = (IHaveReach) itemstack.getItem();
                        float reach = ieri.getReach();
                        Entity hitEntity = this.getMouseOverExtended(reach);
                        if (hitEntity != null && hitEntity.invulnerableTime == 0 && hitEntity != thePlayer) {
                            SRPMain.NETWORK.sendToServer(new SRPPacketMeleeRange(hitEntity.getId()));
                        }
                    }
                }
            }
        }
    }
    @OnlyIn(Dist.CLIENT)
    private Entity getMouseOverExtended(float dist) {
        Minecraft mc = Minecraft.getInstance();
        Entity theRenderViewEntity = mc.getCameraEntity();
        if (theRenderViewEntity == null || mc.level == null) {
            return null;
        }
        double reach = (double) dist;
        Vector3d pos = theRenderViewEntity.getEyePosition(1.0F);
        Vector3d lookvec = theRenderViewEntity.getViewVector(1.0F);
        Vector3d end = pos.add(lookvec.x * reach, lookvec.y * reach, lookvec.z * reach);
        AxisAlignedBB searchBox = theRenderViewEntity.getBoundingBox().expandTowards(lookvec.scale(reach)).inflate(1.0D, 1.0D, 1.0D);
        EntityRayTraceResult result = ProjectileHelper.getEntityHitResult(
                theRenderViewEntity,
                pos,
                end,
                searchBox,
                (entity) -> !entity.isSpectator() && entity.isPickable(),
                reach * reach
        );
        return result != null ? result.getEntity() : null;
    }

   public static class FogProperties {
      public float density;
      public float red;
      public float green;
      public float blue = 0.0F;

      public FogProperties(float red, float green, float blue, float density) {
         this.density = density;
         this.red = red;
         this.green = green;
         this.blue = blue;
      }

      public FogProperties() {
      }
   }
   private static final Map<UUID, FogProperties> playerFogProperties = new HashMap();
   private ArrayList<ISound> musicToRemove = new ArrayList();
   public static byte clientCurrentEvoPhase;
   public static int clientScent = 0;
   public static int clientVector = 0;
   public static int musicTimer = 1000;
   private byte lockedMu = 0;
}