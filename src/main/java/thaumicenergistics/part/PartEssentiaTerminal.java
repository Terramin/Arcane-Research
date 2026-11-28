package thaumicenergistics.part;

// EN: Essentia terminal part. Implements ITerminalHost so AE2 can treat it as a terminal host.
// RU: Часть терминала эссенции. Реализует ITerminalHost, чтобы AE2 считал его терминалом.

import appeng.api.networking.security.IActionHost;
import appeng.api.parts.IPartItem;
import appeng.api.storage.ITerminalHost;
import appeng.api.storage.MEStorage;
import appeng.api.storage.ISubMenuHost;
import appeng.api.util.IConfigManager;
import appeng.menu.ISubMenu;
import appeng.util.ConfigManager;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import thaumicenergistics.container.part.EssentiaTerminalMenu;
import thaumicenergistics.init.ThEMenus;

public final class PartEssentiaTerminal extends PartBase implements ITerminalHost {
    private final IConfigManager configManager = new ConfigManager(this::markForSave);

    public PartEssentiaTerminal(IPartItem<?> partItem) {
        super(partItem);
        getMainNode().setIdlePowerUsage(0.5);
    }

    private void markForSave() {
        if (getHost() != null) {
            getHost().markForSave();
        }
    }

    @Override
    public MEStorage getInventory() {
        var node = getMainNode().getNode();
        if (node == null || node.getGrid() == null) {
            return null;
        }
        return node.getGrid().getStorageService().getInventory();
    }

    @Override
    public IConfigManager getConfigManager() {
        return configManager;
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getPartItem().asItem());
    }

    @Override
    public boolean onPartActivate(Player player, InteractionHand hand, Vec3 pos) {
        if (player instanceof ServerPlayer serverPlayer && getBlockEntity() != null) {
            NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("container.thaumicenergistics.essentia");
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                    return new EssentiaTerminalMenu(ThEMenus.ESSENTIA_TERMINAL.get(), id, inventory,
                            getBlockEntity().getBlockPos(), getSide());
                }
            }, buf -> {
                buf.writeBlockPos(getBlockEntity().getBlockPos());
                buf.writeEnum(getSide() == null ? Direction.NORTH : getSide());
            });
        }
        return true;
    }
}
