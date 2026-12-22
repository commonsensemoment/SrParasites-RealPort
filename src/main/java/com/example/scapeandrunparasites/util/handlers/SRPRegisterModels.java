package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockEvolutionLure;
import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.block.BlockInfestedBush;
import com.example.scapeandrunparasites.block.BlockInfestedOre;
import com.example.scapeandrunparasites.block.BlockParasiteBush;
import com.example.scapeandrunparasites.block.BlockParasiteCanister;
import com.example.scapeandrunparasites.block.BlockParasiteLoot;
import com.example.scapeandrunparasites.block.BlockParasitePlank;
import com.example.scapeandrunparasites.block.BlockParasiteRubble;
import com.example.scapeandrunparasites.block.BlockParasiteRubbleDense;
import com.example.scapeandrunparasites.block.BlockParasiteSapling;
import com.example.scapeandrunparasites.block.BlockParasiteStain;
import com.example.scapeandrunparasites.block.BlockParasiteTrunk;
import com.example.scapeandrunparasites.block.BlockWebBase;
import com.example.scapeandrunparasites.block.slabs.BlockSlabRubble;
import com.example.scapeandrunparasites.block.slabs.BlockSlabStain;
import com.example.scapeandrunparasites.client.IModelSRP;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber({Dist.CLIENT})
public class SRPRegisterModels {
   @SubscribeEvent
   public static void registerModels(ModelRegistryEvent event) {
      registerItemModels();
   }

   private static void registerItemModels() {
      for(Item item : SRPItems.SRP_ITEMS.get()) {
         if (item instanceof IModelSRP) {
            ((IModelSRP)item).registerModels();
         }
      }

      for(Block block : SRPBlocks.SRP_BLOCKS.get()) {
         if (block instanceof IModelSRP) {
            ((IModelSRP)block).registerModels();
         }
      }

      registerItemModel((Block)SRPBlocks.InfestPurify.get());
      registerItemModel(SRPBlocks.EscaBulb.get());
      registerItemModel(SRPBlocks.EscaBulbWhite.get());
      registerItemModel(SRPBlocks.EscaBulbOrange.get());
      registerItemModel(SRPBlocks.EscaBulbMagenta.get());
      registerItemModel(SRPBlocks.EscaBulbLightBlue.get());
      registerItemModel(SRPBlocks.EscaBulbYellow.get());
      registerItemModel(SRPBlocks.EscaBulbLime.get());
      registerItemModel(SRPBlocks.EscaBulbPink.get());
      registerItemModel(SRPBlocks.EscaBulbGray.get());
      registerItemModel(SRPBlocks.EscaBulbLightGray.get());
      registerItemModel(SRPBlocks.EscaBulbCyan.get());
      registerItemModel(SRPBlocks.EscaBulbPurple.get());
      registerItemModel(SRPBlocks.EscaBulbBlue.get());
      registerItemModel(SRPBlocks.EscaBulbBrown.get());
      registerItemModel(SRPBlocks.EscaBulbGreen.get());
      registerItemModel(SRPBlocks.EscaBulbRed.get());
      registerItemModel(SRPBlocks.EscaBulbBlack.get());
      registerItemModel(SRPBlocks.HarlequinnGrass.get());
      registerItemModel(SRPBlocks.HarleskinnBlock.get());
      registerItemModel(SRPBlocks.PolandSkinBlock.get());
      registerItemModel(SRPBlocks.HairFollicleBlock.get());
      registerItemModel(SRPBlocks.LocsBlock.get());
      registerItemModel(SRPBlocks.HirsuteHair.get());
      registerItemModel(SRPBlocks.TressesHair.get());
      registerItemModel(SRPBlocks.LipomaMass.get());
      registerItemModel(SRPBlocks.HarleskinnStairs.get());
      registerItemModel(SRPBlocks.FleshStairs.get());
      registerItemModel(SRPBlocks.CookedFleshStairs.get());
      registerItemModel(SRPBlocks.BruisewoodPlankStairs.get());
      registerItemModel(SRPBlocks.InfestedSandstoneStairs.get());
      registerItemModel(SRPBlocks.GothPlanksStairs.get());
      registerItemModel(SRPBlocks.DeadheadPlankStairs.get());
      registerItemModel(SRPBlocks.ResidueStairs.get());
      registerItemModel(SRPBlocks.InfestedPlanksStairs.get());
      registerItemModel(SRPBlocks.ConsumedPlanksStairs.get());
      registerItemModel(SRPBlocks.InfestedStoneBricksStairs.get());
      registerItemModel(SRPBlocks.InfestedPolishedStoneBricksStairs.get());
      registerItemModel(SRPBlocks.InfestedStoneStairs.get());
      registerItemModel(SRPBlocks.WheatheredBricksStairs.get());
      registerItemModel(SRPBlocks.WheatheredCobblestoneStairs.get());
      registerItemModel(SRPBlocks.FrostWeatheredStoneStairs.get());
      registerItemModel(SRPItems.infestedbonemeal.get());
      registerItemModel(SRPItems.BLOODY_IRON_INGOT.get());
      registerItemModel(SRPItems.BLOODY_ROD.get());
      registerItemModel(SRPItems.BLOODY_BONE.get());
      registerItemModel(SRPItems.ada_vermin_drop.get());
      registerItemModel(SRPItems.ada_viscera_drop.get());
      registerItemModel(SRPItems.hijacked_drop.get());
      registerItemModel(SRPItems.hive_scrap.get());
      registerItemModel(SRPBlocks.HarleskinnFence.get());
      registerItemModel(SRPBlocks.InfestedFence.get());
      registerItemModel(SRPBlocks.DeadheadFence.get());
      registerItemModel(SRPBlocks.GothFence.get());
      registerItemModel(SRPBlocks.ConsumedFence.get());
      registerItemModel(SRPBlocks.BrusewoodFence.get());
      registerItemModel(SRPBlocks.FleshFence.get());
      registerItemModel(SRPBlocks.CookedFleshFence.get());
      registerItemModel(SRPBlocks.GothLadder.get());
      registerItemModel(SRPBlocks.FleshLadder.get());
      registerItemModel(SRPBlocks.BruisewoodLadder.get());
      registerItemModel(SRPBlocks.InfestedLadder.get());
      registerItemModel(SRPBlocks.DeadheadLadder.get());
      registerItemModel(SRPBlocks.CookedFleshLadder.get());
      registerItemModel(SRPBlocks.ConsumedLadder.get());
      registerItemModel(SRPBlocks.DeadheadBookshelf.get());
      registerItemModel(SRPBlocks.CookedFleshBookshelf.get());
      registerItemModel(SRPBlocks.ConsumedBookshelf.get());
      registerItemModel(SRPBlocks.InfestedBookshelf.get());
      registerItemModel(SRPBlocks.BruisewoodBookshelf.get());
      registerItemModel(SRPBlocks.FleshBookshelf.get());
      registerItemModel(SRPBlocks.GothBookshelf.get());
      registerItemModel(SRPBlocks.HarleskinnSlab.get());
      registerItemModel(SRPBlocks.InfestedCobblestoneSlab.get());
      registerItemModel(SRPBlocks.InfestedStoneSlab.get());
      registerItemModel(SRPBlocks.InfestedDirtSlab.get());
      registerItemModel(SRPBlocks.InfestedPlankSlab.get());
      registerItemModel(SRPBlocks.ReinforcedHivestoneSlab.get());
      registerItemModel(SRPBlocks.ParasiticColonyCoreSlab.get());
      registerItemModel(SRPBlocks.SacOfFleshSlab.get());
      registerItemModel(SRPBlocks.DeadHeadPlankSlab.get());
      registerItemModel(SRPBlocks.WeatheredBricksSlab.get());
      registerItemModel(SRPBlocks.ParasiticCompressedColonyStoneSlab.get());
      registerItemModel(SRPBlocks.WeatheredCobblestoneSlab.get());
      registerItemModel(SRPBlocks.FrostWeatheredStoneSlab.get());
      registerItemModel(SRPBlocks.InfestedStoneBrickSlab.get());
      registerItemModel(SRPBlocks.InfestedTerracottaSlab.get());
      registerItemModel(SRPBlocks.PolishedInfestedStoneSlab.get());
      registerItemModel(SRPBlocks.ResidueBrickSlab.get());
      registerItemModel(SRPBlocks.InfestedSandstoneSlab.get());
      registerItemModel(SRPBlocks.GothPlankSlab.get());
      registerItemModel(SRPBlocks.BruisewoodPlankSlab.get());
      registerItemModel(SRPBlocks.ConsumedPlankSlab.get());
      registerItemModel(SRPBlocks.ConsumedPlankSlab.get());
      registerItemModel(SRPBlocks.PolandSkinSlab.get());
      registerItemModel(SRPBlocks.LocsBlockSlab.get());
      registerItemModel(SRPBlocks.FleshSlab.get());
      registerItemModel(SRPBlocks.CookedFleshSlab.get());
      registerItemModel(SRPBlocks.InfestedLeaves.get());
      registerItemModel(SRPBlocks.InfestedLeavesFast.get());
      registerItemModel(SRPBlocks.DeadheadLeaves.get());
      registerItemModel(SRPBlocks.InfestedPlanks.get());
      registerItemModel(SRPBlocks.ParasiteCactus.get());
      registerItemModel(SRPBlocks.CookedFleshPlanks.get());
      registerItemModel(SRPBlocks.CookedFlesh.get());
      registerItemModel(SRPBlocks.FleshPlanks.get());
      registerItemModel(SRPBlocks.InfestedStoneBricks.get());
      registerItemModel(SRPBlocks.InfestedTerracotta.get());
      registerItemModel(SRPBlocks.PolishedInfestedStone.get());
      registerItemModel(SRPBlocks.ResidueBricks.get());
      registerItemModel(SRPBlocks.InfestedColumn.get());
      registerItemModel(SRPBlocks.InfestedSandstone.get());
      registerItemModel(SRPBlocks.InfestedSandstoneChiseled.get());
      registerItemModel(SRPBlocks.InfestedSandstoneCut.get());
      registerItemModel(SRPBlocks.SnowTallGrass.get());
      registerItemModel(SRPBlocks.SnowShortGrass.get());
      registerItemModel(SRPBlocks.SnowCoveredGrass.get());
      registerItemModel(SRPBlocks.DeadheadGrassShort);
      registerItemModel(SRPBlocks.DeadheadGrassTall);
      registerItemModel((Block)SRPBlocks.ASHEN_GLASS_PANE.get());
      registerItemModel((Block)SRPBlocks.SHROUDED_GLASS_PANE.get());
      registerItemModel((Block)SRPBlocks.HARLEQUINN_GLASS_PANE.get());
      registerItemModel((Block)SRPBlocks.BLOODY_GLASS_PANE.get());
      registerItemModel((Block)SRPBlocks.INFESTED_GLASS_PANE.get());
      registerItemModel((Block)SRPBlocks.SHADE_GLASS_PANE.get());
      registerItemModel((Block)SRPBlocks.SEPIA_GLASS_PANE.get());
      registerItemModel((Block)SRPBlocks.MOODY_GLASS_PANE.get());
      registerItemModel(SRPBlocks.ShroudedGlass.get());
      registerItemModel(SRPBlocks.HarlequinnGlass.get());
      registerItemModel(SRPBlocks.BloodyGlass.get());
      registerItemModel(SRPBlocks.InfestedGlass.get());
      registerItemModel(SRPBlocks.AshenGlass.get());
      registerItemModel(SRPBlocks.ShadeGlass.get());
      registerItemModel(SRPBlocks.SepiaGlass.get());
      registerItemModel(SRPBlocks.MoodyGlass.get());
      registerItemModel(SRPBlocks.BiomassBlock.get());
      registerItemModel(SRPBlocks.TrophyVoidOrb.get());
      registerItemModel(SRPBlocks.TrophyBoomOrb.get());
      registerItemModel(SRPBlocks.ResidueBlock.get());
      registerItemModel(SRPBlocks.ResiduePlants.get());
      registerItemModel(SRPBlocks.FogNullifier.get());
      registerItemModel(SRPBlocks.InfuserFurnace.get());
      SRPMain.proxy.modelReg(Item.byBlock(SRPBlocks.InfuserFurnace.get()), 0, "inventory");
      registerItemModel(SRPBlocks.diseasedSponge.get());
      registerItemModel(SRPBlocks.SemiorganicBlock.get());
      registerItemModel(SRPBlocks.EpitomeInfestationWarpDiffuser.get());
      registerItemModel(SRPBlocks.AssimilatedPumpkin.get());
      registerItemModel(SRPBlocks.AssimilatedJackOLantern.get());
      registerItemModel(SRPBlocks.AssimilatedSugarCane.get());
      registerItemModel(SRPBlocks.GothStem.get());
      registerItemModel(SRPBlocks.GothPlanks.get());
      registerItemModel(SRPBlocks.BrusewoodPlanks.get());
      registerItemModel(SRPBlocks.BrusewoodTrapdoor.get());
      registerItemModel(SRPBlocks.ConsumedPlanks.get());
      registerItemModel(SRPBlocks.ConsumedWorkbench.get());
      registerItemModel(SRPBlocks.InfestedWorkbench.get());
      registerItemModel(SRPBlocks.ConsumedTrapdoor.get());
      registerItemModel(SRPItems.itemThornshadeBerry.get());
      registerItemModel(SRPItems.bookofvengeance.get());
      registerItemModel(((Item)(new ItemDoor(SRPBlocks.GothDoor.get())).setRegistryName(SRPBlocks.GothDoor.get().getRegistryName())).stacksTo("srparasites." + SRPBlocks.GothDoor.get().getRegistryName()));
      registerItemModel(((Item)(new ItemDoor(SRPBlocks.BrusewoodDoor.get())).setRegistryName(SRPBlocks.BrusewoodDoor.get().getRegistryName())).stacksTo("srparasites." + SRPBlocks.BrusewoodDoor.get().getRegistryName()));
      registerItemModel(((Item)(new ItemDoor(SRPBlocks.ConsumedDoor.get())).setRegistryName(SRPBlocks.ConsumedDoor.get().getRegistryName())).stacksTo("srparasites." + SRPBlocks.ConsumedDoor.get().getRegistryName()));
      registerItemModel(SRPBlocks.Alveoli.get());
      registerItemModel(SRPBlocks.SickAlveoli.get());
      registerItemModel(SRPBlocks.AlveoliGrowth.get());
      registerItemModel(SRPBlocks.SolidAlveoliBlock.get());
      registerItemModel(SRPBlocks.InfestedCobblestone.get());
      registerItemModel(SRPItems.ALVEOLAR_FLUID.get());
      registerItemModel(SRPItems.FOG_BOTTLE.get());
      registerItemModel(SRPItems.DEADBLOOD_FLUID.get());
      registerItemModel(SRPItems.VENKROL_BOOTS.get());
      registerItemModel((Item)SRPItems.MOD_ADAPTED.get());
      registerItemModel((Item)SRPItems.MOD_ANCIENT.get());
      registerItemModel((Item)SRPItems.MOD_ASSIMILATED.get());
      registerItemModel((Item)SRPItems.MOD_CRUDE.get());
      registerItemModel((Item)SRPItems.MOD_DESMOID.get());
      registerItemModel((Item)SRPItems.MOD_DETERRENT.get());
      registerItemModel((Item)SRPItems.MOD_ESCHAR.get());
      registerItemModel((Item)SRPItems.MOD_FERAL.get());
      registerItemModel((Item)SRPItems.MOD_HIJACKED.get());
      registerItemModel((Item)SRPItems.MOD_IDEAL.get());
      registerItemModel((Item)SRPItems.MOD_INBORN.get());
      registerItemModel((Item)SRPItems.MOD_NEXUS.get());
      registerItemModel((Item)SRPItems.MOD_ORIGIN.get());
      registerItemModel((Item)SRPItems.MOD_PREEMINENT.get());
      registerItemModel((Item)SRPItems.MOD_PRIMITIVE.get());
      registerItemModel((Item)SRPItems.MOD_PURE.get());
      registerItemModel((Item)SRPItems.MOD_RESISTANCE.get());
      registerItemModel((Item)SRPItems.MOD_ASSIMARA.get());
      registerItemModel((Item)SRPItems.MOD_DERIVED.get());
      registerItemModel((Item)SRPItems.MOD_VECTORS.get());
      registerItemModel((Item)SRPItems.MOD_PHASE.get());
      registerItemModel((Item)SRPItems.MOD_DISLODGEMENT.get());
      registerItemModel(SRPItems.acanra_drop.get());
      registerItemModel(SRPItems.aemana_drop.get());
      registerItemModel(SRPItems.ahull_drop.get());
      registerItemModel(SRPItems.anogla_drop.get());
      registerItemModel(SRPItems.ashyco_drop.get());
      registerItemModel(SRPItems.abano_drop.get());
      registerItemModel(SRPItems.aranrac_drop.get());
      registerItemModel(SRPItems.alum_drop.get());
      registerItemModel(SRPItems.SRP_FIELD_GUIDE.get());
      registerItemModel(SRPItems.THORNSHADE_DECANTER.get());
      registerItemModel(SRPItems.modulebase.get());
      registerItemModel(SRPItems.tissuespike.get());
      registerItemModel(SRPItems.organsynth.get());
      registerItemModel(SRPItems.infected_drop.get());
      registerItemModel(SRPItems.venkrol_drop.get());
      registerItemModel(SRPItems.dod_drop.get());
      registerItemModel(SRPItems.phase_report.get());
      registerItemModel(SRPItems.DARK_DAYS_ICON.get());
      registerItemModel(SRPItems.ADAPTED_ICON.get());
      registerItemModel(SRPItems.PRIMITIVE_ICON.get());
      registerItemModel(SRPItems.CRUDE_ICON.get());
      registerItemModel(SRPItems.PURE_ICON.get());
      registerItemModel(SRPItems.HUNT_SEASON_ICON.get());
      registerItemModel(SRPItems.GUERILLA_ICON.get());
      registerItemModel(SRPItems.ECSTASY_ICON.get());
      registerItemModel(SRPItems.ENEMY_OF_ENEMY_ICON.get());
      registerItemModel(SRPItems.FOG_NULLIFIER_ICON.get());
      registerItemModel(SRPItems.SELF_DESTRUCT_ICON.get());
      registerItemModel(SRPItems.POTION_COLUMBUS_ICON.get());
      registerItemModel(SRPItems.POTION_STOLAS_ICON.get());
      registerItemModel(SRPItems.HELLFIRE_CHECMICAL_WARFARE_ICON.get());
      registerItemModel(SRPItems.COSMIC_STRUCTUREAL_FAILURE_ICON.get());
      registerItemModel(SRPItems.ROOTS_ICON.get());
      registerItemModel(SRPItems.itembase.get());
      registerItemModel(SRPItems.itemEvolve.get());
      registerItemModel(SRPItems.itemAssimilate.get());
      registerItemModel(SRPItems.itemDevolve.get());
      registerItemModel(SRPItems.itemVariant.get());
      registerItemModel(SRPItems.itemthrow.get());
      registerItemModel(SRPItems.itemEVClock.get());
      registerItemModel(SRPItems.itemLevelClock.get());
      registerItemModel(SRPItems.biomeCompass.get());
      registerItemModel(SRPItems.colonyCompass.get());
      registerItemModel(SRPItems.originCompass.get());
      registerItemModel(SRPItems.DISLODGEMENT_REPORT.get());
      registerItemModel(SRPItems.BOUGH.get());
      registerItemModel(SRPItems.GREEK_FIRE.get());
      registerItemModel(SRPItems.shrimp.get());
      registerItemModel(Item.byBlock(SRPBlocks.INFESTED_POT.get()));
      registerItemModel(Item.byBlock(SRPBlocks.CONSUMED_POT.get()));
      registerItemModel(Item.byBlock(SRPBlocks.POTTED_ASSIMILATED_BLOSSOM.get()));
      registerItemModel(Item.byBlock(SRPBlocks.POTTED_CONSUMED_ASSIMILATED_BLOSSOM.get()));
      registerItemModel(Item.byBlock(SRPBlocks.POTTED_CONSUMED_ASSIMILATED_BLOSSOM.get()));
      registerItemModel(Item.byBlock(SRPBlocks.ASSIMILATED_BLOSSOM.get()));
      registerItemModel(SRPItems.tendrons.get());
      registerItemModel(SRPItems.hardbone.get());
      registerItemModel(SRPItems.infblade.get());
      registerItemModel(SRPItems.livingcore.get());
      registerItemModel(SRPItems.vileshell.get());
      registerItemModel(SRPItems.bone.get());
      registerItemModel(SRPItems.pearl.get());
      registerItemModel(SRPItems.falseapple.get());
      registerItemModel(SRPItems.semiorganicingot.get());
      registerItemModel(SRPItems.fishlin.get());
      registerItemModel(SRPItems.alveoligrowth.get());
      registerItemModel(SRPItems.VECTOR_MAP);
      registerItemModel(SRPItems.itemlurecomponent1.get());
      registerItemModel(SRPItems.itemlurecomponent2.get());
      registerItemModel(SRPItems.itemlurecomponent3.get());
      registerItemModel(SRPItems.itemlurecomponent4.get());
      registerItemModel(SRPItems.itemlurecomponent5.get());
      registerItemModel(SRPItems.itemlurecomponent6.get());
      registerItemModel(SRPItems.itemlurecomponent7.get());
      registerItemModel(SRPItems.itemlurecomponent8.get());
      registerItemModel(SRPItems.itemlurecomponent9.get());
      registerItemModel(SRPItems.itemlurecomponent10.get());
      registerItemModel(SRPItems.itemlurecomponent10.get());
      registerItemModel(SRPItems.itemlurecomponent10.get());
      registerItemModel(SRPItems.itemlurecomponent10.get());
      registerItemModel(SRPItems.weapon_scythe.get());
      registerItemModel(SRPItems.weapon_scytheSentient.get());
      registerItemModel(SRPItems.weapon_axe.get());
      registerItemModel(SRPItems.weapon_axeSentient.get());
      registerItemModel(SRPItems.weapon_sword.get());
      registerItemModel(SRPItems.weapon_swordSentient.get());
      registerItemModel(SRPItems.weapon_cleaver.get());
      registerItemModel(SRPItems.weapon_cleaverSentient.get());
      registerItemModel(SRPItems.weapon_bow.get());
      registerItemModel(SRPItems.weapon_bow_sentient.get());
      registerItemModel(SRPItems.weapon_maul.get());
      registerItemModel(SRPItems.weapon_maulSentient.get());
      registerItemModel(SRPItems.weapon_lance.get());
      registerItemModel(SRPItems.weapon_lanceSentient.get());
      registerItemModel(SRPItems.armor_helmet.get());
      registerItemModel(SRPItems.armor_chest.get());
      registerItemModel(SRPItems.armor_pants.get());
      registerItemModel(SRPItems.armor_boots.get());
      registerItemModel(SRPItems.armor_helmetSentient.get());
      registerItemModel(SRPItems.armor_chestSentient.get());
      registerItemModel(SRPItems.armor_pantsSentient.get());
      registerItemModel(SRPItems.armor_bootsSentient.get());
      registerItemModel(SRPItems.hijacked_iron_boots.get());
      registerItemModel(SRPItems.hijacked_iron_helmet.get());
      registerItemModel(SRPItems.hijacked_iron_chestpiece.get());
      registerItemModel(SRPItems.hijacked_iron_leggings.get());
      registerItemModel(SRPItems.mobility_armor_helmet.get());
      registerItemModel(SRPItems.mobility_armor_boots.get());
      registerItemModel(SRPItems.mobility_armor_chestpiece.get());
      registerItemModel(SRPItems.mobility_armor_leggings.get());
      registerItemModel(SRPItems.hijacked_iron_hoe.get());
      registerItemModel(SRPItems.hijacked_iron_axe.get());
      registerItemModel(SRPItems.hijacked_iron_shovel.get());
      registerItemModel(SRPItems.hijacked_iron_sword.get());
      registerItemModel(SRPItems.hijacked_iron_pickaxe.get());
      registerItemModel(SRPItems.disc1.get());
      registerItemModel(SRPItems.disc2.get());
      registerItemModel(SRPItems.disc3.get());
      registerItemModel(SRPBlocks.InfestedStain.get());
      registerItemModel(SRPBlocks.InfestedRubble.get());
      registerItemModel(SRPBlocks.InfestedTrunk.get());
      registerItemModel(SRPBlocks.InfestRemain.get());
      registerItemModel(SRPBlocks.BiomeHeart.get());
      registerItemModel(SRPBlocks.ColonyHeart.get());
      registerItemModel(SRPBlocks.ColonyOutpost.get());
      registerItemModel(SRPBlocks.BiomePurifier.get());
      registerItemModel(SRPBlocks.SRPWeb.get());
      registerItemModel(SRPItems.signstatus.get());
      registerItemModel(SRPBlocks.DeadheadPressurePlate.get());
      registerItemModel(SRPBlocks.InfestedPressurePlate.get());
      registerItemModel(SRPBlocks.CookedFleshPressurePlate.get());
      registerItemModel(SRPBlocks.FleshPressurePlate.get());
      registerItemModel(SRPBlocks.GothPressurePlate.get());
      registerItemModel(SRPBlocks.BrusewoodPressurePlate.get());
      registerItemModel(SRPBlocks.ConsumedPressurePlate.get());
      registerItemModel(SRPBlocks.InfestedButton.get());
      registerItemModel(SRPBlocks.CookedFleshButton.get());
      registerItemModel(SRPBlocks.FleshButton.get());
      registerItemModel(SRPBlocks.GothButton.get());
      registerItemModel(SRPBlocks.BrucewoodButton.get());
      registerItemModel(SRPBlocks.ConsumedButton.get());
      registerItemModel(SRPBlocks.ParasiteStructure.get());
      registerItemModel(SRPBlocks.buglin.get());
      registerItemModel(SRPBlocks.ParasiteThin.get());
      registerItemModel((Block)SRPBlocks.ParasiteRubbleSlabHalf.get());
      registerItemModel((Block)SRPBlocks.ParasiteStainSlabHalf.get());
      registerItemModel(SRPBlocks.ParasiteVine.get());
      registerItemModel(SRPBlocks.ParasiteFog.get());
      registerItemModel(SRPBlocks.ParasiteMouth.get());
      registerItemModel((Block)SRPBlocks.ParasiteCanisterActive.get());
      registerItemModel(SRPBlocks.ParasiteRubbleFleshWall.get());
      registerItemModel(SRPBlocks.dodN.get());
      registerItemModel(SRPBlocks.InfestedSand.get());
      registerItemModel(SRPBlocks.BloodyIce.get());
      registerItemModel(SRPBlocks.gothShroom.get());
      registerItemModel(SRPBlocks.NODE_LAMP.get());
      registerItemModel(SRPBlocks.RELAY_CONTROLLER.get());
      registerItemModel(SRPBlocks.PARASITE_BARRIER.get());
      registerItemModel(SRPBlocks.DermoidCyst.get());
      registerItemModel(SRPBlocks.RelayBase.get());
      registerItemModel(SRPBlocks.RelayMiddle.get());
      registerItemModel(SRPBlocks.RelayRoof.get());
      registerItemModel(SRPBlocks.INFESTED_FURNACE.get());
      registerItemModel(SRPBlocks.ParasitePlankDeadheadWall.get());
      registerItemModel(SRPBlocks.ParasiteRubbleWeathbWall.get());
      registerItemModel(SRPBlocks.ParasiteRubbleDenseColonyWall.get());
      registerItemModel(SRPBlocks.ParasiteRubbleWeathfsWall.get());
      registerItemModel(SRPBlocks.ParasiteRubbleDenseBiomeWall.get());
      registerItemModel(SRPBlocks.ParasiteRubbleWeathbcWall.get());
      registerItemModel(SRPBlocks.ParasiteRubbleBricksWall.get());
      registerItemModel(SRPBlocks.ParasiteCanisterBagWall.get());
      registerItemModel(SRPBlocks.InfestedRubbleWall.get());
      registerItemModel(SRPBlocks.InfestedStainWall.get());
      registerItemModel(SRPBlocks.ParasiteStainFleshWall.get());
      registerItemModel(SRPBlocks.ParasiteRubbleMetalWall.get());
      registerItemModel(SRPBlocks.InfestedPlankWall.get());
      registerItemModel(SRPBlocks.ResidueBrickWall.get());
      registerItemModel(SRPBlocks.BruisewoodPlankWall.get());
      registerItemModel(SRPBlocks.PolishedInfestedStoneWall.get());
      registerItemModel(SRPBlocks.InfestedStoneBrickWall.get());
      registerItemModel(SRPBlocks.GothPlankWall.get());
      registerItemModel(SRPBlocks.InfestedSandstoneWall.get());
      registerItemModel(SRPBlocks.ConsumedPlankWall.get());
      registerBlockVariants();
      RegisterCustomMashesAndStates();
      SRPMain.logger.info("Models registered");
   }

   private static void registerItemModel(Item item) {
      if (item == null) {
         SRPMain.logger.error("registerItemModel(Item): item is NULL");
      } else if (item.getRegistryName() == null) {
         SRPMain.logger.error("registerItemModel(Item): item has NULL registry name: {} ({})", item, item.getClass().getName());
      } else {
         ModelResourceLocation location = new ModelResourceLocation(item.getRegistryName(), "inventory");
         ModelLoader.setCustomModelResourceLocation(item, 0, location);
      }
   }

   private static void registerItemModel(Block block) {
      if (block == null) {
         SRPMain.logger.error("registerItemModel(Block): block is NULL");
      } else {
         Item item = Item.byBlock(block);
         if (item != null && item != Items.AIR) {
            registerItemModel(item);
         } else {
            SRPMain.logger.error("registerItemModel(Block): no BlockItem for block {} reg={}", block, block.getRegistryName());
         }
      }
   }

   private static void registerItemModel(Block block, int meta, String fileName) {
      if (block == null) {
         SRPMain.logger.error("registerItemModel(Block,meta,file): block is NULL file={}", fileName);
      } else {
         Item item = Item.byBlock(block);
         if (item != null && item != Items.AIR) {
            ModelResourceLocation location = new ModelResourceLocation(new ResourceLocation("srparasites", fileName), "inventory");
            ModelLoader.setCustomModelResourceLocation(item, meta, location);
         } else {
            SRPMain.logger.error("registerItemModel(Block,meta,file): no BlockItem for block {} reg={} meta={} file={}", block, block.getRegistryName(), meta, fileName);
         }
      }
   }

   private static void registerBlockVariants() {
      for(int i = 0; i < BlockWebBase.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.SRPWeb.get(), i, "web_" + BlockWebBase.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockGore.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.goreSim.get(), i, "gore_sim_" + BlockGore.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockGore.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.gorePri.get(), i, "gore_pri_" + BlockGore.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockGore.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.goreAda.get(), i, "gore_ada_" + BlockGore.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockGore.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.gorePur.get(), i, "gore_pur_" + BlockGore.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockGore.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.goreFer.get(), i, "gore_fer_" + BlockGore.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockGore.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.goreMar.get(), i, "gore_mar_" + BlockGore.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockEvolutionLure.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.evolutionLure.get(), i, "lure_" + BlockEvolutionLure.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockInfestedBush.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.InfestedBush.get(), i, "infestedbush_" + BlockInfestedBush.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteCanister.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteCanister.get(), i, "canister_" + BlockParasiteCanister.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteRubble.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteRubble.get(), i, "rubble_" + BlockParasiteRubble.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteStain.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteStain.get(), i, "stain_" + BlockParasiteStain.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteTrunk.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteTrunk.get(), i, "trunk_" + BlockParasiteTrunk.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasitePlank.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasitePlank.get(), i, "plank_" + BlockParasitePlank.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteBush.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteBush.get(), i, "parasitebush_" + BlockParasiteBush.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteSapling.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteSapling.get(), i, "sapling_" + BlockParasiteSapling.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteRubbleDense.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteRubbleDense.get(), i, "rubbledense_" + BlockParasiteRubbleDense.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockInfestedOre.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.InfestedOre.get(), i, "infestedore_" + BlockInfestedOre.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockParasiteLoot.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteLoot.get(), i, "loot_" + BlockParasiteLoot.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockSlabRubble.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteRubbleSlabHalf.get(), i, "slab_" + BlockSlabRubble.EnumType.values()[i].getSerializedName());
      }

      for(int i = 0; i < BlockSlabStain.EnumType.values().length; ++i) {
         registerItemModel(SRPBlocks.ParasiteStainSlabHalf.get(), i, "slab_" + BlockSlabStain.EnumType.values()[i].getSerializedName());
      }

      registerItemModel(SRPBlocks.BloodyIce.get(), 0, "bloodyice");
   }

   public static void RegisterCustomMashesAndStates() {
      ModelLoader.setCustomMeshDefinition(Item.byBlock(SRPBlocks.DeadBlood.get()), new ItemMeshDefinition() {
         public ModelResourceLocation func_178113_a(ItemStack stack) {
            return new ModelResourceLocation("srparasites:deadblood", "fluid");
         }
      });
      ModelLoader.setCustomStateMapper(SRPBlocks.DeadBlood.get(), new StateMapperBase() {
         protected ModelResourceLocation func_178132_a(BlockState state) {
            return new ModelResourceLocation("srparasites:deadblood", "fluid");
         }
      });
   }

   @EventBusSubscriber(
      modid = "srparasites",
      value = {Dist.CLIENT}
   )
   public static final class SRPClientParticles {
      public static TextureAtlasSprite INFESTED_LEAF_SPRITE;
      public static final TextureAtlasSprite[] INFESTED_LEAF = new TextureAtlasSprite[4];

      @SubscribeEvent
      public static void onTextureStitch(TextureStitchEvent.Pre e) {
         TextureMap map = e.getMap();
         INFESTED_LEAF_SPRITE = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves"));
         INFESTED_LEAF[0] = INFESTED_LEAF_SPRITE;
         INFESTED_LEAF[1] = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves2"));
         INFESTED_LEAF[2] = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves3"));
         INFESTED_LEAF[3] = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves4"));
      }

      public static TextureAtlasSprite randomInfestedLeaf(Random rand) {
         return INFESTED_LEAF[rand.nextInt(INFESTED_LEAF.length)];
      }
   }
}
