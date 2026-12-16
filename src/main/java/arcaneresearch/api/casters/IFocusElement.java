package arcaneresearch.api.casters;

import javax.annotation.Nullable;

public interface IFocusElement {
    String getKey();

     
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
