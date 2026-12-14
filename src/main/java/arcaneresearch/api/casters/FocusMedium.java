package arcaneresearch.api.casters;

public abstract class FocusMedium extends FocusNode {
    @Override
    public EnumUnitType getType() {
        return EnumUnitType.MEDIUM;
    }

    @Override
    public EnumSupplyType[] mustBeSupplied() {
        return this instanceof FocusMediumRoot
                ? new EnumSupplyType[0]
                : new EnumSupplyType[]{EnumSupplyType.TRAJECTORY};
    }

    @Override
    public EnumSupplyType[] willSupply() {
        return new EnumSupplyType[]{EnumSupplyType.TARGET};
    }

    public boolean hasIntermediary() {
        return false;
    }

    /** @return whether execution succeeded; currently ignored by FocusEngine */
    public boolean execute(Trajectory trajectory) {
        return true;
    }
}
