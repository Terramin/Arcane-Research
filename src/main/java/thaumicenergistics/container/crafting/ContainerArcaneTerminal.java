package thaumicenergistics.container.crafting;

// EN: Arcane terminal menu. Uses ArcaneResearch's crafting manager instead of the old 1.12 CraftingManager.
// RU: Меню арканого терминала. Использует менеджер крафта ArcaneResearch вместо CraftingManager из 1.12.
// EN: TODO(CONT-06): port the 600-line old logic: vis cost/discount, crystal consumption, ME refill, JEI transfer.
// RU: TODO(CONT-06): перенести 600 строк старой логики: vis, кристаллы, подпитка из ME, JEI-transfer.
// EN: TODO(CONT-06B): consuming the result should trigger the actual craft (recipe.assemble + vis drain).
// RU: TODO(CONT-06B): при взятии результата должен выполняться крафт (assemble + списание vis).
// EN: TODO(CONT-06G): InventoryArcaneWorkbench is @Deprecated in ArcaneResearch — replace with a local matrix.
// RU: TODO(CONT-06G): InventoryArcaneWorkbench помечен @Deprecated — заменить на локальную матрицу.

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.api.crafting.IArcaneRecipe;
import arcaneresearch.api.wands.WandHelper;
import arcaneresearch.common.container.InventoryArcaneWorkbench;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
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
    private final InventoryArcaneWorkbench matrix;
    private final SimpleContainer result = new SimpleContainer(1);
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
        addSlot(new Slot(result, 0, 130, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                // EN: TODO(CONT-06H): refill consumed ingredients from ME before draining vis.
                // RU: TODO(CONT-06H): перед списанием vis пополнить из ME израсходованные ингредиенты.
                if (currentRecipe != null) {
                    AuraHelper.drainVis(p.level(), pos, currentRecipe.getVis(), false);
                    WandHelper.consumeVisFromInventory(p, currentRecipe.getCrystals());
                    MEStorage storage = getStorage();
                    for (int i = 0; i < 9; i++) {
                        ItemStack ingredient = matrix.getItem(i).copy();
                        matrix.removeItem(i, 1);
                        if (storage != null && !ingredient.isEmpty()) {
                            // EN: TODO(CONT-06J): use Actionable.SIMULATE and check isPreferredStorageFor.
                            // RU: TODO(CONT-06J): использовать SIMULATE и проверять isPreferredStorageFor.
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
    public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == matrix) {
            updateResult();
        }
    }

    private void updateResult() {
        // EN: TODO(CONT-06C): use findMatchingArcaneRecipe + check vis before showing the result.
        // RU: TODO(CONT-06C): использовать findMatchingArcaneRecipe и проверять vis перед показом результата.
        IArcaneRecipe recipe = ArcaneresearchCraftingManager.findMatchingArcaneRecipe(matrix, player);
        currentRecipe = recipe;
        // EN: TODO(CONT-06I): hide the result when available vis is less than recipe.getVis().
        // RU: TODO(CONT-06I): скрывать результат, если доступного vis меньше recipe.getVis().
        result.setItem(0, recipe == null ? ItemStack.EMPTY
                : recipe.assemble(matrix, player.level().registryAccess()));
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        // EN: TODO(CONT-06D): implement shift-click (ME -> matrix / matrix -> inventory).
        // RU: TODO(CONT-06D): реализовать shift-click (ME -> матрица / матрица -> инвентарь).
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player p) {
        // EN: TODO(CONT-06E): verify the part on the given side is still our arcane terminal.
        // RU: TODO(CONT-06E): проверить, что часть на этой стороне всё ещё арканый терминал.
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

    public BlockPos getPos() {
        return pos;
    }
}
