package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import net.minecraft.block.IGrowable;
import net.minecraft.world.World;
import net.minecraftforge.event.world.SaplingGrowTreeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SRPEventHandlerTerrainGen {
    @SubscribeEvent
    public void allowTreeGrowthTick(SaplingGrowTreeEvent event) {
        if (event.getWorld() instanceof World) {
            World world = (World) event.getWorld();
            if (world.getBlockState(event.getPos()).getBlock() instanceof IGrowable) {
                if (world.getBlockState(event.getPos()).getBlock() != SRPBlocks.ParasiteSapling.get()) {
                    int heart = ParasiteEventWorld.canBiomeStillExist(world, event.getPos(), false);
                    switch (heart) {
                        case 1:
                            if (SRPConfigWorld.nodeCropStopNodeOne > world.random.nextDouble()) {
                                event.setResult(Result.DENY);
                            }
                            break;
                        case 2:
                            if (SRPConfigWorld.nodeCropStopNodeTwo > world.random.nextDouble()) {
                                event.setResult(Result.DENY);
                            }
                            break;
                        case 3:
                            if (SRPConfigWorld.nodeCropStopNodeThree > world.random.nextDouble()) {
                                event.setResult(Result.DENY);
                            }
                            break;
                    }
                }
            }
        }
    }
}

