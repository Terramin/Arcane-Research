package arcaneresearch.common.lib;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.common.entities.projectile.EntityAlumentum;












@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class BehaviorDispenseAlumetum implements DispenseBehavior {

    public static final Identifier ID =
            Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "alumentum");

    public static final ResourceKey<List<DispenseBehavior>> BEHAVIOR_KEY =
            ResourceKey.create(Registries.DISPENSE_BEHAVIOR, ID);

    public static final BehaviorDispenseAlumetum INSTANCE = new BehaviorDispenseAlumetum();





    public static final MapCodec<? extends DispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.DISPENSE_BEHAVIOR_TYPE, ID, () -> MAP_CODEC);
    }

    @Override
    public MapCodec<? extends DispenseBehavior> codec() {
        return MAP_CODEC;
    }

    @Override
    public DispenseResult execute(BlockSource source, ItemStack dispensed) {
        ServerLevel level = source.level();
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Position position = DispenserBlock.getDispensePosition(source);
        EntityAlumentum projectile =
                new EntityAlumentum(level, position.x(), position.y(), position.z());
        Projectile.spawnProjectileUsingShoot(projectile, level, dispensed,
                direction.getStepX(), direction.getStepY(), direction.getStepZ(), 1.1F, 6.0F);
        dispensed.shrink(1);
        return DispenseResult.success(dispensed);
    }
}
