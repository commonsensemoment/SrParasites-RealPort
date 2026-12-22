package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.IModelSRP;
import com.example.scapeandrunparasites.entity.monster.abomination.EntityAboBodies;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityBanoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityCanraAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityEmanaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityGimAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityIkiAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityLumAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityNoglaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityShycoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityWymoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityZaaAdapted;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOronco;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityTerla;
import com.example.scapeandrunparasites.entity.monster.crude.EntityCruxA;
import com.example.scapeandrunparasites.entity.monster.crude.EntityCruxB;
import com.example.scapeandrunparasites.entity.monster.crude.EntityDone;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHeed;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHost;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHostII;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooS;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLeer;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import com.example.scapeandrunparasites.entity.monster.derived.EntityKirin;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityTonro;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityUnvo;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDod;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeem;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIV;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSV;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerBear;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerCow;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHorse;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHuman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerPig;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerSheep;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerVillager;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerWolf;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiBlaze;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiGolem;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiSkeleton;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityButhol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityGothol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityNuuh;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityRathol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityViin;
import com.example.scapeandrunparasites.entity.monster.infected.EntityDorpa;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfBear;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfCow;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfDragonE;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHorse;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHuman;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfPig;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfSheep;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfVillager;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfWolf;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfCowHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfDragonEHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHorseHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHumanHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfPigHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfSheepHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfVillagerHead;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfWolfHead;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeBear;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeCow;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeEnderman;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeHuman;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeSheep;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeVillager;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityBano;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityCanra;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityEmana;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityGim;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityIki;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityLum;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityShyco;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityWymo;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityZaa;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAlafha;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAnged;
import com.example.scapeandrunparasites.entity.monster.pure.EntityEsor;
import com.example.scapeandrunparasites.entity.monster.pure.EntityFlog;
import com.example.scapeandrunparasites.entity.monster.pure.EntityGanro;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOmboo;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOrch;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityElvia;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityJinjo;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityLencia;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityPheon;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityVesta;
import com.example.scapeandrunparasites.entity.projectile.EntityDropPod;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemMobSpawner extends ItemBase implements IModelSRP {
    private static final Map<String, String> SPAWNER_TO_ENTITY_ID = new HashMap<>();

    static {
        SPAWNER_TO_ENTITY_ID.put("pod", "droppod");
        SPAWNER_TO_ENTITY_ID.put("mes", "thrall");
        SPAWNER_TO_ENTITY_ID.put("cruxa", "crux");
        SPAWNER_TO_ENTITY_ID.put("heed", "heed");
        SPAWNER_TO_ENTITY_ID.put("jinjo", "bomber_heavy");
        SPAWNER_TO_ENTITY_ID.put("elvia", "wraith");
        SPAWNER_TO_ENTITY_ID.put("pheon", "haunter");
        SPAWNER_TO_ENTITY_ID.put("lencia", "bogle");
        SPAWNER_TO_ENTITY_ID.put("vesta", "carrier_colony");
        SPAWNER_TO_ENTITY_ID.put("flam", "succor");
        SPAWNER_TO_ENTITY_ID.put("shyco", "pri_longarms");
        SPAWNER_TO_ENTITY_ID.put("shycoadapted", "ada_longarms");
        SPAWNER_TO_ENTITY_ID.put("dorpa", "sim_bigspider");
        SPAWNER_TO_ENTITY_ID.put("rathol", "carrier_heavy");
        SPAWNER_TO_ENTITY_ID.put("gothol", "carrier_light");
        SPAWNER_TO_ENTITY_ID.put("emana", "pri_yelloweye");
        SPAWNER_TO_ENTITY_ID.put("emanaadapted", "ada_yelloweye");
        SPAWNER_TO_ENTITY_ID.put("iki", "pri_vermin");
        SPAWNER_TO_ENTITY_ID.put("wymo", "pri_tozoon");
        SPAWNER_TO_ENTITY_ID.put("lodo", "buglin");
        SPAWNER_TO_ENTITY_ID.put("mudo", "rupter");
        SPAWNER_TO_ENTITY_ID.put("nuuh", "mangler");
        SPAWNER_TO_ENTITY_ID.put("ata", "gnat");
        SPAWNER_TO_ENTITY_ID.put("venkrol", "beckon_si");
        SPAWNER_TO_ENTITY_ID.put("venkrolsii", "beckon_sii");
        SPAWNER_TO_ENTITY_ID.put("venkrolsiii", "beckon_siii");
        SPAWNER_TO_ENTITY_ID.put("venkrolsiv", "beckon_siv");
        SPAWNER_TO_ENTITY_ID.put("nak", "seizer");
        SPAWNER_TO_ENTITY_ID.put("dod", "dispatcher_si");
        SPAWNER_TO_ENTITY_ID.put("dodsii", "dispatcher_sii");
        SPAWNER_TO_ENTITY_ID.put("dodsiii", "dispatcher_siii");
        SPAWNER_TO_ENTITY_ID.put("dodsiv", "dispatcher_siv");
        SPAWNER_TO_ENTITY_ID.put("infhuman", "sim_human");
        SPAWNER_TO_ENTITY_ID.put("infhumanhead", "sim_humanhead");
        SPAWNER_TO_ENTITY_ID.put("infcow", "sim_cow");
        SPAWNER_TO_ENTITY_ID.put("infcowhead", "sim_cowhead");
        SPAWNER_TO_ENTITY_ID.put("infsheep", "sim_sheep");
        SPAWNER_TO_ENTITY_ID.put("infsquid", "sim_squid");
        SPAWNER_TO_ENTITY_ID.put("infsheephead", "sim_sheephead");
        SPAWNER_TO_ENTITY_ID.put("infwolf", "sim_wolf");
        SPAWNER_TO_ENTITY_ID.put("infwolfhead", "sim_wolfhead");
        SPAWNER_TO_ENTITY_ID.put("infpig", "sim_pig");
        SPAWNER_TO_ENTITY_ID.put("infpighead", "sim_pighead");
        SPAWNER_TO_ENTITY_ID.put("infvillager", "sim_villager");
        SPAWNER_TO_ENTITY_ID.put("infvillagerhead", "sim_villagerhead");
        SPAWNER_TO_ENTITY_ID.put("infplayer", "sim_adventurer");
        SPAWNER_TO_ENTITY_ID.put("infplayerhead", "sim_adventurerhead");
        SPAWNER_TO_ENTITY_ID.put("inhoos", "incompleteform_small");
        SPAWNER_TO_ENTITY_ID.put("inhoom", "incompleteform_medium");
        SPAWNER_TO_ENTITY_ID.put("infhorse", "sim_horse");
        SPAWNER_TO_ENTITY_ID.put("infhorsehead", "sim_horsehead");
        SPAWNER_TO_ENTITY_ID.put("infenderman", "sim_enderman");
        SPAWNER_TO_ENTITY_ID.put("infendermanhead", "sim_endermanhead");
        SPAWNER_TO_ENTITY_ID.put("infbear", "sim_bear");
        SPAWNER_TO_ENTITY_ID.put("infdragone", "sim_dragone");
        SPAWNER_TO_ENTITY_ID.put("infdragonehead", "sim_dragonehead");
        SPAWNER_TO_ENTITY_ID.put("host", "host");
        SPAWNER_TO_ENTITY_ID.put("hostii", "hostii");
        SPAWNER_TO_ENTITY_ID.put("hull", "pri_manducater");
        SPAWNER_TO_ENTITY_ID.put("hulladapted", "ada_manducater");
        SPAWNER_TO_ENTITY_ID.put("canra", "pri_summoner");
        SPAWNER_TO_ENTITY_ID.put("canraadapted", "ada_summoner");
        SPAWNER_TO_ENTITY_ID.put("buthol", "carrier_flying");
        SPAWNER_TO_ENTITY_ID.put("alafha", "overseer");
        SPAWNER_TO_ENTITY_ID.put("nogla", "pri_reeker");
        SPAWNER_TO_ENTITY_ID.put("noglaadapted", "ada_reeker");
        SPAWNER_TO_ENTITY_ID.put("bano", "pri_bolster");
        SPAWNER_TO_ENTITY_ID.put("banoadapted", "ada_bolster");
        SPAWNER_TO_ENTITY_ID.put("oronco", "anc_dreadnaut");
        SPAWNER_TO_ENTITY_ID.put("terla", "anc_overlord");
        SPAWNER_TO_ENTITY_ID.put("anged", "vigilante");
        SPAWNER_TO_ENTITY_ID.put("lesh", "movingflesh");
        SPAWNER_TO_ENTITY_ID.put("tonro", "kyphosis");
        SPAWNER_TO_ENTITY_ID.put("unvo", "sentry");
        SPAWNER_TO_ENTITY_ID.put("ganro", "warden");
        SPAWNER_TO_ENTITY_ID.put("omboo", "bomber_light");
        SPAWNER_TO_ENTITY_ID.put("esor", "marauder");
        SPAWNER_TO_ENTITY_ID.put("orch", "monarch");
        SPAWNER_TO_ENTITY_ID.put("flog", "grunt");
        SPAWNER_TO_ENTITY_ID.put("ranrac", "pri_arachnida");
        SPAWNER_TO_ENTITY_ID.put("ranracadapted", "ada_arachnida");
        SPAWNER_TO_ENTITY_ID.put("lum", "pri_devourer");
        SPAWNER_TO_ENTITY_ID.put("ferbear", "fer_bear");
        SPAWNER_TO_ENTITY_ID.put("fercow", "fer_cow");
        SPAWNER_TO_ENTITY_ID.put("ferenderman", "fer_enderman");
        SPAWNER_TO_ENTITY_ID.put("ferhuman", "fer_human");
        SPAWNER_TO_ENTITY_ID.put("ferhorse", "fer_horse");
        SPAWNER_TO_ENTITY_ID.put("fersheep", "fer_sheep");
        SPAWNER_TO_ENTITY_ID.put("ferpig", "fer_pig");
        SPAWNER_TO_ENTITY_ID.put("higolem", "hi_golem");
        SPAWNER_TO_ENTITY_ID.put("fervillager", "fer_villager");
        SPAWNER_TO_ENTITY_ID.put("ferwolf", "fer_wolf");
        SPAWNER_TO_ENTITY_ID.put("hiblaze", "hi_blaze");
        SPAWNER_TO_ENTITY_ID.put("hiskeleton", "hi_skeleton");
        SPAWNER_TO_ENTITY_ID.put("kol", "worker");
    }

    private final String spawnerName;

    public ItemMobSpawner(String name) {
        super("itemmobspawner_" + name, 64, (byte) 0);
      SRPItems.SRP_ITEMS.get().add(this);
        this.spawnerName = name;
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        World world = context.getLevel();
        if (!(world instanceof ServerWorld)) {
            return ActionResultType.SUCCESS;
        }

        ItemStack itemstack = context.getItemInHand();
        BlockPos blockpos = context.getClickedPos();
        Direction direction = context.getClickedFace();
        BlockState blockstate = world.getBlockState(blockpos);

        if (blockstate.is(Blocks.SPAWNER)) {
            world.removeBlockEntity(blockpos);
        }

        BlockPos spawnPos = blockstate.getCollisionShape(world, blockpos).isEmpty() ? blockpos : blockpos.relative(direction);
        if (this.spawnerName.equals("pod")) {
            spawnPos = spawnPos.above(25);
        }

        Entity spawned = spawnFromRegistry((ServerWorld) world, itemstack, context.getPlayer(), spawnPos, true, !Objects.equals(blockpos, spawnPos) && direction == Direction.UP);
        if (spawned != null) {
            if (context.getPlayer() != null && !context.getPlayer().abilities.instabuild) {
                itemstack.shrink(1);
            }
        }

        return ActionResultType.CONSUME;
    }

    @Override
    public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        BlockRayTraceResult raytraceresult = getPlayerPOVHitResult(worldIn, playerIn, RayTraceContext.FluidMode.SOURCE_ONLY);
        if (raytraceresult.getType() != RayTraceResult.Type.BLOCK) {
            return ActionResult.pass(itemstack);
        } else if (!(worldIn instanceof ServerWorld)) {
            return ActionResult.success(itemstack);
        } else {
            BlockPos blockpos = raytraceresult.getBlockPos();
            if (!(worldIn.getBlockState(blockpos).getBlock() instanceof FlowingFluidBlock)) {
                return ActionResult.pass(itemstack);
            } else if (worldIn.mayInteract(playerIn, blockpos) && playerIn.mayUseItemAt(blockpos, raytraceresult.getDirection(), itemstack)) {
                Entity spawned = spawnFromRegistry((ServerWorld) worldIn, itemstack, playerIn, blockpos, false, false);
                if (spawned == null) {
                    return ActionResult.pass(itemstack);
                } else {
                    if (!playerIn.abilities.instabuild) {
                        itemstack.shrink(1);
                    }
                    playerIn.awardStat(Stats.ITEM_USED.get(this));
                    return ActionResult.consume(itemstack);
                }
            } else {
                return ActionResult.fail(itemstack);
            }
        }
    }

   private Entity spawnEntity(World worldIn, double x, double y, double z, PlayerEntity playerIn) {
      MobEntity entity = new ZombieEntity(worldIn);
      if (!SRPConfig.allowMobs) {
         return entity;
      } else {
         if (this.name.equals("pod")) {
            entity = new EntityDropPod(worldIn);
            y += (double)25.0F;
         } else {
            if (this.name.equals("mes") && SRPConfigMobs.cruxaEnabled) {
               return this.spawnPlayer2(worldIn, x, y, z, playerIn);
            }

            if (this.name.equals("cruxa") && SRPConfigMobs.cruxaEnabled) {
               entity = new EntityCruxA(worldIn);
            } else if (this.name.equals("cruxb") && SRPConfigMobs.cruxaEnabled) {
               entity = new EntityCruxB(worldIn);
            } else if (this.name.equals("heed") && SRPConfigMobs.heedEnabled) {
               entity = new EntityHeed(worldIn);
            } else if (this.name.equals("done") && SRPConfigMobs.heedEnabled) {
               entity = new EntityDone(worldIn);
            } else if (this.name.equals("jinjo") && SRPConfigMobs.jinjoEnabled) {
               entity = new EntityJinjo(worldIn);
            } else if (this.name.equals("elvia") && SRPConfigMobs.jinjoEnabled) {
               entity = new EntityElvia(worldIn);
            } else if (this.name.equals("pheon") && SRPConfigMobs.jinjoEnabled) {
               entity = new EntityPheon(worldIn);
            } else if (this.name.equals("lencia") && SRPConfigMobs.jinjoEnabled) {
               entity = new EntityLencia(worldIn);
            } else if (this.name.equals("vesta") && SRPConfigMobs.jinjoEnabled) {
               entity = new EntityVesta(worldIn);
            } else if (this.name.equals("rathol") && SRPConfigMobs.ratholEnabled) {
               entity = new EntityRathol(worldIn);
            } else if (this.name.equals("gothol") && SRPConfigMobs.ratholEnabled) {
               entity = new EntityGothol(worldIn);
            } else if (this.name.equals("lodo") && SRPConfigMobs.lodoEnabled) {
               entity = new EntityLodo(worldIn);
            } else if (this.name.equals("mudo") && SRPConfigMobs.mudoEnabled) {
               entity = new EntityMudo(worldIn);
            } else if (this.name.equals("nuuh") && SRPConfigMobs.mudoEnabled) {
               entity = new EntityNuuh(worldIn);
            } else if (this.name.equals("ata")) {
               entity = new EntityAta(worldIn);
            } else if (this.name.equals("viin")) {
               entity = new EntityViin(worldIn);
            } else if (this.name.equals("venkrol") && SRPConfigSystems.rsEnabled) {
               entity = new EntityVenkrol(worldIn);
            } else if (this.name.equals("venkrolsii") && SRPConfigSystems.rsEnabled) {
               entity = new EntityVenkrolSII(worldIn);
            } else if (this.name.equals("venkrolsiii") && SRPConfigSystems.rsEnabled) {
               entity = new EntityVenkrolSIII(worldIn);
            } else if (this.name.equals("venkrolsiv") && SRPConfigSystems.rsEnabled) {
               entity = new EntityVenkrolSIV(worldIn);
            } else if (this.name.equals("venkrolsv") && SRPConfigSystems.rsEnabled) {
               entity = new EntityVenkrolSV(worldIn);
            } else if (this.name.equals("nak") && SRPConfigSystems.rsEnabled) {
               entity = new EntityNak(worldIn);
            } else if (this.name.equals("leem") && SRPConfigSystems.rsEnabled) {
               entity = new EntityLeem(worldIn);
            } else if (this.name.equals("leemsii") && SRPConfigSystems.rsEnabled) {
               entity = new EntityLeemSII(worldIn);
            } else if (this.name.equals("leemsiii") && SRPConfigSystems.rsEnabled) {
               entity = new EntityLeemSIII(worldIn);
            } else if (this.name.equals("leemsiv") && SRPConfigSystems.rsEnabled) {
               entity = new EntityLeemSIV(worldIn);
            } else if (this.name.equals("dod") && SRPConfigSystems.rsEnabled) {
               entity = new EntityDod(worldIn);
            } else if (this.name.equals("dodsii") && SRPConfigSystems.rsEnabled) {
               entity = new EntityDodSII(worldIn);
            } else if (this.name.equals("dodsiii") && SRPConfigSystems.rsEnabled) {
               entity = new EntityDodSIII(worldIn);
            } else if (this.name.equals("dodsiv") && SRPConfigSystems.rsEnabled) {
               entity = new EntityDodSIV(worldIn);
            } else if (this.name.equals("dorpa") && SRPConfigMobs.dorpaEnabled) {
               entity = new EntityDorpa(worldIn);
            } else if (this.name.equals("infhuman") && SRPConfigMobs.infhumanEnabled) {
               entity = new EntityInfHuman(worldIn);
            } else if (this.name.equals("infhumanhead") && SRPConfigMobs.infhumanEnabled) {
               entity = new EntityInfHumanHead(worldIn);
            } else if (this.name.equals("infcow") && SRPConfigMobs.infcowEnabled) {
               entity = new EntityInfCow(worldIn);
            } else if (this.name.equals("infcowhead") && SRPConfigMobs.infcowEnabled) {
               entity = new EntityInfCowHead(worldIn);
            } else if (this.name.equals("infsheep") && SRPConfigMobs.infsheepEnabled) {
               entity = new EntityInfSheep(worldIn);
            } else if (this.name.equals("infsquid") && SRPConfigMobs.infsquidEnabled) {
               entity = new EntityInfSquid(worldIn);
            } else if (this.name.equals("infsheephead") && SRPConfigMobs.infsheepEnabled) {
               entity = new EntityInfSheepHead(worldIn);
            } else if (this.name.equals("infwolf") && SRPConfigMobs.infwolfEnabled) {
               entity = new EntityInfWolf(worldIn);
            } else if (this.name.equals("infwolfhead") && SRPConfigMobs.infwolfEnabled) {
               entity = new EntityInfWolfHead(worldIn);
            } else if (this.name.equals("infpig") && SRPConfigMobs.infpigEnabled) {
               entity = new EntityInfPig(worldIn);
            } else if (this.name.equals("infpighead") && SRPConfigMobs.infpigEnabled) {
               entity = new EntityInfPigHead(worldIn);
            } else if (this.name.equals("infvillager") && SRPConfigMobs.infvillagerEnabled) {
               entity = new EntityInfVillager(worldIn);
            } else if (this.name.equals("infvillagerhead") && SRPConfigMobs.infvillagerEnabled) {
               entity = new EntityInfVillagerHead(worldIn);
            } else {
               if (this.name.equals("infplayer") && SRPConfigMobs.infadventurerEnabled) {
                  return this.spawnPlayer(worldIn, x, y, z, playerIn);
               }

               if (this.name.equals("infplayerhead") && SRPConfigMobs.infadventurerEnabled) {
                  return this.spawnPlayerHead(worldIn, x, y, z, playerIn);
               }

               if (this.name.equals("inhoos")) {
                  entity = new EntityInhooS(worldIn);
               } else if (this.name.equals("inhoom")) {
                  entity = new EntityInhooM(worldIn);
               } else if (this.name.equals("infhorse") && SRPConfigMobs.infhorseEnabled) {
                  entity = new EntityInfHorse(worldIn);
               } else if (this.name.equals("infhorsehead") && SRPConfigMobs.infhorseEnabled) {
                  entity = new EntityInfHorseHead(worldIn);
               } else if (this.name.equals("infenderman") && SRPConfigMobs.infendermanEnabled) {
                  entity = new EntityInfEnderman(worldIn);
               } else if (this.name.equals("infendermanhead") && SRPConfigSystems.rsEnabled) {
                  entity = new EntityInfEndermanHead(worldIn);
               } else if (this.name.equals("infbear") && SRPConfigMobs.infbearEnabled) {
                  entity = new EntityInfBear(worldIn);
               } else if (this.name.equals("infdragone")) {
                  entity = new EntityInfDragonE(worldIn);
               } else if (this.name.equals("infdragonehead") && SRPConfigSystems.rsEnabled) {
                  entity = new EntityInfDragonEHead(worldIn);
               } else if (this.name.equals("host") && SRPConfigMobs.hostEnabled) {
                  entity = new EntityHost(worldIn);
               } else if (this.name.equals("hostii") && SRPConfigMobs.hostEnabled) {
                  entity = new EntityHostII(worldIn);
               } else if (this.name.equals("hull") && SRPConfigMobs.hullEnabled) {
                  entity = new EntityHull(worldIn);
               } else if (this.name.equals("hulladapted") && SRPConfigMobs.hullEnabled) {
                  entity = new EntityHullAdapted(worldIn);
               } else if (this.name.equals("canra") && SRPConfigMobs.canraEnabled) {
                  entity = new EntityCanra(worldIn);
               } else if (this.name.equals("canraadapted") && SRPConfigMobs.canraEnabled) {
                  entity = new EntityCanraAdapted(worldIn);
               } else if (this.name.equals("nogla") && SRPConfigMobs.noglaEnabled) {
                  entity = new EntityNogla(worldIn);
               } else if (this.name.equals("noglaadapted") && SRPConfigMobs.noglaEnabled) {
                  entity = new EntityNoglaAdapted(worldIn);
               } else if (this.name.equals("gim") && SRPConfigMobs.gimEnabled) {
                  entity = new EntityGim(worldIn);
               } else if (this.name.equals("gimadapted") && SRPConfigMobs.gimEnabled) {
                  entity = new EntityGimAdapted(worldIn);
               } else if (this.name.equals("zaa") && SRPConfigMobs.zaaEnabled) {
                  entity = new EntityZaa(worldIn);
               } else if (this.name.equals("zaaadapted") && SRPConfigMobs.zaaEnabled) {
                  entity = new EntityZaaAdapted(worldIn);
               } else if (this.name.equals("bano") && SRPConfigMobs.zetmoEnabled) {
                  entity = new EntityBano(worldIn);
               } else if (this.name.equals("banoadapted") && SRPConfigMobs.zetmoEnabled) {
                  entity = new EntityBanoAdapted(worldIn);
               } else if (this.name.equals("ranrac") && SRPConfigMobs.arachnidaEnabled) {
                  entity = new EntityRanrac(worldIn);
               } else if (this.name.equals("ranracadapted") && SRPConfigMobs.arachnidaEnabled) {
                  entity = new EntityRanracAdapted(worldIn);
               } else if (this.name.equals("lum") && SRPConfigMobs.lumEnabled) {
                  entity = new EntityLum(worldIn);
               } else if (this.name.equals("lumadapted") && SRPConfigMobs.lumEnabled) {
                  entity = new EntityLumAdapted(worldIn);
               } else if (this.name.equals("shyco") && SRPConfigMobs.shycoEnabled) {
                  entity = new EntityShyco(worldIn);
               } else if (this.name.equals("shycoadapted") && SRPConfigMobs.shycoEnabled) {
                  entity = new EntityShycoAdapted(worldIn);
               } else if (this.name.equals("emana") && SRPConfigMobs.emanaEnabled) {
                  entity = new EntityEmana(worldIn);
               } else if (this.name.equals("emanaadapted") && SRPConfigMobs.emanaEnabled) {
                  entity = new EntityEmanaAdapted(worldIn);
               } else if (this.name.equals("iki")) {
                  entity = new EntityIki(worldIn);
               } else if (this.name.equals("ikiadapted")) {
                  entity = new EntityIkiAdapted(worldIn);
               } else if (this.name.equals("wymo")) {
                  entity = new EntityWymo(worldIn);
               } else if (this.name.equals("wymoadapted")) {
                  entity = new EntityWymoAdapted(worldIn);
               } else if (this.name.equals("buthol") && SRPConfigMobs.butholEnabled) {
                  entity = new EntityButhol(worldIn);
               } else if (this.name.equals("alafha") && SRPConfigMobs.alafhaEnabled) {
                  entity = new EntityAlafha(worldIn);
               } else if (this.name.equals("oronco") && SRPConfigMobs.oroncoEnabled) {
                  entity = new EntityOronco(worldIn);
               } else if (this.name.equals("terla") && SRPConfigMobs.terlaEnabled) {
                  entity = new EntityTerla(worldIn);
               } else if (this.name.equals("anged") && SRPConfigMobs.angedEnabled) {
                  entity = new EntityAnged(worldIn);
               } else if (this.name.equals("lesh")) {
                  entity = new EntityLesh(worldIn);
               } else if (this.name.equals("leer")) {
                  entity = new EntityLeer(worldIn);
               } else if (this.name.equals("tonro") && SRPConfigMobs.tonroEnabled) {
                  entity = new EntityTonro(worldIn);
               } else if (this.name.equals("unvo") && SRPConfigMobs.unvoEnabled) {
                  entity = new EntityUnvo(worldIn);
               } else if (this.name.equals("ganro") && SRPConfigMobs.ganroEnabled) {
                  entity = new EntityGanro(worldIn);
               } else if (this.name.equals("omboo") && SRPConfigMobs.ombooEnabled) {
                  entity = new EntityOmboo(worldIn);
               } else if (this.name.equals("esor") && SRPConfigMobs.esorEnabled) {
                  entity = new EntityEsor(worldIn);
               } else if (this.name.equals("orch") && SRPConfigMobs.esorEnabled) {
                  entity = new EntityOrch(worldIn);
               } else if (this.name.equals("flog") && SRPConfigMobs.flogEnabled) {
                  entity = new EntityFlog(worldIn);
               } else if (this.name.equals("ferbear") && SRPConfigMobs.ferbearEnabled) {
                  entity = new EntityFerBear(worldIn);
               } else if (this.name.equals("fercow") && SRPConfigMobs.fercowEnabled) {
                  entity = new EntityFerCow(worldIn);
               } else if (this.name.equals("ferenderman") && SRPConfigMobs.ferendermanEnabled) {
                  entity = new EntityFerEnderman(worldIn);
               } else if (this.name.equals("ferhuman") && SRPConfigMobs.ferhumanEnabled) {
                  entity = new EntityFerHuman(worldIn);
               } else if (this.name.equals("ferhorse") && SRPConfigMobs.ferhorseEnabled) {
                  entity = new EntityFerHorse(worldIn);
               } else if (this.name.equals("fersheep") && SRPConfigMobs.fersheepEnabled) {
                  entity = new EntityFerSheep(worldIn);
               } else if (this.name.equals("ferpig") && SRPConfigMobs.ferpigEnabled) {
                  entity = new EntityFerPig(worldIn);
               } else if (this.name.equals("ferwolf")) {
                  entity = new EntityFerWolf(worldIn);
               } else if (this.name.equals("fervillager") && SRPConfigMobs.fervillagerEnabled) {
                  entity = new EntityFerVillager(worldIn);
               } else if (this.name.equals("marcow")) {
                  entity = new EntitySpeCow(worldIn);
               } else if (this.name.equals("marenderman")) {
                  entity = new EntitySpeEnderman(worldIn);
               } else if (this.name.equals("marvillager")) {
                  entity = new EntitySpeVillager(worldIn);
               } else if (this.name.equals("marhuman")) {
                  entity = new EntitySpeHuman(worldIn);
               } else if (this.name.equals("marsheep")) {
                  entity = new EntitySpeSheep(worldIn);
               } else if (this.name.equals("marbear")) {
                  entity = new EntitySpeBear(worldIn);
               } else if (this.name.equals("abobodies")) {
                  entity = new EntityAboBodies(worldIn);
               } else if (this.name.equals("higolem") && SRPConfigMobs.higolemEnabled) {
                  entity = new EntityHiGolem(worldIn);
               } else if (this.name.equals("hiblaze")) {
                  entity = new EntityHiBlaze(worldIn);
               } else if (this.name.equals("hiskeleton")) {
                  entity = new EntityHiSkeleton(worldIn);
               } else if (this.name.equals("kirin")) {
                  entity = new EntityKirin(worldIn);
               } else if (this.name.equals("heblu") && SRPConfigMobs.hebluEnabled) {
                  entity = new EntityHeblu(worldIn);
               }
            }
         }

         entity.moveTo(x, y, z, MathHelper.wrapDegrees(worldIn.random.nextFloat() * 360.0F), 0.0F);
         entity.yHeadRot = entity.yRot;
         entity.yBodyRot = entity.yRot;
         entity.finalizeSpawn(worldIn.finalizeSpawn(new BlockPos(entity)), (ILivingEntityData)null);
         worldIn.addFreshEntity(entity);
         return entity;
      }
   }
    @Nullable
    private Entity spawnFromRegistry(ServerWorld world, ItemStack stack, @Nullable PlayerEntity player, BlockPos pos, boolean shouldOffsetY, boolean shouldOffsetYMore) {
        if (!SRPConfig.allowMobs) return null;
        String entityPath = SPAWNER_TO_ENTITY_ID.getOrDefault(this.spawnerName, this.spawnerName);
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, entityPath));
        if (type == null) return null;
        Entity entity = type.spawn(world, stack, player, pos, SpawnReason.SPAWN_EGG, shouldOffsetY, shouldOffsetYMore);
        if (entity != null && player != null && (this.spawnerName.equals("infplayer") || this.spawnerName.equals("infplayerhead") || this.spawnerName.equals("mes"))) {
            entity.setCustomName(player.getName());
            entity.setCustomNameVisible(true);
        }
        return entity;
    }
    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List tooltip, ITooltipFlag flagIn) {
    }

   public void registerModels() {
      SRPMain.proxy.modelReg(this, 0, "inventory");
   }
}