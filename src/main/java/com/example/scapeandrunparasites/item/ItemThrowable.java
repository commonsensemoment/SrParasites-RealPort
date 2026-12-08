package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.projectile.EntityThrowableAntiInfestedBlock;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemThrowable extends Item {
    public ItemThrowable(String name, int maxStack) {
        super(new Item.Properties()
                .stacksTo(maxStack)
                .tab(SRPMain.SRP_CREATIVETAB));
    }

    @Override
    public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);
        if (!playerIn.abilities.instabuild) {
            itemstack.shrink(1);
        }

        worldIn.playSound(null, playerIn.getX(), playerIn.getY(), playerIn.getZ(),
                SoundEvents.EGG_THROW, SoundCategory.PLAYERS,
                0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));

        if (!worldIn.isClientSide) {
            EntityThrowableAntiInfestedBlock projectile = new EntityThrowableAntiInfestedBlock(worldIn, playerIn);
            projectile.shootFromRotation(playerIn, playerIn.xRot, playerIn.yRot, 0.0F, 1.5F, 1.0F);
            worldIn.addFreshEntity(projectile);
            playerIn.getCooldowns().addCooldown(this, 20);
        }

        playerIn.awardStat(Stats.ITEM_USED.get(this));
        return ActionResult.sidedSuccess(itemstack, worldIn.isClientSide());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        tooltip.add(new TranslationTextComponent("tootip.srparasites.quench")
                .withStyle(TextFormatting.AQUA));
    }
}
