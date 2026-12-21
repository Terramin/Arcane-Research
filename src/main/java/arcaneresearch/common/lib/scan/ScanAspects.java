package arcaneresearch.common.lib.scan;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectHelper;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.capabilities.ArcaneresearchCapabilities;
import arcaneresearch.common.lib.aura.INode;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import arcaneresearch.helper.RegsHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * The single aspect / research-key / knowledge resolution of the scan
 * subsystem.
 *
 * <p>Both the server reward path ({@link ScanService}) and every client
 * display (hand lens, HUD, inventory scan) call this class, which is the
 * invariant that makes "what you see" equal to "what you get". It uses the
 * public {@link AspectHelper} and
 * {@link ArcaneresearchCraftingManager#getObjectTags(ItemStack)} APIs - the
 * same resolution the aspect tooltip uses - and never re-implements them.</p>
 */
public final class ScanAspects {

    private ScanAspects() {
    }

    /** Canonical research key of an aspect: {@code !} + lower-case tag. */
    public static String aspectResearchKey(@Nullable Aspect aspect) {
        if (aspect == null || aspect.getTag() == null) {
            return "";
        }
        return "!" + aspect.getTag().toLowerCase(Locale.ROOT);
    }

    /** Whether the player has researched this aspect. */
    public static boolean isKnown(@Nullable Player player, @Nullable Aspect aspect) {
        if (player == null || aspect == null) {
            return false;
        }
        try {
            return ArcaneresearchCapabilities.isResearchKnown(player, aspectResearchKey(aspect));
        } catch (Exception e) {
            return false;
        }
    }

    /** Full item aspect resolution (the tooltip cascade), or null. */
    @Nullable
    public static AspectList itemAspects(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        try {
            AspectList aspects = ArcaneresearchCraftingManager.getObjectTags(stack);
            return aspects == null || aspects.isEmpty() ? null : aspects;
        } catch (Exception e) {
            return null;
        }
    }

    /** Entity aspects (players always read as {@code MAN}). */
    @Nullable
    public static AspectList entityAspects(@Nullable Entity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof Player) {
            AspectList man = new AspectList();
            man.add(Aspect.MAN, 4);
            return man;
        }
        try {
            return AspectHelper.getEntityAspects(entity);
        } catch (Exception e) {
            return null;
        }
    }

    /** The stack shown in the aspect tooltip for a block, with fallbacks. */
    public static ItemStack pickStack(Level level, BlockPos pos, Player viewer) {
        if (level == null || pos == null) {
            return ItemStack.EMPTY;
        }
        try {
            ItemStack stack = ScanPlatform.cloneStack(level, pos, viewer);
            if (stack != null && !stack.isEmpty()) {
                return stack;
            }
        } catch (Exception ignored) {
        }
        try {
            return new ItemStack(level.getBlockState(pos).getBlock().asItem());
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    /** Aspects of a block: clone stack first, plain block item as fallback. */
    @Nullable
    public static AspectList blockAspects(Level level, BlockPos pos, Player viewer) {
        if (level == null || pos == null) {
            return null;
        }
        AspectList aspects = itemAspects(pickStack(level, pos, viewer));
        if (aspects != null) {
            return aspects;
        }
        try {
            return itemAspects(new ItemStack(level.getBlockState(pos).getBlock()));
        } catch (Exception e) {
            return null;
        }
    }

    /** Aspects of an aura node, derived from its vis and node type. */
    @Nullable
    public static AspectList nodeAspects(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        try {
            if (!(level.getBlockEntity(pos) instanceof INode node)) {
                return null;
            }
            AspectList base;
            try {
                base = node.getAspects();
            } catch (Exception e) {
                base = null;
            }
            AspectList tags = new AspectList();
            if (base != null) {
                for (Aspect aspect : base.getAspectsSortedByName()) {
                    if (aspect == null) {
                        continue;
                    }
                    try {
                        tags.merge(aspect, Math.max(4, base.getAmount(aspect) / 10));
                    } catch (Exception ignored) {
                    }
                }
            }
            try {
                Object type = node.getNodeType();
                if (type != null) {
                    switch (type.toString()) {
                        case "UNSTABLE" -> tags.merge(Aspect.ENTROPY, 4);
                        case "HUNGRY", "TAINTED" -> tags.merge(Aspect.FLUX, 4);
                        case "PURE" -> {
                            tags.merge(Aspect.LIFE, 2);
                            tags.add(Aspect.ORDER, 2);
                        }
                        case "DARK" -> {
                            tags.merge(Aspect.DEATH, 2);
                            tags.add(Aspect.DARKNESS, 2);
                        }
                        default -> {
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            return tags.isEmpty() ? null : tags;
        } catch (Exception e) {
            return null;
        }
    }

    /** Aspects of any resolved target (null for sky/none). */
    @Nullable
    public static AspectList aspectsFor(Level level, ScanTarget target, Player viewer) {
        if (level == null || target == null) {
            return null;
        }
        return switch (target.kind()) {
            case BLOCK -> blockAspects(level, target.pos(), viewer);
            case NODE -> nodeAspects(level, target.pos());
            case ENTITY -> {
                Entity entity = target.entity();
                if (entity instanceof ItemEntity item) {
                    ItemStack stack = item.getItem();
                    if (!stack.isEmpty()) {
                        ItemStack one = stack.copy();
                        one.setCount(1);
                        yield itemAspects(one);
                    }
                    yield null;
                }
                yield entityAspects(entity);
            }
            default -> null;
        };
    }

    /**
     * Deterministic wallet key of a target: {@code B:<item>} for blocks,
     * {@code N:<dimension>:<pos>} for nodes, {@code E:<entity type>} (or the
     * item id for dropped items). Empty for sky/none.
     */
    public static String keyFor(Level level, ScanTarget target, Player viewer) {
        if (level == null || target == null) {
            return "";
        }
        try {
            return switch (target.kind()) {
                case BLOCK -> {
                    BlockPos pos = target.pos();
                    if (pos == null) {
                        yield "";
                    }
                    ItemStack pick = pickStack(level, pos, viewer);
                    if (pick != null && !pick.isEmpty()) {
                        ResourceLocation id = RegsHelper.itemKey(pick.getItem());
                        if (id != null) {
                            yield "B:" + id;
                        }
                    }
                    ResourceLocation blockId = RegsHelper.blockKey(level.getBlockState(pos).getBlock());
                    yield blockId == null ? "" : "B:" + blockId;
                }
                case NODE -> {
                    BlockPos pos = target.pos();
                    if (pos == null) {
                        yield "";
                    }
                    String dim = "";
                    try {
                        dim = level.dimension().location().toString();
                    } catch (Exception ignored) {
                    }
                    yield "N:" + dim + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
                }
                case ENTITY -> {
                    Entity entity = target.entity();
                    if (entity == null) {
                        yield "";
                    }
                    if (entity instanceof ItemEntity item) {
                        ItemStack stack = item.getItem();
                        if (!stack.isEmpty()) {
                            ResourceLocation id = RegsHelper.itemKey(stack.getItem());
                            if (id != null) {
                                yield "B:" + id;
                            }
                        }
                        yield "B:empty";
                    }
                    ResourceLocation id = RegsHelper.entityKey(entity.getType());
                    yield id == null ? "" : "E:" + id;
                }
                default -> "";
            };
        } catch (Exception e) {
            return "";
        }
    }

    /** Primary research key peeked from the scan-thing registry (may be empty). */
    public static String registryResearchKey(Player player, ScanTarget target) {
        if (player == null || target == null) {
            return "";
        }
        try {
            return arcaneresearch.api.research.ScanningManager
                    .primaryResearchKey(player, target.scanObject());
        } catch (Exception e) {
            return "";
        }
    }

    /** Celestial research key for the sky, or empty when nothing is visible. */
    public static String skyResearchKey(Level level, Player player) {
        if (level == null || player == null) {
            return "";
        }
        ScanSkyModel.SkySample sky = ScanPlatform.sky(level, player);
        if (sky == null) {
            return "";
        }
        return ScanSkyModel.resolve(sky, aim(player), ScanPlatform.worldDay(level)).key();
    }

    /** The player's aim in the shared model. */
    public static ScanSkyModel.Aim aim(Player player) {
        return new ScanSkyModel.Aim(player.getYRot(), player.getXRot(), player.getDirection());
    }

    /** Display name of a target ("" when there is nothing to show). */
    public static String nameFor(Level level, ScanTarget target, Player viewer) {
        if (target == null) {
            return "";
        }
        try {
            return switch (target.kind()) {
                case ENTITY -> {
                    Entity entity = target.entity();
                    if (entity == null) {
                        yield "";
                    }
                    if (entity instanceof ItemEntity item && !item.getItem().isEmpty()) {
                        yield item.getItem().getHoverName().getString();
                    }
                    yield entity.getName().getString();
                }
                case BLOCK, NODE -> {
                    if (target.pos() == null || level == null) {
                        yield "";
                    }
                    ItemStack stack = pickStack(level, target.pos(), viewer);
                    yield stack.isEmpty()
                            ? level.getBlockState(target.pos()).getBlock().getName().getString()
                            : stack.getHoverName().getString();
                }
                default -> "";
            };
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Builds the one result model of a scan. The aspects are an owned copy;
     * the research key is the celestial key for the sky and the registry peek
     * otherwise.
     */
    public static ScanReading reading(Level level, Player viewer, ScanTarget target) {
        ScanTarget resolved = target == null ? ScanTarget.none() : target;
        AspectList aspects = aspectsFor(level, resolved, viewer);
        if (aspects != null) {
            aspects = aspects.copy();
        }
        String key = keyFor(level, resolved, viewer);
        String research = resolved.isSky()
                ? skyResearchKey(level, viewer)
                : registryResearchKey(viewer, resolved);
        return new ScanReading(resolved, key, research, aspects,
                nameFor(level, resolved, viewer));
    }

    /**
     * Whether every compound aspect of the list has known components, kept
     * from the original scan API.
     */
    public static boolean validScan(Player player, AspectList aspects) {
        if (player == null || aspects == null) {
            return false;
        }
        try {
            Aspect[] list = aspects.getAspects();
            if (list == null) {
                return false;
            }
            for (Aspect aspect : list) {
                if (aspect == null || aspect.isPrimal()) {
                    continue;
                }
                Aspect[] comp = aspect.getComponents();
                if (comp == null || comp.length < 2 || comp[0] == null || comp[1] == null) {
                    return false;
                }
                if (!isKnown(player, comp[0]) || !isKnown(player, comp[1])) {
                    return false;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }
}
