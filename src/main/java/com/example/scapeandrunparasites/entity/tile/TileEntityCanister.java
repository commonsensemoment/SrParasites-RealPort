package com.example.scapeandrunparasites.entity.tile;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockParasiteCanister;
import com.example.scapeandrunparasites.block.BlockParasiteCanisterC;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.DoubleSidedInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.LockableLootTileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.Direction;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class TileEntityCanister extends LockableLootTileEntity implements ITickableTileEntity {
    private NonNullList<ItemStack> chestContents;
    public int numPlayersUsing;
    private int ticksSinceSync;

    public TileEntityCanister(TileEntityType<?> typeIn) {
        super(typeIn);
        this.chestContents = NonNullList.withSize(40, ItemStack.EMPTY);
    }

    public TileEntityCanister() {
        this(SRPBlocks.CANISTER_TILE.get());
    }

    @Override
    public int getContainerSize() {
        return 40;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemstack : this.chestContents) {
            if (!itemstack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected ITextComponent getDefaultName() {
        return new TranslationTextComponent("container.chest");
    }

    @Override
    public void load(BlockState state, CompoundNBT compound) {
        super.load(state, compound);
        this.chestContents = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(compound)) {
            ItemStackHelper.loadAllItems(compound, this.chestContents);
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT compound) {
        super.save(compound);
        if (!this.trySaveLootTable(compound)) {
            ItemStackHelper.saveAllItems(compound, this.chestContents);
        }
        return compound;
    }

    @Override
    public int getMaxStackSize() {
        return 100;
    }

    @Override
    public void tick() {
        if (this.level == null) {
            return;
        }
        int i = this.worldPosition.getX();
        int j = this.worldPosition.getY();
        int k = this.worldPosition.getZ();
        ++this.ticksSinceSync;

        if (!this.level.isClientSide && this.numPlayersUsing != 0 && (this.ticksSinceSync + i + j + k) % 200 == 0) {
            this.numPlayersUsing = 0;
            AxisAlignedBB scanBox = new AxisAlignedBB(
                    (double) ((float) i - 5.0F), (double) ((float) j - 5.0F), (double) ((float) k - 5.0F),
                    (double) ((float) (i + 1) + 5.0F), (double) ((float) (j + 1) + 5.0F), (double) ((float) (k + 1) + 5.0F));

            for (PlayerEntity entityplayer : this.level.getEntitiesOfClass(PlayerEntity.class, scanBox)) {
                if (entityplayer.containerMenu instanceof ChestContainer) {
                    IInventory iinventory = ((ChestContainer) entityplayer.containerMenu).getContainer();
                    if (iinventory == this || (iinventory instanceof DoubleSidedInventory && ((DoubleSidedInventory) iinventory).contains(this))) {
                        ++this.numPlayersUsing;
                    }
                }
            }
        }

        if (!this.level.isClientSide && this.ticksSinceSync % 20 == 0 && this.ticksSinceSync > 20 * SRPConfig.cystDelay) {
            int ccc = 0;

            for (int in = 0; this.getContainerSize() > in; ++in) {
                IItemHandler handler = this.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, (Direction) null).orElse(null);
                if (handler != null && handler.getStackInSlot(in).getItem() != Items.AIR) {
                    ItemStack stack = handler.getStackInSlot(in);
                    ResourceLocation regName = stack.getItem().getRegistryName();
                    if (regName != null && !ParasiteEventEntity.checkName(regName.toString(), SRPConfig.cystItemBlackList, false)) {
                        if (stack.isDamageableItem()) {
                            if (stack.hurt(5, this.level.random, (ServerPlayerEntity) null)) {
                                stack.shrink(1);
                                if (SRPConfigSystems.useEvolution) {
                                    SRPSaveData data = SRPSaveData.get(this.level);
                                    data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfig.cystConsumePoint, true, this.level, true);
                                }
                            }
                        } else {
                            stack.shrink(1);
                            if (SRPConfigSystems.useEvolution) {
                                SRPSaveData data = SRPSaveData.get(this.level);
                                data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfig.cystConsumePoint, true, this.level, true);
                            }
                        }

                        if (this.level.random.nextBoolean()) {
                            this.level.playSound((PlayerEntity) null, (double) this.worldPosition.getX(), (double) this.worldPosition.getY(), (double) this.worldPosition.getZ(), SRPSounds.CYST_EATING.get(), SoundCategory.HOSTILE, 0.25F, 1.0F);
                        }

                        SRPMain.NETWORK.send(net.minecraftforge.fml.network.PacketDistributor.ALL.noArg(), new SRPPacketParticle((double) this.worldPosition.getX() + 0.5D, (double) this.worldPosition.getY() + 0.7D, (double) this.worldPosition.getZ() + 0.5D, 0.5F, 0.5F, (byte) 2));
                        this.setChanged();
                        return;
                    }
                } else {
                    ++ccc;
                }
            }

            if (ccc == this.getContainerSize()) {
                if (this.level.getBlockState(this.worldPosition.below()).getBlock() != Blocks.AIR) {
                    this.level.setBlockAndUpdate(this.worldPosition, SRPBlocks.ParasiteCanister.get().defaultBlockState().setValue(BlockParasiteCanister.VARIANT, BlockParasiteCanister.EnumType.CYST));
                } else {
                    this.level.setBlockAndUpdate(this.worldPosition, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

   public void tick() {
      int i = this.worldPosition.getX();
      int j = this.worldPosition.getY();
      int k = this.worldPosition.getZ();
      ++this.ticksSinceSync;
      if (!this.level.isClientSide && this.numPlayersUsing != 0 && (this.ticksSinceSync + i + j + k) % 200 == 0) {
         this.numPlayersUsing = 0;

         for(PlayerEntity entityplayer : this.level.getEntitiesOfClass(PlayerEntity.class, new AxisAlignedBB((double)((float)i - 5.0F), (double)((float)j - 5.0F), (double)((float)k - 5.0F), (double)((float)(i + 1) + 5.0F), (double)((float)(j + 1) + 5.0F), (double)((float)(k + 1) + 5.0F)))) {
            if (entityplayer.containerMenu instanceof ChestContainer) {
               IInventory iinventory = ((ChestContainer)entityplayer.containerMenu).getContainer();
               if (iinventory == this || iinventory instanceof DoubleSidedInventory && ((DoubleSidedInventory)iinventory).contains(this)) {
                  ++this.numPlayersUsing;
               }
            }
         }
      }

      if (!this.level.isClientSide && this.ticksSinceSync % 20 == 0 && this.ticksSinceSync > 20 * SRPConfig.cystDelay) {
         int ccc = 0;

         for(int in = 0; in < this.getContainerSize(); ++in) {
            if (((IItemHandler)Objects.requireNonNull(this.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, (Direction)null))).getStackInSlot(in).getItem() != Items.AIR) {
               ItemStack stack = ((IItemHandler)Objects.requireNonNull(this.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, (Direction)null))).getStackInSlot(in);
               if (!ParasiteEventEntity.checkName(((ResourceLocation)Objects.requireNonNull(stack.getItem().getRegistryName())).toString(), SRPConfig.cystItemBlackList, false)) {
                  if (stack.isDamageableItem()) {
                     if (stack.hurt(5, this.level.random, (ServerPlayerEntity)null)) {
                        stack.shrink(1);
                        if (SRPConfigSystems.useEvolution) {
                           SRPSaveData data = SRPSaveData.get(this.level);
                           data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfig.cystConsumePoint, true, this.level, true, 43);
                        }
                     }
                  } else {
                     stack.shrink(1);
                     if (SRPConfigSystems.useEvolution) {
                        SRPSaveData data = SRPSaveData.get(this.level);
                        data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfig.cystConsumePoint, true, this.level, true, 44);
                     }
                  }

                  if (this.level.random.nextBoolean()) {
                     this.level.playSound((PlayerEntity)null, (double)this.worldPosition.getX(), (double)this.worldPosition.getY(), (double)this.worldPosition.getZ(), SRPSounds.CYST_EATING.get(), SoundCategory.HOSTILE, 0.25F, 1.0F);
                  }

                  SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle((double)this.worldPosition.getX() + (double)0.5F, (double)this.worldPosition.getY() + 0.7, (double)this.worldPosition.getZ() + (double)0.5F, 0.5F, 0.5F, (byte)2));
                  return;
               }
            } else {
               ++ccc;
            }
         }

         if (ccc == this.getContainerSize()) {
            if (this.level.getBlockState(this.worldPosition.below()).getBlock() != Blocks.AIR) {
               this.level.setBlock(this.worldPosition, SRPBlocks.ParasiteCanister.get().defaultBlockState().setValue(BlockParasiteCanister.VARIANT, BlockParasiteCanister.EnumType.CYST));
            } else {
               this.level.setBlock(this.worldPosition, Blocks.AIR.defaultBlockState());
            }
         }
      }

   }

    public boolean addStack(List<ItemStack> moblist2) {
        IItemHandler handler = this.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, (Direction) null).orElse(null);
        if (handler == null) {
            return false;
        }
        for (ItemStack mob : moblist2) {
            if (!mob.isEmpty()) {
                for (int in = 0; 26 >= in; ++in) {
                    ItemStack slot = handler.getStackInSlot(in);
                    if (ItemStack.isSame(slot, mob)) {
                        mob = handler.insertItem(in, mob, false);
                    } else if (slot.getItem() == Items.AIR) {
                        mob = handler.insertItem(in, mob, false);
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id == 1) {
            this.numPlayersUsing = type;
            return true;
        } else {
            return super.triggerEvent(id, type);
        }
    }

    @Override
    public void startOpen(PlayerEntity player) {
        if (!player.isSpectator() && this.level != null) {
            if (0 > this.numPlayersUsing) {
                this.numPlayersUsing = 0;
            }
            ++this.numPlayersUsing;
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.numPlayersUsing);
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    @Override
    public void stopOpen(PlayerEntity player) {
        if (!player.isSpectator() && this.level != null && this.getBlockState().getBlock() instanceof BlockParasiteCanisterC) {
            --this.numPlayersUsing;
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 1, this.numPlayersUsing);
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction facing) {
        return super.getCapability(capability, facing);
    }

    @Nullable
    public IItemHandler getSingleChestHandler() {
        return super.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, (Direction) null).orElse(null);
    }
    @Override
    protected Container createMenu(int id, PlayerInventory player) {
        return new ChestContainer(net.minecraft.inventory.container.ContainerType.GENERIC_9x4, id, player, this, 4);
    }
    @Override
    protected NonNullList getItems() {
        return this.chestContents;
    }
    @Override
    protected void setItems(NonNullList itemsIn) {
        this.chestContents = itemsIn;
    }
}