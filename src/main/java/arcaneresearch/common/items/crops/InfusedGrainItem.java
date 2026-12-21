package arcaneresearch.common.items.crops;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.api.aspects.IEssentiaContainerItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Harvested grain, tagged with the aspect of the crop it came from. */
public final class InfusedGrainItem extends Item implements IEssentiaContainerItem {
    private static final String ASPECT = "grainAspect";
    private static final int RANDOM_EFFECT_DURATION = 15 * 20;

    public InfusedGrainItem() {
        super(new Properties().food(new FoodProperties.Builder()
                .nutrition(1)
                .saturationMod(0.5F)
                .alwaysEat()
                .build()));
    }

    @Override
    public net.minecraft.world.item.UseAnim getUseAnimation(ItemStack stack) {
        return net.minecraft.world.item.UseAnim.DRINK;
    }

    public static InfusedGrainItem get() {
        return (InfusedGrainItem) arcaneresearch.init.ModItems.INFUSED_GRAIN.get();
    }

    public static ItemStack stackFor(Aspect aspect) {
        ItemStack stack = new ItemStack(get());
        AspectList list = new AspectList().add(aspect == null ? Aspect.AIR : aspect, 1);
        CompoundTag tag = new CompoundTag();
        list.writeToNBT(tag);
        stack.getOrCreateTag().put(ASPECT, tag);
        return stack;
    }

    public static Aspect getAspect(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(ASPECT)) {
            return Aspect.AIR;
        }
        AspectList list = new AspectList();
        list.readFromNBT(stack.getTag().getCompound(ASPECT));
        Aspect[] aspects = list.getAspects();
        return aspects.length == 0 ? Aspect.AIR : aspects[0];
    }

    @Override
    public AspectList getAspects(ItemStack stack) {
        return new AspectList().add(getAspect(stack), 1);
    }

    @Override
    public void setAspects(ItemStack stack, AspectList aspects) {
        Aspect[] values = aspects.getAspects();
        if (values.length > 0) {
            stackFor(values[0]);
        }
    }

    @Override
    public boolean ignoreContainedAspects() {
        return false;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide && remainingUseDuration % 2 == 0) {
            int color = getAspect(stack).getColor();
            float r = ((color >> 16) & 0xFF) / 255.0F;
            float g = ((color >> 8) & 0xFF) / 255.0F;
            float b = (color & 0xFF) / 255.0F;
            double yaw = Math.toRadians(entity.getYRot());
            double pitch = Math.toRadians(entity.getXRot());
            double forwardX = -Math.sin(yaw) * Math.cos(pitch);
            double forwardY = -Math.sin(pitch);
            double forwardZ = Math.cos(yaw) * Math.cos(pitch);
            for (int i = 0; i < 2; i++) {
                level.addParticle(
                        new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(r, g, b), 1.0F),
                        entity.getX() + forwardX * 0.3D + (entity.getRandom().nextDouble() - 0.5D) * 0.15D,
                        entity.getEyeY() - 0.15D + forwardY * 0.2D + (entity.getRandom().nextDouble() - 0.5D) * 0.1D,
                        entity.getZ() + forwardZ * 0.3D + (entity.getRandom().nextDouble() - 0.5D) * 0.15D,
                        forwardX * 0.05D + (entity.getRandom().nextDouble() - 0.5D) * 0.05D,
                        entity.getRandom().nextDouble() * 0.05D,
                        forwardZ * 0.05D + (entity.getRandom().nextDouble() - 0.5D) * 0.05D);
            }
        }
        super.onUseTick(level, entity, stack, remainingUseDuration);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            MobEffect randomEffect = randomEffect(level, level.random.nextInt(3) != 0);
            if (randomEffect != null) {
                entity.addEffect(new MobEffectInstance(randomEffect, RANDOM_EFFECT_DURATION, 0));
            }
        }
        return result;
    }

    @Nullable
    private static MobEffect randomEffect(Level level, boolean preferBeneficial) {
        List<MobEffect> candidates = new ArrayList<>();
        List<MobEffect> fallback = new ArrayList<>();
        for (MobEffect effect : ForgeRegistries.MOB_EFFECTS.getValues()) {
            if (effect == null) continue;
            MobEffectCategory category = effect.getCategory();
            if (category == MobEffectCategory.NEUTRAL) continue;
            fallback.add(effect);
            if (category == (preferBeneficial ? MobEffectCategory.BENEFICIAL : MobEffectCategory.HARMFUL)) {
                candidates.add(effect);
            }
        }
        List<MobEffect> pool = !candidates.isEmpty() ? candidates : fallback;
        if (pool.isEmpty()) return null;
        return pool.get(level.random.nextInt(pool.size()));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        Aspect aspect = getAspect(stack);
        tooltip.add(Component.translatable("arcaneresearch.aspect." + aspect.getTag())
                .withStyle(style -> style.withColor(aspect.getColor())));
    }
}
