package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfig;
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
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemMobSpawner extends ItemBase {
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
}