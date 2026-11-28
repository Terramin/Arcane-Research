package thaumicenergistics.part;

// EN: Common logic for essentia buses: expose a neighbouring IAspectContainer to AE2 and support upgrades.
// RU: Общая логика шин эссенции: открывать соседний IAspectContainer для AE2 и поддерживать апгрейды.
// EN: TODO(PART-07): terminal-like parts still use PartBase; only buses are upgradeable here.
// RU: TODO(PART-07): терминалы по-прежнему используют PartBase; здесь апгрейды только у шин.
// EN: TODO(PART-05B): filter GUI (ghost slots) is not ported — filter persists in NBT only.
// RU: TODO(PART-05B): GUI фильтра (ghost-слоты) не портирован — фильтр сохраняется только в NBT.

import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.api.storage.IStorageMounts;
import appeng.api.storage.IStorageProvider;
import appeng.api.storage.MEStorage;
import appeng.core.definitions.AEItems;
import appeng.parts.PartModel;
import appeng.parts.automation.UpgradeablePart;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.IAspectContainer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import thaumicenergistics.container.part.ContainerEssentiaBus;
import thaumicenergistics.init.ThEMenus;
import thaumicenergistics.integration.appeng.grid.EssentiaContainerAdapter;
import thaumicenergistics.util.EssentiaFilter;

public abstract class PartEssentiaBusBase extends UpgradeablePart implements IStorageProvider, IGridTickable {
    private final EssentiaFilter filter = new EssentiaFilter();
    private IAspectContainer lastContainer;

    protected PartEssentiaBusBase(IPartItem<?> partItem) {
        super(partItem);
        getMainNode()
                .addService(IStorageProvider.class, this)
                .addService(IGridTickable.class, this);
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        // EN: TODO(PART-02): tune collision boxes per bus type.
        // RU: TODO(PART-02): подстроить боксы коллизии под каждый тип шины.
        bch.addBox(2, 2, 2, 14, 14, 14);
    }

    protected String getModelPath() {
        return "part/essentia_import_bus/base";
    }

    @Override
    public IPartModel getStaticModels() {
        // EN: TODO(PART-09): add on/off/has_channel visual states from the original part models.
        // RU: TODO(PART-09): добавить состояния on/off/has_channel из оригинальных моделей.
        return new PartModel(ResourceLocation.fromNamespaceAndPath(
                thaumicenergistics.ThaumicEnergistics.MOD_ID, getModelPath()));
    }

    protected IAspectContainer getConnectedContainer() {
        if (getBlockEntity() == null || getLevel() == null || getSide() == null) {
            return null;
        }
        BlockEntity neighbour = ArcaneresearchApiHelper.getConnectableTile(
                getLevel(),
                getBlockEntity().getBlockPos().relative(getSide()),
                getSide().getOpposite());
        // EN: TODO(AR-08): verify Direction convention of ArcaneresearchApiHelper.getConnectableTile.
        // RU: TODO(AR-08): проверить соглашение по Direction в ArcaneresearchApiHelper.getConnectableTile.
        return neighbour instanceof IAspectContainer container ? container : null;
    }

    @Override
    public void mountInventories(IStorageMounts storageMounts) {
        IAspectContainer container = getConnectedContainer();
        lastContainer = container;
        if (container != null) {
            storageMounts.mount(new EssentiaContainerAdapter(container));
        }
    }

    protected MEStorage getMEStorage() {
        var node = getMainNode().getNode();
        if (node == null || node.getGrid() == null) {
            return null;
        }
        return node.getGrid().getStorageService().getInventory();
    }

    protected IActionSource getActionSource() {
        // EN: TODO(PART-10): use IActionSource.ofPlayer when a player configured the bus.
        // RU: TODO(PART-10): использовать IActionSource.ofPlayer, когда шину настраивал игрок.
        return IActionSource.ofMachine(this);
    }

    protected int getTransferAmount() {
        // EN: RV6 speed upgrades: 1/4/16/64/128 essentia per operation.
        // RU: Апгрейды скорости RV6: 1/4/16/64/128 эссенции за операцию.
        return switch (getInstalledUpgrades(AEItems.SPEED_CARD)) {
            case 0 -> 1;
            case 1 -> 4;
            case 2 -> 16;
            case 3 -> 64;
            default -> 128;
        };
    }

    protected boolean isAllowed(Aspect aspect) {
        return filter.isInFilter(aspect);
    }

    public EssentiaFilter getFilter() {
        return filter;
    }

    @Override
    public void writeToNBT(CompoundTag data) {
        super.writeToNBT(data);
        data.put("Filter", filter.toNBT());
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        super.readFromNBT(data);
        if (data.contains("Filter", CompoundTag.TAG_COMPOUND)) {
            filter.fromNBT(data.getCompound("Filter"));
        }
    }

    @Override
    public boolean onPartActivate(Player player, InteractionHand hand, Vec3 pos) {
        if (player instanceof ServerPlayer serverPlayer && getBlockEntity() != null) {
            NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("container.thaumicenergistics.essentia_bus");
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                    return new ContainerEssentiaBus(ThEMenus.ESSENTIA_BUS.get(), id, inventory,
                            getBlockEntity().getBlockPos(), getSide(), PartEssentiaBusBase.this);
                }
            }, buf -> {
                buf.writeBlockPos(getBlockEntity().getBlockPos());
                buf.writeEnum(getSide() == null ? Direction.NORTH : getSide());
            });
        }
        return true;
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(5, 20, false, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        IAspectContainer current = getConnectedContainer();
        if (current != lastContainer) {
            // EN: TODO(AE2-33): refresh the grid's storage cache when the neighbour changes.
            // RU: TODO(AE2-33): обновлять кэш хранилища сетки при смене соседнего контейнера.
            IStorageProvider.requestUpdate(getMainNode());
        }
        return TickRateModulation.SAME;
    }
}
