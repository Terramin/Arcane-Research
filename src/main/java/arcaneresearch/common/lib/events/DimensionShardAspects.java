package arcaneresearch.common.lib.events;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.ArcaneresearchApi;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import arcaneresearch.common.items.resources.DimensionShards;

/** Ported from KamiFeature.aspects(): scan aspects for the dimensional shards. */
public final class DimensionShardAspects {
    private DimensionShardAspects() {
    }

    public static void registerAspects() {
        Item nether = DimensionShards.netherShard();
        Item ender = DimensionShards.enderShard();
        if (nether != null) {
            ArcaneresearchApi.registerObjectTag(new ItemStack(nether), new AspectList()
                    .add(Aspect.CRYSTAL, 1).add(Aspect.MAGIC, 1)
                    .add(Aspect.FIRE, 2).add(Aspect.ENTROPY, 2));
        }
        if (ender != null) {
            ArcaneresearchApi.registerObjectTag(new ItemStack(ender), new AspectList()
                    .add(Aspect.CRYSTAL, 1).add(Aspect.MAGIC, 1)
                    .add(Aspect.ELDRITCH, 2).add(Aspect.MOTION, 2));
        }
    }
}
