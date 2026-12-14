package arcaneresearch.common.tiles.devices;

import arcaneresearch.client.fx.FXDispatcher;
import arcaneresearch.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Зеркало переноса предметов. Принимает предметы (в т.ч. воронками) и
 * перебрасывает их в парное зеркало, а входящие предметы выбрасывает перед
 * собой. Наведённое на блок зеркало-предмет получает его координаты.
 */
public class TileMirror extends TileMirrorBase implements Container {

    private static final int INSTABILITY_THRESHOLD = 128;

    private final List<ItemStack> outputStacks = new ArrayList<>();

    /**
     * @param type  тип блок-энтити
     * @param pos   позиция
     * @param state состояние блока
     */
    public TileMirror(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * @param pos   позиция
     * @param state состояние блока
     */
    public TileMirror(BlockPos pos, BlockState state) {
        this(ModBlockEntities.MIRROR_ITEM.get(), pos, state);
    }

    /**
     * Серверный тик: выброс накопленных предметов и общая логика зеркала.
     *
     * @param level мир
     * @param pos   позиция
     * @param state состояние блока
     * @param tile  тайл зеркала
     */
    public static void serverTick(Level level, BlockPos pos, BlockState state, TileMirror tile) {
        tile.ejectItems();
        tile.baseTick();
    }

    @Override
    protected boolean isSameMirror(@Nullable BlockEntity be) {
        return be instanceof TileMirror;
    }

    @Override
    protected int instabilityThreshold() {
        return INSTABILITY_THRESHOLD;
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag itemList = new ListTag();
        for (ItemStack stack : outputStacks) {
            if (!stack.isEmpty()) {
                itemList.add(stack.save(new CompoundTag()));
            }
        }
        tag.put("Items", itemList);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        outputStacks.clear();
        ListTag itemList = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0, n = itemList.size(); i < n; i++) {
            ItemStack stack = ItemStack.of(itemList.getCompound(i));
            if (!stack.isEmpty()) {
                outputStacks.add(stack);
            }
        }
    }

    /**
     * Переносит предмет-сущность, коснувшуюся зеркала, в парное зеркало.
     *
     * @param itemEntity предмет, попавший в зеркало
     * @return {@code true}, если перенос удался
     */
    public boolean transport(ItemEntity itemEntity) {
        if (!linked || !isLinkValid()) return false;
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) return false;
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (te instanceof TileMirror target) {
            ItemStack items = itemEntity.getItem();
            target.addStack(items.copy());
            addInstability(items.getCount());
            itemEntity.discard();
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
            }
            return true;
        }
        return false;
    }

    /**
     * Кладёт предмет в очередь на выброс (используется ручным зеркалом).
     *
     * @param items предмет
     * @return {@code true}, если предмет принят
     */
    public boolean transportDirect(ItemStack items) {
        if (items.isEmpty()) return false;
        addStack(items.copy());
        return true;
    }

    /**
     * Добавляет предмет в очередь выходящих.
     *
     * @param stack предмет
     */
    public void addStack(ItemStack stack) {
        outputStacks.add(stack.copy());
        setChanged();
    }

    /** Раз в тик выбрасывает по одному предмету из очереди перед зеркалом. */
    private void ejectItems() {
        if (outputStacks.isEmpty() || count <= 20) return;
        assert level != null;
        int index = level.random.nextInt(outputStacks.size());
        ItemStack stack = outputStacks.get(index);
        if (stack.isEmpty()) {
            outputStacks.remove(index);
            setChanged();
            return;
        }
        ItemStack outItem = stack.copy();
        outItem.setCount(1);
        if (spawnItem(outItem)) {
            stack.shrink(1);
            addInstability(1);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
            }
            if (stack.isEmpty()) {
                outputStacks.remove(index);
            }
        }
    }

    /** Создаёт предмет-сущность перед зеркалом по направлению его грани. */
    private boolean spawnItem(ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        try {
            // как в оригинале: предмет появляется в центре зеркала и вылетает
            // по направлению его грани с небольшим импульсом
            Direction facing = getFacing();
            ItemEntity itemEntity = new ItemEntity(level,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.25, worldPosition.getZ() + 0.5,
                    stack);
            itemEntity.setDeltaMovement(facing.getStepX() * 0.15F,
                    facing.getStepY() * 0.15F, facing.getStepZ() * 0.15F);
            itemEntity.setPortalCooldown(20);
            level.addFreshEntity(itemEntity);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void addInstability(int amount) {
        addInstability(null, amount);
    }

    /**
     * Обрабатывает события блока: {@code id == 1} рисует частицы переноса
     * на клиенте.
     */
    @Override
    public boolean triggerEvent(int id, int data) {
        if (id == 1) {
            if (level != null && level.isClientSide) {
                spawnWispyMotes();
            }
            return true;
        }
        return super.triggerEvent(id, data);
    }

    @OnlyIn(Dist.CLIENT)
    private void spawnWispyMotes() {
        Direction face = getFacing();
        assert level != null;
        double xx = worldPosition.getX() + 0.33 + level.random.nextFloat() * 0.33f - face.getStepX() / 2.0;
        double yy = worldPosition.getY() + 0.33 + level.random.nextFloat() * 0.33f - face.getStepY() / 2.0;
        double zz = worldPosition.getZ() + 0.33 + level.random.nextFloat() * 0.33f - face.getStepZ() / 2.0;
        FXDispatcher.INSTANCE.drawWispyMotes(xx, yy, zz,
                face.getStepX() / 50.0 + level.random.nextGaussian() * 0.01,
                face.getStepY() / 50.0 + level.random.nextGaussian() * 0.01,
                face.getStepZ() / 50.0 + level.random.nextGaussian() * 0.01,
                10 + level.random.nextInt(20),
                level.random.nextFloat() / 3.0f, 0.0f, level.random.nextFloat() / 2.0f,
                (float) (level.random.nextGaussian() * 0.01));
    }

    /** Один виртуальный слот для приёма предметов. */
    @Override
    public int getContainerSize() {
        return 1;
    }

    /** Как и в оригинале, контейнер не считается пустым. */
    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    /**
     * Принимает предмет из воронки/трубы: если есть валидная связь, кладёт
     * его в очередь парного зеркала, иначе выбрасывает перед собой.
     */
    @Override
    public void setItem(int slot, @NotNull ItemStack stack) {
        if (!linked || !isLinkValid()) {
            spawnItem(stack.copy());
            return;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            spawnItem(stack.copy());
            return;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (te instanceof TileMirror target) {
            target.addStack(stack.copy());
            addInstability(stack.getCount());
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
            }
        } else {
            spawnItem(stack.copy());
        }
    }

    /**
     * Как {@code isItemValidForSlot} в оригинале: принимать предметы можно
     * только когда зеркало-приёмник существует.
     */
    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        ServerLevel targetWorld = getTargetWorld();
        return targetWorld != null && targetWorld.getBlockEntity(getLinkedPos()) instanceof TileMirror;
    }

    /** У зеркала нет игрового интерфейса-контейнера, как и в оригинале. */
    @Override
    public boolean stillValid(@NotNull Player player) {
        return false;
    }

    @Override
    public void clearContent() {
        outputStacks.clear();
    }
}
