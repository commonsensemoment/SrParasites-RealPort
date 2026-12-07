package com.example.scapeandrunparasites.item.tool;

import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WeaponMeleeLance extends WeaponToolMeleeBase {
    public WeaponMeleeLance(IItemTier tier, String name, double attackSpeed, float range, float attackDamage, boolean fear, byte id) {
        super(tier, name, attackSpeed, range, attackDamage, fear, id);
    }

    @Override
    @Nullable
    public Item getNext() {
        return this == SRPItems.weapon_lance.get() ? SRPItems.weapon_lanceSentient.get() : null;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean flag = super.hurtEnemy(stack, target, attacker);
        if (flag) {
            double chance = this.calling ? 0.25D : 0.1D;
            int amp = this.calling ? 1 : 0;
            if (attacker.getRandom().nextDouble() < chance) {
                SRPPotions.applyStackPotion(SRPPotions.DLER_E.get(), target, 200, amp);
            }
        }
        return flag;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + this.idTool).withStyle(TextFormatting.YELLOW));
        tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + (this.idTool * 10)).withStyle(TextFormatting.RED));
        if (this.calling && SRPConfigSystems.useScent) {
            tooltip.add(new TranslationTextComponent("tootip.srparasites.weaponm." + (this.idTool * 100)).withStyle(TextFormatting.BLACK));
        }
    }
}
