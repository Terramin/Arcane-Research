package thaumicenergistics.container.part;

// EN: Configurator menu for essentia buses: 9 aspect filter slots + upgrades + player inventory.
// RU: Меню настройки шин эссенции: 9 слотов фильтра аспектов, апгрейды и инвентарь игрока.

import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import arcaneresearch.api.ArcaneresearchApiHelper;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.common.items.resources.ItemCrystalEssence;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import thaumicenergistics.part.PartEssentiaBusBase;

public final class ContainerEssentiaBus extends AbstractContainerMenu {
    private final SimpleContainer filters = new SimpleContainer(9);
    private final PartEssentiaBusBase part;

    public ContainerEssentiaBus(MenuType<?> type, int id, Inventory playerInventory,
            BlockPos pos, Direction side, PartEssentiaBusBase part) {
        super(type, id);
        this.part = part;

        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(filters, i, 30 + (i % 3) * 18, 20 + (i / 3) * 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        if (part != null) {
            int i = 0;
            for (Aspect aspect : part.getFilter().getAspects().getAspects()) {
                if (i >= 9) break;
                filters.setItem(i++, ArcaneresearchApiHelper.makeCrystal(aspect));
            }
        }
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory != filters || part == null) {
            return;
        }
        var filter = part.getFilter();
        filter.clear();
        for (int i = 0; i < filters.getContainerSize(); i++) {
            ItemStack stack = filters.getItem(i);
            Aspect aspect = ItemCrystalEssence.getAspect(stack);
            if (aspect != null) {
                filter.getAspects().add(aspect, 1);
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = getSlot(index);
        if (slot == null || !slot.hasItem()) return stack;
        ItemStack held = slot.getItem();
        stack = held.copy();
        if (index < 9) {
            if (!moveItemStackTo(held, 9, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(held, 0, 9, false)) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, held);
        return stack;
    }

    public void setFilter(arcaneresearch.api.aspects.AspectList aspects) {
        if (part == null) return;
        for (int i = 0; i < filters.getContainerSize(); i++) {
            filters.setItem(i, ItemStack.EMPTY);
        }
        int i = 0;
        for (arcaneresearch.api.aspects.Aspect aspect : aspects.getAspects()) {
            if (i >= filters.getContainerSize()) break;
            filters.setItem(i++, ArcaneresearchApiHelper.makeCrystal(aspect));
        }
        part.getFilter().clear();
        part.getFilter().getAspects().add(aspects);
        if (part.getHost() != null) {
            part.getHost().markForSave();
        }
    }

    public void setBlacklist(boolean blacklist) {
        if (part != null) {
            part.getFilter().setBlacklist(blacklist);
            if (part.getHost() != null) {
                part.getHost().markForSave();
            }
        }
    }

    public boolean isBlacklist() {
        return part != null && part.getFilter().isBlacklist();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    /** EN: Resolves the bus part from the cable bus block entity. RU: Находит шину в block entity кабеля. */
    public static PartEssentiaBusBase findBus(BlockEntity host, Direction side) {
        if (host instanceof IPartHost partHost) {
            IPart part = partHost.getPart(side);
            if (part instanceof PartEssentiaBusBase bus) {
                return bus;
            }
        }
        return null;
    }
}
