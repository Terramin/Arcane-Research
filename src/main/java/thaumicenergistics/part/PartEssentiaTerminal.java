package thaumicenergistics.part;

// EN: Essentia terminal part. Implements ITerminalHost so AE2 can treat it as a terminal host.
// RU: Часть терминала эссенции. Реализует ITerminalHost, чтобы AE2 считал его терминалом.
// EN: TODO(PART-06): the GUI is a stub — ME list, fill/empty actions and watcher sync come in phase 5.
// RU: TODO(PART-06): GUI пока заглушка — список ME, действия fill/empty и watcher появятся в фазе 5.
// EN: TODO(PART-06B): add IConfigurableObject settings (sort/view style) via appeng.api.config.Setting.
// RU: TODO(PART-06B): добавить настройки через appeng.api.config.Setting (сортировка/стиль).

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
        // EN: TODO(PART-06C): add a IStorageWatcherNode service for live updates.
        // RU: TODO(PART-06C): добавить сервис IStorageWatcherNode для живых обновлений.
    }

    private void markForSave() {
        // EN: TODO(PART-06D): mark the host for save and sync the config to clients.
        // RU: TODO(PART-06D): пометить хост на сохранение и синхронизировать настройки клиентам.
        if (getHost() != null) {
            getHost().markForSave();
        }
    }

    @Override
    public MEStorage getInventory() {
        // EN: TODO(PART-06E): wrap the grid inventory so only essentia keys are visible.
        // RU: TODO(PART-06E): обернуть инвентарь сетки, чтобы видны были только ключи эссенции.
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
        // EN: TODO(PART-06F): reopen the terminal menu when returning from a submenu.
        // RU: TODO(PART-06F): переоткрывать меню терминала при возврате из подменю.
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
