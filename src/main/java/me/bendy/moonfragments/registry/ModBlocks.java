package me.bendy.moonfragments.registry;

import me.bendy.moonfragments.MoonFragments;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MoonFragments.MODID);

    /**
     * Storage block for nine fragments. Same properties as the vanilla block of iron, except that it glows:
     * light level 15 here, and a full-bright model.
     */
    public static final DeferredBlock<Block> MOON_FRAGMENT_BLOCK = BLOCKS.registerSimpleBlock("moon_fragment_block",
            p -> p.mapColor(MapColor.ICE)
                    .lightLevel(state -> 15)
                    .instrument(NoteBlockInstrument.IRON_XYLOPHONE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.IRON));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private ModBlocks() {
    }
}
