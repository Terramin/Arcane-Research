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
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import arcaneresearch.common.lib.capabilities.ArcaneresearchCapabilities;

import java.util.ArrayList;
import java.util.List;

public class ScanningManager {

    // TODO: Static list is never cleared; ConfigResearch.init() runs again on /reload and re-adds
    //  every scannable, so entries duplicate. Add clear()/dedupe (and thread-safe access).
    private static final List<IScanThing> things = new ArrayList<>();

    public static void addScannableThing(IScanThing obj) {
        things.add(obj);
    }

    public static boolean removeScannableThing(IScanThing obj) {
        return things.remove(obj);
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
                player.displayClientMessage(
                        Component.literal("\u00a75\u00a7o")
                                .append(Component.translatable("tc.unknownobject")),
                        true);
            } else {
                player.displayClientMessage(
                        Component.literal("\u00a7a\u00a7o")
                                .append(Component.translatable("tc.knownobject")),
                        true);
            }
        }

        if (object instanceof BlockPos pos) {
            Level level = player.level();
            var blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {
                // TODO: Only the UP side is queried; sided containers expose a partial view there
                //  (furnace UP = input only). Use side null or iterate all sides for the full inventory.
                blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP)
                        .ifPresent(handler -> {
                            int scanned = 0;
                            for (int slot = 0; slot < handler.getSlots(); slot++) {
                                ItemStack stack = handler.getStackInSlot(slot);
                                if (!stack.isEmpty()) {
                                    scanTheThing(player, stack, silent);
                                    scanned++;
                                }
                                // TODO: Warns after scanning the 100th item even if no items remain;
                                //  the message also ignores `silent`. Refine the limit check.
                                if (scanned >= 100) {
                                    player.displayClientMessage(
                                            Component.literal("\u00a75\u00a7o")
                                                    .append(Component.translatable("tc.invtoolarge")),
                                            true);
                                    break;
                                }
                            }
                        });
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
                result = state.getBlock().getCloneItemStack(state, hit, level, pos, player);
            }
            if (result.isEmpty()) {
                result = state.getBlock().getCloneItemStack(level, pos, state);
            }

            if (result.isEmpty()) {
                var fluidState = level.getFluidState(pos);
                if (fluidState.is(Fluids.WATER) || fluidState.is(Fluids.FLOWING_WATER)) {
                    result = new ItemStack(Items.WATER_BUCKET);
                } else if (fluidState.is(Fluids.LAVA) || fluidState.is(Fluids.FLOWING_LAVA)) {
                    result = new ItemStack(Items.LAVA_BUCKET);
                }
            }
        }

        return result;
    }

    private static BlockHitResult rayTrace(Player player) {
        Vec3 eyePos = player.getEyePosition(0);
        Vec3 lookVec = player.getLookAngle();
        // TODO: Hardcoded 4-block ray is shorter than the 9-block scan range, so hit context is
        //  lost for farther blocks; use the player's block reach or pass the caller's hit.
        Vec3 endPos = eyePos.add(lookVec.x * 4, lookVec.y * 4, lookVec.z * 4);

        return player.level().clip(new ClipContext(
                eyePos, endPos,
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY,
                player
        ));
    }

    private static boolean progressResearch(Player player, String researchKey) {
        // TODO: internalMethods is always non-null (defaults to the Dummy handler), so the
        //  fallback below is unreachable; test for DummyInternalMethodHandler instead.
        if (arcaneresearch.api.ArcaneresearchApi.internalMethods != null) {
            return arcaneresearch.api.ArcaneresearchApi.internalMethods.progressResearch(player, researchKey);
        }
        return ArcaneresearchCapabilities.getKnowledge(player)
                .map(k -> {
                    if (!k.isResearchKnown(researchKey)) {
                        k.addResearch(researchKey);
                        return true;
                    }
                    return false;
                })
                .orElse(false);
    }

    public static boolean knowsResearch(Player player, String researchKey) {
        return ArcaneresearchCapabilities.isResearchKnown(player, researchKey);
    }

    public static int getScannableCount() {
        return things.size();
    }
}