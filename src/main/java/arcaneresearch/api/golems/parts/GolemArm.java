package arcaneresearch.api.golems.parts;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemAPI;

import java.util.Locale;

public class GolemArm {
    private static final GolemPartRegistry<GolemArm> REGISTRY =
            new GolemPartRegistry<>((arm, id) -> arm.id = id);
    public int id;
    public String key;
    public String[] research;
    public ResourceLocation icon;
    public Object[] components;
    public EnumGolemTrait[] traits;
    public IArmFunction function;
    public PartModel model;

    public GolemArm(String key, String[] research, ResourceLocation icon, PartModel model,
                    Object[] components, EnumGolemTrait[] traits) {
        this.key = key;
        this.research = research;
        this.icon = icon;
        this.components = components;
        this.traits = traits;
        this.model = model;
        this.function = null;
    }

    public GolemArm(String key, String[] research, ResourceLocation icon, PartModel model,
                    Object[] components, IArmFunction function, EnumGolemTrait[] traits) {
        this(key, research, icon, model, components, traits);
        this.function = function;
    }

    public static void register(GolemArm arm) {
        REGISTRY.register(arm);
    }

    public Component getLocalizedName() {
        return Component.translatable("golem.arm." + key.toLowerCase(Locale.ROOT));
    }

    public Component getLocalizedDescription() {
        return Component.translatable("golem.arm.text." + key.toLowerCase(Locale.ROOT));
    }

    public static GolemArm[] getArms() {
        return REGISTRY.toArray(new GolemArm[0]);
    }

    public static GolemArm getById(int id) {
        return REGISTRY.get(id);
    }

    public interface IArmFunction extends IGenericFunction {
        void onMeleeAttack(IGolemAPI golem, Entity target);

        void onRangedAttack(IGolemAPI golem, LivingEntity target, float distanceFactor);

        net.minecraft.world.entity.ai.goal.Goal getRangedAttackAI(RangedAttackMob mob);
    }
}
