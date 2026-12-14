package arcaneresearch.common.items.consumables;

/**
 * Чистые значения и арифметика варпа для мыла рассудка. Вынесены отдельно
 * от классов Minecraft, чтобы их можно было проверять тестами.
 */
public final class SanitySoapRules {

    /** Сколько тиков нужно использовать мыло. */
    public static final int USE_DURATION = 100;
    /** После скольких тиков использование считается завершённым. */
    public static final int USE_THRESHOLD = 95;

    /** Сколько очков обычного варпа снимает одно использование. */
    public static final int BASE_CLEANSED = 1;

    private SanitySoapRules() {
    }

    /**
     * @param heldTicks сколько тиков мыло уже используется
     * @return {@code true}, если использование дало эффект
     */
    public static boolean isComplete(int heldTicks) {
        return heldTicks > USE_THRESHOLD;
    }

    /**
     * Сколько очков обычного варпа снять за одно использование.
     *
     * @param warpWard           действует ли защита от варпа
     * @param inPurifyingFluid   стоит ли игрок в очищающей жидкости
     * @return снимаемое количество (минимум {@link #BASE_CLEANSED})
     */
    public static int cleansedAmount(boolean warpWard, boolean inPurifyingFluid) {
        int amount = BASE_CLEANSED;
        if (warpWard) {
            amount++;
        }
        if (inPurifyingFluid) {
            amount++;
        }
        return amount;
    }
}
