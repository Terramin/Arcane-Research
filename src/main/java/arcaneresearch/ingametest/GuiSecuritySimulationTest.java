package arcaneresearch.ingametest;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.CrucibleRecipe;
import arcaneresearch.api.golems.seals.ISealConfigFilter;
import arcaneresearch.api.golems.seals.ISealGui;
import arcaneresearch.api.golems.seals.SealPos;
import arcaneresearch.common.golems.seals.SealEmpty;
import arcaneresearch.common.golems.seals.SealEntity;
import arcaneresearch.common.golems.seals.SealHandler;
import arcaneresearch.common.lib.network.misc.PacketSelectThaumotoriumRecipeToServer;
import arcaneresearch.common.menu.PechMenu;
import arcaneresearch.common.menu.SealMenu;
import arcaneresearch.common.menu.ThaumatoriumMenu;
import arcaneresearch.common.tiles.crafting.TileThaumatorium;
import arcaneresearch.common.tiles.essentia.TileAlembic;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModEntities;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

/**
 * Permanent regression tests for the GUI-audit findings that are not purely
 * client-side: furnace essentia/facing rules, recipe-selection packet
 * validation, seal menu validity and authorization, and the Pech trade output
 * merge.
 */
@GameTestHolder(Arcaneresearch.MODID)
public final class GuiSecuritySimulationTest {

    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    private GuiSecuritySimulationTest() {
    }

    /** The facing side is the item output, not an essentia output, so tubes there may feed the furnace. */
    @GameTest(template = "warp_arena", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void thaumatoriumFacingSideAcceptsEssentia(GameTestHelper helper) {
        BlockPos rel = new BlockPos(2, 1, 2);
        helper.setBlock(rel.below(), ModBlocks.CRUCIBLE.get());
        helper.setBlock(rel, ModBlocks.THAUMATORIUM.get());
        TileThaumatorium tile = (TileThaumatorium) helper.getBlockEntity(rel);

        Direction facing = tile.getFacing();
        helper.assertTrue(facing != null, "the furnace must have a facing side");
        helper.assertTrue(tile.isConnectable(facing),
                "the item-output side (" + facing + ") must be connectable");
        helper.assertTrue(tile.canInputFrom(facing),
                "the item-output side (" + facing + ") must accept essentia");
        helper.assertFalse(tile.isConnectable(null),
                "a null side is not connectable");
        helper.assertFalse(tile.canInputFrom(null),
                "a null side cannot input essentia");
        helper.succeed();
    }

    /** The active craft must use its resolved recipe aspects, not the synchronized display list. */
    @GameTest(template = "warp_arena", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void thaumatoriumCraftUsesSelectedRecipeAspects(GameTestHelper helper) {
        BlockPos rel = new BlockPos(3, 2, 3);
        helper.setBlock(rel.below(2), Blocks.LAVA);
        helper.setBlock(rel.below(), ModBlocks.CRUCIBLE.get());
        helper.setBlock(rel, ModBlocks.THAUMATORIUM.get());
        TileThaumatorium tile = (TileThaumatorium) helper.getBlockEntity(rel);

        CrucibleRecipe recipe = new CrucibleRecipe("arcaneresearch:regression_craft_aspects",
                new ItemStack(Items.STONE), new ItemStack(Items.DIRT),
                new AspectList().add(Aspect.AIR, 1));

        tile.setItem(0, new ItemStack(Items.DIRT));
        // A hash the catalogue does not know: the display list stays empty while
        // the selected recipe is already resolved on the tile.
        tile.recipeHash = new ArrayList<>(List.of(424243));
        tile.recipeEssentia = new ArrayList<>();
        tile.recipePlayer = new ArrayList<>(List.of("owner"));
        tile.maxRecipes = 1;
        tile.currentCraft = 0;
        try {
            set(tile, "currentRecipe", recipe);
            // Heated, and the next tick is a craft tick.
            set(tile, "heated", true);
            set(tile, "counter", 4);
        } catch (Exception e) {
            throw new IllegalStateException("cannot prepare the furnace state", e);
        }

        TileThaumatorium.serverTick(helper.getLevel(), helper.absolutePos(rel), tile.getBlockState(), tile);

        helper.assertTrue(Aspect.AIR.equals(tile.currentSuction),
                "suction must come from the selected recipe's aspects, was " + tile.currentSuction);
        helper.succeed();
    }

    /** fill() must not take essentia from a tube when no recipe is resolved to accept it. */
    @GameTest(template = "warp_arena", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void thaumatoriumFillKeepsEssentiaWithoutRecipe(GameTestHelper helper) {
        BlockPos rel = new BlockPos(5, 1, 5);
        helper.setBlock(rel.below(), ModBlocks.CRUCIBLE.get());
        helper.setBlock(rel, ModBlocks.THAUMATORIUM.get());
        helper.setBlock(rel.east(), ModBlocks.ALEMBIC.get());
        TileThaumatorium tile = (TileThaumatorium) helper.getBlockEntity(rel);
        TileAlembic source = (TileAlembic) helper.getBlockEntity(rel.east());

        source.aspect = Aspect.AIR;
        source.amount = 5;
        tile.clearCurrentRecipe();
        tile.currentSuction = Aspect.AIR;

        try {
            Method fill = TileThaumatorium.class.getDeclaredMethod("fill");
            fill.setAccessible(true);
            fill.invoke(tile);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot invoke TileThaumatorium.fill", e);
        }

        helper.assertTrue(source.amount == 5,
                "essentia must stay in the source when no recipe accepts it, was " + source.amount);
        helper.succeed();
    }

    /**
     * A selection for a furnace may only be applied by a player who has that
     * furnace's menu open and is close enough; adding also requires the recipe
     * to be selectable by the sender.
     */
    @GameTest(template = "warp_arena", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void thaumatoriumSelectionRequiresOpenMenu(GameTestHelper helper) throws Exception {
        BlockPos rel = new BlockPos(3, 1, 3);
        helper.setBlock(rel.below(), ModBlocks.CRUCIBLE.get());
        helper.setBlock(rel, ModBlocks.THAUMATORIUM.get());
        BlockPos pos = helper.absolutePos(rel);
        TileThaumatorium tile = (TileThaumatorium) helper.getBlockEntity(rel);

        ServerPlayer player = mockServerPlayer(helper);
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        Vec3 near = new Vec3(origin.getX() + rel.getX() + 0.5,
                origin.getY() + rel.getY() + 1.0,
                origin.getZ() + rel.getZ() + 0.5);
        set(player, "position", near);

        int hash = 424242;
        resetRecipes(tile, hash);

        // No menu open: rejected.
        sendSelection(player, pos, hash);
        helper.assertTrue(tile.recipeHash.contains(hash),
                "a selection without the furnace menu must be rejected");

        // Menu open, but the player is far away: rejected.
        ThaumatoriumMenu menu = new ThaumatoriumMenu(1, player.getInventory(), tile);
        player.containerMenu = menu;
        set(player, "position", new Vec3(origin.getX() + 100.5, origin.getY() + 1.0, origin.getZ() + 100.5));
        sendSelection(player, pos, hash);
        helper.assertTrue(tile.recipeHash.contains(hash),
                "a selection from 100 blocks away must be rejected");

        // Menu open and in range: the legit removal still works.
        set(player, "position", near);
        sendSelection(player, pos, hash);
        helper.assertFalse(tile.recipeHash.contains(hash),
                "an in-range player with the menu open must still be able to remove a recipe");
        helper.succeed();
    }

    /** Walking away or losing the seal entity closes the seal menu. */
    @GameTest(template = "warp_arena", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void sealMenuValidityFollowsSealAndRange(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        SealPos sealPos = new SealPos(origin.offset(2, 1, 2), Direction.UP);
        SealEntity seal = new SealEntity(helper.getLevel(), sealPos, new SealEmpty());
        seal.setOwner(player.getUUID().toString());
        helper.assertTrue(SealHandler.addSealEntity(helper.getLevel(), seal),
                "could not register the seal for the test");
        try {
            SealMenu menu = new SealMenu(2, player.getInventory(), seal);

            player.setPos(origin.getX() + 2.5, origin.getY() + 1.0, origin.getZ() + 2.5);
            helper.assertTrue(menu.stillValid(player),
                    "the menu must stay valid for a nearby player while the seal exists");

            player.setPos(origin.getX() + 100.5, origin.getY() + 1.0, origin.getZ() + 100.5);
            helper.assertFalse(menu.stillValid(player),
                    "the menu must close when the player walks away");

            player.setPos(origin.getX() + 2.5, origin.getY() + 1.0, origin.getZ() + 2.5);
            SealHandler.removeSealEntity(helper.getLevel(), sealPos, true);
            helper.assertFalse(menu.stillValid(player),
                    "the menu must close when the seal is removed");
        } finally {
            SealHandler.removeSealEntity(helper.getLevel(), sealPos, true);
        }
        helper.succeed();
    }

    /** Only the seal owner may change its settings through the menu. */
    @GameTest(template = "warp_arena", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void sealMenuChangesRequireOwner(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        Player stranger = helper.makeMockPlayer();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        SealPos sealPos = new SealPos(origin.offset(1, 1, 1), Direction.UP);
        SealEntity seal = new SealEntity(helper.getLevel(), sealPos, new SealEmpty());
        seal.setOwner(stranger.getUUID().toString());
        helper.assertTrue(SealHandler.addSealEntity(helper.getLevel(), seal),
                "could not register the seal for the test");
        try {
            player.setPos(origin.getX() + 1.5, origin.getY() + 1.0, origin.getZ() + 1.5);
            SealMenu menu = new SealMenu(3, player.getInventory(), seal);

            byte before = seal.getPriority();
            menu.clickMenuButton(player, 81);
            helper.assertTrue(seal.getPriority() == before,
                    "priority changed by a non-owner: " + before + " -> " + seal.getPriority());

            menu.setCurrentCategory(ISealGui.CAT_FILTER);
            menu.setCarried(new ItemStack(Items.STONE));
            menu.clicked(0, 0, ClickType.PICKUP, player);
            ISealConfigFilter filter = (ISealConfigFilter) seal.getSeal();
            helper.assertTrue(filter.getInv().get(0).isEmpty(),
                    "a non-owner must not change the filter through a ghost slot");

            seal.setOwner(player.getUUID().toString());
            menu.clickMenuButton(player, 81);
            helper.assertTrue(seal.getPriority() == (byte) (before + 1),
                    "the owner must still be able to change the priority, was " + seal.getPriority());
        } finally {
            SealHandler.removeSealEntity(helper.getLevel(), sealPos, true);
        }
        helper.succeed();
    }

    /** A full merge target (63 + 1) must be used instead of a further output slot. */
    @GameTest(template = "warp_arena", timeoutTicks = 200)
    @PrefixGameTestTemplate(false)
    public static void pechMenuMergesIntoFullStack(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos rel = new BlockPos(6, 1, 6);
        Entity pech = helper.spawn(ModEntities.PECH.get(), rel);
        if (!(pech instanceof arcaneresearch.common.entities.monster.EntityPech pechEntity)) {
            pech.discard();
            helper.fail("spawned entity is not an EntityPech");
            return;
        }
        try {
            PechMenu menu = new PechMenu(4, player.getInventory(), pechEntity);
            Container trade = menu.getTradeInventory();
            trade.setItem(1, new ItemStack(Items.STONE, 63));
            trade.setItem(2, new ItemStack(Items.DIRT, 1));
            trade.setItem(3, new ItemStack(Items.DIRT, 1));
            trade.setItem(4, new ItemStack(Items.DIRT, 1));

            try {
                Method addStack = PechMenu.class.getDeclaredMethod("addStack", ItemStack.class);
                addStack.setAccessible(true);
                addStack.invoke(menu, new ItemStack(Items.STONE, 1));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("cannot invoke PechMenu.addStack", e);
            }

            helper.assertTrue(trade.getItem(1).getCount() == 64,
                    "63 + 1 must merge into the existing stack, was " + trade.getItem(1).getCount());
            helper.assertTrue(trade.getItem(2).is(Items.DIRT),
                    "the next output slot must not be consumed by the merge");
        } finally {
            pechEntity.discard();
        }
        helper.succeed();
    }

    private static void resetRecipes(TileThaumatorium tile, int hash) {
        tile.recipeHash = new ArrayList<>(List.of(hash));
        tile.recipeEssentia = new ArrayList<>(List.of(new AspectList().add(Aspect.AIR, 1)));
        tile.recipePlayer = new ArrayList<>(List.of("owner"));
        tile.maxRecipes = 1;
    }

    private static void sendSelection(ServerPlayer player, BlockPos pos, int recipeHash) throws Exception {
        PacketSelectThaumotoriumRecipeToServer packet =
                new PacketSelectThaumotoriumRecipeToServer(player, pos, recipeHash);
        NetworkEvent.Context context = networkContext(player);
        PacketSelectThaumotoriumRecipeToServer.handle(packet, () -> context);
    }

    /** A real ServerPlayer object bound to the GameTest level without a network connection. */
    private static ServerPlayer mockServerPlayer(GameTestHelper helper) throws Exception {
        ServerPlayer player = allocate(ServerPlayer.class);
        set(player, "level", helper.getLevel());
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        set(player, "position", new Vec3(origin.getX() + 0.5, origin.getY() + 1, origin.getZ() + 0.5));
        set(player, "persistentData", new CompoundTag());
        set(player, "inventory", new Inventory(player));
        return player;
    }

    /** A network context whose sender is the given player, without a real connection. */
    private static NetworkEvent.Context networkContext(ServerPlayer player) throws Exception {
        NetworkEvent.Context context = allocate(NetworkEvent.Context.class);
        Object listener = allocate(Class.forName("net.minecraft.server.network.ServerGamePacketListenerImpl"));
        set(listener, "player", player);
        Object connection = allocate(Class.forName("net.minecraft.network.Connection"));
        set(connection, "packetListener", listener);
        set(context, "networkManager", connection);
        set(context, "networkDirection", NetworkDirection.PLAY_TO_SERVER);
        set(context, "packetHandled", false);
        return context;
    }

    private static Field field(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new IllegalArgumentException("No field '" + name + "' on " + type.getName());
    }

    private static void set(Object target, String name, Object value) throws Exception {
        field(target.getClass(), name).set(target, value);
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocate(Class<T> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        try {
            return (T) allocateInstance.invoke(unsafe, type);
        } catch (InvocationTargetException e) {
            throw e.getCause() instanceof Exception exception
                    ? exception
                    : new IllegalStateException(e.getCause());
        }
    }
}
