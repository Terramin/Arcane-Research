package arcaneresearch.common.lib.events;

import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.init.ModBlocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

/** Aspect assignments for ancient stone and crusted stone blocks. */
public final class StoneBlockAspects {
    private StoneBlockAspects() {
    }

    public static void registerAspects() {
        // Ancient stone family (ruin/eldritch masonry)
        register(ModBlocks.ANCIENT_STONE, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.ELDRITCH, 1));
        register(ModBlocks.ANCIENT_STONE_TILE, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.ELDRITCH, 1).add(Aspect.ORDER, 1));
        register(ModBlocks.ANCIENT_STONE_ROCK, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.ELDRITCH, 2));
        register(ModBlocks.ANCIENT_STONE_GLYPHED, new AspectList()
                .add(Aspect.EARTH, 2).add(Aspect.ELDRITCH, 2).add(Aspect.MIND, 2).add(Aspect.LIGHT, 1));
        register(ModBlocks.ANCIENT_STONE_DOORWAY, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.ELDRITCH, 2).add(Aspect.MECHANISM, 1).add(Aspect.TRAP, 1));
        register(ModBlocks.ANCIENT_STONE_STAIRS, new AspectList()
                .add(Aspect.EARTH, 2).add(Aspect.ELDRITCH, 1));
        register(ModBlocks.ANCIENT_STONE_SLAB, new AspectList()
                .add(Aspect.EARTH, 1).add(Aspect.ELDRITCH, 1));
        register(ModBlocks.ANCIENT_PILLAR, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.ELDRITCH, 1).add(Aspect.ORDER, 1));
        register(ModBlocks.PEDESTAL_ANCIENT, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.ELDRITCH, 2).add(Aspect.CRAFT, 1));

        // Crusted stone (taint-encrusted stone)
        register(ModBlocks.CRUSTED_STONE, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.FLUX, 1));
        register(ModBlocks.GLOWING_CRUSTED_STONE, new AspectList()
                .add(Aspect.EARTH, 3).add(Aspect.FLUX, 1).add(Aspect.LIGHT, 2));
    }

    private static void register(RegistryObject<Block> block, AspectList aspects) {
        if (block == null || !block.isPresent()) return;
        ArcaneresearchApi.registerObjectTag(new ItemStack(block.get()), aspects);
    }
}
