package arcaneresearch.discovered.table;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.discovered.note.ItemDiscoveredResearchNote;
import org.jetbrains.annotations.NotNull;

public class CognitionNoteTableMenu extends AbstractContainerMenu {
    public static final int DATA_COUNT = 18;
    public static final int BUTTON_RESEARCH = 0;
    public static final int BUTTON_TOGGLE_SAFE = 1;

    private final CognitionNoteTableTile tile;
    private final ContainerLevelAccess access;
    private final Container tableInventory;
    private final ContainerData data;

    public CognitionNoteTableMenu(int id, Inventory playerInventory, FriendlyByteBuf buf) {
        this(id, playerInventory, buf == null ? null : buf.readBlockPos());
    }

    public CognitionNoteTableMenu(int id, Inventory playerInventory, BlockPos pos) {
        this(id, playerInventory, pos == null ? null : getTile(playerInventory, pos));
    }

    public CognitionNoteTableMenu(int id, Inventory playerInventory, CognitionNoteTableTile tile) {
        super(DiscoveredTableSetup.getMenuType(), id);
        if (playerInventory == null) {
            throw new IllegalStateException("Player inventory is null");
        }
        // The server-side menu is always opened through the block entity, but
        // the client copy may arrive before the block entity is visible; fall
        // back to a detached inventory instead of throwing (which disconnects).
        if (tile == null && (playerInventory.player == null
                || !playerInventory.player.level().isClientSide())) {
            throw new IllegalStateException("CognitionNoteTableTile is null");
        }
        this.tile = tile;
        this.tableInventory = tile != null ? tile : new SimpleContainer(CognitionNoteTableTile.SIZE);
        this.access = tile != null && tile.getLevel() != null
                ? ContainerLevelAccess.create(tile.getLevel(), tile.getBlockPos())
                : null;
        this.data = new SimpleContainerData(DATA_COUNT);
        addDataSlots(data);
        try {
            if (tile != null && tile.getLevel() != null && !tile.getLevel().isClientSide()) {
                tile.recalcIfNeeded();
            }
        } catch (Exception ignored) {
        }
        for (int i = 0; i < CognitionNoteTableTile.INPUT_COUNT; i++) {
            addSlot(new Slot(tableInventory, i, 15, 16 + i * 24, net.minecraft.world.inventory.Slot.Section.INPUT));
        }
        addSlot(new DiscoveredNoteSlot(tableInventory, CognitionNoteTableTile.NOTE_SLOT, 75, 65, playerInventory.player));
        addSlot(new DiscoveredPaperSlot(tableInventory, CognitionNoteTableTile.PAPER_SLOT, 75, 97));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 40 + col * 18, 160 + row * 18, net.minecraft.world.inventory.Slot.Section.INVENTORY));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 40 + col * 18, 218, net.minecraft.world.inventory.Slot.Section.HOTBAR));
        }
    }

    private static CognitionNoteTableTile getTile(Inventory playerInventory, FriendlyByteBuf buf) {
        if (playerInventory == null || buf == null) {
            throw new IllegalStateException("Missing inventory or buffer");
        }
        return getTile(playerInventory, buf.readBlockPos());
    }

    private static CognitionNoteTableTile getTile(Inventory playerInventory, BlockPos pos) {
        if (playerInventory == null || pos == null) {
            throw new IllegalStateException("Missing inventory, player or position");
        }
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        if (be instanceof CognitionNoteTableTile t) {
            return t;
        }
        if (playerInventory.player.level().isClientSide()) {
            return null;
        }
        throw new IllegalStateException("No CognitionNoteTableTile at " + pos);
    }

    public Aspect getTagAspect(int i) {
        if (i < 0 || i >= CognitionNoteTableTile.INPUT_COUNT) {
            return null;
        }
        return DiscoveredTableResearch.aspectByIndex(data.get(i));
    }

    public int getTagAmount(int i) {
        if (i < 0 || i >= CognitionNoteTableTile.INPUT_COUNT) {
            return 0;
        }
        return data.get(5 + i);
    }

    public float getTagBonus(int i) {
        if (i < 0 || i >= CognitionNoteTableTile.INPUT_COUNT) {
            return 0.0F;
        }
        return data.get(10 + i) / 100.0F;
    }

    public boolean isSafe() {
        return data.get(15) != 0;
    }

    public int getChance() {
        return data.get(16);
    }

    public ItemStack getNoteStack() {
        Slot slot = getSlot(CognitionNoteTableTile.NOTE_SLOT);
        return slot.getItem();
    }

    public CognitionNoteTableTile getTable() {
        return tile;
    }

    @Override
    public void broadcastChanges() {
        if (tile != null && tile.getLevel() != null && !tile.getLevel().isClientSide()) {
            tile.recalcIfNeeded();
            for (int i = 0; i < CognitionNoteTableTile.INPUT_COUNT; i++) {
                data.set(i, DiscoveredTableResearch.aspectIndex(tile.getTag(i)));
                data.set(5 + i, tile.getTagAmount(i));
                data.set(10 + i, Math.round(tile.getTagBonus(i) * 100.0F));
            }
            data.set(15, tile.isSafe() ? 1 : 0);
            data.set(16, tile.getBaseChance());
            data.set(17, tile.getBaseLoss());
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int id) {
        if (tile == null) {
            return false;
        }
        if (id == BUTTON_RESEARCH && tile.canResearch()) {
            tile.startResearch(player);
            return true;
        }
        if (id == BUTTON_TOGGLE_SAFE) {
            tile.toggleSafe();
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (access == null) {
            // Client copy without a bound table: keep the screen alive.
            return true;
        }
        Block block = DiscoveredTableSetup.getBlock();
        if (block == null) {
            return false;
        }
        return stillValid(access, player, block);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        int totalSlots = slots.size();
        if (index < 0 || index >= totalSlots) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack inSlot = slot.getItem();
        ItemStack result = inSlot.copy();
        int containerSize = CognitionNoteTableTile.SIZE;
        if (index < containerSize) {
            if (!moveItemStackTo(inSlot, containerSize, totalSlots, true)) {
                return ItemStack.EMPTY;
            }
        } else if (inSlot.getItem() instanceof ItemDiscoveredResearchNote) {
            if (!moveItemStackTo(inSlot, CognitionNoteTableTile.NOTE_SLOT,
                    CognitionNoteTableTile.NOTE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (inSlot.is(Items.PAPER)) {
            if (!moveItemStackTo(inSlot, CognitionNoteTableTile.PAPER_SLOT,
                    CognitionNoteTableTile.PAPER_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(inSlot, 0, CognitionNoteTableTile.INPUT_COUNT, false)) {
            return ItemStack.EMPTY;
        }
        if (inSlot.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }
}