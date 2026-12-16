package arcaneresearch.client.tint;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.common.blocks.misc.BlockNitor;
import arcaneresearch.common.blocks.world.ore.BlockCrystalBase;
import arcaneresearch.common.items.ItemLiquidAspectBucket;
import arcaneresearch.common.items.casters.ItemFocus;
import arcaneresearch.common.items.crops.InfusedGrainItem;
import arcaneresearch.common.items.crops.InfusedSeedsItem;
import arcaneresearch.common.necromancy.Souls;
import arcaneresearch.helper.TintHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

 








public final class ItemTints {
    private ItemTints() {
    }

     
    public record AspectContainer(Container container) implements ItemTintSource {
        public enum Container implements StringRepresentable {
            PHIAL("phial"),
            JAR("jar"),
            LABEL("label"),
            CRYSTAL_ESSENCE("crystal_essence"),
            WISP_ESSENCE("wisp_essence"),
            LIQUID_ASPECT_BUCKET("liquid_aspect_bucket"),
            SOUL("soul"),
            INFUSED_SEEDS("infused_seeds"),
            INFUSED_GRAIN("infused_grain");

            public static final Codec<Container> CODEC = StringRepresentable.fromEnum(Container::values);
            private final String name;

            Container(String name) {
                this.name = name;
            }

            @Override
            public String getSerializedName() {
                return name;
            }
        }

        public static final MapCodec<AspectContainer> MAP_CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(Container.CODEC.fieldOf("container").forGetter(AspectContainer::container))
                        .apply(i, AspectContainer::new));

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            int color = switch (container) {
                case PHIAL -> TintHelper.phialAspect(stack);
                case JAR -> TintHelper.jarAspect(stack);
                case LABEL -> TintHelper.labelAspect(stack);
                case CRYSTAL_ESSENCE -> TintHelper.crystalEssenceAspect(stack);
                case WISP_ESSENCE -> TintHelper.wispEssenceAspect(stack);
                case LIQUID_ASPECT_BUCKET -> {
                    Aspect aspect = ItemLiquidAspectBucket.getAspect(stack);
                    yield aspect == null ? TintHelper.WHITE : aspect.getColor();
                }
                case SOUL -> stack.getItem() instanceof Souls.SoulAspectItem soul
                        ? soul.getAspect().getColor() : TintHelper.WHITE;
                case INFUSED_SEEDS -> InfusedSeedsItem.getAspect(stack).getColor();
                case INFUSED_GRAIN -> InfusedGrainItem.getAspect(stack).getColor();
            };
            return TintHelper.opaque(color);
        }

        @Override
        public MapCodec<AspectContainer> type() {
            return MAP_CODEC;
        }
    }

     
    public record BlockColor(Kind kind) implements ItemTintSource {
        public enum Kind implements StringRepresentable {
            CANDLE("candle"),
            BANNER("banner"),
            NITOR("nitor"),
            CRYSTAL("crystal");

            public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
            private final String name;

            Kind(String name) {
                this.name = name;
            }

            @Override
            public String getSerializedName() {
                return name;
            }
        }

        public static final MapCodec<BlockColor> MAP_CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(Kind.CODEC.fieldOf("kind").forGetter(BlockColor::kind))
                        .apply(i, BlockColor::new));

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            if (!(stack.getItem() instanceof BlockItem blockItem)) {
                return TintHelper.NONE;
            }
            Block block = blockItem.getBlock();
            return switch (kind) {
                case CANDLE -> TintHelper.opaque(TintHelper.candleMapColor(stack));
                case BANNER -> TintHelper.opaque(TintHelper.bannerColor(stack, 1));
                case NITOR -> block instanceof BlockNitor nitor
                        ? TintHelper.opaque(nitor.getColorValue()) : TintHelper.NONE;
                case CRYSTAL -> block instanceof BlockCrystalBase crystal
                        ? TintHelper.opaque(crystal.getColor()) : TintHelper.NONE;
            };
        }

        @Override
        public MapCodec<BlockColor> type() {
            return MAP_CODEC;
        }
    }

     
    public record Banner(Part part) implements ItemTintSource {
        public enum Part implements StringRepresentable {
            BASE("base"),
            SYMBOL("symbol");

            public static final Codec<Part> CODEC = StringRepresentable.fromEnum(Part::values);
            private final String name;

            Part(String name) {
                this.name = name;
            }

            @Override
            public String getSerializedName() {
                return name;
            }
        }

        public static final MapCodec<Banner> MAP_CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(Part.CODEC.fieldOf("part").forGetter(Banner::part))
                        .apply(i, Banner::new));

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            return TintHelper.opaque(TintHelper.bannerColor(stack, part == Part.BASE ? 1 : 2));
        }

        @Override
        public MapCodec<Banner> type() {
            return MAP_CODEC;
        }
    }

     
    public record CasterFocus() implements ItemTintSource {
        public static final MapCodec<CasterFocus> MAP_CODEC = MapCodec.unit(new CasterFocus());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            return TintHelper.opaque(TintHelper.casterFocusColor(stack, 1));
        }

        @Override
        public MapCodec<CasterFocus> type() {
            return MAP_CODEC;
        }
    }

     
    public record Focus() implements ItemTintSource {
        public static final MapCodec<Focus> MAP_CODEC = MapCodec.unit(new Focus());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            if (!(stack.getItem() instanceof ItemFocus)) {
                return TintHelper.NONE;
            }
            return TintHelper.opaque(TintHelper.focusColor(stack));
        }

        @Override
        public MapCodec<Focus> type() {
            return MAP_CODEC;
        }
    }

     
    public record GolemMaterial() implements ItemTintSource {
        public static final MapCodec<GolemMaterial> MAP_CODEC = MapCodec.unit(new GolemMaterial());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            return TintHelper.opaque(TintHelper.golemMaterialColor(stack));
        }

        @Override
        public MapCodec<GolemMaterial> type() {
            return MAP_CODEC;
        }
    }

     
    public record Dyeable() implements ItemTintSource {
        public static final MapCodec<Dyeable> MAP_CODEC = MapCodec.unit(new Dyeable());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            return TintHelper.dyeableColor(stack, 0);
        }

        @Override
        public MapCodec<Dyeable> type() {
            return MAP_CODEC;
        }
    }

     
    public record Foliage(boolean silverwood) implements ItemTintSource {
        public static final MapCodec<Foliage> MAP_CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(Codec.BOOL.optionalFieldOf("silverwood", false).forGetter(Foliage::silverwood))
                        .apply(i, Foliage::new));

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            return silverwood ? TintHelper.NONE : TintHelper.opaque(FoliageColor.get(0.5D, 1.0D));
        }

        @Override
        public MapCodec<Foliage> type() {
            return MAP_CODEC;
        }
    }

     
    public record ResearchNote() implements ItemTintSource {
        public static final MapCodec<ResearchNote> MAP_CODEC = MapCodec.unit(new ResearchNote());

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            try {
                return TintHelper.opaque(
                        TintHelper.researchNoteColor(stack, 1, NoteData.read(stack)));
            } catch (Exception ignored) {
                return TintHelper.NONE;
            }
        }

        @Override
        public MapCodec<ResearchNote> type() {
            return MAP_CODEC;
        }
    }
}
