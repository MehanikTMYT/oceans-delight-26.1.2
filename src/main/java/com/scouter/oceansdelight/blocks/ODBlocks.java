package com.scouter.oceansdelight.blocks;

import com.scouter.oceansdelight.OceansDelight;
import com.scouter.oceansdelight.items.ODItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ODBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OceansDelight.MODID);

    // PORT(26.1): BlockBehaviour.Properties.id must be set before the Block constructor runs
    // (effectiveDrops/effectiveDescriptionId require it), and only registerBlock(...) does that -
    // the plain register(Supplier) overload leaves the id null and NPEs. Hence the Function form:
    // it receives Properties with the id already applied.
    public static final DeferredBlock<Block> GUARDIAN_SOUP = BLOCKS.registerBlock(
            "guardian_soup",
            properties -> new GuardianSoupBlock(properties, ODItems.BOWL_OF_GUARDIAN_SOUP, true),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                    .strength(0.5F, 6.0F)
                    .noOcclusion()
                    .sound(SoundType.LANTERN));
}
