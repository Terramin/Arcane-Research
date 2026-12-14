package arcaneresearch.common.tiles.crafting;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;
import arcaneresearch.common.lib.crafting.ArcaneresearchCraftingManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Чистые правила стола разборки: сколько тиков идёт разборка, какие предметы
 * принимаются и какой первоосновный аспект выпадает. Вынесены из тайла,
 * чтобы их можно было проверять тестами.
 */
public final class DeconstructionRules {

    /** Сколько тиков разбирается один предмет. */
    public static final int BREAK_TICKS = 40;
    /** Знаменатель шанса выпадения аспекта. */
    public static final int DROP_ROLL = 80;

    private DeconstructionRules() {
    }

    /**
     * Принимает ли стол предмет: у него должны быть зарегистрированные аспекты.
     *
     * @param stack проверяемый предмет
     * @return {@code true}, если предмет можно разобрать
     */
    public static boolean hasAspects(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        AspectList tags = ArcaneresearchCraftingManager.getObjectTags(stack);
        return tags != null && tags.size() > 0;
    }

    /**
     * Бросает шанс выпадения знания при разборке. Чем больше суммарное
     * количество первоосновных аспектов, тем выше шанс; выпавший аспект
     * выбирается случайно.
     *
     * @param random  источник случайности
     * @param primals первоосновные аспекты разобранного предмета
     * @return выпавший аспект или {@code null}
     */
    @Nullable
    public static Aspect rollAspect(RandomSource random, @Nullable AspectList primals) {
        if (random == null || primals == null) {
            return null;
        }
        int weight = primals.visSize();
        if (weight <= 0 || random.nextInt(DROP_ROLL) >= weight) {
            return null;
        }
        Aspect[] options = primals.getAspects();
        if (options == null || options.length == 0) {
            return null;
        }
        return options[random.nextInt(options.length)];
    }
}
