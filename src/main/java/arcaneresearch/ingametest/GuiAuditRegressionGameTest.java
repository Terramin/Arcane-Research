package arcaneresearch.ingametest;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.research.theorycraft.ResearchTableData;
import arcaneresearch.api.research.theorycraft.TheorycraftCard;
import arcaneresearch.common.items.casters.ItemFocusPouch;
import arcaneresearch.common.menu.FocusPouchMenu;
import arcaneresearch.common.menu.ResearchTableMenu;
import arcaneresearch.common.tiles.crafting.TileResearchTable;
import arcaneresearch.discovered.scan.ScanWallet;
import arcaneresearch.discovered.table.HexEconomy;
import arcaneresearch.discovered.table.HexNoteTableBlock;
import arcaneresearch.discovered.table.HexNoteTableTile;
import arcaneresearch.discovered.table.HexResearchTableMenu;
import arcaneresearch.discovered.table.HexTableRegistry;
import arcaneresearch.init.ModBlocks;
import arcaneresearch.init.ModItems;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Permanent regression tests for the GUI-audit findings. Each scenario is a
 * self-contained GameTest and asserts the fixed behaviour, so it fails on the
 * old (buggy) implementation and passes after the fix.
 */
@GameTestHolder(Arcaneresearch.MODID)
public final class GuiAuditRegressionGameTest {

    static {
        StructureUtils.testStructuresDir = "ingametest";
    }

    public GuiAuditRegressionGameTest() {
    }

    // ------------------------------------------------------------------ helpers

    private static Player mockPlayer(GameTestHelper helper) {
        Player player = helper.makeMockPlayer();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        player.setPos(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 0.5D);
        player.getInventory().clearContent();
        return player;
    }

    private static TileResearchTable researchTable(GameTestHelper helper, BlockPos rel) {
        helper.setBlock(rel, ModBlocks.RESEARCH_TABLE.get());
        BlockEntity be = helper.getBlockEntity(rel);
        if (!(be instanceof TileResearchTable tile)) {
            helper.fail("research table block entity missing at " + rel);
            throw new IllegalStateException("missing research table");
        }
        return tile;
    }

    private static int count(Player player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    // ------------------------------------------------------------------ findings

    /**
     * Finding 1: shift-clicking a damageable item that is not scribe tools must
     * fall through to the normal inventory ranges instead of being routed into
     * the scribe-tools-only slot 0 (where it silently vanished from the cursor).
     */
    @GameTest(template = "warp_arena", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void researchShiftClickDamageableItem(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        ResearchTableMenu menu = new ResearchTableMenu(101, player.getInventory(),
                researchTable(helper, new BlockPos(1, 1, 1)));

        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND_PICKAXE));
        ItemStack moved = menu.quickMoveStack(player, 2);

        helper.assertFalse(moved.isEmpty(),
                "shift-clicking a damageable non-scribe item must move it");
        helper.assertTrue(player.getInventory().getItem(9).isEmpty(),
                "the source inventory slot must be emptied");
        helper.assertTrue(count(player, Items.DIAMOND_PICKAXE) == 1,
                "the pickaxe must be somewhere in the player inventory exactly once");

        // Scribe tools must still be routed into slot 0.
        player.getInventory().setItem(10, new ItemStack(ModItems.SCRIBING_TOOLS.get()));
        menu.quickMoveStack(player, 3);
        helper.assertTrue(menu.getSlot(0).getItem().is(ModItems.SCRIBING_TOOLS.get()),
                "scribe tools must still go into the scribing tools slot");

        player.getInventory().clearContent();
        helper.succeed();
    }

    /**
     * Finding 2: card activation has to validate (already selected, enough
     * inspiration), run the card, and only then consume the required items.
     */
    @GameTest(template = "warp_arena", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void researchCardActivationGuards(GameTestHelper helper) {
        TileResearchTable tile = researchTable(helper, new BlockPos(2, 1, 1));

        // (a) Not enough inspiration: rejected before the card runs.
        Player player = mockPlayer(helper);
        ResearchTableMenu menu = new ResearchTableMenu(110, player.getInventory(), tile);
        AtomicBoolean activated = new AtomicBoolean();
        ResearchTableData data = theoryData(tile, card(2, activated, true, null, null), false);
        data.inspiration = 0;
        data.inspirationStart = 5;
        boolean clicked = menu.clickMenuButton(player, 4);
        tile.data = null;
        helper.assertFalse(clicked, "a card that costs more inspiration than available must be rejected");
        helper.assertTrue(data.inspiration == 0,
                "inspiration must stay 0, was " + data.inspiration);
        helper.assertFalse(data.cardChoices.get(0).selected,
                "a rejected card must not be marked selected");
        helper.assertFalse(activated.get(), "the card must not run when it is too expensive");

        // (b) Already selected: rejected without running the card again.
        player = mockPlayer(helper);
        menu = new ResearchTableMenu(111, player.getInventory(), tile);
        activated.set(false);
        data = theoryData(tile, card(1, activated, true, null, null), true);
        data.inspiration = 5;
        clicked = menu.clickMenuButton(player, 4);
        tile.data = null;
        helper.assertFalse(clicked, "an already selected card must be rejected");
        helper.assertTrue(data.inspiration == 5,
                "inspiration must not change for an already selected card, was " + data.inspiration);
        helper.assertFalse(activated.get(), "an already selected card must not run again");

        // (c) A failing card must not consume the required item.
        player = mockPlayer(helper);
        menu = new ResearchTableMenu(112, player.getInventory(), tile);
        player.getInventory().setItem(0, new ItemStack(Items.DIRT));
        activated.set(false);
        data = theoryData(tile, card(1, activated, false,
                new ItemStack[]{new ItemStack(Items.DIRT)}, new boolean[]{true}), false);
        data.inspiration = 5;
        clicked = menu.clickMenuButton(player, 4);
        tile.data = null;
        helper.assertFalse(clicked, "a card whose activation failed must report failure");
        helper.assertTrue(player.getInventory().getItem(0).is(Items.DIRT),
                "the required item must not be consumed when activation fails");
        helper.assertTrue(data.inspiration == 5,
                "inspiration must not change when activation fails, was " + data.inspiration);

        // (d) A throwing card must not consume the required item either.
        player = mockPlayer(helper);
        menu = new ResearchTableMenu(113, player.getInventory(), tile);
        player.getInventory().setItem(0, new ItemStack(Items.DIRT));
        TheorycraftCard throwing = new TheorycraftCard() {
            @Override
            public int getInspirationCost() {
                return 1;
            }

            @Override
            public String getLocalizedName() {
                return "regression-throwing";
            }

            @Override
            public String getLocalizedText() {
                return "regression-throwing";
            }

            @Override
            public ItemStack[] getRequiredItems() {
                return new ItemStack[]{new ItemStack(Items.DIRT)};
            }

            @Override
            public boolean[] getRequiredItemsConsumed() {
                return new boolean[]{true};
            }

            @Override
            public boolean activate(Player player, ResearchTableData data) {
                throw new IllegalStateException("injected card failure");
            }
        };
        data = theoryData(tile, throwing, false);
        data.inspiration = 5;
        clicked = menu.clickMenuButton(player, 4);
        tile.data = null;
        helper.assertFalse(clicked, "a throwing card must report failure");
        helper.assertTrue(player.getInventory().getItem(0).is(Items.DIRT),
                "the required item must not be consumed when activation throws");
        helper.assertTrue(data.inspiration == 5,
                "inspiration must not change when activation throws, was " + data.inspiration);

        // (e) A successful card consumes the item, is selected and pays its cost.
        player = mockPlayer(helper);
        menu = new ResearchTableMenu(114, player.getInventory(), tile);
        player.getInventory().setItem(0, new ItemStack(Items.DIRT));
        activated.set(false);
        data = theoryData(tile, card(1, activated, true,
                new ItemStack[]{new ItemStack(Items.DIRT)}, new boolean[]{true}), false);
        data.inspiration = 2;
        clicked = menu.clickMenuButton(player, 4);
        tile.data = null;
        helper.assertTrue(clicked, "a valid card must activate");
        helper.assertTrue(activated.get(), "the card must run exactly once");
        helper.assertTrue(data.cardChoices.get(0).selected, "the card must be marked selected");
        helper.assertTrue(data.inspiration == 1,
                "inspiration must be 1 after paying one, was " + data.inspiration);
        helper.assertTrue(player.getInventory().getItem(0).isEmpty(),
                "the required item must be consumed on success");

        // (f) A card that spends inspiration itself can never drive it negative.
        player = mockPlayer(helper);
        menu = new ResearchTableMenu(115, player.getInventory(), tile);
        TheorycraftCard spender = new TheorycraftCard() {
            @Override
            public int getInspirationCost() {
                return 1;
            }

            @Override
            public String getLocalizedName() {
                return "regression-spender";
            }

            @Override
            public String getLocalizedText() {
                return "regression-spender";
            }

            @Override
            public boolean activate(Player player, ResearchTableData data) {
                data.inspiration = 0;
                return true;
            }
        };
        data = theoryData(tile, spender, false);
        data.inspiration = 2;
        menu.clickMenuButton(player, 4);
        tile.data = null;
        helper.assertTrue(data.inspiration >= 0,
                "inspiration must never go negative, was " + data.inspiration);

        helper.succeed();
    }

    /**
     * Finding 3: the client factory must survive a null buffer and a missing
     * block entity by binding a detached inventory instead of throwing.
     */
    @GameTest(template = "warp_arena", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void researchMenuClientFactory(GameTestHelper helper) {
        Player player = mockPlayer(helper);

        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        buffer.writeBlockPos(helper.absolutePos(new BlockPos(6, 1, 6)));
        ResearchTableMenu detached = new ResearchTableMenu(103, player.getInventory(), buffer);
        helper.assertTrue(detached.getBlockEntity() == null,
                "no block entity is expected at an empty position");
        helper.assertFalse(detached.stillValid(player),
                "a detached research menu must not stay valid");

        ResearchTableMenu nullBuffer = new ResearchTableMenu(104, player.getInventory(),
                (FriendlyByteBuf) null);
        helper.assertTrue(nullBuffer.getBlockEntity() == null,
                "a null buffer must produce a detached menu instead of throwing");

        helper.succeed();
    }

    /**
     * Finding 4: a hex research menu is only valid while it is bound to a real
     * table within range, and a detached fallback container returns its contents
     * when the menu closes.
     */
    @GameTest(template = "warp_arena", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void hexMenuBindingAndOwnership(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        BlockPos mainRel = new BlockPos(1, 1, 2);
        helper.setBlock(mainRel, HexTableRegistry.NOTE_BLOCK.defaultBlockState()
                .setValue(HexNoteTableBlock.PART, HexNoteTableBlock.Part.MAIN)
                .setValue(HexNoteTableBlock.FACING, Direction.NORTH));
        helper.setBlock(mainRel.north(), HexTableRegistry.NOTE_BLOCK.defaultBlockState()
                .setValue(HexNoteTableBlock.PART, HexNoteTableBlock.Part.SIDE)
                .setValue(HexNoteTableBlock.FACING, Direction.SOUTH));
        BlockEntity be = helper.getBlockEntity(mainRel);
        helper.assertTrue(be instanceof HexNoteTableTile, "hex note table block entity missing");
        HexNoteTableTile tile = (HexNoteTableTile) be;

        // A client menu that did bind the table is valid nearby and invalid far away.
        FriendlyByteBuf bound = new FriendlyByteBuf(Unpooled.buffer());
        bound.writeBlockPos(tile.getBlockPos());
        HexResearchTableMenu boundMenu = new HexResearchTableMenu(105, player.getInventory(), bound);
        helper.assertTrue(boundMenu.stillValid(player),
                "a menu bound to the nearby table must be valid");

        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        player.setPos(origin.getX() + 100.0D, origin.getY() + 1.0D, origin.getZ() + 100.0D);
        helper.assertFalse(boundMenu.stillValid(player),
                "a bound menu must be invalid when the player is out of range");
        player.setPos(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 0.5D);

        // A client menu that failed to bind the table is never valid, even nearby.
        FriendlyByteBuf unbound = new FriendlyByteBuf(Unpooled.buffer());
        unbound.writeBlockPos(helper.absolutePos(new BlockPos(10, 1, 10)));
        HexResearchTableMenu unboundMenu = new HexResearchTableMenu(106, player.getInventory(), unbound);
        helper.assertFalse(unboundMenu.stillValid(player),
                "an unbound menu must be invalid even when the player is nearby");

        // A null buffer position is never valid.
        HexResearchTableMenu noPos = new HexResearchTableMenu(HexTableRegistry.MENU, 107,
                player.getInventory(), (HexNoteTableTile) null);
        helper.assertFalse(noPos.stillValid(player),
                "a menu without a table position must be invalid");

        // The detached fallback container belongs to the menu: closing it gives
        // its contents back to the player instead of silently dropping them.
        player.getInventory().clearContent();
        noPos.getSlot(0).set(new ItemStack(Items.STONE));
        noPos.getSlot(1).set(new ItemStack(Items.DIRT));
        noPos.removed(player);
        int stone = count(player, Items.STONE);
        int dirt = count(player, Items.DIRT);
        helper.assertTrue(stone == 1 && dirt == 1,
                "detached menu contents must be returned to the player (stone=" + stone
                        + ", dirt=" + dirt + ")");
        helper.assertTrue(noPos.getSlot(0).getItem().isEmpty(),
                "returned stacks must be cleared from the menu");

        player.getInventory().clearContent();
        helper.succeed();
    }

    /**
     * Finding 5: when the wallet removal fails, no aspect may be placed for
     * free - the economy must report failure.
     */
    @GameTest(template = "warp_arena", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void hexEconomyWalletFailure(GameTestHelper helper) throws Exception {
        ServerPlayer player = mockServerPlayer(helper);
        Aspect aspect = Aspect.AIR;
        String key = aspect.getTag();
        if (key == null) {
            helper.fail("Aspect.AIR has no tag");
            return;
        }

        CompoundTag persistent = player.getPersistentData();
        CompoundTag wallet = new CompoundTag();
        wallet.put("aspects", new ThrowingAspectsTag(key));
        CompoundTag persisted = new CompoundTag();
        persisted.put("HexScanWallet", wallet);
        persistent.put(Player.PERSISTED_NBT_TAG, persisted);

        boolean taken = HexEconomy.takeAspect(player, (HexResearchTableMenu) null, aspect);
        int left = persisted.getCompound("HexScanWallet").getCompound("aspects").getInt(key);

        helper.assertFalse(taken,
                "takeAspect must refuse the aspect when the wallet removal fails");
        helper.assertTrue(left == 1,
                "the wallet must still hold the aspect, holds " + left);

        // The normal wallet path still works.
        persistent.remove(Player.PERSISTED_NBT_TAG);
        ScanWallet.add(player, aspect, 1);
        helper.assertTrue(HexEconomy.takeAspect(player, (HexResearchTableMenu) null, aspect),
                "a real wallet balance must still be spendable");
        helper.assertTrue(ScanWallet.getAmount(player, aspect) == 0,
                "the real wallet must be debited");

        persistent.remove(Player.PERSISTED_NBT_TAG);
        helper.succeed();
    }

    /**
     * Finding 6: stillValid must track the exact pouch stack the menu was
     * opened for, not just the item type.
     */
    @GameTest(template = "warp_arena", timeoutTicks = 400)
    @PrefixGameTestTemplate(false)
    public static void focusPouchIdentity(GameTestHelper helper) {
        Player player = mockPlayer(helper);
        if (!(ModItems.FOCUS_POUCH.get() instanceof ItemFocusPouch pouchItem)) {
            helper.fail("focus pouch item is not an ItemFocusPouch");
            return;
        }
        int selected = player.getInventory().selected;
        player.getInventory().setItem(selected, new ItemStack(pouchItem, 1));
        FocusPouchMenu menu = new FocusPouchMenu(108, player.getInventory(), InteractionHand.MAIN_HAND);

        helper.assertTrue(menu.stillValid(player), "the opened pouch must keep the menu valid");

        player.getInventory().setItem(selected, new ItemStack(pouchItem, 2));
        helper.assertFalse(menu.stillValid(player),
                "a different pouch stack (count 2) must invalidate the menu");

        player.getInventory().setItem(selected, ItemStack.EMPTY);
        helper.assertFalse(menu.stillValid(player),
                "an empty hand must invalidate the menu");

        player.getInventory().setItem(selected, new ItemStack(pouchItem, 1));
        helper.assertTrue(menu.stillValid(player),
                "the exact opened pouch stack must keep the menu valid again");

        player.getInventory().clearContent();
        helper.succeed();
    }

    // ------------------------------------------------------------------ card helpers

    private static ResearchTableData theoryData(TileResearchTable tile, TheorycraftCard card,
                                                boolean selected) {
        ResearchTableData data = new ResearchTableData(tile);
        data.inspirationStart = 5;
        data.cardChoices = new ArrayList<>();
        data.cardChoices.add(new ResearchTableData.CardChoice("regression", card, false, selected));
        tile.data = data;
        return data;
    }

    private static TheorycraftCard card(int cost, AtomicBoolean activated, boolean result,
                                        ItemStack[] required, boolean[] consumed) {
        return new TheorycraftCard() {
            @Override
            public int getInspirationCost() {
                return cost;
            }

            @Override
            public String getLocalizedName() {
                return "regression";
            }

            @Override
            public String getLocalizedText() {
                return "regression";
            }

            @Override
            public ItemStack[] getRequiredItems() {
                return required;
            }

            @Override
            public boolean[] getRequiredItemsConsumed() {
                return consumed;
            }

            @Override
            public boolean activate(Player player, ResearchTableData data) {
                activated.set(true);
                return result;
            }
        };
    }

    // ------------------------------------------------------------------ mocks

    /**
     * A real ServerPlayer object bound to the GameTest level without a network
     * connection, allocated without running a constructor.
     */
    private static ServerPlayer mockServerPlayer(GameTestHelper helper) throws Exception {
        ServerPlayer player = allocate(ServerPlayer.class);
        set(player, "level", helper.getLevel());
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        set(player, "position", new Vec3(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 0.5D));
        set(player, "persistentData", new CompoundTag());
        return player;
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

    /**
     * An aspects tag that reports one stored aspect but throws when the wallet
     * tries to actually remove it, simulating a failing {@code ScanWallet.remove}.
     */
    private static final class ThrowingAspectsTag extends CompoundTag {
        private final String key;

        private ThrowingAspectsTag(String key) {
            this.key = key;
        }

        @Override
        public int getInt(String name) {
            return this.key.equals(name) ? 1 : 0;
        }

        @Override
        public void putInt(String name, int value) {
            throw new IllegalStateException("injected wallet removal failure");
        }

        @Override
        public void remove(String name) {
            throw new IllegalStateException("injected wallet removal failure");
        }
    }
}
