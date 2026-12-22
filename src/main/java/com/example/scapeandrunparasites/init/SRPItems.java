package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.item.ItemAdvancementIcon;
import com.example.scapeandrunparasites.item.ItemAlveolarFluid;
import com.example.scapeandrunparasites.item.ItemAlveoli;
import com.example.scapeandrunparasites.item.ItemBaseNoTooltip;
import com.example.scapeandrunparasites.item.ItemBeholderPearl;
import com.example.scapeandrunparasites.item.ItemBookOfVengeance;
import com.example.scapeandrunparasites.item.ItemBough;
import com.example.scapeandrunparasites.item.ItemClockDevelopment;
import com.example.scapeandrunparasites.item.ItemDeadBlood;
import com.example.scapeandrunparasites.item.ItemDiscRecord;
import com.example.scapeandrunparasites.item.ItemDislodgementReport;
import com.example.scapeandrunparasites.item.ItemFalseApple;
import com.example.scapeandrunparasites.item.ItemFishlin;
import com.example.scapeandrunparasites.item.ItemFogBottle;
import com.example.scapeandrunparasites.item.ItemGreekFire;
import com.example.scapeandrunparasites.item.hijacked.ItemHijackedIronAxe;
import com.example.scapeandrunparasites.item.hijacked.ItemHijackedIronHoe;
import com.example.scapeandrunparasites.item.hijacked.ItemHijackedIronPickaxe;
import com.example.scapeandrunparasites.item.hijacked.ItemHijackedIronShovel;
import com.example.scapeandrunparasites.item.hijacked.ItemHijackedIronSword;
import com.example.scapeandrunparasites.item.ItemInfestedBonemeal;
import com.example.scapeandrunparasites.item.ItemMobilityArmor;
import com.example.scapeandrunparasites.item.ItemPhaseReport;
import com.example.scapeandrunparasites.item.ItemSRPFieldGuide;
import com.example.scapeandrunparasites.item.ItemShrimp;
import com.example.scapeandrunparasites.item.ItemTheSignCharm;
import com.example.scapeandrunparasites.item.ItemThornshadeBerry;
import com.example.scapeandrunparasites.item.ItemThornshadeDecanter;
import com.example.scapeandrunparasites.item.ItemVectorMapReport;
import com.example.scapeandrunparasites.item.ItemVenkrolBoots;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.item.ItemBase;
import com.example.scapeandrunparasites.item.ItemLure;
import com.example.scapeandrunparasites.item.ItemMobSpawner;
import com.example.scapeandrunparasites.item.ItemCompass;
import com.example.scapeandrunparasites.item.ItemThrowable;
import com.example.scapeandrunparasites.item.tool.WeaponMeleeAxe;
import com.example.scapeandrunparasites.item.tool.WeaponMeleeCleaver;
import com.example.scapeandrunparasites.item.tool.WeaponMeleeLance;
import com.example.scapeandrunparasites.item.tool.WeaponMeleeMaul;
import com.example.scapeandrunparasites.item.tool.WeaponMeleeScythe;
import com.example.scapeandrunparasites.item.tool.WeaponMeleeSword;
import com.example.scapeandrunparasites.item.tool.WeaponToolArmorBase;
import com.example.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import com.example.scapeandrunparasites.item.tool.WeaponToolRangeBase;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.function.Supplier;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.block.BlockEvolutionLure;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockItemUseContext;

public class SRPItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SRPMain.MOD_ID);

    // --- Custom 1.16.5 Tool Tier & Armor Materials (Replaces 1.12.2 EnumHelper) ---
    public static final IItemTier MATERIAL_LIVING = new IItemTier() {
        @Override
        public int getUses() {
            return SRPConfig.weapon_living_durability;
        }

        @Override
        public float getSpeed() {
            return 1.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 1.0F;
        }

        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public int getEnchantmentValue() {
            return 1;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }
    };

    public static final IArmorMaterial ARMOR_LIVING = new SRPArmorMaterial(
            "livings",
            () -> SRPConfig.livingDura,
            () -> new int[]{SRPConfig.livingBoots, SRPConfig.livingLegs, SRPConfig.livingChest, SRPConfig.livingHelm},
            1,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> SRPConfig.livingToughness
    );

    public static final IArmorMaterial ARMOR_SENTIENT = new SRPArmorMaterial(
            "sentients",
            () -> SRPConfig.sentienDura,
            () -> new int[]{SRPConfig.sentientBoots, SRPConfig.sentientLegs, SRPConfig.sentientChest, SRPConfig.sentientHelm},
            1,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> SRPConfig.sentientToughness
    );

    // --- Drops & General Items ---
    public static final RegistryObject<Item> acanra_drop = ITEMS.register("ada_summoner_drop", () -> new ItemBase("ada_summoner_drop", 16, (byte) 1));
    public static final RegistryObject<Item> aemana_drop = ITEMS.register("ada_yelloweye_drop", () -> new ItemBase("ada_yelloweye_drop", 16, (byte) 2));
    public static final RegistryObject<Item> ahull_drop = ITEMS.register("ada_manducater_drop", () -> new ItemBase("ada_manducater_drop", 16, (byte) 3));
    public static final RegistryObject<Item> anogla_drop = ITEMS.register("ada_reeker_drop", () -> new ItemBase("ada_reeker_drop", 16, (byte) 4));
    public static final RegistryObject<Item> ashyco_drop = ITEMS.register("ada_longarms_drop", () -> new ItemBase("ada_longarms_drop", 16, (byte) 5));
    public static final RegistryObject<Item> abano_drop = ITEMS.register("ada_bolster_drop", () -> new ItemBase("ada_bolster_drop", 16, (byte) 20));
    public static final RegistryObject<Item> aranrac_drop = ITEMS.register("ada_arachnida_drop", () -> new ItemBase("ada_arachnida_drop", 16, (byte) 21));
    public static final RegistryObject<Item> alum_drop = ITEMS.register("ada_devourer_drop", () -> new ItemBase("ada_devourer_drop", 16, (byte) 22));
    public static final RegistryObject<Item> infected_drop = ITEMS.register("assimilated_flesh", () -> new ItemBase("assimilated_flesh", 16, (byte) 6));
    public static final RegistryObject<Item> venkrol_drop = ITEMS.register("beckon_drop", () -> new ItemBase("beckon_drop", 16, (byte) 23));
    public static final RegistryObject<Item> dod_drop = ITEMS.register("dispatcher_drop", () -> new ItemBase("dispatcher_drop", 16, (byte) 24));

    public static final RegistryObject<Item> itembase = ITEMS.register("itemtab", () -> new ItemBase("itemtab", 1, (byte) 7));
    public static final RegistryObject<Item> itemAssimilate = ITEMS.register("itemassimilate", () -> new ItemBase("itemassimilate", 1, (byte) 28));
    public static final RegistryObject<Item> itemEvolve = ITEMS.register("itemevolve", () -> new ItemBase("itemevolve", 1, (byte) 25));
    public static final RegistryObject<Item> itemDevolve = ITEMS.register("itemdevolve", () -> new ItemBase("itemdevolve", 1, (byte) 26));
    public static final RegistryObject<Item> itemVariant = ITEMS.register("itemvariant", () -> new ItemBase("itemvariant", 1, (byte) 27));
    public static final RegistryObject<Item> itemthrow = ITEMS.register("itemthrow", () -> new ItemThrowable("itemthrow", 16));
    public static final RegistryObject<Item> biomeCompass = ITEMS.register("nodecompass", () -> new ItemCompass("nodecompass", 1));

    public static final RegistryObject<Item> tendrons = ITEMS.register("dried_tendons", () -> new ItemBase("dried_tendons", 1, (byte) 8));
    public static final RegistryObject<Item> infblade = ITEMS.register("infectious_blade_fragment", () -> new ItemBase("infectious_blade_fragment", 1, (byte) 9));
    public static final RegistryObject<Item> livingcore = ITEMS.register("living_core", () -> new ItemBase("living_core", 1, (byte) 10));
    public static final RegistryObject<Item> vileshell = ITEMS.register("vile_shell", () -> new ItemBase("vile_shell", 1, (byte) 11));
    public static final RegistryObject<Item> hardbone = ITEMS.register("hardened_bone_handle", () -> new ItemBase("hardened_bone_handle", 1, (byte) 12));
    public static final RegistryObject<Item> bone = ITEMS.register("bone", () -> new ItemBase("bone", 1, (byte) 13));

    // --- Lure Components & Flattened Evolution Lure Stages ---
    public static final RegistryObject<Item> itemlurecomponent1 = ITEMS.register("lurecomponent1", () -> new ItemLure("lurecomponent1", 16, (byte) 1));
    public static final RegistryObject<Item> itemlurecomponent2 = ITEMS.register("lurecomponent2", () -> new ItemLure("lurecomponent2", 16, (byte) 2));
    public static final RegistryObject<Item> itemlurecomponent3 = ITEMS.register("lurecomponent3", () -> new ItemLure("lurecomponent3", 16, (byte) 3));
    public static final RegistryObject<Item> itemlurecomponent4 = ITEMS.register("lurecomponent4", () -> new ItemLure("lurecomponent4", 16, (byte) 4));
    public static final RegistryObject<Item> itemlurecomponent5 = ITEMS.register("lurecomponent5", () -> new ItemLure("lurecomponent5", 16, (byte) 5));
    public static final RegistryObject<Item> itemlurecomponent6 = ITEMS.register("lurecomponent6", () -> new ItemLure("lurecomponent6", 16, (byte) 6));

    public static final RegistryObject<Item> evolutionlure_one = registerLureItem("evolutionlure_one", BlockEvolutionLure.EnumType.ONE);
    public static final RegistryObject<Item> evolutionlure_two = registerLureItem("evolutionlure_two", BlockEvolutionLure.EnumType.TWO);
    public static final RegistryObject<Item> evolutionlure_three = registerLureItem("evolutionlure_three", BlockEvolutionLure.EnumType.THREE);
    public static final RegistryObject<Item> evolutionlure_four = registerLureItem("evolutionlure_four", BlockEvolutionLure.EnumType.FOUR);
    public static final RegistryObject<Item> evolutionlure_five = registerLureItem("evolutionlure_five", BlockEvolutionLure.EnumType.FIVE);
    public static final RegistryObject<Item> evolutionlure_six = registerLureItem("evolutionlure_six", BlockEvolutionLure.EnumType.SIX);
    public static final RegistryObject<Item> evolutionlure_seven = registerLureItem("evolutionlure_seven", BlockEvolutionLure.EnumType.SEVEN);
    public static final RegistryObject<Item> evolutionlure_eight = registerLureItem("evolutionlure_eight", BlockEvolutionLure.EnumType.EIGHT);
    public static final RegistryObject<Item> evolutionlure_nine = registerLureItem("evolutionlure_nine", BlockEvolutionLure.EnumType.NINE);
    public static final RegistryObject<Item> evolutionlure_ten = registerLureItem("evolutionlure_ten", BlockEvolutionLure.EnumType.TEN);

    // --- Mob Spawners ---
    public static final RegistryObject<Item> itemmobspawner_dorpa = registerSpawner("dorpa");
    public static final RegistryObject<Item> itemmobspawner_infsquid = registerSpawner("infsquid");
    public static final RegistryObject<Item> itemmobspawner_infbear = registerSpawner("infbear");
    public static final RegistryObject<Item> itemmobspawner_infhuman = registerSpawner("infhuman");
    public static final RegistryObject<Item> itemmobspawner_infhumanhead = registerSpawner("infhumanhead");
    public static final RegistryObject<Item> itemmobspawner_infenderman = registerSpawner("infenderman");
    public static final RegistryObject<Item> itemmobspawner_infendermanhead = registerSpawner("infendermanhead");
    public static final RegistryObject<Item> itemmobspawner_infcow = registerSpawner("infcow");
    public static final RegistryObject<Item> itemmobspawner_infcowhead = registerSpawner("infcowhead");
    public static final RegistryObject<Item> itemmobspawner_infsheep = registerSpawner("infsheep");
    public static final RegistryObject<Item> itemmobspawner_infsheephead = registerSpawner("infsheephead");
    public static final RegistryObject<Item> itemmobspawner_infwolf = registerSpawner("infwolf");
    public static final RegistryObject<Item> itemmobspawner_infwolfhead = registerSpawner("infwolfhead");
    public static final RegistryObject<Item> itemmobspawner_infpig = registerSpawner("infpig");
    public static final RegistryObject<Item> itemmobspawner_infpighead = registerSpawner("infpighead");
    public static final RegistryObject<Item> itemmobspawner_infvillager = registerSpawner("infvillager");
    public static final RegistryObject<Item> itemmobspawner_infvillagerhead = registerSpawner("infvillagerhead");
    public static final RegistryObject<Item> itemmobspawner_inhooS = registerSpawner("inhoos");
    public static final RegistryObject<Item> itemmobspawner_inhooM = registerSpawner("inhoom");
    public static final RegistryObject<Item> itemmobspawner_infhorse = registerSpawner("infhorse");
    public static final RegistryObject<Item> itemmobspawner_infhorsehead = registerSpawner("infhorsehead");
    public static final RegistryObject<Item> itemmobspawner_infplayer = registerSpawner("infplayer");
    public static final RegistryObject<Item> itemmobspawner_infplayerhead = registerSpawner("infplayerhead");
    public static final RegistryObject<Item> itemmobspawner_infdragone = registerSpawner("infdragone");
    public static final RegistryObject<Item> itemmobspawner_infdragonehead = registerSpawner("infdragonehead");
    public static final RegistryObject<Item> itemmobspawner_ferbear = registerSpawner("ferbear");
    public static final RegistryObject<Item> itemmobspawner_ferhuman = registerSpawner("ferhuman");
    public static final RegistryObject<Item> itemmobspawner_fercow = registerSpawner("fercow");
    public static final RegistryObject<Item> itemmobspawner_ferenderman = registerSpawner("ferenderman");
    public static final RegistryObject<Item> itemmobspawner_ferhorse = registerSpawner("ferhorse");
    public static final RegistryObject<Item> itemmobspawner_ferpig = registerSpawner("ferpig");
    public static final RegistryObject<Item> itemmobspawner_fersheep = registerSpawner("fersheep");
    public static final RegistryObject<Item> itemmobspawner_fervillager = registerSpawner("fervillager");
    public static final RegistryObject<Item> itemmobspawner_ferwolf = registerSpawner("ferwolf");
    public static final RegistryObject<Item> itemmobspawner_higolem = registerSpawner("higolem");
    public static final RegistryObject<Item> itemmobspawner_hiblaze = registerSpawner("hiblaze");
    public static final RegistryObject<Item> itemmobspawner_hiskeleton = registerSpawner("hiskeleton");
    public static final RegistryObject<Item> itemmobspawner_host = registerSpawner("host");
    public static final RegistryObject<Item> itemmobspawner_hostii = registerSpawner("hostii");
    public static final RegistryObject<Item> itemmobspawner_heed = registerSpawner("heed");
    public static final RegistryObject<Item> itemmobspawner_cruxa = registerSpawner("cruxa");
    public static final RegistryObject<Item> itemmobspawner_mes = registerSpawner("mes");
    public static final RegistryObject<Item> itemmobspawner_lesh = registerSpawner("lesh");
    public static final RegistryObject<Item> itemmobspawner_shyco = registerSpawner("shyco");
    public static final RegistryObject<Item> itemmobspawner_canra = registerSpawner("canra");
    public static final RegistryObject<Item> itemmobspawner_nogla = registerSpawner("nogla");
    public static final RegistryObject<Item> itemmobspawner_hull = registerSpawner("hull");
    public static final RegistryObject<Item> itemmobspawner_emana = registerSpawner("emana");
    public static final RegistryObject<Item> itemmobspawner_bano = registerSpawner("bano");
    public static final RegistryObject<Item> itemmobspawner_wymo = registerSpawner("wymo");
    public static final RegistryObject<Item> itemmobspawner_iki = registerSpawner("iki");
    public static final RegistryObject<Item> itemmobspawner_ranrac = registerSpawner("ranrac");
    public static final RegistryObject<Item> itemmobspawner_lum = registerSpawner("lum");
    public static final RegistryObject<Item> itemmobspawner_shycoadapted = registerSpawner("shycoadapted");
    public static final RegistryObject<Item> itemmobspawner_canraadapted = registerSpawner("canraadapted");
    public static final RegistryObject<Item> itemmobspawner_noglaadapted = registerSpawner("noglaadapted");
    public static final RegistryObject<Item> itemmobspawner_hulladapted = registerSpawner("hulladapted");
    public static final RegistryObject<Item> itemmobspawner_emanaadapted = registerSpawner("emanaadapted");
    public static final RegistryObject<Item> itemmobspawner_banoadapted = registerSpawner("banoadapted");
    public static final RegistryObject<Item> itemmobspawner_ranracadapted = registerSpawner("ranracadapted");
    public static final RegistryObject<Item> itemmobspawner_lodo = registerSpawner("lodo");
    public static final RegistryObject<Item> itemmobspawner_mudo = registerSpawner("mudo");
    public static final RegistryObject<Item> itemmobspawner_nuuh = registerSpawner("nuuh");
    public static final RegistryObject<Item> itemmobspawner_ata = registerSpawner("ata");
    public static final RegistryObject<Item> itemmobspawner_rathol = registerSpawner("rathol");
    public static final RegistryObject<Item> itemmobspawner_gothol = registerSpawner("gothol");
    public static final RegistryObject<Item> itemmobspawner_buthol = registerSpawner("buthol");
    public static final RegistryObject<Item> itemmobspawner_venkrol = registerSpawner("venkrol");
    public static final RegistryObject<Item> itemmobspawner_venkrolsii = registerSpawner("venkrolsii");
    public static final RegistryObject<Item> itemmobspawner_venkrolsiii = registerSpawner("venkrolsiii");
    public static final RegistryObject<Item> itemmobspawner_venkrolsiv = registerSpawner("venkrolsiv");
    public static final RegistryObject<Item> itemmobspawner_tonro = registerSpawner("tonro");
    public static final RegistryObject<Item> itemmobspawner_unvo = registerSpawner("unvo");
    public static final RegistryObject<Item> itemmobspawner_nak = registerSpawner("nak");
    public static final RegistryObject<Item> itemmobspawner_dod = registerSpawner("dod");
    public static final RegistryObject<Item> itemmobspawner_dodsii = registerSpawner("dodsii");
    public static final RegistryObject<Item> itemmobspawner_dodsiii = registerSpawner("dodsiii");
    public static final RegistryObject<Item> itemmobspawner_dodsiv = registerSpawner("dodsiv");
    public static final RegistryObject<Item> itemmobspawner_alafha = registerSpawner("alafha");
    public static final RegistryObject<Item> itemmobspawner_ganro = registerSpawner("ganro");
    public static final RegistryObject<Item> itemmobspawner_omboo = registerSpawner("omboo");
    public static final RegistryObject<Item> itemmobspawner_esor = registerSpawner("esor");
    public static final RegistryObject<Item> itemmobspawner_orch = registerSpawner("orch");
    public static final RegistryObject<Item> itemmobspawner_flog = registerSpawner("flog");
    public static final RegistryObject<Item> itemmobspawner_jinjo = registerSpawner("jinjo");
    public static final RegistryObject<Item> itemmobspawner_anged = registerSpawner("anged");
    public static final RegistryObject<Item> itemmobspawner_pheon = registerSpawner("pheon");
    public static final RegistryObject<Item> itemmobspawner_vesta = registerSpawner("vesta");
    public static final RegistryObject<Item> itemmobspawner_lencia = registerSpawner("lencia");
    public static final RegistryObject<Item> itemmobspawner_elvia = registerSpawner("elvia");
    public static final RegistryObject<Item> itemmobspawner_oronco = registerSpawner("oronco");
    public static final RegistryObject<Item> itemmobspawner_terla = registerSpawner("terla");
    public static final RegistryObject<Item> itemmobspawner_pod = registerSpawner("pod");
    // --- Weapons ---
    public static final RegistryObject<Item> weapon_scythe = ITEMS.register("weapon_scythe",
            () -> new WeaponMeleeScythe(MATERIAL_LIVING, "scythe", -3.1D, SRPConfig.weapon_scythe_range, (float) (SRPConfig.weapon_scythe_damage - 1), false, (byte) 1));
    public static final RegistryObject<Item> weapon_scytheSentient = ITEMS.register("weapon_scythe_sentient",
            () -> new WeaponMeleeScythe(MATERIAL_LIVING, "scythe_sentient", -3.3D, SRPConfig.weapon_scythe_S_range, (float) (SRPConfig.weapon_scythe_S_damage - 1), true, (byte) 2));
    public static final RegistryObject<Item> weapon_axe = ITEMS.register("weapon_axe",
            () -> new WeaponMeleeAxe(MATERIAL_LIVING, "axe", -3.1D, SRPConfig.weapon_axe_range, (float) (SRPConfig.weapon_axe_damage - 1), false, (byte) 3));
    public static final RegistryObject<Item> weapon_axeSentient = ITEMS.register("weapon_axe_sentient",
            () -> new WeaponMeleeAxe(MATERIAL_LIVING, "axe_sentient", -3.3D, SRPConfig.weapon_axe_S_range, (float) (SRPConfig.weapon_axe_S_damage - 1), true, (byte) 4));
    public static final RegistryObject<Item> weapon_sword = ITEMS.register("weapon_sword",
            () -> new WeaponMeleeSword(MATERIAL_LIVING, "sword", -3.1D, SRPConfig.weapon_sword_range, (float) (SRPConfig.weapon_sword_damage - 1), false, (byte) 5));
    public static final RegistryObject<Item> weapon_swordSentient = ITEMS.register("weapon_sword_sentient",
            () -> new WeaponMeleeSword(MATERIAL_LIVING, "sword_sentient", -3.3D, SRPConfig.weapon_sword_S_range, (float) (SRPConfig.weapon_sword_S_damage - 1), true, (byte) 6));
    public static final RegistryObject<Item> weapon_cleaver = ITEMS.register("weapon_cleaver",
            () -> new WeaponMeleeCleaver(MATERIAL_LIVING, "cleaver", -3.1D, SRPConfig.weapon_cleaver_range, (float) (SRPConfig.weapon_cleaver_damage - 1), false, (byte) 7));
    public static final RegistryObject<Item> weapon_cleaverSentient = ITEMS.register("weapon_cleaver_sentient",
            () -> new WeaponMeleeCleaver(MATERIAL_LIVING, "cleaver_sentient", -3.3D, SRPConfig.weapon_cleaver_S_range, (float) (SRPConfig.weapon_cleaver_S_damage - 1), true, (byte) 8));
    public static final RegistryObject<Item> weapon_maul = ITEMS.register("weapon_maul",
            () -> new WeaponMeleeMaul(MATERIAL_LIVING, "maul", -3.1D, SRPConfig.weapon_maul_range, (float) (SRPConfig.weapon_maul_damage - 1), false, (byte) 9));
    public static final RegistryObject<Item> weapon_maulSentient = ITEMS.register("weapon_maul_sentient",
            () -> new WeaponMeleeMaul(MATERIAL_LIVING, "maul_sentient", -3.3D, SRPConfig.weapon_maul_S_range, (float) (SRPConfig.weapon_maul_S_damage - 1), true, (byte) 10));
    public static final RegistryObject<Item> weapon_lance = ITEMS.register("weapon_lance",
            () -> new WeaponMeleeLance(MATERIAL_LIVING, "lance", -3.1D, SRPConfig.weapon_lance_range, (float) (SRPConfig.weapon_lance_damage - 1), false, (byte) 11));
    public static final RegistryObject<Item> weapon_lanceSentient = ITEMS.register("weapon_lance_sentient",
            () -> new WeaponMeleeLance(MATERIAL_LIVING, "lance_sentient", -3.3D, SRPConfig.weapon_lance_S_range, (float) (SRPConfig.weapon_lance_S_damage - 1), true, (byte) 12));
    public static final RegistryObject<Item> weapon_bow = ITEMS.register("weapon_bow",
            () -> new WeaponToolRangeBase("bow", SRPConfig.weapon_living_durability, SRPConfig.weapon_bow_bonus, SRPConfig.weapon_bow_damageCap, SRPConfig.weapon_bow_damage, false, (byte) 1));
    public static final RegistryObject<Item> weapon_bow_sentient = ITEMS.register("weapon_bow_sentient",
            () -> new WeaponToolRangeBase("bow_sentient", SRPConfig.weapon_living_durability, SRPConfig.weapon_bow_sentient_bonus, SRPConfig.weapon_bow_sentient_damageCap, SRPConfig.weapon_bow_sentient_damage, true, (byte) 2));
    // --- Armor ---
    public static final RegistryObject<Item> armor_helmet = ITEMS.register("armor_helm",
            () -> new WeaponToolArmorBase(ARMOR_LIVING, "helm", false, (byte) 1, EquipmentSlotType.HEAD));
    public static final RegistryObject<Item> armor_chest = ITEMS.register("armor_chest",
            () -> new WeaponToolArmorBase(ARMOR_LIVING, "chest", false, (byte) 2, EquipmentSlotType.CHEST));
    public static final RegistryObject<Item> armor_pants = ITEMS.register("armor_pants",
            () -> new WeaponToolArmorBase(ARMOR_LIVING, "pants", false, (byte) 3, EquipmentSlotType.LEGS));
    public static final RegistryObject<Item> armor_boots = ITEMS.register("armor_boots",
            () -> new WeaponToolArmorBase(ARMOR_LIVING, "boots", false, (byte) 4, EquipmentSlotType.FEET));
    public static final RegistryObject<Item> armor_helmetSentient = ITEMS.register("armor_helm_sentient",
            () -> new WeaponToolArmorBase(ARMOR_SENTIENT, "helm_sentient", true, (byte) 5, EquipmentSlotType.HEAD));
    public static final RegistryObject<Item> armor_chestSentient = ITEMS.register("armor_chest_sentient",
            () -> new WeaponToolArmorBase(ARMOR_SENTIENT, "chest_sentient", true, (byte) 6, EquipmentSlotType.CHEST));
    public static final RegistryObject<Item> armor_pantsSentient = ITEMS.register("armor_pants_sentient",
            () -> new WeaponToolArmorBase(ARMOR_SENTIENT, "pants_sentient", true, (byte) 7, EquipmentSlotType.LEGS));
    public static final RegistryObject<Item> armor_bootsSentient = ITEMS.register("armor_boots_sentient",
            () -> new WeaponToolArmorBase(ARMOR_SENTIENT, "boots_sentient", true, (byte) 8, EquipmentSlotType.FEET));
    private static RegistryObject registerSpawner(String mobName) {
        return ITEMS.register("itemmobspawner_" + mobName, () -> new ItemMobSpawner(mobName));
    }
    private static RegistryObject<Item> registerLureItem(String name, BlockEvolutionLure.EnumType variant) {
        return ITEMS.register(name, () -> new BlockItem(SRPBlocks.evolutionLure.get(),
                new Item.Properties().stacksTo(16).tab(SRPMain.SRP_CREATIVETAB)) {
            @Override
            protected BlockState getPlacementState(BlockItemUseContext context) {
                BlockState state = super.getPlacementState(context);
                return state != null ? state.setValue(BlockEvolutionLure.VARIANT, variant) : null;
            }
        });
    }
    @OnlyIn(Dist.CLIENT)
    public static void registerClientProperties() {
        ItemCompass.registerClientProperties();
        WeaponToolMeleeBase.registerVinniProperty(weapon_scythe.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_scytheSentient.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_axe.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_axeSentient.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_sword.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_swordSentient.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_cleaver.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_cleaverSentient.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_maul.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_maulSentient.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_lance.get());
        WeaponToolMeleeBase.registerVinniProperty(weapon_lanceSentient.get());
        WeaponToolRangeBase.registerClientProperties(weapon_bow.get());
        WeaponToolRangeBase.registerClientProperties(weapon_bow_sentient.get());
        WeaponToolArmorBase.registerVinniProperty(armor_helmet.get());
        WeaponToolArmorBase.registerVinniProperty(armor_chest.get());
        WeaponToolArmorBase.registerVinniProperty(armor_pants.get());
        WeaponToolArmorBase.registerVinniProperty(armor_boots.get());
        WeaponToolArmorBase.registerVinniProperty(armor_helmetSentient.get());
        WeaponToolArmorBase.registerVinniProperty(armor_chestSentient.get());
        WeaponToolArmorBase.registerVinniProperty(armor_pantsSentient.get());
        WeaponToolArmorBase.registerVinniProperty(armor_bootsSentient.get());
    }
    private static class SRPArmorMaterial implements IArmorMaterial {
        private static final int[] HEALTH_PER_SLOT = new int[]{13, 15, 16, 11};
        private final String baseName;
        private final java.util.function.IntSupplier durabilityMultiplier;
        private final java.util.function.Supplier<int[]> slotProtections;
        private final int enchantmentValue;
        private final SoundEvent sound;
        private final java.util.function.DoubleSupplier toughness;

        SRPArmorMaterial(String baseName,
                         java.util.function.IntSupplier durabilityMultiplier,
                         java.util.function.Supplier<int[]> slotProtections,
                         int enchantmentValue,
                         SoundEvent sound,
                         java.util.function.DoubleSupplier toughness) {
            this.baseName = baseName;
            this.durabilityMultiplier = durabilityMultiplier;
            this.slotProtections = slotProtections;
            this.enchantmentValue = enchantmentValue;
            this.sound = sound;
            this.toughness = toughness;
        }

        @Override
        public int getDurabilityForSlot(EquipmentSlotType slot) {
            return HEALTH_PER_SLOT[slot.getIndex()] * this.durabilityMultiplier.getAsInt();
        }

        @Override
        public int getDefenseForSlot(EquipmentSlotType slot) {
            return this.slotProtections.get()[slot.getIndex()];
        }

        @Override
        public int getEnchantmentValue() {
            return this.enchantmentValue;
        }

        @Override
        public SoundEvent getEquipSound() {
            return this.sound;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }

        @Override
        public String getName() {
            return SRPMain.MOD_ID + ":" + this.baseName + (SRPConfig.useVinniT ? "_v" : "");
        }

        @Override
        public float getToughness() {
            return (float) this.toughness.getAsDouble();
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    }

    // --- Added in SRP 1.10.9 ---
    public static final RegistryObject<Item> phase_report = ITEMS.register("phase_report", () -> new ItemPhaseReport("phase_report", 1, (byte)-1));
    public static final RegistryObject<Item> DARK_DAYS_ICON = ITEMS.register("dark_days_icon", () -> new ItemAdvancementIcon("dark_days_icon"));
    public static final RegistryObject<Item> ADAPTED_ICON = ITEMS.register("adapted_icon", () -> new ItemAdvancementIcon("adapted_icon"));
    public static final RegistryObject<Item> PRIMITIVE_ICON = ITEMS.register("primitive_icon", () -> new ItemAdvancementIcon("primitive_icon"));
    public static final RegistryObject<Item> CRUDE_ICON = ITEMS.register("crude_icon", () -> new ItemAdvancementIcon("crude_icon"));
    public static final RegistryObject<Item> PURE_ICON = ITEMS.register("pure_icon", () -> new ItemAdvancementIcon("pure_icon"));
    public static final RegistryObject<Item> HUNT_SEASON_ICON = ITEMS.register("hunt_season_icon", () -> new ItemAdvancementIcon("hunt_season_icon"));
    public static final RegistryObject<Item> GUERILLA_ICON = ITEMS.register("guerilla_icon", () -> new ItemAdvancementIcon("guerilla_icon"));
    public static final RegistryObject<Item> ECSTASY_ICON = ITEMS.register("ecstasy_icon", () -> new ItemAdvancementIcon("ecstasy_icon"));
    public static final RegistryObject<Item> ENEMY_OF_ENEMY_ICON = ITEMS.register("enemy_of_enemy_icon", () -> new ItemAdvancementIcon("enemy_of_enemy_icon"));
    public static final RegistryObject<Item> FOG_NULLIFIER_ICON = ITEMS.register("fog_nullifier_icon", () -> new ItemAdvancementIcon("fog_nullifier_icon"));
    public static final RegistryObject<Item> SELF_DESTRUCT_ICON = ITEMS.register("self_destruct_icon", () -> new ItemAdvancementIcon("self_destruct_icon"));
    public static final RegistryObject<Item> POTION_COLUMBUS_ICON = ITEMS.register("potion_columbus_icon", () -> new ItemAdvancementIcon("potion_columbus_icon"));
    public static final RegistryObject<Item> POTION_STOLAS_ICON = ITEMS.register("potion_stolas_icon", () -> new ItemAdvancementIcon("potion_stolas_icon"));
    public static final RegistryObject<Item> HELLFIRE_CHECMICAL_WARFARE_ICON = ITEMS.register("hellfire_chemical_warfare_icon", () -> new ItemAdvancementIcon("hellfire_chemical_warfare_icon"));
    public static final RegistryObject<Item> COSMIC_STRUCTUREAL_FAILURE_ICON = ITEMS.register("cosmic_structural_failure_icon", () -> new ItemAdvancementIcon("cosmic_structural_failure_icon"));
    public static final RegistryObject<Item> ROOTS_ICON = ITEMS.register("roots_icon", () -> new ItemAdvancementIcon("roots_icon"));
    public static final RegistryObject<Item> ALVEOLAR_FLUID = ITEMS.register("alveolar_fluid", () -> new ItemAlveolarFluid("alveolar_fluid"));
    public static final RegistryObject<Item> DEADBLOOD_FLUID = ITEMS.register("deadblood_fluid", () -> new ItemDeadBlood("deadblood_fluid"));
    public static final RegistryObject<Item> FOG_BOTTLE = ITEMS.register("fog_bottle", () -> new ItemFogBottle());
    public static final RegistryObject<Item> SRP_FIELD_GUIDE = ITEMS.register("srp_field_guide", () -> new ItemSRPFieldGuide());
    public static final RegistryObject<Item> THORNSHADE_DECANTER = ITEMS.register("thornshade_decanter", () -> new ItemThornshadeDecanter());
    public static final RegistryObject<Item> pearl = ITEMS.register("pearl", () -> new ItemBeholderPearl());
    public static final RegistryObject<Item> VENKROL_BOOTS = ITEMS.register("venkrol_boots", () -> new ItemVenkrolBoots("venkrol_boots"));
    public static final RegistryObject<Item> alveoligrowth = ITEMS.register("alveoligrowth", () -> new ItemAlveoli("alveoligrowth"));
    public static final RegistryObject<Item> infestedbonemeal = ITEMS.register("infested_bonemeal", () -> new ItemInfestedBonemeal("infested_bonemeal"));
    public static final RegistryObject<Item> BOUGH = ITEMS.register("bough", () -> new ItemBough("bough", 1, (byte)34));
    public static final RegistryObject<Item> GREEK_FIRE = ITEMS.register("greek_fire", () -> new ItemGreekFire("greek_fire", 16, (byte)31));
    public static final RegistryObject<Item> BLOODY_IRON_INGOT = ITEMS.register("bloody_iron_ingot", () -> new ItemBase("bloody_iron_ingot", 64, (byte)-1));
    public static final RegistryObject<Item> BLOODY_ROD = ITEMS.register("bloody_rod", () -> new ItemBase("bloody_rod", 64, (byte)-1));
    public static final RegistryObject<Item> BLOODY_BONE = ITEMS.register("bloody_bone", () -> new ItemBase("bloody_bone", 64, (byte)-1));
    public static final RegistryObject<Item> ada_vermin_drop = ITEMS.register("ada_vermin_drop", () -> new ItemBase("ada_vermin_drop", 64, (byte)-1));
    public static final RegistryObject<Item> ada_viscera_drop = ITEMS.register("ada_viscera_drop", () -> new ItemBase("ada_viscera_drop", 64, (byte)-1));
    public static final RegistryObject<Item> hijacked_drop = ITEMS.register("hijacked_drop", () -> new ItemBase("hijacked_drop", 64, (byte)-1));
    public static final RegistryObject<Item> hive_scrap = ITEMS.register("hive_scrap", () -> new ItemBase("hive_scrap", 64, (byte)-1));
    public static final RegistryObject<Item> itemLevelClock = ITEMS.register("levelclock", () -> new ItemClockDevelopment("levelclock", 1, (byte)-1));
    public static final RegistryObject<Item> DISLODGEMENT_REPORT = ITEMS.register("dislodgement_report", () -> new ItemDislodgementReport("dislodgement_report", 1, (byte)-1));
    public static final RegistryObject<Item> shrimp = ITEMS.register("shrimp", () -> new ItemShrimp("shrimp"));
    public static final RegistryObject<Item> hijacked_iron_sword = ITEMS.register("hijacked_iron_sword", () -> new ItemHijackedIronSword("hijacked_iron_sword", SRPToolMaterials.HIJACKED_IRON));
    public static final RegistryObject<Item> hijacked_iron_axe = ITEMS.register("hijacked_iron_axe", () -> new ItemHijackedIronAxe("hijacked_iron_axe", SRPToolMaterials.HIJACKED_IRON));
    public static final RegistryObject<Item> hijacked_iron_shovel = ITEMS.register("hijacked_iron_shovel", () -> new ItemHijackedIronShovel("hijacked_iron_shovel", SRPToolMaterials.HIJACKED_IRON));
    public static final RegistryObject<Item> hijacked_iron_hoe = ITEMS.register("hijacked_iron_hoe", () -> new ItemHijackedIronHoe("hijacked_iron_hoe", SRPToolMaterials.HIJACKED_IRON));
    public static final RegistryObject<Item> hijacked_iron_pickaxe = ITEMS.register("hijacked_iron_pickaxe", () -> new ItemHijackedIronPickaxe("hijacked_iron_pickaxe", SRPToolMaterials.HIJACKED_IRON));
    public static final RegistryObject<Item> modulebase = ITEMS.register("module_base", () -> new ItemBaseNoTooltip("module_base", 1, (byte)0));
    public static final RegistryObject<Item> tissuespike = ITEMS.register("tissue_spike", () -> new ItemBaseNoTooltip("tissue_spike", 1, (byte)0));
    public static final RegistryObject<Item> organsynth = ITEMS.register("organ_synth", () -> new ItemBaseNoTooltip("organ_synth", 1, (byte)0));
    public static final RegistryObject<Item> falseapple = ITEMS.register("false_apple", () -> new ItemFalseApple("false_apple"));
    public static final RegistryObject<Item> semiorganicingot = ITEMS.register("semiorganic_ingot", () -> new ItemBase("semiorganic_ingot", 64, (byte)14));
    public static final RegistryObject<Item> fishlin = ITEMS.register("fishlin", () -> new ItemFishlin("fishlin"));
    public static final RegistryObject<Item> itemThornshadeBerry = ITEMS.register("thornshade_berry", () -> new ItemThornshadeBerry());
    public static final RegistryObject<Item> signstatus = ITEMS.register("the_sign_charm", () -> new ItemTheSignCharm("the_sign_charm"));
    public static final RegistryObject<Item> bookofvengeance = ITEMS.register("book_of_vengeance", () -> new ItemBookOfVengeance());
    public static final RegistryObject<Item> itemlurecomponent7 = ITEMS.register("lurecomponent7", () -> new ItemLure("lurecomponent7", 16, (byte)7));
    public static final RegistryObject<Item> itemlurecomponent8 = ITEMS.register("lurecomponent8", () -> new ItemLure("lurecomponent8", 16, (byte)8));
    public static final RegistryObject<Item> itemlurecomponent9 = ITEMS.register("lurecomponent9", () -> new ItemLure("lurecomponent9", 16, (byte)9));
    public static final RegistryObject<Item> itemlurecomponent10 = ITEMS.register("lurecomponent10", () -> new ItemLure("lurecomponent10", 16, (byte)10));
    public static final RegistryObject<Item> itemmobspawner_quac = ITEMS.register("itemmobspawner_quac", () -> new ItemMobSpawner("quac"));
    public static final RegistryObject<Item> itemmobspawner_leer = ITEMS.register("itemmobspawner_leer", () -> new ItemMobSpawner("leer"));
    public static final RegistryObject<Item> itemmobspawner_specow = ITEMS.register("itemmobspawner_marcow", () -> new ItemMobSpawner("marcow"));
    public static final RegistryObject<Item> itemmobspawner_speenderman = ITEMS.register("itemmobspawner_marenderman", () -> new ItemMobSpawner("marenderman"));
    public static final RegistryObject<Item> itemmobspawner_spevillager = ITEMS.register("itemmobspawner_marvillager", () -> new ItemMobSpawner("marvillager"));
    public static final RegistryObject<Item> itemmobspawner_spehuman = ITEMS.register("itemmobspawner_marhuman", () -> new ItemMobSpawner("marhuman"));
    public static final RegistryObject<Item> itemmobspawner_spesheep = ITEMS.register("itemmobspawner_marsheep", () -> new ItemMobSpawner("marsheep"));
    public static final RegistryObject<Item> itemmobspawner_spebear = ITEMS.register("itemmobspawner_marbear", () -> new ItemMobSpawner("marbear"));
    public static final RegistryObject<Item> itemmobspawner_done = ITEMS.register("itemmobspawner_done", () -> new ItemMobSpawner("done"));
    public static final RegistryObject<Item> itemmobspawner_cruxb = ITEMS.register("itemmobspawner_cruxb", () -> new ItemMobSpawner("cruxb"));
    public static final RegistryObject<Item> itemmobspawner_abofaces = ITEMS.register("itemmobspawner_abobodies", () -> new ItemMobSpawner("abobodies"));
    public static final RegistryObject<Item> itemmobspawner_abohead = ITEMS.register("itemmobspawner_abohead", () -> new ItemMobSpawner("abohead"));
    public static final RegistryObject<Item> itemmobspawner_gim = ITEMS.register("itemmobspawner_gim", () -> new ItemMobSpawner("gim"));
    public static final RegistryObject<Item> itemmobspawner_zaa = ITEMS.register("itemmobspawner_zaa", () -> new ItemMobSpawner("zaa"));
    public static final RegistryObject<Item> itemmobspawner_wymoadapted = ITEMS.register("itemmobspawner_wymoadapted", () -> new ItemMobSpawner("wymoadapted"));
    public static final RegistryObject<Item> itemmobspawner_ikiadapted = ITEMS.register("itemmobspawner_ikiadapted", () -> new ItemMobSpawner("ikiadapted"));
    public static final RegistryObject<Item> itemmobspawner_lumadapted = ITEMS.register("itemmobspawner_lumadapted", () -> new ItemMobSpawner("lumadapted"));
    public static final RegistryObject<Item> itemmobspawner_gimadapted = ITEMS.register("itemmobspawner_gimadapted", () -> new ItemMobSpawner("gimadapted"));
    public static final RegistryObject<Item> itemmobspawner_zaaadapted = ITEMS.register("itemmobspawner_zaaadapted", () -> new ItemMobSpawner("zaaadapted"));
    public static final RegistryObject<Item> itemmobspawner_leem = ITEMS.register("itemmobspawner_leem", () -> new ItemMobSpawner("leem"));
    public static final RegistryObject<Item> itemmobspawner_leemsii = ITEMS.register("itemmobspawner_leemsii", () -> new ItemMobSpawner("leemsii"));
    public static final RegistryObject<Item> itemmobspawner_leemsiii = ITEMS.register("itemmobspawner_leemsiii", () -> new ItemMobSpawner("leemsiii"));
    public static final RegistryObject<Item> itemmobspawner_leemsiv = ITEMS.register("itemmobspawner_leemsiv", () -> new ItemMobSpawner("leemsiv"));
    public static final RegistryObject<Item> itemmobspawner_heblu = ITEMS.register("itemmobspawner_heblu", () -> new ItemMobSpawner("heblu"));
    public static final RegistryObject<Item> itemmobspawner_kirin = ITEMS.register("itemmobspawner_kirin", () -> new ItemMobSpawner("kirin"));
    public static final RegistryObject<Item> mobility_armor_helmet = ITEMS.register("mobility_armor_helmet", () -> new ItemMobilityArmor("mobility_armor_helmet", ARMOR_MOBILITY, EquipmentSlotType.HEAD));
    public static final RegistryObject<Item> mobility_armor_chestpiece = ITEMS.register("mobility_armor_chestpiece", () -> new ItemMobilityArmor("mobility_armor_chestpiece", ARMOR_MOBILITY, EquipmentSlotType.CHEST));
    public static final RegistryObject<Item> mobility_armor_leggings = ITEMS.register("mobility_armor_leggings", () -> new ItemMobilityArmor("mobility_armor_leggings", ARMOR_MOBILITY, EquipmentSlotType.LEGS));
    public static final RegistryObject<Item> mobility_armor_boots = ITEMS.register("mobility_armor_boots", () -> new ItemMobilityArmor("mobility_armor_boots", ARMOR_MOBILITY, EquipmentSlotType.FEET));
    public static final RegistryObject<Item> disc3 = ITEMS.register("discthree", () -> new ItemDiscRecord("discthree", 1, (byte)3, SRPSounds.DISC3.get()));
    public static final RegistryObject<Item> VECTOR_MAP = ITEMS.register("vector_map", () -> new ItemVectorMapReport("vector_map"));
}