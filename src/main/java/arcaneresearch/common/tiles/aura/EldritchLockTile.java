package arcaneresearch.common.tiles.aura;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import arcaneresearch.common.entities.monster.boss.EntityCultistPortalGreater;
import arcaneresearch.common.entities.monster.boss.EntityEldritchGolem;
import arcaneresearch.common.entities.monster.boss.EntityEldritchWarden;
import arcaneresearch.common.entities.monster.boss.EntityTaintacleGiant;
import arcaneresearch.common.entities.monster.tainted.EntityTaintacle;
import arcaneresearch.common.tiles.TileArcaneresearch;
import arcaneresearch.common.world.maze.Cell;
import arcaneresearch.common.world.maze.CellLoc;
import arcaneresearch.common.world.maze.GenCommon;
import arcaneresearch.common.world.maze.MapBossData;
import arcaneresearch.common.world.maze.MazeHandler;
import arcaneresearch.common.world.structures.StructureHelper;
import arcaneresearch.init.ModSounds;
import org.jetbrains.annotations.NotNull;





public class EldritchLockTile extends TileArcaneresearch {
    private byte facing = 0;
    public int count = -1;
    private static final int[][] PED = {{2, 2, 2}, {0, -1, 1}, {3, 3, 3}};

    public EldritchLockTile(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }









    public static void serverTick(Level level, BlockPos pos, BlockState state, EldritchLockTile tile) {
        if (level.isClientSide()) return;
        if (tile.count == -1) return;
        tile.count++;
        if (tile.count % 5 == 0) {
            level.playSound(null, pos, ModSounds.PUMP.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        if (tile.count > 100) {
            tile.doBossSpawn();
        }
    }

    private void doBossSpawn() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        level.playSound(null, worldPosition, ModSounds.ICE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);

        int cx = worldPosition.getX() >> 4;
        int cz = worldPosition.getZ() >> 4;
        int centerx = cx;
        int centerz = cz;
        int exit = 0;
        for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
                Cell c = MazeHandler.get(new CellLoc(cx + a, cz + b));
                if (c != null && c.feature == 2) {
                    centerx = cx + a;
                    centerz = cz + b;
                }
                if (c != null && c.feature >= 2 && c.feature <= 5 && (c.north || c.south || c.east || c.west)) {
                    exit = c.feature;
                }
            }
        }

        MapBossData mbd = MapBossData.get(serverLevel);
        mbd.bossCount++;
        if (serverLevel.getRandom().nextFloat() < 0.25F) mbd.bossCount++;
        mbd.setDirty();

        switch (Math.floorMod(mbd.bossCount, 4)) {
            case 0 -> spawnGolemBossRoom(serverLevel, centerx, centerz, exit);
            case 1 -> spawnWardenBossRoom(serverLevel, centerx, centerz, exit);
            case 2 -> spawnCultistBossRoom(serverLevel, centerx, centerz, exit);
            default -> spawnTaintBossRoom(serverLevel, centerx, centerz, exit);
        }

        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    BlockPos p = worldPosition.offset(dx, dy, dz);
                    if (level.getBlockEntity(p) instanceof EldritchLockTile lock && lock.count < 0) {
                        lock.count = 0;
                        lock.setChanged();
                        BlockState s = level.getBlockState(p);
                        level.sendBlockUpdated(p, s, s, 3);
                        serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.ENCHANT,
                                p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D,
                                8, 0.5D, 0.5D, 0.5D, 0.0D);
                    }
                }
            }
        }

        clearVoidDoors(serverLevel);
        level.removeBlock(worldPosition, false);
    }

    private void spawnWardenBossRoom(ServerLevel level, int cx, int cz, int exit) {
        messageNearby(level, "arcaneresearch.boss.warden");
        int x = cx * 16 + 16;
        int y = 50;
        int z = cz * 16 + 16;
        int x2 = x;
        int z2 = z;
        switch (exit) {
            case 2 -> {
                x2 += 8;
                z2 += 8;
            }
            case 3 -> {
                x2 -= 8;
                z2 += 8;
            }
            case 4 -> {
                x2 += 8;
                z2 -= 8;
            }
            case 5 -> {
                x2 -= 8;
                z2 -= 8;
            }
            default -> {
            }
        }
        GenCommon.genObelisk(level, x2, y + 4, z);
        GenCommon.genObelisk(level, x, y + 4, z2);
        level.setBlock(new BlockPos(x2, y + 2, z), StructureHelper.state("arcaneresearch:eldritch_stone"), 3);
        level.setBlock(new BlockPos(x, y + 2, z2), StructureHelper.state("arcaneresearch:eldritch_stone"), 3);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a != 0 && b != 0 && level.getRandom().nextFloat() < 0.9F) {
                    placeUrnOrCrate(level, x2 + a, y + 2, z + b);
                }
                if (a != 0 && b != 0 && level.getRandom().nextFloat() < 0.9F) {
                    placeUrnOrCrate(level, x + a, y + 2, z2 + b);
                }
            }
        }
        placeTrap(level, x - 2, y + 3, z - 2);
        placeTrap(level, x - 2, y + 3, z + 2);
        placeTrap(level, x + 2, y + 3, z + 2);
        placeTrap(level, x + 2, y + 3, z - 2);
        setCosmetic15(level, x - 2, y + 2, z - 2);
        setCosmetic15(level, x - 2, y + 2, z + 2);
        setCosmetic15(level, x + 2, y + 2, z + 2);
        setCosmetic15(level, x + 2, y + 2, z - 2);
        placePedestal(level, x2, y, z2);

        EntityEldritchWarden boss = new EntityEldritchWarden(level);
        boss.snapTo(x2 + 0.5D, y + 3, z2 + 0.5D, 0.0F, 0.0F);
        boss.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(x2, y + 3, z2)), EntitySpawnReason.TRIGGERED, null);
        boss.setHomeTo(new BlockPos(x, y + 2, z), 32);
        level.addFreshEntity(boss);
    }

    private void spawnGolemBossRoom(ServerLevel level, int cx, int cz, int exit) {
        messageNearby(level, "arcaneresearch.boss.golem");
        int x = cx * 16 + 16;
        int y = 50;
        int z = cz * 16 + 16;
        int x2 = 0;
        int z2 = 0;
        switch (exit) {
            case 2 -> {
                x2 = 8;
                z2 = 8;
            }
            case 3 -> {
                x2 = -8;
                z2 = 8;
            }
            case 4 -> {
                x2 = 8;
                z2 = -8;
            }
            case 5 -> {
                x2 = -8;
                z2 = -8;
            }
            default -> {
            }
        }
        GenCommon.genObelisk(level, x + x2, y + 4, z + z2);
        GenCommon.genObelisk(level, x - x2, y + 4, z + z2);
        GenCommon.genObelisk(level, x + x2, y + 4, z - z2);
        level.setBlock(new BlockPos(x + x2, y + 2, z + z2),
                arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_LOCK.get().defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - x2, y + 2, z + z2),
                arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_LOCK.get().defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + x2, y + 2, z - z2),
                arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_LOCK.get().defaultBlockState(), 3);
        placePedestal(level, x, y, z);
        for (int a = -10; a <= 10; a++) {
            for (int b = -10; b <= 10; b++) {
                if (((a < -2 && b < -2) || (a > 2 && b > 2) || (a < -2 && b > 2) || (a > 2 && b < -2))
                        && level.getRandom().nextFloat() < 0.15F && level.isEmptyBlock(new BlockPos(x + a, y + 2, z + b))) {
                    float rr = level.getRandom().nextFloat();
                    int md = (rr < 0.05F) ? 2 : ((rr < 0.2F) ? 1 : 0);
                    BlockState loot = level.getRandom().nextFloat() < 0.3F ? lootCrate(md) : lootUrn(md);
                    level.setBlock(new BlockPos(x + a, y + 2, z + b), loot, 3);
                }
            }
        }
        EntityEldritchGolem boss = new EntityEldritchGolem(level);
        boss.snapTo(x + 0.5D, y + 3, z + 0.5D, 0.0F, 0.0F);
        boss.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(x, y + 3, z)), EntitySpawnReason.TRIGGERED, null);
        level.addFreshEntity(boss);
    }

    private void spawnCultistBossRoom(ServerLevel level, int cx, int cz, int exit) {
        messageNearby(level, "arcaneresearch.boss.crimson");
        int x = cx * 16 + 16;
        int y = 50;
        int z = cz * 16 + 16;
        for (int a = -4; a <= 4; a++) {
            for (int b = -4; b <= 4; b++) {
                if (((Math.abs(a) != 2 && Math.abs(b) != 2) || !level.getRandom().nextBoolean())
                        && ((Math.abs(a) != 3 && Math.abs(b) != 3) || level.getRandom().nextFloat() <= 0.33F)
                        && ((Math.abs(a) != 4 && Math.abs(b) != 4) || level.getRandom().nextFloat() <= 0.25F)) {
                    level.setBlock(new BlockPos(x + b, y + 1, z + a),
                            arcaneresearch.init.ModBlocks.ELDRITCH_STONE.get().defaultBlockState(), 3);
                }
            }
        }
        for (int a = 0; a < 5; a++) {
            for (int b = 0; b < 5; b++) {
                if (a == 0 || a == 4 || b == 0 || b == 4) {
                    level.setBlock(new BlockPos(x - 8 + b * 4, y + 2, z - 8 + a * 4),
                            arcaneresearch.init.ModBlocks.ANCIENT_STONE.get().defaultBlockState(), 3);
                    level.setBlock(new BlockPos(x - 8 + b * 4, y + 3, z - 8 + a * 4),
                            arcaneresearch.init.ModBlocks.ELDRITCH_STONE.get().defaultBlockState(), 3);
                    placeSlab(level, x - 8 + b * 4, y + 4, z - 8 + a * 4, false);
                    level.setBlock(new BlockPos(x - 8 + b * 4, y + 10, z - 8 + a * 4),
                            arcaneresearch.init.ModBlocks.ANCIENT_STONE.get().defaultBlockState(), 3);
                    level.setBlock(new BlockPos(x - 8 + b * 4, y + 9, z - 8 + a * 4),
                            arcaneresearch.init.ModBlocks.ELDRITCH_STONE.get().defaultBlockState(), 3);
                    placeSlab(level, x - 8 + b * 4, y + 8, z - 8 + a * 4, true);
                }
            }
        }
        EntityCultistPortalGreater boss = new EntityCultistPortalGreater(level);
        boss.snapTo(x + 0.5D, y + 2, z + 0.5D, 0.0F, 0.0F);
        boss.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(x, y + 2, z)), EntitySpawnReason.TRIGGERED, null);
        level.addFreshEntity(boss);
    }

    private void spawnTaintBossRoom(ServerLevel level, int cx, int cz, int exit) {
        messageNearby(level, "arcaneresearch.boss.taint");
        int x = cx * 16 + 16;
        int y = 50;
        int z = cz * 16 + 16;
        for (int a = -12; a <= 12; a++) {
            for (int b = -12; b <= 12; b++) {
                arcaneresearch.common.lib.utils.Utils.setBiomeAt(level, x + b, z + a,
                        arcaneresearch.common.world.biomes.BiomeHandler.TAINT);
                for (int c = 0; c < 9; c++) {
                    BlockPos p = new BlockPos(x + b, y + 2 + c, z + a);
                    if (level.getBlockState(p).isAir() && GenCommonIsAdjacentToSolid(level, p) && level.getRandom().nextInt(3) != 0) {
                        BlockState fibre = arcaneresearch.init.ModBlocks.TAINT_FIBRE.get().defaultBlockState();
                        level.setBlock(p, fibre, 3);
                    }
                }
                if (level.getRandom().nextFloat() < 0.15D) {
                    level.setBlock(new BlockPos(x + b, y + 2, z + a),
                            arcaneresearch.init.ModBlocks.TAINT_CRUST.get().defaultBlockState(), 3);
                    if (level.getRandom().nextFloat() < 0.2D) {
                        level.setBlock(new BlockPos(x + b, y + 3, z + a),
                                arcaneresearch.init.ModBlocks.TAINT_CRUST.get().defaultBlockState(), 3);
                    }
                }
                if (((Math.abs(a) != 4 && Math.abs(b) != 4) || !level.getRandom().nextBoolean())
                        && ((Math.abs(a) < 5 && Math.abs(b) < 5) || level.getRandom().nextFloat() <= 0.33F)
                        && ((Math.abs(a) < 7 && Math.abs(b) < 7) || level.getRandom().nextFloat() <= 0.25F)) {
                    level.setBlock(new BlockPos(x + b, y + 1, z + a),
                            arcaneresearch.init.ModBlocks.TAINT_SOIL.get().defaultBlockState(), 3);
                }
            }
        }

        EntityTaintacle boss1 = (level.getDifficulty() != net.minecraft.world.Difficulty.HARD)
                ? new EntityTaintacle(level) : new EntityTaintacleGiant(level);
        boss1.snapTo(x + 0.5D, y + 3, z + 0.5D, 0.0F, 0.0F);
        arcaneresearch.common.lib.utils.EntityUtils.makeChampion(boss1, true);
        level.addFreshEntity(boss1);

        EntityTaintacle boss2 = level.getRandom().nextBoolean() ? new EntityTaintacle(level) : new EntityTaintacleGiant(level);
        boss2.snapTo(x + 3.5D, y + 3, z + 3.5D, 0.0F, 0.0F);
        arcaneresearch.common.lib.utils.EntityUtils.makeChampion(boss2, true);
        level.addFreshEntity(boss2);

        EntityTaintacle boss3 = (boss2 instanceof EntityTaintacleGiant) ? new EntityTaintacle(level) : new EntityTaintacleGiant(level);
        boss3.snapTo(x - 2.5D, y + 3, z + 3.5D, 0.0F, 0.0F);
        arcaneresearch.common.lib.utils.EntityUtils.makeChampion(boss3, true);
        level.addFreshEntity(boss3);

        EntityTaintacle boss4 = level.getRandom().nextBoolean() ? new EntityTaintacle(level) : new EntityTaintacleGiant(level);
        boss4.snapTo(x + 3.5D, y + 3, z - 2.5D, 0.0F, 0.0F);
        arcaneresearch.common.lib.utils.EntityUtils.makeChampion(boss4, true);
        level.addFreshEntity(boss4);

        EntityTaintacle boss5 = (boss4 instanceof EntityTaintacleGiant) ? new EntityTaintacle(level) : new EntityTaintacleGiant(level);
        boss5.snapTo(x - 2.5D, y + 3, z - 2.5D, 0.0F, 0.0F);
        arcaneresearch.common.lib.utils.EntityUtils.makeChampion(boss5, true);
        level.addFreshEntity(boss5);
    }

    private void placePedestal(ServerLevel level, int x, int y, int z) {
        for (int a = 0; a < 3; a++) {
            for (int b = 0; b < 3; b++) {
                int v = PED[a][b];
                BlockPos p = new BlockPos(x - 1 + b, y + 2, z - 1 + a);
                if (v < 0) {
                    level.setBlock(p, arcaneresearch.init.ModBlocks.GLOWING_CRUSTED_STONE.get().defaultBlockState(), 3);
                } else {
                    BlockState stairs = StructureHelper.state("arcaneresearch:ancient_stone_stairs");
                    net.minecraft.core.Direction facing = switch (v & 3) {
                        case 0 -> net.minecraft.core.Direction.EAST;
                        case 1 -> net.minecraft.core.Direction.WEST;
                        case 2 -> net.minecraft.core.Direction.SOUTH;
                        case 3 -> net.minecraft.core.Direction.NORTH;
                        default -> net.minecraft.core.Direction.NORTH;
                    };
                    if (stairs.hasProperty(net.minecraft.world.level.block.StairBlock.FACING)) {
                        stairs = stairs.setValue(net.minecraft.world.level.block.StairBlock.FACING, facing);
                    }
                    if (stairs.hasProperty(net.minecraft.world.level.block.StairBlock.HALF)) {
                        stairs = stairs.setValue(net.minecraft.world.level.block.StairBlock.HALF,
                                (v & 4) != 0 ? net.minecraft.world.level.block.state.properties.Half.TOP
                                        : net.minecraft.world.level.block.state.properties.Half.BOTTOM);
                    }
                    level.setBlock(p, stairs, 3);
                }
            }
        }
    }

    private void placeUrnOrCrate(ServerLevel level, int x, int y, int z) {
        float rr = level.getRandom().nextFloat();
        int md = (rr < 0.1F) ? 2 : ((rr < 0.3F) ? 1 : 0);
        boolean crate = level.getRandom().nextFloat() < 0.3F;
        level.setBlock(new BlockPos(x, y, z), crate ? lootCrate(md) : lootUrn(md), 3);
    }

    private void placeTrap(ServerLevel level, int x, int y, int z) {
        level.setBlock(new BlockPos(x, y, z),
                arcaneresearch.common.blocks.aura.AuraBlocks.ELDRITCH_TRAP.get().defaultBlockState(), 3);
    }

    private void placeSlab(ServerLevel level, int x, int y, int z, boolean top) {
        BlockState slab = arcaneresearch.init.ModBlocks.ELDRITCH_STONE_SLAB.get().defaultBlockState();
        if (slab.hasProperty(net.minecraft.world.level.block.SlabBlock.TYPE)) {
            slab = slab.setValue(net.minecraft.world.level.block.SlabBlock.TYPE,
                    top ? net.minecraft.world.level.block.state.properties.SlabType.TOP
                            : net.minecraft.world.level.block.state.properties.SlabType.BOTTOM);
        }
        level.setBlock(new BlockPos(x, y, z), slab, 3);
    }

    private void setCosmetic15(ServerLevel level, int x, int y, int z) {
        level.setBlock(new BlockPos(x, y, z), StructureHelper.state("arcaneresearch:ancient_stone_tile"), 3);
    }

    private static BlockState lootCrate(int md) {
        return switch (md) {
            case 0 -> StructureHelper.state("arcaneresearch:loot_crate_common");
            case 1 -> StructureHelper.state("arcaneresearch:loot_crate_uncommon");
            default -> StructureHelper.state("arcaneresearch:loot_crate_rare");
        };
    }

    private static BlockState lootUrn(int md) {
        return switch (md) {
            case 0 -> StructureHelper.state("arcaneresearch:loot_urn_common");
            case 1 -> StructureHelper.state("arcaneresearch:loot_urn_uncommon");
            default -> StructureHelper.state("arcaneresearch:loot_urn_rare");
        };
    }

    private static boolean GenCommonIsAdjacentToSolid(ServerLevel level, BlockPos pos) {
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            BlockPos p = pos.relative(dir);
            if (level.getBlockState(p).isSolidRender()) return true;
        }
        return false;
    }

    private void messageNearby(ServerLevel level, String key) {
        AABB box = new AABB(worldPosition).inflate(32.0D);
        for (var player : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, box)) {
            player.sendSystemMessage(Component.translatable(key));
        }
    }

    private void clearVoidDoors(ServerLevel level) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    p.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    BlockState st = level.getBlockState(p);
                    if (st.is(arcaneresearch.common.blocks.aura.AuraBlocks.AIRY.get())) {
                        level.removeBlock(p, false);
                    }
                }
            }
        }
    }

    public byte getFacing() {
        return facing;
    }

    public void setFacing(byte face) {
        this.facing = face;
        setChanged();
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.hasProperty(arcaneresearch.common.blocks.aura.EldritchLockBlock.FACING)) {
                net.minecraft.core.Direction dir = net.minecraft.core.Direction.from3DDataValue(face & 7);
                if (dir.getAxis().isHorizontal()) {
                    state = state.setValue(arcaneresearch.common.blocks.aura.EldritchLockBlock.FACING, dir);
                    level.setBlock(worldPosition, state, 3);
                }
            }
            BlockState s2 = level.getBlockState(worldPosition);
            level.sendBlockUpdated(worldPosition, s2, s2, 3);
        }
    }

    @Override
    protected void writeSyncNBT(CompoundTag tag) {
        super.writeSyncNBT(tag);
        tag.putByte("facing", facing);
        tag.putInt("count", count);
    }

    @Override
    protected void readSyncNBT(CompoundTag tag) {
        super.readSyncNBT(tag);
        facing = tag.getByteOr("facing", (byte)0);
        count = tag.getIntOr("count", 0);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        portSaveExtra(tag);
        output.store(WholeTagCodec.MAP_CODEC, tag);
    }

    private void portSaveExtra(CompoundTag tag) {
        tag.putByte("facing", facing);
        tag.putInt("count", count);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        input.read(WholeTagCodec.MAP_CODEC).ifPresent(this::portLoadExtra);
    }

    private void portLoadExtra(CompoundTag tag) {
        facing = tag.getByteOr("facing", (byte)0);
        if (tag.contains("count")) count = tag.getIntOr("count", 0);
    }
}
