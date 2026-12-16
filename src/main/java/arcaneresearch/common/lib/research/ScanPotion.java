package arcaneresearch.common.lib.research;

import arcaneresearch.api.research.IScanThing;
import arcaneresearch.api.research.ScanningManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;

import java.util.Collection;
import java.util.List;

public class ScanPotion implements IScanThing {

    private final MobEffect effect;
    private String researchKey;

    public ScanPotion(MobEffect effect) {
        this.effect = effect;
    }

    @Override
    public boolean checkThing(Player player, Object obj) {
        return getEffect(player, obj) != null;
    }

    private MobEffectInstance getEffect(Player player, Object obj) {
        if (obj == null || effect == null) return null;

        if (obj instanceof LivingEntity living) {
            Collection<MobEffectInstance> effects = living.getActiveEffects();
            if (effects.isEmpty()) return null;

            for (MobEffectInstance instance : effects) {
                if (instance != null && instance.getEffect().value() == effect) {
                    return instance;
                }
            }
            return null;
        }

        if (player == null) return null;

        ItemStack stack = ScanningManager.getItemFromParams(player, obj);
        if (stack == null || stack.isEmpty()) return null;

        PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        for (MobEffectInstance instance : contents.getAllEffects()) {
            if (instance != null && instance.getEffect().value() == effect) {
                return instance;
            }
        }
        return null;
    }

    @Override
    public String getResearchKey(Player player, Object obj) {
        if (effect == null) return "";

        if (researchKey == null) {
            Identifier id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
            researchKey = id != null ? "!" + id : "";
        }
        return researchKey;
    }
}