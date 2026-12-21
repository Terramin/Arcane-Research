package arcaneresearch.api.research;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;

import java.util.ArrayList;
import java.util.List;

public class ScanningManager {

    /** Reaches the same distance as the thaumometer interaction range. */
    private static final double SCAN_REACH = 9.0D;

    /**
     * The one registry of scan things.
     *
     * <p>Registration order is the matching order; the first matching thing
     * with a non-empty research key is the "primary" key of a target. The
     * list is copy-on-write so it can be iterated safely from both game
     * threads while a reload registers entries.</p>
     */
    private static final List<IScanThing> things = new java.util.concurrent.CopyOnWriteArrayList<>();

    public static void addScannableThing(IScanThing obj) {
        if (obj != null) {
            things.add(obj);
        }
    }

    public static boolean removeScannableThing(IScanThing obj) {
        return things.remove(obj);
    }

    /** Clears the registry (data reloads re-register everything). */
    public static void clearScannableThings() {
        things.clear();
    }

    /** Read-only snapshot of the registered things, in matching order. */
    public static List<IScanThing> getScannableThings() {
        return List.copyOf(things);
    }

    /**
     * All non-empty research keys of the things matching this object, in
     * registration order. Pure: {@code checkThing}/{@code getResearchKey}
     * must not have side effects.
     */
    public static List<String> researchKeys(Player player, Object object) {
        List<String> keys = new ArrayList<>();
        if (player == null) {
            return keys;
        }
        for (IScanThing thing : things) {
            try {
                if (thing.checkThing(player, object)) {
                    String key = thing.getResearchKey(player, object);
                    if (key != null && !key.isEmpty() && !keys.contains(key)) {
                        keys.add(key);
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return keys;
    }

    /** The first research key {@link #researchKeys} would return, or "". */
    public static String primaryResearchKey(Player player, Object object) {
        if (player == null) {
            return "";
        }
        for (IScanThing thing : things) {
            try {
                if (thing.checkThing(player, object)) {
                    String key = thing.getResearchKey(player, object);
                    if (key != null && !key.isEmpty()) {
                        return key;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    public static void scanTheThing(Player player, Object object) {
        scanTheThing(player, object, false);
    }

    public static void scanTheThing(Player player, Object object, boolean silent) {
        boolean found = false;
        boolean suppress = false;

        for (IScanThing thing : things) {
            if (thing.checkThing(player, object)) {
                String researchKey = thing.getResearchKey(player, object);

                if (researchKey == null || researchKey.isEmpty() || progressResearch(player, researchKey)) {
                    if (researchKey == null || researchKey.isEmpty()) {
                        suppress = true;
                    }
                    found = true;
                    thing.onSuccess(player, object);
                }
            }
        }

        if (!suppress && !silent) {
            if (!found) {
                sendMessage(player, Component.literal("\u00a75\u00a7o")
                        .append(Component.translatable("arcaneresearch.unknownobject")), true);
            } else {
                sendMessage(player, Component.literal("\u00a7a\u00a7o")
                        .append(Component.translatable("arcaneresearch.knownobject")), true);
            }
        }

        if (object instanceof BlockPos pos) {
            Level level = player.level();
            var blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {


                ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, Direction.UP);
                if (handler != null) {
                    int scanned = 0;
                    for (int slot = 0; slot < handler.size(); slot++) {
                        ItemStack stack = handler.getResource(slot).toStack(handler.getAmountAsInt(slot));
                        if (!stack.isEmpty()) {
                            scanTheThing(player, stack, silent);
                            scanned++;
                        }


                        if (scanned >= 100) {
                            sendMessage(player, Component.literal("\u00a75\u00a7o")
                                    .append(Component.translatable("arcaneresearch.invtoolarge")), true);
                            break;
                        }
                    }
                }
            }
        }
    }

    public static boolean isThingStillScannable(Player player, Object object) {
        for (IScanThing thing : things) {
            if (thing.checkThing(player, object)) {
                try {
                    String key = thing.getResearchKey(player, object);
                    if (key != null && !key.isEmpty()
                            && !ArcaneresearchCapabilities.isResearchKnown(player, key)) {
                        return true;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return false;
    }

    public static ItemStack getItemFromParams(Player player, Object obj) {
        ItemStack result = ItemStack.EMPTY;

        if (obj instanceof ItemStack stack) {
            result = stack;
        } else if (obj instanceof ItemEntity itemEntity && !itemEntity.getItem().isEmpty()) {
            result = itemEntity.getItem();
        } else if (obj instanceof BlockPos pos) {
            Level level = player.level();
            BlockState state = level.getBlockState(pos);

            BlockHitResult hit = rayTrace(player);
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                    && hit.getBlockPos().equals(pos)) {
                result = state.getCloneItemStack(pos, level, false, player);
            }
            if (result.isEmpty()) {
                result = state.getCloneItemStack(pos, level, false, player);
            }

            if (result.isEmpty()) {
                var fluidState = level.getFluidState(pos);
                if (fluidState.is(Fluids.WATER)) {
                    result = new ItemStack(Items.WATER_BUCKET);
                } else if (fluidState.is(Fluids.LAVA)) {
                    result = new ItemStack(Items.LAVA_BUCKET);
                }
            }
        }

        return result;
    }

     
    private static void sendMessage(Player player, Component message, boolean overlay) {
        if (overlay) {
            player.sendOverlayMessage(message);
        } else {
            player.sendSystemMessage(message);
        }
    }

    private static BlockHitResult rayTrace(Player player) {
        Vec3 eyePos = player.getEyePosition(0);
        Vec3 lookVec = player.getLookAngle();


        Vec3 endPos = eyePos.add(lookVec.x * SCAN_REACH, lookVec.y * SCAN_REACH, lookVec.z * SCAN_REACH);

        return player.level().clip(new ClipContext(
                eyePos, endPos,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY,
                player
        ));
    }

    private static boolean progressResearch(Player player, String researchKey) {


        if (arcaneresearch.api.ArcaneresearchApi.internalMethods != null) {
            return arcaneresearch.api.ArcaneresearchApi.internalMethods.progressResearch(player, researchKey);
        }
        arcaneresearch.api.capabilities.IPlayerKnowledge knowledge =
                ArcaneresearchCapabilities.getKnowledge(player);
        if (knowledge == null) {
            return false;
        }
        if (!knowledge.isResearchKnown(researchKey)) {
            knowledge.addResearch(researchKey);
            return true;
        }
        return false;
    }

    public static boolean knowsResearch(Player player, String researchKey) {
        return ArcaneresearchCapabilities.isResearchKnown(player, researchKey);
    }

    public static int getScannableCount() {
        return things.size();
    }
}