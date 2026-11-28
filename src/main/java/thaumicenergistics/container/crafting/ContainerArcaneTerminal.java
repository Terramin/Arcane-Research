package thaumicenergistics.container.crafting;

// EN: Arcane terminal menu. Uses ArcaneResearch's crafting manager instead of the old 1.12 CraftingManager.
// RU: Меню арканого терминала. Использует менеджер крафта ArcaneResearch вместо CraftingManager из 1.12.

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.wands.WandHelper;
import arcaneresearch.common.container.InventoryArcaneWorkbench;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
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

public final class ContainerArcaneTerminal extends AbstractContainerMenu {
    private static final int ME_ITEM_SLOTS = 9;

    private final InventoryArcaneWorkbench matrix;
    private final SimpleContainer meItems = new SimpleContainer(ME_ITEM_SLOTS);
    private final SimpleContainer result = new SimpleContainer(1);
    private int ticks;
    private final BlockPos pos;
    private final Direction side;
    private final Player player;
    private IArcaneRecipe currentRecipe;

    public ContainerArcaneTerminal(MenuType<?> type, int id, Inventory playerInventory,
            BlockEntity host, BlockPos pos, Direction side, Player player) {
        super(type, id);
        this.pos = pos;
        this.side = side;
        this.player = player;
        this.matrix = new InventoryArcaneWorkbench(host, this);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new Slot(matrix, col + row * 3, 30 + col * 18, 20 + row * 18));
            }
        }
        for (int i = 0; i < ME_ITEM_SLOTS; i++) {
            addSlot(new Slot(meItems, i, 8 + i * 18, 104) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addSlot(new Slot(result, 0, 130, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                if (currentRecipe != null) {
                    AuraHelper.drainVis(p.level(), pos, currentRecipe.getVis(), false);
                    WandHelper.consumeVisFromInventory(p, currentRecipe.getCrystals());
                    MEStorage storage = getStorage();
                    for (int i = 0; i < 9; i++) {
                        ItemStack ingredient = matrix.getItem(i).copy();
                        matrix.removeItem(i, 1);
                        if (storage != null && !ingredient.isEmpty()) {
                            AEItemKey key = AEItemKey.of(ingredient);
                            if (key != null && storage.extract(key, 1, Actionable.MODULATE,
                                    IActionSource.empty()) > 0) {
                                ItemStack refill = ingredient.copy();
                                refill.setCount(1);
                                matrix.setItem(i, refill);
                            }
                        }
                    }
                }
                super.onTake(p, stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (++ticks % 20 == 0 && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            MEStorage storage = getStorage();
            if (storage != null) {
                KeyCounter counter = new KeyCounter();
                storage.getAvailableStacks(counter);
                java.util.List<GenericStack> items = new java.util.ArrayList<>();
                for (Object2LongMap.Entry<AEKey> entry : counter) {
                    if (entry.getKey() instanceof AEItemKey) {
                        items.add(new GenericStack(entry.getKey(), entry.getLongValue()));
                    }
                }
                thaumicenergistics.network.PacketHandler.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new thaumicenergistics.network.packets.PacketMEItemUpdate(items));
            }
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer && currentRecipe != null) {
            float required = currentRecipe.getVis();
            thaumicenergistics.network.PacketHandler.CHANNEL.send(
                    net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> serverPlayer),
                    new thaumicenergistics.network.packets.PacketVisUpdate(
                            AuraHelper.getVis(player.level(), pos), required, 0f));
        }
    }

    @Override
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == matrix) {
            updateResult();
        }
    }

    private void updateResult() {
        IArcaneRecipe recipe = ArcaneresearchCraftingManager.findMatchingArcaneRecipe(matrix, player);
        currentRecipe = recipe;
        result.setItem(0, recipe == null ? ItemStack.EMPTY
                : recipe.assemble(matrix, player.level().registryAccess()));
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player p) {
        return p.level().getBlockEntity(pos) != null;
    }

    public InventoryArcaneWorkbench getMatrix() {
        return matrix;
    }

    private MEStorage getStorage() {
        var node = GridHelper.getExposedNode(player.level(), pos, side);
        if (node == null || node.getGrid() == null) {
            return null;
        }
        return node.getGrid().getStorageService().getInventory();
    }

    public void updateItemView(java.util.List<GenericStack> stacks) {
        for (int i = 0; i < ME_ITEM_SLOTS; i++) {
            meItems.setItem(i, ItemStack.EMPTY);
        }
        int i = 0;
        for (GenericStack stack : stacks) {
            if (i >= ME_ITEM_SLOTS || !(stack.what() instanceof AEItemKey key)) continue;
            meItems.setItem(i++, key.toStack((int) Math.min(64, Math.max(1, stack.amount()))));
        }
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getSide() {
        return side;
    }
}
