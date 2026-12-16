package arcaneresearch.common.items.consumables;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Мыло рассудка: правила")
class SanitySoapRulesTest {

    @Test
    @DisplayName("эффект наступает только после порога использования")
    void completion() {
        assertFalse(SanitySoapRules.isComplete(SanitySoapRules.USE_THRESHOLD));
        assertTrue(SanitySoapRules.isComplete(SanitySoapRules.USE_THRESHOLD + 1));
    }

    @Test
    @DisplayName("защита от варпа и очищающая жидкость добавляют по очку")
    void cleansedAmount() {
        assertEquals(1, SanitySoapRules.cleansedAmount(false, false));
        assertEquals(2, SanitySoapRules.cleansedAmount(true, false));
        assertEquals(2, SanitySoapRules.cleansedAmount(false, true));
        assertEquals(3, SanitySoapRules.cleansedAmount(true, true));
    }
}
