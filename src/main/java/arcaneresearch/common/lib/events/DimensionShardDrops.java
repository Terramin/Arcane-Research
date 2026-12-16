package arcaneresearch.common.lib.events;

import arcaneresearch.Arcaneresearch;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.common.items.resources.DimensionShards;

 
@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class DimensionShardDrops {
    public static final double ENDER_CHANCE = 1.0 / 32.0;
    public static final double NETHER_CHANCE = 1.0 / 16.0;

    private DimensionShardDrops() {
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !(event.getSource().getEntity() instanceof Player)) {
            return;
        }

        ResourceKey<Level> dimension = entity.level().dimension();
        RandomSource random = entity.getRandom();
        if (entity instanceof Enderman && dimension == Level.END && random.nextDouble() <= ENDER_CHANCE) {
            addDrop(entity, event, DimensionShards.enderShard());
        }
        if (entity instanceof ZombifiedPiglin && dimension == Level.NETHER && random.nextDouble() <= NETHER_CHANCE) {
            addDrop(entity, event, DimensionShards.netherShard());
        }
    }

    private static void addDrop(LivingEntity entity, LivingDropsEvent event, Item item) {
        if (item == null) {
            return;
        }
        ItemEntity drop = new ItemEntity(entity.level(), entity.getX(), entity.getY() + 0.5D,
                entity.getZ(), new ItemStack(item));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }
}
