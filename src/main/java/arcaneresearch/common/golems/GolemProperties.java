package arcaneresearch.common.golems;

import arcaneresearch.api.golems.EnumGolemTrait;
import arcaneresearch.api.golems.IGolemProperties;
import arcaneresearch.api.golems.parts.GolemAddon;
import arcaneresearch.api.golems.parts.GolemArm;
import arcaneresearch.api.golems.parts.GolemHead;
import arcaneresearch.api.golems.parts.GolemLeg;
import arcaneresearch.api.golems.parts.GolemMaterial;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable-ish part loadout of a golem, packed into a single long.
 *
 * <p>See {@link GolemDataCodec} for the field layout and {@link GolemPartComponents} for the
 * items produced when the golem is dismantled.</p>
 */
public class GolemProperties implements IGolemProperties {

    private long data;
    private Set<EnumGolemTrait> traitCache;

    public GolemProperties() {
    }

    public static IGolemProperties fromLong(long data) {
        GolemProperties properties = new GolemProperties();
        properties.data = data;
        return properties;
    }

    public static void registerDefaultParts() {
        GolemDefaults.register();
    }

    @Override
    public Set<EnumGolemTrait> getTraits() {
        if (traitCache == null) {
            traitCache = new HashSet<>();
            addTraits(getMaterial());
            addTraits(getHead());
            addTraits(getArms());
            addTraits(getLegs());
            addTraits(getAddon());
        }
        return traitCache;
    }

    private void addTraits(GolemMaterial part) {
        addTraits(part == null ? null : part.traits);
    }

    private void addTraits(GolemHead part) {
        addTraits(part == null ? null : part.traits);
    }

    private void addTraits(GolemArm part) {
        addTraits(part == null ? null : part.traits);
    }

    private void addTraits(GolemLeg part) {
        addTraits(part == null ? null : part.traits);
    }

    private void addTraits(GolemAddon part) {
        addTraits(part == null ? null : part.traits);
    }

    private void addTraits(EnumGolemTrait[] traits) {
        if (traits == null) {
            return;
        }
        for (EnumGolemTrait trait : traits) {
            if (trait == null) {
                continue;
            }
            if (trait.opposite != null && traitCache.contains(trait.opposite)) {
                traitCache.remove(trait.opposite);
            } else {
                traitCache.add(trait);
            }
        }
    }

    @Override
    public boolean hasTrait(EnumGolemTrait trait) {
        return trait != null && getTraits().contains(trait);
    }

    @Override
    public GolemMaterial getMaterial() {
        return GolemMaterial.getById(GolemDataCodec.getByte(data, GolemDataCodec.FIELD_MATERIAL));
    }

    @Override
    public void setMaterial(GolemMaterial material) {
        Objects.requireNonNull(material, "material");
        data = GolemDataCodec.setByte(data, material.id, GolemDataCodec.FIELD_MATERIAL);
        traitCache = null;
    }

    @Override
    public GolemHead getHead() {
        return GolemHead.getById(GolemDataCodec.getByte(data, GolemDataCodec.FIELD_HEAD));
    }

    @Override
    public void setHead(GolemHead head) {
        Objects.requireNonNull(head, "head");
        data = GolemDataCodec.setByte(data, head.id, GolemDataCodec.FIELD_HEAD);
        traitCache = null;
    }

    @Override
    public GolemArm getArms() {
        return GolemArm.getById(GolemDataCodec.getByte(data, GolemDataCodec.FIELD_ARMS));
    }

    @Override
    public void setArms(GolemArm arms) {
        Objects.requireNonNull(arms, "arms");
        data = GolemDataCodec.setByte(data, arms.id, GolemDataCodec.FIELD_ARMS);
        traitCache = null;
    }

    @Override
    public GolemLeg getLegs() {
        return GolemLeg.getById(GolemDataCodec.getByte(data, GolemDataCodec.FIELD_LEGS));
    }

    @Override
    public void setLegs(GolemLeg legs) {
        Objects.requireNonNull(legs, "legs");
        data = GolemDataCodec.setByte(data, legs.id, GolemDataCodec.FIELD_LEGS);
        traitCache = null;
    }

    @Override
    public GolemAddon getAddon() {
        return GolemAddon.getById(GolemDataCodec.getByte(data, GolemDataCodec.FIELD_ADDON));
    }

    @Override
    public void setAddon(GolemAddon addon) {
        Objects.requireNonNull(addon, "addon");
        data = GolemDataCodec.setByte(data, addon.id, GolemDataCodec.FIELD_ADDON);
        traitCache = null;
    }

    @Override
    public int getRank() {
        return GolemDataCodec.getByte(data, GolemDataCodec.FIELD_RANK);
    }

    @Override
    public void setRank(int rank) {
        data = GolemDataCodec.setByte(data, rank, GolemDataCodec.FIELD_RANK);
    }

    @Override
    public long toLong() {
        return data;
    }

    @Override
    public ItemStack[] generateComponents() {
        return GolemPartComponents.generate(this);
    }
}
