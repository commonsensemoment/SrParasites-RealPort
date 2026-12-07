package com.example.scapeandrunparasites.item.tool;

import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class WeaponMeleeMaul extends WeaponToolMeleeBase {
    public WeaponMeleeMaul(IItemTier tier, String name, double attackSpeed, float range, float attackDamage, boolean fear, byte id) {
        super(tier, name, attackSpeed, range, attackDamage, fear, id);
    }

    @Override
    @Nullable
    public Item getNext() {
        return this == SRPItems.weapon_maul.get() ? SRPItems.weapon_maulSentient.get() : null;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean flag = super.hurtEnemy(stack, target, attacker);
        if (flag && attacker instanceof PlayerEntity && target.getHealth() <= 0.0F) {
            target.invulnerableTime = 0;
            int aoe = this.calling ? 13 : 6;
            int times = this.calling ? 5 : 2;
            PlayerEntity player = (PlayerEntity) attacker;

            AxisAlignedBB box = target.getBoundingBox().inflate(aoe);
            List<LivingEntity> mobList = target.level.getEntitiesOfClass(LivingEntity.class, box);
            CompoundNBT compound = stack.getOrCreateTag();

            for (LivingEntity mob : mobList) {
                if (mob != target && mob != player) {
                    for (int i = 0; i <= times; ++i) {
                        player.attack(mob);
                        if (mob.getHealth() <= 0.0F) {
                            compound.putInt("srpkills", compound.getInt("srpkills") + (int) target.getMaxHealth());
                        }
                    }
                }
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
