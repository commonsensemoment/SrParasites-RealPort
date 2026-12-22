package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.potion.EffectDodSmokeTrail;
import com.example.scapeandrunparasites.potion.PotionDistortedEnlightenment;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.potion.SRPEffectBase;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.Potion;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class SRPPotions {
    public static final DeferredRegister<Effect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.POTIONS, SRPMain.MOD_ID);

    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(ForgeRegistries.POTION_TYPES, SRPMain.MOD_ID);

    // --- Status Effects (1.12.2 Potion -> 1.16.5 Effect) ---
    public static final RegistryObject<Effect> COTH_E = EFFECTS.register("coth",
            () -> new SRPEffectBase("coth", EffectType.HARMFUL, 894258));
    public static final RegistryObject<Effect> FEAR_E = EFFECTS.register("fear",
            () -> new SRPEffectBase("fear", EffectType.HARMFUL, 894257));
    public static final RegistryObject<Effect> RES_E = EFFECTS.register("antimall",
            () -> new SRPEffectBase("antimall", EffectType.HARMFUL, 894257));
    public static final RegistryObject<Effect> BLEED_E = EFFECTS.register("bleed",
            () -> new SRPEffectBase("bleed", EffectType.HARMFUL, 894257));
    public static final RegistryObject<Effect> CORRO_E = EFFECTS.register("corrosive",
            () -> new SRPEffectBase("corrosive", EffectType.HARMFUL, 894257));
    public static final RegistryObject<Effect> VIRA_E = EFFECTS.register("viral",
            () -> new SRPEffectBase("viral", EffectType.HARMFUL, 894257));
    public static final RegistryObject<Effect> RAGE_E = EFFECTS.register("rage",
            () -> new SRPEffectBase("rage", EffectType.BENEFICIAL, 894257)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, "91AEAA56-376B-4498-935B-2F7F68070635",
                            SRPConfigSystems.rageSpeed, AttributeModifier.Operation.MULTIPLY_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9",
                            SRPConfigSystems.rageDamage, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<Effect> EPEL_E = EFFECTS.register("repel",
            () -> new SRPEffectBase("repel", EffectType.BENEFICIAL, 894257));
    public static final RegistryObject<Effect> SENS_E = EFFECTS.register("senses",
            () -> new SRPEffectBase("senses", EffectType.BENEFICIAL, 894257)
                    .addAttributeModifier(Attributes.FOLLOW_RANGE, "7107DE5E-7CE8-4030-940E-514C1F160890",
                            0.1D, AttributeModifier.Operation.MULTIPLY_TOTAL));
    public static final RegistryObject<Effect> PREY_E = EFFECTS.register("prey",
            () -> new SRPEffectBase("prey", EffectType.HARMFUL, 894257));
    public static final RegistryObject<Effect> DEBAR_E = EFFECTS.register("debar",
            () -> new SRPEffectBase("debar", EffectType.HARMFUL, 894258));
    public static final RegistryObject<Effect> DLER_E = EFFECTS.register("needler",
            () -> new SRPEffectBase("needler", EffectType.HARMFUL, 894258));
    public static final RegistryObject<Effect> FOSTER_E = EFFECTS.register("foster",
            () -> new SRPEffectBase("foster", EffectType.BENEFICIAL, 894258));
    public static final RegistryObject<Effect> LINK_E = EFFECTS.register("link",
            () -> new SRPEffectBase("link", EffectType.BENEFICIAL, 894258));
    public static final RegistryObject<Effect> PIVOT_E = EFFECTS.register("pivot",
            () -> new SRPEffectBase("pivot", EffectType.BENEFICIAL, 894258));

    // --- Potion Bottles / Arrows (1.12.2 PotionType -> 1.16.5 Potion) ---
    public static final RegistryObject<Potion> COTH_P = POTIONS.register("coth",
            () -> new Potion("srparasites:coth", new EffectInstance(COTH_E.get(), 2400)));
    public static final RegistryObject<Potion> FEAR_P = POTIONS.register("fear",
            () -> new Potion("srparasites:fear", new EffectInstance(FEAR_E.get(), 2400)));
    public static final RegistryObject<Potion> RES_P = POTIONS.register("res",
            () -> new Potion("srparasites:antimall", new EffectInstance(RES_E.get(), 2400)));
    public static final RegistryObject<Potion> CORRO_P = POTIONS.register("corro",
            () -> new Potion("srparasites:corrosive", new EffectInstance(CORRO_E.get(), 2400)));
    public static final RegistryObject<Potion> VIRA_P = POTIONS.register("vira",
            () -> new Potion("srparasites:viral", new EffectInstance(VIRA_E.get(), 2400)));
    public static final RegistryObject<Potion> RAGE_P = POTIONS.register("rage",
            () -> new Potion("srparasites:rage", new EffectInstance(RAGE_E.get(), 2400)));
    public static final RegistryObject<Potion> EPEL_P = POTIONS.register("repel",
            () -> new Potion("srparasites:repel", new EffectInstance(EPEL_E.get(), 2400)));
    public static final RegistryObject<Potion> SENS_P = POTIONS.register("senses",
            () -> new Potion("srparasites:senses", new EffectInstance(SENS_E.get(), 2400)));
    public static final RegistryObject<Potion> DEBAR_P = POTIONS.register("debar",
            () -> new Potion("srparasites:debar", new EffectInstance(DEBAR_E.get(), 2400)));
    public static final RegistryObject<Potion> FOSTER_P = POTIONS.register("foster",
            () -> new Potion("srparasites:foster", new EffectInstance(FOSTER_E.get(), 2400)));
    public static final RegistryObject<Potion> LINK_P = POTIONS.register("link",
            () -> new Potion("srparasites:link", new EffectInstance(LINK_E.get(), 2400)));
    public static final RegistryObject<Potion> PIVOT_P = POTIONS.register("pivot",
            () -> new Potion("srparasites:pivot", new EffectInstance(PIVOT_E.get(), 2400)));

    public static void applyStackPotion(Effect effect, LivingEntity in, int duration, int amp) {
        if (amp >= 0) {
            if (amp + 1 >= 256) return;
        } else if (amp - 1 <= -256) {
            return;
        }

        EffectInstance flag = in.getEffect(effect);
        if (flag == null) {
            in.addEffect(new EffectInstance(effect, duration, amp, false, false));
        } else {
            String name = effect.getRegistryName() != null ? effect.getRegistryName().toString() : "";
            for (String limitEntry : SRPConfig.stackablePotionsLimit) {
                String[] here = limitEntry.split(";");
                if (here[0].equals(name)) {
                    int lockAmp = Integer.parseInt(here[1]);
                    if (amp > lockAmp || flag.getAmplifier() + 1 > lockAmp) {
                        in.addEffect(new EffectInstance(effect, duration, lockAmp, false, false));
                        return;
                    }
                    break;
                }
            }

            if (flag.getAmplifier() < amp) {
                in.addEffect(new EffectInstance(effect, duration, amp, false, false));
                return;
            }

            int nextAmp = flag.getAmplifier() < 0 ? flag.getAmplifier() - 1 : flag.getAmplifier() + 1;
            int newDur = flag.getDuration();
            if (newDur + 40 <= duration) {
                newDur = duration;
            } else {
                newDur += 10;
            }

            in.addEffect(new EffectInstance(effect, newDur, nextAmp, false, false));
        }
    }

    public static boolean applySense(LivingEntity in, int duration, double rangeToCover, int withLimit) {
        if (in instanceof EntityPStationary) {
            return false;
        }

        if (rangeToCover >= (double) (withLimit * withLimit)) {
            return false;
        }

        ModifiableAttributeInstance followAttr = in.getAttribute(Attributes.FOLLOW_RANGE);
        if (followAttr == null) return false;

        double rangeB = followAttr.getBaseValue();
        if (rangeB * rangeB > rangeToCover) {
            return true;
        }

        int amp = 0;
        double bonus = rangeB * 0.1D;
        int count = 0;

        while (count <= 10) {
            if ((rangeB + bonus) * (rangeB + bonus) >= rangeToCover) {
                in.addEffect(new EffectInstance(SENS_E.get(), duration, amp, false, false));
                return true;
            }
            ++amp;
            bonus = rangeB * 0.1D * (double) amp;
            ++count;
        }

        return false;
    }

    // --- Added in SRP 1.10.9 ---
    public static final RegistryObject<Effect> DOD_SMOKE_TRAIL_E = EFFECTS.register("dod_smoke_trail",
            () -> new EffectDodSmokeTrail());
    public static final RegistryObject<Effect> THORNSHADE_THORNS_E = EFFECTS.register("thornshade_thorns",
            () -> new SRPEffectBase("thornshade_thorns", false, 4333438, 1, 0));
    public static final RegistryObject<Effect> DISTORTED_ENLIGHTENMENT_E = EFFECTS.register("distorted_enlightenment",
            () -> new PotionDistortedEnlightenment("distorted_enlightenment", true, 8970751, 0, 0));
}