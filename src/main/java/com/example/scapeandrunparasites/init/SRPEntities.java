package com.example.scapeandrunparasites.init;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class SRPEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, SRPMain.MOD_ID);

    // --- Inborn Parasites ---
    public static final RegistryObject<EntityType<EntityLodo>> BUGLIN = ENTITIES.register("buglin",
            () -> EntityType.Builder.of(EntityLodo::new, EntityClassification.MONSTER)
                    .sized(0.5F, 0.3F)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(SRPMain.MOD_ID, "buglin").toString()));

    public static final RegistryObject<EntityType<EntityMudo>> RUPTER = ENTITIES.register("rupter",
            () -> EntityType.Builder.of(EntityMudo::new, EntityClassification.MONSTER)
                    .sized(0.85F, 1.0F)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(SRPMain.MOD_ID, "rupter").toString()));

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(BUGLIN.get(), EntityLodo.createAttributes().build());
        event.put(RUPTER.get(), EntityMudo.createAttributes().build());
    }
}