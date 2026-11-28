package thaumicenergistics.part;

import appeng.api.config.Settings;
import appeng.api.config.SortOrder;
import appeng.api.config.ViewItems;
import appeng.api.networking.IStackWatcher;
import appeng.api.networking.storage.IStorageWatcherNode;
import appeng.api.parts.IPartItem;
import appeng.api.stacks.AEKey;
import appeng.api.storage.ITerminalHost;
import appeng.api.storage.MEStorage;
import appeng.api.util.IConfigManager;
import appeng.menu.ISubMenu;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraftforge.network.PacketDistributor;

import thaumicenergistics.container.part.EssentiaTerminalMenu;
import thaumicenergistics.init.ThEMenus;
import thaumicenergistics.integration.appeng.EssentiaOnlyStorage;
import thaumicenergistics.network.PacketHandler;
import thaumicenergistics.network.packets.PacketMEEssentiaUpdate;

/** EN: Essentia terminal part with filtered ME view and live storage updates. RU: Часть терминала эссенции. */
public final class PartEssentiaTerminal extends PartBase implements ITerminalHost, IStorageWatcherNode {
    private final IConfigManager configManager;
    private IStackWatcher watcher;

    public PartEssentiaTerminal(IPartItem<?> partItem) {
        super(partItem);
        getMainNode().setIdlePowerUsage(0.5).addService(IStorageWatcherNode.class, this);
        configManager = new appeng.util.ConfigManager(this::saveSettings);
        configManager.registerSetting(Settings.SORT_BY, SortOrder.NAME);
        configManager.registerSetting(Settings.VIEW_MODE, ViewItems.ALL);
    }

    private void saveSettings() {
        if (getHost() != null) {
            getHost().markForSave();
        }
    }

    @Override
    public void writeToNBT(CompoundTag data) {
        super.writeToNBT(data);
        configManager.writeToNBT(data);
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        super.readFromNBT(data);
        configManager.readFromNBT(data);
    }

    @Override
    public void updateWatcher(IStackWatcher newWatcher) {
        watcher = newWatcher;
        if (watcher != null) {
            watcher.setWatchAll(true);
        }
    }

    @Override
    public void onStackChange(AEKey what, long amount) {
        if (watcher == null || getLevel() == null || !(what instanceof thaumicenergistics.integration.appeng.AEEssentiaKey)) {
            return;
        }
        var node = getMainNode().getNode();
        if (node == null || node.getGrid() == null) return;
        appeng.api.stacks.KeyCounter counter = new appeng.api.stacks.KeyCounter();
        node.getGrid().getStorageService().getInventory().getAvailableStacks(counter);
        PacketHandler.CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(
                () -> getLevel().getChunkAt(getBlockEntity().getBlockPos())),
                new PacketMEEssentiaUpdate(counter));
    }

    @Override
    public MEStorage getInventory() {
        var node = getMainNode().getNode();
        if (node == null || node.getGrid() == null) return null;
        return new EssentiaOnlyStorage(node.getGrid().getStorageService().getInventory());
    }

    @Override
    public IConfigManager getConfigManager() {
        return configManager;
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        openMenu(player);
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getPartItem().asItem());
    }

    @Override
    public boolean onPartActivate(Player player, InteractionHand hand, Vec3 pos) {
        openMenu(player);
        return true;
    }

    private void openMenu(Player player) {
        if (player instanceof ServerPlayer serverPlayer && getBlockEntity() != null) {
            NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("container.thaumicenergistics.essentia");
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                    return new EssentiaTerminalMenu(ThEMenus.ESSENTIA_TERMINAL.get(), id, inventory,
                            getBlockEntity().getBlockPos(), getSide() == null ? Direction.NORTH : getSide());
                }
            }, buf -> {
                buf.writeBlockPos(getBlockEntity().getBlockPos());
                buf.writeEnum(getSide() == null ? Direction.NORTH : getSide());
            });
        }
    }
}
