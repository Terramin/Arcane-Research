package arcaneresearch.api.casters;

import javax.annotation.Nullable;

public interface IFocusElement {
    String getKey();

    /** @return the research key gating this element, or null when it is not gated (e.g. packages). */
    @Nullable
    String getResearch();

    EnumUnitType getType();

    enum EnumUnitType {
        EFFECT,
        MEDIUM,
        MOD,
        PACKAGE
    }
}
