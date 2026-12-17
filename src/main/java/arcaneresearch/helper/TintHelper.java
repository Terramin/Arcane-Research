package arcaneresearch.helper;
import arcaneresearch.api.wands.FocusItem;
import arcaneresearch.api.wands.IFocusHost;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.crops.CropKind;
public final class TintHelper {
    public static final int WHITE = 0xFFFFFF;
    public static final int NONE = -1;
    private TintHelper() {
    }
    public static int aspectTint(Aspect aspect) {
        return opaque((aspect == null ? Aspect.AIR : aspect).getColor());
    }
    public static int cropTint(Aspect aspect, CropKind kind, int tintIndex) {
        if (tintIndex != 0) {
            return NONE;
        }
        return aspectTint(aspect != null ? aspect : kindAspect(kind));
    }
    public static Aspect kindAspect(CropKind kind) {
        if (kind == null) {
            return Aspect.PLANT;
        }
        return switch (kind) {
            case AER -> Aspect.AIR;
            case IGNIS -> Aspect.FIRE;
            case AQUA -> Aspect.WATER;
            case TERRA -> Aspect.EARTH;
            case ORDO -> Aspect.ORDER;
            case PERDITIO -> Aspect.ENTROPY;
            default -> Aspect.PLANT;
        };
    }
    public static int leavesTint(boolean silverwood, int foliageColor, int tintIndex) {
        if (tintIndex != 0) {
            return NONE;
        }
        return silverwood ? NONE : opaque(foliageColor);
    }

     
    public static int dyeMapColor(net.minecraft.world.item.DyeColor dye) {
        net.minecraft.world.level.material.MapColor color = switch (dye) {
            case WHITE -> net.minecraft.world.level.material.MapColor.SNOW;
            case ORANGE -> net.minecraft.world.level.material.MapColor.COLOR_ORANGE;
            case MAGENTA -> net.minecraft.world.level.material.MapColor.COLOR_MAGENTA;
            case LIGHT_BLUE -> net.minecraft.world.level.material.MapColor.COLOR_LIGHT_BLUE;
            case YELLOW -> net.minecraft.world.level.material.MapColor.COLOR_YELLOW;
            case LIME -> net.minecraft.world.level.material.MapColor.COLOR_LIGHT_GREEN;
            case PINK -> net.minecraft.world.level.material.MapColor.COLOR_PINK;
            case GRAY -> net.minecraft.world.level.material.MapColor.COLOR_GRAY;
            case LIGHT_GRAY -> net.minecraft.world.level.material.MapColor.COLOR_LIGHT_GRAY;
            case CYAN -> net.minecraft.world.level.material.MapColor.COLOR_CYAN;
            case PURPLE -> net.minecraft.world.level.material.MapColor.COLOR_PURPLE;
            case BLUE -> net.minecraft.world.level.material.MapColor.COLOR_BLUE;
            case BROWN -> net.minecraft.world.level.material.MapColor.COLOR_BROWN;
            case GREEN -> net.minecraft.world.level.material.MapColor.COLOR_GREEN;
            case RED -> net.minecraft.world.level.material.MapColor.COLOR_RED;
            case BLACK -> net.minecraft.world.level.material.MapColor.COLOR_BLACK;
        };
        return color.col;
    }
    public static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }
    public static int phialAspect(ItemStack stack) {
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof arcaneresearch.common.items.consumables.ItemPhial) {
            try {
                AspectList aspects = ((arcaneresearch.common.items.consumables.ItemPhial)
                        stack.getItem()).getAspects(stack);
                if (aspects != null && aspects.size() > 0) {
                    return aspects.getAspects()[0].getColor();
                }
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int jarAspect(ItemStack stack) {
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof arcaneresearch.common.blocks.essentia.BlockJarItem jarItem) {
            try {
                AspectList aspects = jarItem.getAspects(stack);
                if (aspects != null && aspects.size() > 0) {
                    return aspects.getAspects()[0].getColor();
                }
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int crystalEssenceAspect(ItemStack stack) {
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof arcaneresearch.common.items.resources.ItemCrystalEssence crystal) {
            try {
                AspectList aspects = crystal.getAspects(stack);
                if (aspects != null && aspects.size() > 0) {
                    return aspects.getAspects()[0].getColor();
                }
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int wispEssenceAspect(ItemStack stack) {
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof arcaneresearch.common.items.resources.ItemWispEssence) {
            try {
                AspectList aspects =
                        ((arcaneresearch.common.items.resources.ItemWispEssence) stack.getItem())
                                .getAspects(stack);
                if (aspects != null && aspects.size() > 0) {
                    return aspects.getAspects()[0].getColor();
                }
            } catch (Exception ignored) {
            }
            try {
                Object[] all = Aspect.aspects.values().toArray();
                if (all.length > 0) {
                    int idx = (int) (System.currentTimeMillis() / 500L % all.length);
                    return ((Aspect) all[idx]).getColor();
                }
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int labelAspect(ItemStack stack) {
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof arcaneresearch.common.items.consumables.ItemLabel label) {
            try {
                Aspect aspect = label.getAspect(stack);
                if (aspect != null) {
                    return aspect.getColor();
                }
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int candleMapColor(ItemStack stack) {
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem
                && blockItem.getBlock() instanceof arcaneresearch.common.blocks.basic.BlockCandle candle) {
            try {
                return CommonColors.TEXTURE_TINT_COLORS.pick(candle.getColor());
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int bannerColor(ItemStack stack, int tintIndex) {
        net.minecraft.world.item.DyeColor dye = null;
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem
                && blockItem.getBlock() instanceof arcaneresearch.common.blocks.basic.BlockBannerTC banner) {
            try {
                dye = banner.getDyeColor();
            } catch (Exception ignored) {
            }
        }
        int dyeColor = dye != null ? CommonColors.TEXTURE_TINT_COLORS.pick(dye)
                : net.minecraft.world.level.material.MapColor.COLOR_RED.col;
        if (tintIndex == 1) {
            return dyeColor;
        }
        if (tintIndex == 2) {
            CompoundTag tag = stack != null
                    ? stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                    : new CompoundTag();
            if (tag.contains("aspect")) {
                try {
                    Aspect aspect = Aspect.getAspect(tag.getStringOr("aspect", ""));
                    if (aspect != null) {
                        return aspect.getColor();
                    }
                } catch (Exception ignored) {
                }
            }
            return dyeColor;
        }
        return WHITE;
    }
    public static int casterFocusColor(ItemStack stack, int tintIndex) {
        if (tintIndex > 0 && stack != null && !stack.isEmpty()
                && stack.getItem() instanceof IFocusHost host) {
            try {
                FocusItem focus = host.getFocus(stack);
                if (focus != null) {
                    return focus.getFocusColor(host.getFocusStack(stack));
                }
            } catch (Exception ignored) {
            }
        }
        return NONE;
    }
    public static int focusColor(ItemStack stack) {
        if (stack != null && !stack.isEmpty()
                && stack.getItem() instanceof arcaneresearch.common.items.casters.ItemFocus focus) {
            try {
                return focus.getFocusColor(stack);
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int wandFocusColor(ItemStack stack, int tintIndex) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof IFocusHost wand)) {
            return NONE;
        }
        float ticks = net.minecraft.util.Util.getMillis() / 50.0F;
        if (tintIndex == 1) {
            try {
                FocusItem focus = wand.getFocus(stack);
                if (focus != null) {
                    int rgb = focus.getFocusColor(wand.getFocusStack(stack));

                    float pulse = 0.92F + 0.08F * (0.5F + 0.5F * (float) Math.sin(ticks / 3.0F));
                    return scale(rgb, pulse);
                }
            } catch (Exception ignored) {
            }
            return NONE;
        }
        if (tintIndex == 2) {

            float pulse = 0.875F + 0.125F * (0.5F + 0.5F * (float) Math.sin(ticks / 3.0F));
            return scale(0xFFF2CC, pulse);
        }
        return NONE;
    }

    private static int scale(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.min(255, (int) (((argb >>> 16) & 0xFF) * factor));
        int g = Math.min(255, (int) (((argb >>> 8) & 0xFF) * factor));
        int b = Math.min(255, (int) ((argb & 0xFF) * factor));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    public static int golemMaterialColor(ItemStack stack) {
        CompoundTag tag = stack != null
                ? stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                : new CompoundTag();
        if (tag.contains("props")) {
            try {
                arcaneresearch.api.golems.IGolemProperties props =
                        arcaneresearch.common.golems.GolemProperties.fromLong(
                                tag.getLongOr("props", 0L));
                if (props != null && props.getMaterial() != null) {
                    return props.getMaterial().itemColor;
                }
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int dyeableColor(ItemStack stack, int tintIndex) {
        if (stack != null && !stack.isEmpty()) {
            net.minecraft.world.item.component.DyedItemColor dyed =
                    stack.get(DataComponents.DYED_COLOR);
            if (dyed != null) {
                try {
                    return tintIndex > 0 ? NONE : (0xFF000000 | dyed.rgb());
                } catch (Exception ignored) {
                }
            }
        }
        return NONE;
    }
    public static int nitorBlockColor(net.minecraft.world.level.block.state.BlockState state) {
        if (state != null && state.getBlock()
                instanceof arcaneresearch.common.blocks.misc.BlockNitor nitor) {
            try {
                return nitor.getColorValue();
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int inlayChargeColor(net.minecraft.world.level.block.state.BlockState state, int tintIndex) {
        if (tintIndex == 0 && state != null
                && state.getBlock() instanceof arcaneresearch.common.blocks.devices.BlockInlay
                && state.hasProperty(arcaneresearch.common.blocks.devices.BlockInlay.CHARGE)) {
            try {
                return arcaneresearch.common.blocks.devices.BlockInlay.colorMultiplier(
                        state.getValue(arcaneresearch.common.blocks.devices.BlockInlay.CHARGE));
            } catch (Exception ignored) {
            }
        }
        return WHITE;
    }
    public static int researchNoteColor(ItemStack stack, int tintIndex,
            arcaneresearch.api.research.notes.NoteData data) {
        if (tintIndex != 1 || stack == null
                || !(stack.getItem() instanceof arcaneresearch.discovered.note.ItemDiscoveredResearchNote)) {
            return WHITE;
        }
        if (data == null) {
            return WHITE;
        }
        try {
            for (int i = 0; i < data.tags.length; i++) {
                Aspect aspect = data.tags[i];
                int got = i < data.have.length ? data.have[i] : 0;
                if (aspect != null && got > 0) {
                    return aspect.getColor();
                }
            }
            if (data.tags.length > 0 && data.tags[0] != null) {
                return data.tags[0].getColor();
            }
        } catch (Exception ignored) {
        }
        return WHITE;
    }
}
