package arcaneresearch.common.tiles.devices;

import arcaneresearch.api.aura.AuraHelper;
import arcaneresearch.common.blocks.devices.BlockMirror;
import arcaneresearch.common.tiles.TileArcaneresearch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * Общая база для двух зеркал переноса (предметов и эссенции): состояние
 * связи, её восстановление и проверка, нестабильность и синхронизация.
 * Подклассы решают, какое зеркало считается парным, и добавляют свою
 * функциональность ({@link TileMirror} — перенос предметов,
 * {@link TileMirrorEssentia} — IAspectSource).
 */
public abstract class TileMirrorBase extends TileArcaneresearch {

    /** Ключ NBT с координатой X зеркала-цели. */
    public static final String TAG_LINK_X = "linkX";
    /** Ключ NBT с координатой Y зеркала-цели. */
    public static final String TAG_LINK_Y = "linkY";
    /** Ключ NBT с координатой Z зеркала-цели. */
    public static final String TAG_LINK_Z = "linkZ";
    /** Ключ NBT с измерением зеркала-цели. */
    public static final String TAG_LINK_DIM = "linkDim";

    /** Есть ли у зеркала связь с парным зеркалом. */
    public boolean linked = false;
    /** Координата X парного зеркала. */
    public int linkX = 0;
    /** Координата Y парного зеркала. */
    public int linkY = 0;
    /** Координата Z парного зеркала. */
    public int linkZ = 0;
    /** Измерение парного зеркала. */
    public ResourceKey<Level> linkDimension = Level.OVERWORLD;
    /** Накопленная нестабильность: при превышении порога загрязняет ауру. */
    public int instability = 0;

    /** Счётчик тиков, используется для периодических проверок. */
    protected int count = 0;
    /** Текущий интервал перепроверки связи, растёт при неудаче до 600 тиков. */
    protected int linkCheckInterval = 40;

    @Nullable
    private BlockPos cachedLinkedPos;
    private int cachedLinkX = Integer.MIN_VALUE;
    private int cachedLinkY = Integer.MIN_VALUE;
    private int cachedLinkZ = Integer.MIN_VALUE;

    /**
     * @param type  тип блок-энтити
     * @param pos   позиция
     * @param state состояние блока
     */
    protected TileMirrorBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Является ли сущность парным зеркалом того же типа. */
    protected abstract boolean isSameMirror(@Nullable BlockEntity be);

    /** Порог нестабильности, после которого загрязняется аура. */
    protected abstract int instabilityThreshold();

    /** Хук после восстановления связи (например, обновление linkedFacing). */
    protected void onLinkRestored(ServerLevel targetWorld, BlockPos targetPos) {
    }

    /** Хук при инвалидации связи у парного зеркала. */
    protected void onLinkInvalidated(TileMirrorBase target) {
    }

    /** Общий тик: счётчик, нестабильность и периодическая перепроверка связи. */
    protected final void baseTick() {
        count++;
        checkInstability();
        if (count % linkCheckInterval == 0) {
            if (!isLinkValidSimple()) {
                if (linkCheckInterval < 600) {
                    linkCheckInterval += 20;
                }
                restoreLink();
            } else {
                linkCheckInterval = 40;
            }
        }
    }

    /** Кэшированная позиция парного зеркала. */
    protected final BlockPos getLinkedPos() {
        BlockPos pos = cachedLinkedPos;
        if (pos != null && cachedLinkX == linkX && cachedLinkY == linkY && cachedLinkZ == linkZ) {
            return pos;
        }
        pos = new BlockPos(linkX, linkY, linkZ);
        cachedLinkedPos = pos;
        cachedLinkX = linkX;
        cachedLinkY = linkY;
        cachedLinkZ = linkZ;
        return pos;
    }

    /** Серверный мир, в котором находится парное зеркало, или {@code null}. */
    @Nullable
    protected final ServerLevel getTargetWorld() {
        if (level == null || level.isClientSide()) {
            return null;
        }
        MinecraftServer server = level.getServer();
        return server == null ? null : server.getLevel(linkDimension);
    }

    private boolean isChunkLoaded(ServerLevel world, int x, int z) {
        return world.hasChunkAt(new BlockPos(x, 0, z));
    }

    /**
     * Восстанавливает двустороннюю связь: если у цели ещё нет валидной
     * связи, прописывает в неё наши координаты и помечает себя связанным.
     */
    public void restoreLink() {
        if (!isDestinationValid()) {
            return;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return;
        }
        BlockPos targetPos = getLinkedPos();
        BlockEntity te = targetWorld.getBlockEntity(targetPos);
        if (!isSameMirror(te)) {
            return;
        }
        TileMirrorBase target = (TileMirrorBase) te;
        target.linked = true;
        target.linkX = worldPosition.getX();
        target.linkY = worldPosition.getY();
        target.linkZ = worldPosition.getZ();
        target.linkDimension = level != null ? level.dimension() : Level.OVERWORLD;
        target.syncTile(false);
        onLinkRestored(targetWorld, targetPos);
        linked = true;
        syncTile(false);
        updateLinkedState(targetWorld, targetPos, true);
        if (level != null) {
            updateLinkedState(level, worldPosition, true);
        }
    }

    /**
     * Снимает связь у парного зеркала (если его чанк загружен), чтобы после
     * разрушения/переноса зеркала не осталось висящей ссылки.
     */
    public void invalidateLink() {
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return;
        }
        if (!isChunkLoaded(targetWorld, linkX, linkZ)) {
            return;
        }
        BlockPos targetPos = getLinkedPos();
        BlockEntity te = targetWorld.getBlockEntity(targetPos);
        if (isSameMirror(te)) {
            TileMirrorBase target = (TileMirrorBase) te;
            target.linked = false;
            onLinkInvalidated(target);
            setChanged();
            target.syncTile(false);
            updateLinkedState(targetWorld, targetPos, false);
        }
    }

    /**
     * Полная проверка связи: оба зеркала существуют, связаны друг с другом
     * и находятся в одном измерении. При неудаче сбрасывает {@link #linked}.
     */
    public boolean isLinkValid() {
        if (!linked) {
            return false;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return false;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (!isSameMirror(te)) {
            setLinked();
            return false;
        }
        TileMirrorBase target = (TileMirrorBase) te;
        if (!target.linked || !linksBack(target)) {
            setLinked();
            return false;
        }
        return true;
    }

    /** Проверка связи без побочных эффектов (для периодического тика). */
    public boolean isLinkValidSimple() {
        if (!linked) {
            return false;
        }
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return false;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (!isSameMirror(te)) {
            return false;
        }
        TileMirrorBase target = (TileMirrorBase) te;
        return target.linked && linksBack(target);
    }

    /** Указывает ли парное зеркало обратно на нас (и в нашем ли измерении). */
    private boolean linksBack(TileMirrorBase target) {
        if (target.linkX != worldPosition.getX()
                || target.linkY != worldPosition.getY()
                || target.linkZ != worldPosition.getZ()) {
            return false;
        }
        return target.linkDimension.equals(level != null ? level.dimension() : null);
    }

    /** Можно ли восстановить связь: цель существует и ещё не связана. */
    public boolean isDestinationValid() {
        ServerLevel targetWorld = getTargetWorld();
        if (targetWorld == null) {
            return false;
        }
        BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
        if (!isSameMirror(te)) {
            setLinked();
            return false;
        }
        return !((TileMirrorBase) te).isLinkValid();
    }

    private void setLinked() {
        linked = false;
        syncTile(false);
        if (level != null && !level.isClientSide) {
            updateLinkedState(level, worldPosition, false);
        }
    }

    /**
     * Добавляет нестабильность этому зеркалу и, если передан мир цели, парному.
     *
     * @param targetWorld мир парного зеркала или {@code null}
     * @param amount      величина нестабильности
     */
    protected void addInstability(@Nullable Level targetWorld, int amount) {
        instability += amount;
        setChanged();
        if (targetWorld != null) {
            BlockEntity te = targetWorld.getBlockEntity(getLinkedPos());
            if (te instanceof TileMirrorBase target) {
                target.instability += amount;
                if (target.instability < 0) {
                    target.instability = 0;
                }
                target.setChanged();
            }
        }
    }

    /** Раз в тик: загрязняет ауру при превышении порога и медленно остывает. */
    private void checkInstability() {
        int threshold = instabilityThreshold();
        if (instability > threshold) {
            AuraHelper.polluteAura(level, worldPosition, 1.0f, true);
            instability -= threshold;
            setChanged();
        }
        if (instability > 0 && count % 100 == 0) {
            instability--;
            setChanged();
        }
    }

    /** Направление, в которое смотрит зеркало (грань установки блока). */
    protected final Direction getFacing() {
        BlockState state = getBlockState();
        if (state.hasProperty(BlockMirror.FACING)) {
            return state.getValue(BlockMirror.FACING);
        }
        return Direction.NORTH;
    }

    /** Направление зеркала в указанной позиции мира. */
    protected final Direction getFacingAt(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.hasProperty(BlockMirror.FACING)) {
            return state.getValue(BlockMirror.FACING);
        }
        return Direction.DOWN;
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putBoolean("Linked", linked);
        tag.putInt("LinkX", linkX);
        tag.putInt("LinkY", linkY);
        tag.putInt("LinkZ", linkZ);
        tag.putString("LinkDim", linkDimension.location().toString());
        tag.putInt("Instability", instability);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        linked = tag.contains("Linked") ? tag.getBoolean("Linked") : tag.getBoolean("linked");
        linkX = tag.contains("LinkX") ? tag.getInt("LinkX") : tag.getInt("linkX");
        linkY = tag.contains("LinkY") ? tag.getInt("LinkY") : tag.getInt("linkY");
        linkZ = tag.contains("LinkZ") ? tag.getInt("LinkZ") : tag.getInt("linkZ");
        if (tag.contains("LinkDim")) {
            ResourceLocation dimLoc = ResourceLocation.tryParse(tag.getString("LinkDim"));
            if (dimLoc != null) {
                linkDimension = ResourceKey.create(Registries.DIMENSION, dimLoc);
            }
        } else if (tag.contains("linkDim")) {
            readLegacyLinkDim(tag);
        }
        instability = tag.contains("Instability") ? tag.getInt("Instability") : tag.getInt("instability");
    }

    /** Совместимость со старыми сохранениями, где измерение было числом. */
    private void readLegacyLinkDim(CompoundTag tag) {
        int dim = tag.getInt("linkDim");
        if (dim == -1) {
            linkDimension = Level.NETHER;
        } else if (dim == 1) {
            linkDimension = Level.END;
        } else {
            linkDimension = Level.OVERWORLD;
        }
    }

    /** Прочитать координаты связи из NBT предмета и восстановить связь. */
    public void applyLinkFromStack(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag() || !stack.getTag().contains(TAG_LINK_X)) {
            return;
        }
        CompoundTag tag = stack.getTag();
        linkX = tag.getInt(TAG_LINK_X);
        linkY = tag.getInt(TAG_LINK_Y);
        linkZ = tag.getInt(TAG_LINK_Z);
        ResourceKey<Level> dim = level != null ? level.dimension() : Level.OVERWORLD;
        if (tag.contains(TAG_LINK_DIM)) {
            ResourceLocation dimLoc = ResourceLocation.tryParse(tag.getString(TAG_LINK_DIM));
            if (dimLoc != null) {
                dim = ResourceKey.create(Registries.DIMENSION, dimLoc);
            }
        }
        linkDimension = dim;
        restoreLink();
    }

    /** Записать координаты связи в NBT предмета (дроп/закладка/ручное зеркало). */
    public void writeLinkToStack(ItemStack stack) {
        writeLinkToStack(stack, getLinkedPos(), linkDimension);
    }

    /**
     * Записать в NBT предмета явные координаты зеркала-цели.
     *
     * @param stack     предмет зеркала или ручное зеркало
     * @param pos       позиция зеркала-цели
     * @param dimension измерение зеркала-цели
     */
    public static void writeLinkToStack(ItemStack stack, BlockPos pos,
                                        ResourceKey<Level> dimension) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(TAG_LINK_X, pos.getX());
        tag.putInt(TAG_LINK_Y, pos.getY());
        tag.putInt(TAG_LINK_Z, pos.getZ());
        tag.putString(TAG_LINK_DIM, dimension.location().toString());
    }

    /**
     * Обновляет визуальное состояние блока (свойство {@code linked}) у зеркала
     * в указанной позиции.
     *
     * @param world мир, где находится зеркало
     * @param pos   позиция зеркала
     * @param value новое значение связанности
     */
    public static void updateLinkedState(Level world, BlockPos pos, boolean value) {
        if (world == null || world.isClientSide) {
            return;
        }
        try {
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof BlockMirror
                    && state.hasProperty(BlockMirror.LINKED)
                    && state.getValue(BlockMirror.LINKED) != value) {
                world.setBlock(pos, state.setValue(BlockMirror.LINKED, value), 3);
            }
        } catch (Exception ignored) {
        }
    }
}
