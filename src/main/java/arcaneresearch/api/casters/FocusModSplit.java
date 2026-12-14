package arcaneresearch.api.casters;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import arcaneresearch.api.aspects.Aspect;

import java.util.ArrayList;
import java.util.List;

public abstract class FocusModSplit extends FocusMod {
    private List<FocusPackage> splitPackages = new ArrayList<>();

    public abstract int getSplitCount();

    public float getSplitAngle() {
        return 15.0f;
    }

    public List<FocusPackage> getSplitPackages() {
        return splitPackages;
    }

    public void setSplitPackages(List<FocusPackage> packages) {
        this.splitPackages = packages == null ? new ArrayList<>() : new ArrayList<>(packages);
    }

    @Override
    public EnumSupplyType[] willSupply() {
        return new EnumSupplyType[]{EnumSupplyType.TRAJECTORY};
    }

    @Override
    public Aspect getAspect() {
        return Aspect.ENTROPY;
    }

    public void deserialize(CompoundTag nbt) {
        if (nbt == null) return;
        List<FocusPackage> packages = new ArrayList<>();
        ListTag nodelist = nbt.getList("packages", Tag.TAG_COMPOUND);
        for (int x = 0; x < nodelist.size(); x++) {
            CompoundTag nodenbt = nodelist.getCompound(x);
            FocusPackage fp = new FocusPackage();
            fp.deserialize(nodenbt);
            packages.add(fp);
        }
        splitPackages = packages;
    }

    public CompoundTag serialize() {
        CompoundTag nbt = new CompoundTag();
        ListTag nodelist = new ListTag();
        for (FocusPackage node : splitPackages) {
            nodelist.add(node.serialize());
        }
        nbt.put("packages", nodelist);
        return nbt;
    }

    public boolean execute() {
        return true;
    }

    @Override
    public float getPowerMultiplier() {
        return .75f;
    }
}
