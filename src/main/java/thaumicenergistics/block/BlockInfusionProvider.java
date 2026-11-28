package thaumicenergistics.block;

// EN: Infusion provider block: lets an altar draw essentia from the ME network.
// RU: Блок-провайдер инфузии: позволяет алтарю брать эссенцию из сети ME.
// EN: RV6 parity: shift+right-click prints the stored aspects and marks the tile dirty for a client refresh.
// RU: Паритет RV6: shift+ПКМ печатает хранимые аспекты и помечает tile для обновления клиенту.
// EN: TODO(BLK-INF-01): no aura/vis vertex effect is drawn (1.12 TC6 particle hook has no AR equivalent).
// RU: TODO(BLK-INF-01): эффект ауры/vis не рисуется (хук частиц TC6 1.12 не имеет аналога в AR).

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import thaumicenergistics.tile.TileInfusionProvider;

public final class BlockInfusionProvider extends BlockNetwork {
    public BlockInfusionProvider(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileInfusionProvider(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide || hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TileInfusionProvider provider)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            AspectList aspects = provider.getAspects();
            if (aspects.size() == 0) {
                player.sendSystemMessage(Component.translatable(
                        "chat.thaumicenergistics.infusion_provider.empty"));
            } else {
                player.sendSystemMessage(Component.translatable(
                        "chat.thaumicenergistics.infusion_provider.stored"));
                for (Aspect aspect : aspects.getAspects()) {
                    player.sendSystemMessage(Component.translatable(
                            "chat.thaumicenergistics.infusion_provider.entry",
                            aspect.getName(), aspects.getAmount(aspect)));
                }
            }
        }
        // EN: Equivalent of the old te.markDirty(): refresh the client aspect mirror.
        // RU: Эквивалент старого te.markDirty(): обновить клиентскую копию аспектов.
        provider.setChanged();
        level.sendBlockUpdated(pos, state, state, 3);
        return InteractionResult.SUCCESS;
    }
}
