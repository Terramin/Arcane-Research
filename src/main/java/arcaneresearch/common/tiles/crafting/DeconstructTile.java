package arcaneresearch.common.tiles.crafting;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import arcaneresearch.common.menu.DeconstructMenu;
import arcaneresearch.common.tiles.TileArcaneresearchInventory;
import arcaneresearch.discovered.scan.MsgWalletRequest;
import arcaneresearch.discovered.scan.ScanWallet;
import arcaneresearch.init.ModBlockEntities;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/**
 * Стол разборки: медленно разбирает предмет на первоосновные аспекты и с
 * некоторым шансом открывает один аспект для изучения. Открытый аспект
 * забирается игроком в кошелёк знаний.
 */
public class DeconstructTile extends TileArcaneresearchInventory implements MenuProvider {

    /** Сколько тиков разбирается предмет (совместимый алиас). */
    public static final int BREAK_TICKS = DeconstructionRules.BREAK_TICKS;

    private int breaktime;

    @Nullable
    private Aspect aspect;

    private final ContainerData dataAccess = new SimpleContainerData(1) {
        @Override
        public int get(int index) {
            return index == 0 ? breaktime : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                breaktime = value;
            }
        }
    };

    public DeconstructTile(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DECONSTRUCTION_TABLE.get(), pos, state, 1);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.arcaneresearch.deconstruction_table");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory,
                                           @NotNull Player player) {
        return new DeconstructMenu(containerId, playerInventory, this);
    }

    /** Данные для прогресс-бара, синхронизируемые с клиентом. */
    public ContainerData dataAccess() {
        return dataAccess;
    }

    /** Аспект, ожидающий, пока игрок его заберёт. */
    @Nullable
    public Aspect currentAspect() {
        return aspect;
    }

    public int breaktime() {
        return breaktime;
    }

    public int breaktimeScaled(int scale) {
        return breaktime * scale / BREAK_TICKS;
    }

    /** Аспекты предмета, зарегистрированные в крафт-менеджере. */
    public static AspectList tagsOf(ItemStack stack) {
        return ArcaneresearchCraftingManager.getObjectTags(stack);
    }

    /** @see DeconstructionRules#hasAspects(ItemStack) */
    public static boolean hasAspects(ItemStack stack) {
        return DeconstructionRules.hasAspects(stack);
    }

    /** Серверный тик: продвигает разборку и синхронизирует изменения. */
    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (tickProcess()) {
            setChanged();
        }
    }

    /**
     * Один шаг процесса разборки.
     *
     * @return {@code true}, если состояние изменилось и нужна пометка dirty
     */
    private boolean tickProcess() {
        if (aspect != null || !DeconstructionRules.hasAspects(getItem(0))) {
            if (breaktime == 0) {
                return false;
            }
            breaktime = 0;
            return true;
        }
        if (breaktime == 0) {
            breaktime = BREAK_TICKS;
            return true;
        }
        if (--breaktime == 0) {
            breakItem();
            return true;
        }
        return false;
    }

    /** Уничтожает один предмет и, возможно, открывает аспект. */
    private void breakItem() {
        ItemStack stack = getItem(0);
        if (stack.isEmpty()) {
            return;
        }

        AspectList primals = AspectHelper.reduceToPrimals(tagsOf(stack));
        RandomSource random = level != null ? level.random : RandomSource.create();
        Aspect rolled = DeconstructionRules.rollAspect(random, primals);
        if (rolled != null) {
            aspect = rolled;
        }

        stack.shrink(1);
        if (stack.isEmpty()) {
            setItem(0, ItemStack.EMPTY);
        }

        setChanged();
        if (level != null) {
            syncTile(false);
        }
    }

    /**
     * Забирает открытый аспект в кошелёк знаний игрока.
     *
     * @param player игрок, нажавший кнопку
     * @return забранный аспект или {@code null}, если забирать нечего
     */
    @Nullable
    public Aspect claimAspect(Player player) {
        if (aspect == null || player == null) {
            return null;
        }

        Aspect taken = aspect;
        aspect = null;

        if (player instanceof ServerPlayer serverPlayer) {
            ScanWallet.add(serverPlayer, taken, 1);
            MsgWalletRequest.push(serverPlayer);
        }

        setChanged();
        if (level != null) {
            syncTile(false);
        }
        return taken;
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putInt("Breaktime", breaktime);
        if (aspect != null) {
            tag.putString("Aspect", aspect.getTag());
        }
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        breaktime = tag.getInt("Breaktime");
        aspect = tag.contains("Aspect") ? Aspect.getAspect(tag.getString("Aspect")) : null;
    }
}
