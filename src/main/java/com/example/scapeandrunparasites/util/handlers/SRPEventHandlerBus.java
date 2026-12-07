package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.item.tool.IHaveReach;
import com.example.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.example.scapeandrunparasites.network.SRPPacketFog;
import com.example.scapeandrunparasites.network.SRPPacketMeleeRange;
import com.example.scapeandrunparasites.network.SRPPacketMovingSound;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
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
    private boolean closeG = false;
    private int counerW = 0;
    private int blockInfestedCountCooldown;
    private int blockParasiteCountCooldown;
    private int heart;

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
        if (event.getResult() != Result.DENY && event.getWorld() instanceof World) {
            World world = (World) event.getWorld();
            if (SRPConfigWorld.nodesActivated || SRPConfigSystems.useEvolution) {
                SRPWorldData data = SRPWorldData.get(world);
                switch (data.nearestHeartAge(event.getPos(), false, 0)) {
                    case 1:
                        if ((double) SRPConfigWorld.nodeCropStopNodeOne > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 2:
                        if ((double) SRPConfigWorld.nodeCropStopNodeTwo > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 3:
                        if ((double) SRPConfigWorld.nodeCropStopNodeThree > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                }

                switch (SRPSaveData.get(world).getEvolutionPhase(SRPSaveData.getDimId(world))) {
                    case 1:
                        if (SRPConfigSystems.cropGrowStunnedOne > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 2:
                        if (SRPConfigSystems.cropGrowStunnedTwo > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 3:
                        if (SRPConfigSystems.cropGrowStunnedThree > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 4:
                        if (SRPConfigSystems.cropGrowStunnedFour > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 5:
                        if (SRPConfigSystems.cropGrowStunnedFive > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 6:
                        if (SRPConfigSystems.cropGrowStunnedSix > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 7:
                        if (SRPConfigSystems.cropGrowStunnedSeven > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                    case 8:
                        if (SRPConfigSystems.cropGrowStunnedEight > world.random.nextDouble()) {
                            event.setResult(Result.DENY);
                            return;
                        }
                        break;
                }
            }
        }
    }
    @SubscribeEvent
    public void entityHeal(LivingHealEvent event) {
        if (!event.isCanceled()) {
            LivingEntity entity = event.getEntityLiving();
            if (entity != null && !entity.level.isClientSide) {
                if (isParasiteBiome(entity.level, entity.blockPosition())) {
                    if (entity instanceof EntityParasiteBase) {
                        return;
                    }
                    if (entity instanceof PlayerEntity) {
                        event.setAmount(event.getAmount() * SRPConfigWorld.biomeHealPenalty);
                    } else {
                        ResourceLocation regName = entity.getType().getRegistryName();
                        boolean flag = regName != null && ParasiteEventEntity.checkName(regName.toString(), SRPConfigWorld.biomeHealPenaltyBlackList, SRPConfigWorld.biomeHealPenaltyBlackListWhite);
                        if (flag) {
                            return;
                        }
                        event.setAmount(event.getAmount() * SRPConfigWorld.biomeHealPenalty);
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
                EffectInstance vira = entity.getEffect(SRPPotions.VIRA_E.get());
                float amp = (float) ((vira != null ? vira.getAmplifier() : 0) + 1);
                float damage = event.getAmount();
                event.setAmount(damage + damage * amp * SRPConfigSystems.viralAmount);
            }
            if (entity instanceof PlayerEntity) {
                PlayerEntity player = (PlayerEntity) entity;
                int red = 0;
                float damageV = event.getAmount();
                float realRed = 0.0F;
                String damage = "";
                byte type = 0;
                boolean needCheckP = true;
                boolean paraA = false;
                for (ItemStack itemstack : player.inventory.armor) {
                    if (itemstack.getItem() instanceof WeaponToolArmorBase) {
                        paraA = true;
                        if (needCheckP && event.getSource().getEntity() != null) {
                            if (event.getSource() == DamageSource.IN_FIRE || event.getSource() == DamageSource.ON_FIRE || player.isOnFire()) {
                                event.setAmount(damageV * SRPConfig.firemultyplier);
                                return;
                            }
                            if (event.getSource().getEntity() instanceof PlayerEntity) {
                                damage = event.getSource().getEntity().getName().getString();
                            } else if (event.getSource().getEntity() instanceof LivingEntity) {
                                ResourceLocation reg = event.getSource().getEntity().getType().getRegistryName();
                                damage = reg != null ? reg.toString() : "";
                            } else {
                                damage = event.getSource().msgId;
                                type = 2;
                            }
                            needCheckP = false;
                        }
                        ArrayList<String> resistanceS = new ArrayList<String>();
                        ArrayList<Integer> resistanceI = new ArrayList<Integer>();
                        CompoundNBT compound = itemstack.getTag();
                        boolean lag = ((WeaponToolArmorBase) itemstack.getItem()).canCall();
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
                                return;
                            }
                            for (int i = 0; allResS.size() > i; ++i) {
                                CompoundNBT resT = allResS.getCompound(i);
                                String res = resT.getString("resistance" + i);
                                resistanceS.add(i, res);
                                CompoundNBT resU = allResI.getCompound(i);
                                int resi = resU.getInt("resistance" + i);
                                resistanceI.add(i, resi);
                            }
                        }
                        red += this.hasResistance(damage, resistanceS, resistanceI, lag, player.level.random, type);
                        if (lag) {
                            realRed = (float) red * SRPConfig.sentientPointReduction;
                        } else {
                            realRed = (float) red * SRPConfig.livingPointReduction;
                        }
                        if (resistanceS.size() != resistanceI.size()) {
                            return;
                        }
                        ListNBT allResS = new ListNBT();
                        ListNBT allResI = new ListNBT();
                        for (int i = 0; resistanceS.size() > i; ++i) {
                            String res = resistanceS.get(i);
                            CompoundNBT resT = new CompoundNBT();
                            resT.putString("resistance" + i, res);
                            allResS.add(resT);
                            int resi = resistanceI.get(i);
                            CompoundNBT resU = new CompoundNBT();
                            resU.putInt("resistance" + i, resi);
                            allResI.add(resU);
                        }
                        compound.put("sprresistances", allResS);
                        compound.put("sprresistancei", allResI);
                        compound.putBoolean("sprresistanceb", lag);
                        itemstack.setTag(compound);
                    }
                }
                realRed *= damageV;
                damageV = Math.max(damageV - realRed, 0.0F);
                event.setAmount(damageV);
                if (event.getSource().getEntity() instanceof LivingEntity && paraA && SRPConfig.armorCoth) {
                    SRPPotions.applyStackPotion(SRPPotions.COTH_E.get(), (LivingEntity) event.getSource().getEntity(), 400, 2);
                }
            }
        }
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
    @SubscribeEvent
    public void stitchEventPre(TextureStitchEvent.Pre event) {
        if (event.getMap().location().equals(net.minecraft.client.renderer.texture.AtlasTexture.LOCATION_PARTICLES)) {
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleBiomass.PARTICLES_TEXTURE);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleFog.PARTICLES_TEXTURE);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleMultipleGore.PARTICLES_TEXTUREADAPTED);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleMultipleGore.PARTICLES_TEXTUREINFECTED);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleMultipleGore.PARTICLES_TEXTUREPRIMITIVE);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleMultipleGore.PARTICLES_TEXTURESPIDER);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleMultipleGore.PARTICLES_TEXTUREVOMIT);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleRHappy.PARTICLES_TEXTURE);
            event.addSprite(com.example.scapeandrunparasites.client.particle.ParticleSpore.PARTICLES_TEXTURE);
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
        ParasiteEventWorld.canBiomeStillExist(event.getWorld(), event.getPos(), false);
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
        if (in != null) {
            if (in.hasEffect(SRPPotions.FEAR_E.get()) && SRPConfigSystems.fearActive) {
                EffectInstance fear = in.getEffect(SRPPotions.FEAR_E.get());
                int amp = fear != null ? fear.getAmplifier() : 0;
                if (event.getSource() == DamageSource.FALL && SRPConfigSystems.fearFallDamage != 0.0F) {
                    event.setAmount(event.getAmount() * SRPConfigSystems.fearFallDamage * (float) (amp + 1));
                }
                if (SRPConfigSystems.fearAirDamage == 0.0F) {
                    return;
                }
                if (event.getEntity() instanceof PlayerEntity) {
                    if (((PlayerEntity) event.getEntity()).abilities.flying) {
                        event.setAmount(event.getAmount() * SRPConfigSystems.fearAirDamage * (float) (amp + 1));
                    } else if (!event.getEntity().isOnGround()) {
                        event.setAmount(event.getAmount() * SRPConfigSystems.fearAirDamage * (float) (amp + 1));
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
                    ResourceLocation reg = event.getEntity().getType().getRegistryName();
                    mobname = reg != null ? reg.toString() : "";
                } catch (Exception var7) {
                    SRPMain.LOGGER.log(Level.ERROR, "Problem while spawning entity");
                    return;
                }
                CompoundNBT tags = event.getEntity().getPersistentData();
                boolean parasite = event.getEntity() instanceof EntityParasiteBase;
                boolean flagNC = SRPConfigWorld.nodesActivated || SRPConfigWorld.coloniesActivated || SRPConfigSystems.useEvolution;
                SRPWorldData data = null;
                if (flagNC) {
                    data = SRPWorldData.get(event.getWorld());
                }
                if (SRPConfigWorld.nodesActivated && SRPConfigSystems.cothActive && data != null && data.nearestHeartAge(event.getEntity().blockPosition(), false, 0) != -1) {
                    ((LivingEntity) event.getEntity()).addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                }
                if (!tags.contains("srpcothimmunity") && SRPConfigSystems.cothActive && !parasite) {
                    this.writeCOTHTag((LivingEntity) event.getEntity(), mobname, tags);
                }
                if (parasite) {
                    this.setNewParasiteTask((EntityParasiteBase) event.getEntity(), mobname, flagNC, data);
                } else if (event.getEntity() instanceof CreatureEntity) {
                    this.setNewCreatureTask((CreatureEntity) event.getEntity(), mobname);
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
        if (flagNC && data != null) {
            entity.applyBonuses(data.totalColonyPoints(0), data.totalNodePoints(0), SRPSaveData.get(entity.level).getEvolutionPhase(SRPSaveData.getDimId(entity.level)));
        }
        if (SRPConfig.parasiteGriefing.length != 0) {
            for (int i = 0; SRPConfig.parasiteGriefing.length > i; ++i) {
                if (SRPConfig.parasiteGriefing[i] != null) {
                    String[] task = SRPConfig.parasiteGriefing[i].split(";");
                    if (task[0].equals(mobname)) {
                        if (entity instanceof EntityPStationary) {
                            entity.setSkillBreakBlocksValues(Float.parseFloat(task[1]), MathHelper.ceil(entity.getBbHeight()), Integer.parseInt(task[3]));
                        } else {
                            entity.setSkillBreakBlocksValues(Float.parseFloat(task[1]), MathHelper.ceil(entity.getBbHeight()), Integer.parseInt(task[3]));
                            entity.goalSelector.addGoal(9, new EntityAISkill(entity, Integer.parseInt(task[2]), 64, false, 13));
                        }
                        break;
                    }
                }
            }
        }
        if (entity instanceof EntityPMalleable && data != null) {
            EntityPMalleable uwu = (EntityPMalleable) entity;
            String damage = data.getMostCommonDamageS();
            if (damage != null) {
                int times = data.getMostCommonDamageI();
                while (times > 0) {
                    --times;
                    uwu.addResistance(damage);
                }
                uwu.increaseDamageCap(1);
                uwu.colonySpawned = true;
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
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase != Phase.END) {
            if (ParasiteEventWorld.blockInfestedCount > SRPConfig.BlockInfestedLimit) {
                ++this.blockInfestedCountCooldown;
                if (this.blockInfestedCountCooldown > SRPConfig.BlockInfestedLimitCD) {
                    this.blockInfestedCountCooldown = 0;
                    ParasiteEventWorld.blockInfestedCount = 0;
                }
            }
            if (ParasiteEventWorld.blockParasiteCount > SRPConfig.BlockParasiteLimit) {
                ++this.blockParasiteCountCooldown;
                if (this.blockParasiteCountCooldown > SRPConfig.BlockParasiteLimitCD) {
                    this.blockParasiteCountCooldown = 0;
                    ParasiteEventWorld.blockParasiteCount = 0;
                }
            }
            ++this.counerW;
            if (this.counerW >= SRPConfig.dayTickValue && (SRPConfigWorld.nodesActivated || SRPConfigWorld.coloniesActivated || SRPConfigSystems.useEvolution)) {
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                if (server != null) {
                    if (SRPConfigWorld.coloniesActivated) {
                        for (int i : SRPConfigWorld.blackListedDimensionsColonies) {
                            for (ServerWorld worldX : server.getAllLevels()) {
                                if (SRPSaveData.getDimId(worldX) == i) {
                                    ParasiteEventWorld.checkColonyStatus(worldX);
                                }
                            }
                        }
                    }
                    if (SRPConfigWorld.nodesActivated) {
                        for (int i : SRPConfigWorld.blackListedDimensionsNodes) {
                            for (ServerWorld worldX : server.getAllLevels()) {
                                if (SRPSaveData.getDimId(worldX) == i) {
                                    ParasiteEventWorld.checkNodeStatus(worldX);
                                }
                            }
                        }
                    }
                }
                this.counerW -= SRPConfig.dayTickValue;
            }
        }
    }
    @SubscribeEvent
    public void setLoot(LivingDropsEvent event) {
        if (event.getEntityLiving() instanceof EntityParasiteBase) {
            if (!event.getEntityLiving().level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                return;
            }
            if (event.getEntityLiving().hasEffect(SRPPotions.DEBAR_E.get())) {
                return;
            }
            EntityParasiteBase mob = (EntityParasiteBase) event.getEntityLiving();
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
                default:
                    break;
            }
        } else if (event.getEntity() instanceof LivingEntity && !(event.getEntity() instanceof PlayerEntity) && SRPConfigSystems.cothActive) {
            if (event.getSource().getEntity() instanceof EntityParasiteBase && SRPConfig.mobsKilledDropLoot) {
                event.setCanceled(true);
                return;
            }
            if (((LivingEntity) event.getEntity()).hasEffect(SRPPotions.COTH_E.get())) {
                if (SRPConfigSystems.useEvolution) {
                    if (SRPSaveData.get(event.getEntity().level).getEvolutionPhase(SRPSaveData.getDimId(event.getEntity().level)) >= SRPConfigSystems.evolutionCothStopLoot) {
                        CompoundNBT tags = event.getEntity().getPersistentData();
                        if (tags.contains("srpcothimmunity")) {
                            int key = tags.getInt("srpcothimmunity");
                            if (key != 0) {
                                event.setCanceled(true);
                            }
                        }
                    }
                } else if (SRPConfigSystems.cothLootDisable) {
                    CompoundNBT tags = event.getEntity().getPersistentData();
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
    @SubscribeEvent(priority = EventPriority.NORMAL, receiveCanceled = true)
    public void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == Phase.START) {
            PlayerEntity thePlayer = event.player;
            if (thePlayer.level.isClientSide) {
                if (this.closeG) {
                    thePlayer.closeContainer();
                    this.closeG = false;
                }
            } else if (thePlayer instanceof ServerPlayerEntity) {
                ServerPlayerEntity serverPlayer = (ServerPlayerEntity) thePlayer;
                boolean dlag = isParasiteBiome(thePlayer.level, thePlayer.blockPosition());
                if (1 > ParasiteEventWorld.canBiomeStillExist(thePlayer.level, thePlayer.blockPosition(), false) && !dlag) {
                    if (fog > 0.0F) {
                        fog = Math.max(fog - 8.0E-4F, 0.0F);
                        SRPMain.NETWORK.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new SRPPacketFog(fog));
                    }
                } else {
                    fog = Math.min(fog + 4.5E-4F, SRPConfigWorld.biomeFogDensity);
                    if (SRPConfigWorld.biomeFogDensity > fog) {
                        SRPMain.NETWORK.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new SRPPacketFog(fog));
                    }
                }
                ++this.heart;
                if (SRPConfigWorld.biomeHeartFreq > this.heart) {
                    return;
                }
                this.heart = 0;
                if (dlag) {
                    SRPWorldData data = SRPWorldData.get(thePlayer.level);
                    int age = data.nearestHeartAge(thePlayer.blockPosition(), true, 0);
                    if (age > 0) {
                        int totalS = data.getDistanceSpreadByAge(age, true);
                        float vol = ((float) data.isInRangeOfHeart(thePlayer.blockPosition(), (double) totalS) / (float) totalS - 1.0F) * -1.0F;
                        SRPMain.NETWORK.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new SRPPacketMovingSound(-1, vol));
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public void playerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof PlayerEntity && SRPConfigSystems.cothActive && SRPConfigMobs.infadventurerEnabled && SRPConfigMobs.infadventurerSpawnBy && event.getSource().getEntity() instanceof EntityParasiteBase) {
            PlayerEntity player = (PlayerEntity) event.getEntity();
            if (player.hasEffect(SRPPotions.COTH_E.get()) && player.level instanceof ServerWorld) {
                ServerWorld world = (ServerWorld) player.level;
// TODO: Replace ForgeRegistries lookup with new EntityInfPlayer(world) once EntityInfPlayer is ported
                EntityType<?> infPlayerType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation("srparasites", "sim_adventurer"));
                Entity created = infPlayerType != null ? infPlayerType.create(world) : null;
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
                    world.addFreshEntity(out);
                    world.levelEvent((PlayerEntity) null, 1026, out.blockPosition(), 0);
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
                data.setTotalKills(SRPSaveData.getDimId(world), this.getSleepPointP(data.getEvolutionPhase(SRPSaveData.getDimId(world))) * bonus, true, world, true);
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
            if (!event.world.isClientSide && SRPConfigSystems.useEvolution && SRPConfigSystems.phaseCustomSpawner) {
                if (event.world instanceof ServerWorld) {
                    this.tickSpawn((ServerWorld) event.world);
                }
            }
        }
    }
    private void tickSpawn(ServerWorld server) {
        if (server.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) && !server.isFlat()) {
            com.example.scapeandrunparasites.world.SRPWorldEntitySpawner.findChunksForSpawning(server, true, false, server.getGameTime() % 400L == 0L);
        }
    }
    @SubscribeEvent
    public void light(EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof EntityParasiteBase) {
            ((EntityParasiteBase) event.getEntity()).setKillC(1000000.0D);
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
}