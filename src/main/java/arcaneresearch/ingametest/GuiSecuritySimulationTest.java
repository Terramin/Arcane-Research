package arcaneresearch.ingametest;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.crafting.CrucibleRecipe;
import arcaneresearch.api.golems.seals.ISealConfigFilter;
import arcaneresearch.api.golems.seals.ISealGui;
import arcaneresearch.common.golems.seals.SealEmpty;
import arcaneresearch.common.golems.seals.SealEntity;
import arcaneresearch.common.golems.seals.SealHandler;
import arcaneresearch.common.lib.network.misc.PacketSelectThaumotoriumRecipeToServer;
import arcaneresearch.common.menu.PechMenu;
import arcaneresearch.common.menu.SealMenu;
import arcaneresearch.common.menu.ThaumatoriumMenu;
import arcaneresearch.common.tiles.crafting.TileThaumatorium;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModEntities;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Permanent regression tests for the GUI-audit findings that are not purely
 * client-side: recipe-selection packet validation, seal menu validity and
 * authorization, and the Pech trade output merge.
 */
@EventBusSubscriber(modid = Arcaneresearch.MODID)
public final class GuiSecuritySimulationTest {

    private GuiSecuritySimulationTest() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.TEST_FUNCTION)) {
            return;
        }
        StructureUtils.testStructuresSourceDir = Path.of("ingametest");
        test(event, "thaumatorium_selection_requires_open_menu",
                GuiSecuritySimulationTest::thaumatoriumSelectionRequiresOpenMenu);
        test(event, "seal_menu_validity_follows_seal_and_range",
                GuiSecuritySimulationTest::sealMenuValidityFollowsSealAndRange);
        test(event, "seal_menu_changes_require_owner",
                GuiSecuritySimulationTest::sealMenuChangesRequireOwner);
        test(event, "pech_menu_merges_into_full_stack",
                GuiSecuritySimulationTest::pechMenuMergesIntoFullStack);
    }

    private static void test(RegisterEvent event, String name, Consumer<GameTestHelper> function) {
        event.register(Registries.TEST_FUNCTION,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, name),
                () -> function);
    }

    /**
     * A selection for a furnace may only be applied by a player who has that
     * furnace's menu open and is close enough; adding also requires the recipe
     * to be selectable by the sender.
     */
    public static void thaumatoriumSelectionRequiresOpenMenu(GameTestHelper helper) {
        BlockPos rel = new BlockPos(3, 1, 3);
        helper.setBlock(rel.below(), ModBlocks.CRUCIBLE.get());
        helper.setBlock(rel, ModBlocks.THAUMATORIUM.get());
        BlockPos pos = helper.absolutePos(rel);
        TileThaumatorium tile = helper.getBlockEntity(rel, TileThaumatorium.class);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        double nearX = rel.getX() + 0.5;
        double nearY = rel.getY() + 1.0;
        double nearZ = rel.getZ() + 0.5;
        player.setPos(origin.getX() + nearX, origin.getY() + nearY, origin.getZ() + nearZ);

        int hash = 424242;
        resetRecipes(tile, hash);

        // No menu open: rejected.
        sendSelection(player, pos, hash);
        helper.assertTrue(tile.recipeHash.contains(hash),
                "a selection without the furnace menu must be rejected");

        // Menu open, but the player is far away: rejected.
        ThaumatoriumMenu menu = new ThaumatoriumMenu(1, player.getInventory(), tile);
        player.containerMenu = menu;
        player.setPos(origin.getX() + 100.5, origin.getY() + 1.0, origin.getZ() + 100.5);
        sendSelection(player, pos, hash);
        helper.assertTrue(tile.recipeHash.contains(hash),
                "a selection from 100 blocks away must be rejected");

        // Menu open and in range: the legit removal still works.
        player.setPos(origin.getX() + nearX, origin.getY() + nearY, origin.getZ() + nearZ);
        sendSelection(player, pos, hash);
        helper.assertFalse(tile.recipeHash.contains(hash),
                "an in-range player with the menu open must still be able to remove a recipe");

        // Adding is limited to recipes the sender may select: an unknown
        // research entry is in the furnace list but not known by the player.
        tile.recipeHash = new ArrayList<>();
        tile.recipeEssentia = new ArrayList<>();
        tile.recipePlayer = new ArrayList<>();
        tile.recipes = new ArrayList<>();
        CrucibleRecipe locked = new CrucibleRecipe("arcaneresearch:regression_unknown_research",
                new ItemStack(Items.STONE), new ItemStack(Items.DIRT),
                new AspectList().add(Aspect.AIR, 1));
        tile.recipes.add(locked);
        tile.setItem(0, new ItemStack(Items.DIRT));
        sendSelection(player, pos, locked.hash);
        helper.assertFalse(tile.recipeHash.contains(locked.hash),
                "a recipe whose research the sender does not know must not be added");
        helper.succeed();
    }

    /** Walking away or losing the seal entity closes the seal menu. */
    public static void sealMenuValidityFollowsSealAndRange(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        BlockPos sealBlock = origin.offset(2, 1, 2);
        Direction face = Direction.UP;
        arcaneresearch.api.golems.seals.SealPos sealPos = new arcaneresearch.api.golems.seals.SealPos(sealBlock, face);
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
    public static void sealMenuChangesRequireOwner(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        arcaneresearch.api.golems.seals.SealPos sealPos =
                new arcaneresearch.api.golems.seals.SealPos(origin.offset(1, 1, 1), Direction.UP);
        SealEntity seal = new SealEntity(helper.getLevel(), sealPos, new SealEmpty());
        seal.setOwner(stranger.getUUID().toString());
        helper.assertTrue(SealHandler.addSealEntity(helper.getLevel(), seal),
                "could not register the seal for the test");
        try {
            player.setPos(origin.getX() + 1.5, origin.getY() + 1.0, origin.getZ() + 1.5);
            SealMenu menu = new SealMenu(3, player.getInventory(), seal);

            byte before = seal.getPriority();
            menu.clickMenuButton(player, 81);
            helper.assertValueEqual(seal.getPriority(), before,
                    "priority changed by a non-owner");

            menu.setCurrentCategory(ISealGui.CAT_FILTER);
            menu.setCarried(new ItemStack(Items.STONE));
            menu.clicked(0, 0, ContainerInput.PICKUP, player);
            ISealConfigFilter filter = (ISealConfigFilter) seal.getSeal();
            helper.assertTrue(filter.getInv().get(0).isEmpty(),
                    "a non-owner must not change the filter through a ghost slot");

            seal.setOwner(player.getUUID().toString());
            menu.clickMenuButton(player, 81);
            helper.assertValueEqual(seal.getPriority(), (byte) (before + 1),
                    "the owner must still be able to change the priority");
        } finally {
            SealHandler.removeSealEntity(helper.getLevel(), sealPos, true);
        }
        helper.succeed();
    }

    /** A full merge target (63 + 1) must be used instead of a further output slot. */
    public static void pechMenuMergesIntoFullStack(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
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

            helper.assertValueEqual(trade.getItem(1).getCount(), 64,
                    "stone merged into the 63 stack");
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

    private static void sendSelection(Player player, BlockPos pos, int recipeHash) {
        PacketSelectThaumotoriumRecipeToServer packet =
                new PacketSelectThaumotoriumRecipeToServer(player, pos, recipeHash);
        packet.handle(payloadContext(player));
    }

    private static IPayloadContext payloadContext(Player player) {
        return (IPayloadContext) Proxy.newProxyInstance(
                IPayloadContext.class.getClassLoader(),
                new Class<?>[]{IPayloadContext.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "player" -> player;
                    case "enqueueWork" -> {
                        ((Runnable) args[0]).run();
                        yield null;
                    }
                    default -> defaultValue(method.getReturnType());
                });
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0.0f;
        if (type == double.class) return 0.0d;
        if (type == char.class) return '\0';
        return null;
    }
}
