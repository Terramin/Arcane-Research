package thaumicenergistics.part;

// EN: Arcane crafting terminal part: opens the matrix menu.
// RU: Часть арканого терминала крафта: открывает меню матрицы.
// EN: TODO(PART-02): wire the ME item grid, vis drain and crystal handling in the container.
// RU: TODO(PART-02): подключить ME-сетку предметов, списание vis и кристаллов в контейнере.

import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.parts.PartModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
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
    public IPartModel getStaticModels() {
        return new PartModel(ResourceLocation.fromNamespaceAndPath(
                thaumicenergistics.ThaumicEnergistics.MOD_ID, "part/arcane_terminal/base"));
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
