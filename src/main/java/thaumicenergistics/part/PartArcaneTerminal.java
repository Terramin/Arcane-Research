package thaumicenergistics.part;

// EN: Arcane crafting terminal part: opens the matrix menu.
// RU: Часть арканого терминала крафта: открывает меню матрицы.
// EN: TODO(PART-VIS-03): screen overlay is the static RV6 texture set; no dynamic aspect rendering on the part.
// RU: TODO(PART-VIS-03): оверлей экрана — статический набор текстур RV6; динамического аспекта на части нет.

import appeng.api.parts.IPartItem;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import thaumicenergistics.container.crafting.ContainerArcaneTerminal;
import thaumicenergistics.init.ThEMenus;

public final class PartArcaneTerminal extends PartBase {
    public PartArcaneTerminal(IPartItem<?> partItem) {
        super(partItem);
        getMainNode().setIdlePowerUsage(0.5);
    }

    @Override
    protected String getModelPrefix() {
        // EN: Arcane terminal uses its own base/on/off JSONs plus the shared AE2 status overlay.
        // RU: Арканый терминал использует свои JSON base/on/off и общий индикатор AE2.
        return "part/arcane_terminal";
    }

    @Override
    public boolean onPartActivate(Player player, InteractionHand hand, Vec3 pos) {
        if (player instanceof ServerPlayer serverPlayer && getBlockEntity() != null) {
            NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("container.thaumicenergistics.arcane_terminal");
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                    return new ContainerArcaneTerminal(ThEMenus.ARCANE_TERMINAL.get(), id, inventory,
                            getBlockEntity(), getBlockEntity().getBlockPos(), getSide(), p);
                }
            }, buf -> {
                buf.writeBlockPos(getBlockEntity().getBlockPos());
                buf.writeEnum(getSide() == null ? Direction.NORTH : getSide());
            });
        }
        return true;
    }
}
