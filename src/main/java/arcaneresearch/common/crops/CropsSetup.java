package arcaneresearch.common.crops;

import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.init.ModItems;
import net.minecraft.world.item.ItemStack;

/** Aspect tags for the infused crop chain. */
public final class CropsSetup {
    private CropsSetup() {
    }

    public static void registerAspects() {
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.INFUSED_SEEDS.get()),
                new AspectList().add(Aspect.PLANT, 4).add(Aspect.LIFE, 2));
        ArcaneresearchApi.registerObjectTag(new ItemStack(ModItems.INFUSED_GRAIN.get()),
                new AspectList().add(Aspect.PLANT, 2).add(Aspect.LIFE, 1));
        ArcaneresearchApi.registerObjectTag(new ItemStack(arcaneresearch.init.ModBlocks.INFUSED_FARMLAND.get()),
                new AspectList().add(Aspect.EARTH, 4).add(Aspect.PLANT, 2));
    }
}
