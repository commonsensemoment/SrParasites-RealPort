package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBase extends Item {
    protected byte version;

    public ItemBase(String name, int maxStack, byte id) {
        super(new Item.Properties()
                .stacksTo(maxStack)
                .tab(SRPMain.SRP_CREATIVETAB));
        this.version = id;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        tooltip.add(new TranslationTextComponent("tootip.srparasites.item." + this.version)
                .withStyle(TextFormatting.WHITE));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (this == SRPItems.itemAssimilate.get()) {
            target.getPersistentData().putInt("srpcothimmunity", 3);
            ParasiteEventEntity.convertEntity(target, target.getPersistentData(), true, SRPConfigSystems.COTHVictimParasite);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
