package com.example.scapeandrunparasites.item.tool;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ForgeMod;

public class WeaponToolMeleeBase extends SwordItem implements IHaveReach {
    private final float addReach;
    private final float attackDamage;
    protected final double attackSpeed;
    protected final boolean calling;
    protected final byte idTool;
    protected static final UUID ATTACK_RANGE_MODIFIER = UUID.fromString("7f3b9a12-4c8e-4d1a-9b2e-1c5f8a3d6e90");

   public WeaponToolMeleeBase(Item.ToolMaterial material, String name, double attackspeed, float range, float attackD, boolean fear, byte id) {
      super(material);
      this.setRegistryName("weapon_" + name);
      this.stacksTo("srparasites.weapon_" + name);
      this;
      this.attackSpeed = attackspeed;
      this.addReach = range;
      this.attackDamage = attackD;
      this.calling = fear;
      this.idTool = id;
   }

    @Override
    public float getReach() {
        return this.addReach;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlotType equipmentSlot) {
        if (equipmentSlot == EquipmentSlotType.MAINHAND) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", this.attackDamage, AttributeModifier.Operation.ADDITION));
            builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", this.attackSpeed, AttributeModifier.Operation.ADDITION));
            builder.put(ForgeMod.REACH_DISTANCE.get(), new AttributeModifier(ATTACK_RANGE_MODIFIER, "Weapon reach modifier", this.addReach, AttributeModifier.Operation.ADDITION));
            return builder.build();
        }
        return super.getDefaultAttributeModifiers(equipmentSlot);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean flag = super.hurtEnemy(stack, target, attacker);
        if (flag && 0.0F >= target.getHealth()) {
            CompoundNBT compound = stack.getOrCreateTag();
            int prevKills = compound.getInt("srpkills");
            compound.putInt("srpkills", prevKills + (int) target.getMaxHealth());
        }
        return flag;
    }

    @Override
    public void inventoryTick(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        super.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
        if (!worldIn.isClientSide && entityIn instanceof LivingEntity) {
         if (this.calling && SRPConfigSystems.useScent && worldIn.random.nextInt(100) == 0 && entityIn.tickCount % 40 == 0 && SRPSaveData.get(worldIn).getDeveLevel() >= SRPConfigSystems.deveScentUse) {
                ((LivingEntity) entityIn).addEffect(new EffectInstance(SRPPotions.PREY_E.get(), 1200, 0, false, false));
            }

            if (entityIn.tickCount % 80 == 0) {
                CompoundNBT compound = stack.getTag();
                if (compound != null && this.getNext() != null) {
                    int key = compound.getInt("srpkills");
                    if (key > SRPConfig.weapon_livingSentient_HP_needed) {
                        compound.putInt("srpkills", 0);
                        stack.shrink(1);
                        ItemStack evolved = new ItemStack(this.getNext(), 1);
                        ItemEntity itemEntity = new ItemEntity(worldIn, entityIn.getX(), entityIn.getY(), entityIn.getZ(), evolved);
                        itemEntity.setDefaultPickUpDelay();
                        worldIn.addFreshEntity(itemEntity);

                        if (SRPConfig.thunderEnable) {
                            LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(worldIn);
                            if (bolt != null) {
                                bolt.moveTo(entityIn.getX(), entityIn.getY(), entityIn.getZ());
                                bolt.setVisualOnly(true);
                                worldIn.addFreshEntity(bolt);
                            }
                        }
                    }
                }
            }
        }
    }

    @Nullable
    public Item getNext() {
        return null;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        CompoundNBT compound = stack.getTag();
        if (compound != null) {
            tooltip.add(new StringTextComponent("---> " + compound.getInt("srpkills")).withStyle(TextFormatting.BLUE));
            tooltip.add(new StringTextComponent("  ").withStyle(TextFormatting.BLUE));
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerVinniProperty(Item item) {
        ItemModelsProperties.register(item, new ResourceLocation("vinni"),
                (stack, world, entity) -> SRPConfig.useVinniT ? 1.0F : 0.0F);
    }
}
