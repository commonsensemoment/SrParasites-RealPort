package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.network.SRPPacketMovingSound;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemDiscRecord extends ItemRecord {
   protected byte version;
   private final SoundEvent sound;

   public ItemDiscRecord(String name, int maxStack, byte id, SoundEvent soundIn) {
      super(name, soundIn);
      this.setRegistryName(name);
      this.stacksTo("srparasites." + name);
      this;
      this.sound = soundIn;
      this.field_77777_bU = maxStack;
      this.version = id;
   }

   public ActionResultType useOn(PlayerEntity player, World worldIn, BlockPos pos, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      BlockState iblockstate = worldIn.getBlockState(pos);
      if (iblockstate.getBlock() == Blocks.field_150421_aI && !(Boolean)iblockstate.getValue(BlockJukebox.field_176432_a)) {
         if (!worldIn.isClientSide) {
            SRPMain.network.sendToDimension(new SRPPacketMovingSound(104), SRPSaveData.getDimId(worldIn));
            ItemStack itemstack = player.getItemInHand(hand);
            ((BlockJukebox)Blocks.field_150421_aI).func_176431_a(worldIn, pos, iblockstate, itemstack);
            worldIn.levelEvent((PlayerEntity)null, 1010, pos, Item.func_150891_b(this));
            itemstack.shrink(1);
            player.awardStat(Stats.field_188092_Z);
         }

         return ActionResultType.SUCCESS;
      } else {
         return ActionResultType.PASS;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(this.func_150927_i());
   }
}
