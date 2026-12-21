package arcaneresearch.common.lib.scan;

import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.research.ScanningManager;
import arcaneresearch.common.lib.aura.INode;
import arcaneresearch.discovered.scan.ScanRewards;
import arcaneresearch.discovered.scan.ScanWallet;
import arcaneresearch.discovered.table.HexNoteTableBlock;
import arcaneresearch.invscan.InvScanServer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The one server-side scan path: validation, wallet, knowledge and reward.
 *
 * <p>Every scan request - the world study packet, the inventory slot scan and
 * the self scan - ends here. The client never mutates the wallet; it only
 * asks, and this class re-derives the target from the server's own world
 * before granting anything.</p>
 *
 * <p>Invariants:</p>
 * <ul>
 *   <li>a request without a held/carried thaumometer is ignored;</li>
 *   <li>the claimed target must be the target the server itself resolves
 *       (same position / entity, same kind) and within range;</li>
 *   <li>aspects and keys come from {@link ScanAspects}, the same resolution
 *       the client displays;</li>
 *   <li>a target is granted at most once ({@link ScanWallet#hasScanned}).</li>
 * </ul>
 */
public final class ScanService {

    private ScanService() {
    }

    /** Handles a completed world study (packet {@code study_complete}). */
    public static boolean completeStudy(ServerPlayer player, ScanTarget target) {
        if (player == null || target == null || target.isNone() || target.isSky()) {
            return false;
        }
        if (!ScanPlatform.holdingThaumometer(player)) {
            return false;
        }
        ScanTarget validated = validate(player, target);
        if (validated == null) {
            return false;
        }
        Level level = player.serverLevel();
        String key = ScanAspects.keyFor(level, validated, player);
        if (key.isEmpty()) {
            ScanPlatform.overlay(player, Component.translatable("arcaneresearch.unknownobject"));
            return false;
        }
        if (ScanWallet.hasScanned(player, key)) {
            return false;
        }
        AspectList aspects = ScanAspects.aspectsFor(level, validated, player);
        return ScanRewards.grant(player, key, aspects, false);
    }

    /** Handles scanning the stack under the cursor in a container screen. */
    public static boolean scanInventorySlot(ServerPlayer player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return false;
        }
        String key = InvScanServer.itemScanKey(stack);
        if (ScanWallet.hasScanned(player, key)) {
            return false;
        }
        AspectList aspects = ScanAspects.itemAspects(stack);
        if (aspects != null) {
            aspects = aspects.copy();
        }
        if (!ScanRewards.grant(player, key, aspects, true)) {
            return false;
        }
        ScanningManager.scanTheThing(player, stack, true);
        return true;
    }

    /** Handles scanning the player themself. */
    public static boolean scanSelf(ServerPlayer player) {
        if (player == null || ScanWallet.hasScanned(player, InvScanServer.SELF_KEY)) {
            return false;
        }
        AspectList aspects = ScanAspects.entityAspects(player);
        if (aspects != null) {
            aspects = aspects.copy();
        }
        if (!ScanRewards.grant(player, InvScanServer.SELF_KEY, aspects, true)) {
            return false;
        }
        ScanningManager.scanTheThing(player, player, true);
        return true;
    }

    /**
     * Re-resolves the claimed target on the server and returns the canonical
     * target, or null when the claim does not match the world.
     */
    @Nullable
    private static ScanTarget validate(ServerPlayer player, ScanTarget claimed) {
        try {
            Level level = player.serverLevel();
            return switch (claimed.kind()) {
                case BLOCK, NODE -> validateBlock(player, level, claimed);
                case ENTITY -> validateEntity(player, level, claimed);
                default -> null;
            };
        } catch (Exception e) {
            return null;
        }
    }

    @Nullable
    private static ScanTarget validateBlock(ServerPlayer player, Level level, ScanTarget claimed) {
        BlockPos pos = claimed.pos();
        if (pos == null) {
            return null;
        }
        if (player.getEyePosition().distanceTo(Vec3.atCenterOf(pos))
                > ScanResolver.RANGE + 1.0D) {
            return null;
        }
        BlockHitResult hit = ScanResolver.blockRay(level, player, ScanResolver.RANGE);
        if (hit == null || hit.getType() != HitResult.Type.BLOCK
                || !pos.equals(hit.getBlockPos())) {
            return null;
        }
        if (level.getBlockState(pos).getBlock() instanceof HexNoteTableBlock) {
            return null;
        }
        boolean node = level.getBlockEntity(pos) instanceof INode;
        ScanKind actual = node ? ScanKind.NODE : ScanKind.BLOCK;
        if (claimed.kind() != actual) {
            return null;
        }
        return node ? ScanTarget.node(pos) : ScanTarget.block(pos);
    }

    @Nullable
    private static ScanTarget validateEntity(ServerPlayer player, Level level, ScanTarget claimed) {
        Entity entity = claimed.entity();
        if (entity == null || entity.level() != level || !entity.isAlive()) {
            return null;
        }
        if (player.getEyePosition().distanceTo(entity.position())
                > ScanResolver.RANGE + entity.getBbHeight() + 1.0D) {
            return null;
        }
        Entity pointed = ScanPlatform.pointedEntity(level, player,
                ScanResolver.RANGE, ScanResolver.ENTITY_PADDING);
        return pointed == entity ? ScanTarget.entity(entity) : null;
    }
}
