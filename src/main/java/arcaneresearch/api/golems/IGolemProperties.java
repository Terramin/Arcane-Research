package arcaneresearch.api.golems;

import net.minecraft.world.item.ItemStack;
import arcaneresearch.api.golems.parts.GolemAddon;
import arcaneresearch.api.golems.parts.GolemArm;
import arcaneresearch.api.golems.parts.GolemHead;
import arcaneresearch.api.golems.parts.GolemLeg;
import arcaneresearch.api.golems.parts.GolemMaterial;

import java.util.Set;

public interface IGolemProperties {
    /** @return the live trait cache; callers must not modify it. */
    Set<EnumGolemTrait> getTraits();

    boolean hasTrait(EnumGolemTrait trait);

    // TODO: no fromLong counterpart here; deserialization requires the internal GolemProperties class - add a factory to the interface.
    long toLong();

    ItemStack[] generateComponents();

    void setMaterial(GolemMaterial mat);

    GolemMaterial getMaterial();

    void setHead(GolemHead head);

    GolemHead getHead();

    void setArms(GolemArm arms);

    GolemArm getArms();

    void setLegs(GolemLeg legs);

    GolemLeg getLegs();

    void setAddon(GolemAddon addon);

    GolemAddon getAddon();

    /** @param rank 0..255; the value is stored in a single byte, larger values wrap. */
    void setRank(int rank);

    int getRank();
}
