package arcaneresearch.client.itemmodel;

import arcaneresearch.api.research.notes.NoteData;
import arcaneresearch.api.wands.IFocusHost;
import arcaneresearch.common.blocks.essentia.BlockJarItem;
import arcaneresearch.common.items.misc.ThaumonomiconWrittenItem;
import arcaneresearch.common.items.resources.PrimordialPearlItem;
import arcaneresearch.common.items.tools.ItemGrappleGun;
import arcaneresearch.common.items.wands.ItemWandCap;
import arcaneresearch.common.items.wands.ItemWandRod;
import arcaneresearch.init.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;

 








public final class ItemModelProperties {
    private ItemModelProperties() {
    }

    private static CompoundTag customTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

     
    public record JarFill() implements RangeSelectItemModelProperty {
        public static final MapCodec<JarFill> MAP_CODEC = MapCodec.unit(new JarFill());

        @Override
        public float get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return BlockJarItem.getFill(itemStack) * 25.0F;
        }

        @Override
        public MapCodec<JarFill> type() {
            return MAP_CODEC;
        }
    }

     
    public record CasterFocus() implements ConditionalItemModelProperty {
        public static final MapCodec<CasterFocus> MAP_CODEC = MapCodec.unit(new CasterFocus());

        @Override
        public boolean get(ItemStack itemStack, @Nullable ClientLevel level,
                           @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return itemStack.getItem() instanceof IFocusHost host && host.getFocus(itemStack) != null;
        }

        @Override
        public MapCodec<CasterFocus> type() {
            return MAP_CODEC;
        }
    }

     
    public record WandCapIndex() implements RangeSelectItemModelProperty {
        public static final MapCodec<WandCapIndex> MAP_CODEC = MapCodec.unit(new WandCapIndex());

        @Override
        public float get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return ItemWandCap.getCapIndex(itemStack);
        }

        @Override
        public MapCodec<WandCapIndex> type() {
            return MAP_CODEC;
        }
    }

     
    public record WandRodIndex() implements RangeSelectItemModelProperty {
        public static final MapCodec<WandRodIndex> MAP_CODEC = MapCodec.unit(new WandRodIndex());

        @Override
        public float get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return ItemWandRod.getRodIndex(itemStack);
        }

        @Override
        public MapCodec<WandRodIndex> type() {
            return MAP_CODEC;
        }
    }

     
    public record MirrorLinked() implements ConditionalItemModelProperty {
        public static final MapCodec<MirrorLinked> MAP_CODEC = MapCodec.unit(new MirrorLinked());

        @Override
        public boolean get(ItemStack itemStack, @Nullable ClientLevel level,
                           @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return customTag(itemStack).contains("linkX");
        }

        @Override
        public MapCodec<MirrorLinked> type() {
            return MAP_CODEC;
        }
    }

     
    public record ThaumonomiconStored() implements ConditionalItemModelProperty {
        public static final MapCodec<ThaumonomiconStored> MAP_CODEC = MapCodec.unit(new ThaumonomiconStored());

        @Override
        public boolean get(ItemStack itemStack, @Nullable ClientLevel level,
                           @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return itemStack.getItem() instanceof ThaumonomiconWrittenItem
                    && ThaumonomiconWrittenItem.hasStored(itemStack);
        }

        @Override
        public MapCodec<ThaumonomiconStored> type() {
            return MAP_CODEC;
        }
    }

     
    public record ResearchComplete() implements ConditionalItemModelProperty {
        public static final MapCodec<ResearchComplete> MAP_CODEC = MapCodec.unit(new ResearchComplete());

        @Override
        public boolean get(ItemStack itemStack, @Nullable ClientLevel level,
                           @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            try {
                return NoteData.read(itemStack).isComplete();
            } catch (Exception ignored) {
                return false;
            }
        }

        @Override
        public MapCodec<ResearchComplete> type() {
            return MAP_CODEC;
        }
    }

     
    public record CharmFrame() implements RangeSelectItemModelProperty {
        public static final MapCodec<CharmFrame> MAP_CODEC = MapCodec.unit(new CharmFrame());

        @Override
        public float get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            return (float) ((Util.getMillis() / 100L) % 30L);
        }

        @Override
        public MapCodec<CharmFrame> type() {
            return MAP_CODEC;
        }
    }

     








    public record VariantType() implements RangeSelectItemModelProperty {
        public static final MapCodec<VariantType> MAP_CODEC = MapCodec.unit(new VariantType());

        @Override
        public float get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            if (itemStack.getItem() instanceof ItemGrappleGun grapple) {
                return grapple.isLoaded(itemStack) ? 1.0F : 0.0F;
            }
            if (itemStack.getItem() instanceof PrimordialPearlItem) {
                return PrimordialPearlItem.getVariant(itemStack);
            }
            if (itemStack.getItem() == ModItems.VERDANT_CHARM_LIFE.get()) {
                return 1.0F;
            }
            if (itemStack.getItem() == ModItems.VERDANT_CHARM_SUSTAIN.get()) {
                return 2.0F;
            }
            return 0.0F;
        }

        @Override
        public MapCodec<VariantType> type() {
            return MAP_CODEC;
        }
    }
}
