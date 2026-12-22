package arcaneresearch.discovered.table;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import arcaneresearch.api.aspects.Aspect;
import arcaneresearch.api.aspects.AspectList;

public final class DiscoveredResearchAspects {
    private static final Map<String, AspectList> MAP = new LinkedHashMap<>();

    static {
        register("ALUMENTUM", new AspectList()
                .add(Aspect.ENERGY, 8)
                .add(Aspect.FIRE, 8)
                .add(Aspect.ENTROPY, 4));
        register("ARCANESPA", new AspectList()
                .add(Aspect.WATER, 12)
                .add(Aspect.LIFE, 8)
                .add(Aspect.ALCHEMY, 8));
        register("BATHSALTS", new AspectList()
                .add(Aspect.WATER, 8)
                .add(Aspect.LIFE, 8)
                .add(Aspect.ORDER, 8));
        register("BOOTSTRAVELLER", new AspectList()
                .add(Aspect.MOTION, 24)
                .add(Aspect.FLIGHT, 24)
                .add(Aspect.PROTECT, 16)
                .add(Aspect.EARTH, 16)
                .add(Aspect.WATER, 16));
        register("CENTRIFUGE", new AspectList()
                .add(Aspect.MECHANISM, 16)
                .add(Aspect.MOTION, 12)
                .add(Aspect.EXCHANGE, 8)
                .add(Aspect.MAGIC, 8));
        register("FOCUSADVANCED", new AspectList()
                .add(Aspect.MAGIC, 8)
                .add(Aspect.MIND, 8)
                .add(Aspect.MECHANISM, 4));
        register("FOCUSBOLT", new AspectList()
                .add(Aspect.MAGIC, 8)
                .add(Aspect.AVERSION, 8)
                .add(Aspect.ENERGY, 4));
        register("FOCUSBREAK", new AspectList()
                .add(Aspect.MAGIC, 8)
                .add(Aspect.ENTROPY, 8)
                .add(Aspect.EARTH, 4)
                .add(Aspect.TOOL, 4));
        register("FOCUSCLOUD", new AspectList()
                .add(Aspect.AIR, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.WATER, 4));
        register("FOCUSCURSE", new AspectList()
                .add(Aspect.AVERSION, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.SOUL, 4));
        register("FOCUSELEMENTAL", new AspectList()
                .add(Aspect.MAGIC, 8)
                .add(Aspect.FIRE, 6)
                .add(Aspect.WATER, 6)
                .add(Aspect.EARTH, 6)
                .add(Aspect.AIR, 6));
        register("FOCUSEXCHANGE", new AspectList()
                .add(Aspect.EXCHANGE, 16)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.TOOL, 8));
        register("FOCUSFLUX", new AspectList()
                .add(Aspect.FLUX, 16)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.ENTROPY, 8));
        register("FOCUSGREATER", new AspectList()
                .add(Aspect.MAGIC, 16)
                .add(Aspect.MIND, 8)
                .add(Aspect.ENERGY, 8));
        register("FOCUSHEAL", new AspectList()
                .add(Aspect.LIFE, 16)
                .add(Aspect.SOUL, 8)
                .add(Aspect.MAGIC, 8));
        register("FOCUSMINE", new AspectList()
                .add(Aspect.EARTH, 12)
                .add(Aspect.TOOL, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.ENTROPY, 4));
        register("FOCUSPLAN", new AspectList()
                .add(Aspect.MOTION, 12)
                .add(Aspect.AIR, 8)
                .add(Aspect.MAGIC, 8));
        register("FOCUSPROJECTILE", new AspectList()
                .add(Aspect.MOTION, 16)
                .add(Aspect.AVERSION, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.AIR, 4));
        register("FOCUSRIFT", new AspectList()
                .add(Aspect.VOID, 16)
                .add(Aspect.ELDRITCH, 8)
                .add(Aspect.MAGIC, 8));
        register("FOCUSSCATTER", new AspectList()
                .add(Aspect.MOTION, 12)
                .add(Aspect.AIR, 8)
                .add(Aspect.MAGIC, 8));
        register("FOCUSSPELLBAT", new AspectList()
                .add(Aspect.BEAST, 8)
                .add(Aspect.FLIGHT, 8)
                .add(Aspect.MAGIC, 8));
        register("FOCUSSPLIT", new AspectList()
                .add(Aspect.MOTION, 8)
                .add(Aspect.EXCHANGE, 8)
                .add(Aspect.MAGIC, 8));
        // Ichor is the kami-theory step between INFUSION and the ichorcraft
        // branch: the three aspects of the ichor infusion (humanus/lux/
        // spiritus) plus praecantatio (binding), metallum (ichorium) and
        // ignis (the primal fire in every ichor workbench recipe).
        register("ICHOR", new AspectList()
                .add(Aspect.MAN, 8)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.SOUL, 12)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.METAL, 4)
                .add(Aspect.FIRE, 4));

        register("ICHOR_CLOTH", new AspectList()
                .add(Aspect.ALCHEMY, 12)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.MAN, 8)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.SOUL, 4)
                .add(Aspect.EARTH, 4));
        register("ICHORIUM", new AspectList()
                .add(Aspect.METAL, 12)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.MAN, 8)
                .add(Aspect.ENERGY, 8)
                .add(Aspect.EARTH, 4)
                .add(Aspect.ORDER, 4));
        register("CAP_ichor", new AspectList()
                .add(Aspect.METAL, 12)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.ENERGY, 8)
                .add(Aspect.ORDER, 8)
                .add(Aspect.AIR, 4)
                .add(Aspect.FIRE, 4));
        register("ROD_ichorcloth", new AspectList()
                .add(Aspect.MAGIC, 12)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.TOOL, 8)
                .add(Aspect.PLANT, 8)
                .add(Aspect.SOUL, 4)
                .add(Aspect.AIR, 4));
        register("ICHORCLOTH_ARMOR", new AspectList()
                .add(Aspect.PROTECT, 12)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.MAN, 8)
                .add(Aspect.WATER, 4)
                .add(Aspect.EARTH, 4));
        register("ICHOR_TOOLS", new AspectList()
                .add(Aspect.TOOL, 12)
                .add(Aspect.METAL, 8)
                .add(Aspect.EARTH, 8)
                .add(Aspect.ENERGY, 8)
                .add(Aspect.FIRE, 4)
                .add(Aspect.ORDER, 4));
        register("ICHORCLOTH_HELM_GEM", new AspectList()
                .add(Aspect.LIGHT, 12)
                .add(Aspect.PROTECT, 8)
                .add(Aspect.DESIRE, 8)
                .add(Aspect.AURA, 8)
                .add(Aspect.LIFE, 4)
                .add(Aspect.MIND, 4));
        register("ICHORCLOTH_CHEST_GEM", new AspectList()
                .add(Aspect.AIR, 12)
                .add(Aspect.PROTECT, 8)
                .add(Aspect.FLIGHT, 8)
                .add(Aspect.ORDER, 8)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.ELDRITCH, 4));
        register("ICHORCLOTH_LEGS_GEM", new AspectList()
                .add(Aspect.FIRE, 12)
                .add(Aspect.PROTECT, 8)
                .add(Aspect.SOUL, 8)
                .add(Aspect.ENERGY, 8)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.EXCHANGE, 4));
        register("ICHORCLOTH_BOOTS_GEM", new AspectList()
                .add(Aspect.EARTH, 12)
                .add(Aspect.PROTECT, 8)
                .add(Aspect.TOOL, 8)
                .add(Aspect.MOTION, 8)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.PLANT, 4));
        register("ICHOR_PICK_GEM", new AspectList()
                .add(Aspect.FIRE, 12)
                .add(Aspect.TOOL, 8)
                .add(Aspect.METAL, 8)
                .add(Aspect.EARTH, 8)
                .add(Aspect.PLANT, 4)
                .add(Aspect.EXCHANGE, 4));
        register("ICHOR_SHOVEL_GEM", new AspectList()
                .add(Aspect.EARTH, 12)
                .add(Aspect.TOOL, 8)
                .add(Aspect.PLANT, 8)
                .add(Aspect.TRAP, 8)
                .add(Aspect.SENSES, 4)
                .add(Aspect.FIRE, 4));
        register("ICHOR_AXE_GEM", new AspectList()
                .add(Aspect.WATER, 12)
                .add(Aspect.TOOL, 8)
                .add(Aspect.PLANT, 8)
                .add(Aspect.SENSES, 8)
                .add(Aspect.EARTH, 4)
                .add(Aspect.CRYSTAL, 4));
        register("ICHOR_SWORD_GEM", new AspectList()
                .add(Aspect.AIR, 12)
                .add(Aspect.DESIRE, 8)
                .add(Aspect.SOUL, 8)
                .add(Aspect.TOOL, 8)
                .add(Aspect.ENERGY, 4)
                .add(Aspect.ORDER, 4));
        register("BLOCK_TALISMAN", new AspectList()
                .add(Aspect.VOID, 12)
                .add(Aspect.DARKNESS, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.ELDRITCH, 8)
                .add(Aspect.AIR, 4)
                .add(Aspect.ENTROPY, 4));

        register("FOCUS_SMELT", new AspectList()
                .add(Aspect.FIRE, 12)
                .add(Aspect.ORDER, 8)
                .add(Aspect.ENTROPY, 8)
                .add(Aspect.TOOL, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.LIGHT, 4));
        register("FOCUS_FLIGHT", new AspectList()
                .add(Aspect.AIR, 12)
                .add(Aspect.MOTION, 8)
                .add(Aspect.FLIGHT, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.SOUL, 8)
                .add(Aspect.LIGHT, 4));
        register("FOCUS_DISLOCATION", new AspectList()
                .add(Aspect.ELDRITCH, 12)
                .add(Aspect.VOID, 8)
                .add(Aspect.DARKNESS, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.FLUX, 8)
                .add(Aspect.SOUL, 4));
        register("FOCUS_TELEKINESIS", new AspectList()
                .add(Aspect.MOTION, 12)
                .add(Aspect.AIR, 8)
                .add(Aspect.ENTROPY, 8)
                .add(Aspect.MIND, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.TOOL, 4));
        register("FOCUS_DEFLECT", new AspectList()
                .add(Aspect.PROTECT, 12)
                .add(Aspect.ORDER, 8)
                .add(Aspect.AIR, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.SOUL, 8)
                .add(Aspect.AVERSION, 4));
        register("FOCUS_HEAL", new AspectList()
                .add(Aspect.SOUL, 12)
                .add(Aspect.LIFE, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.LIGHT, 8)
                .add(Aspect.WATER, 8)
                .add(Aspect.MAN, 4));
        register("FOCUS_ENDER_CHEST", new AspectList()
                .add(Aspect.ORDER, 12)
                .add(Aspect.ENTROPY, 8)
                .add(Aspect.ELDRITCH, 8)
                .add(Aspect.VOID, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.TOOL, 4));
        register("FOCUS_SHADOWBEAM", new AspectList()
                .add(Aspect.DARKNESS, 12)
                .add(Aspect.ELDRITCH, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.TOOL, 8)
                .add(Aspect.SOUL, 8)
                .add(Aspect.VOID, 4));
        register("FOCUS_XP_DRAIN", new AspectList()
                .add(Aspect.MIND, 12)
                .add(Aspect.FLUX, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.AURA, 8)
                .add(Aspect.SOUL, 8)
                .add(Aspect.LIFE, 4));
        register("INFUSION", new AspectList()
                .add(Aspect.MAGIC, 16)
                .add(Aspect.CRAFT, 12)
                .add(Aspect.TOOL, 8)
                .add(Aspect.ORDER, 8));
        register("INFUSIONBOOST", new AspectList()
                .add(Aspect.ENERGY, 12)
                .add(Aspect.MAGIC, 12)
                .add(Aspect.ENTROPY, 8));
        register("INFUSIONSTABLE", new AspectList()
                .add(Aspect.ORDER, 12)
                .add(Aspect.PROTECT, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.MECHANISM, 4));
        register("METALPURIFICATION", new AspectList()
                .add(Aspect.METAL, 16)
                .add(Aspect.FIRE, 8)
                .add(Aspect.ORDER, 8));
        register("PORTALSCROLL", new AspectList()
                .add(Aspect.MAGIC, 16)
                .add(Aspect.MOTION, 12)
                .add(Aspect.VOID, 12)
                .add(Aspect.SENSES, 8)
                .add(Aspect.EXCHANGE, 8));
        register("POTIONSPRAYER", new AspectList()
                .add(Aspect.WATER, 12)
                .add(Aspect.ALCHEMY, 8)
                .add(Aspect.MECHANISM, 8)
                .add(Aspect.AIR, 4));
        register("RECHARGEPEDESTAL", new AspectList()
                .add(Aspect.ENERGY, 16)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.MECHANISM, 8)
                .add(Aspect.CRYSTAL, 8));
        register("SANESOAP", new AspectList()
                .add(Aspect.WATER, 8)
                .add(Aspect.ORDER, 8)
                .add(Aspect.LIFE, 8)
                .add(Aspect.SENSES, 4));
        register("THAUMATORIUM", new AspectList()
                .add(Aspect.FIRE, 16)
                .add(Aspect.METAL, 12)
                .add(Aspect.MECHANISM, 8)
                .add(Aspect.EARTH, 8));
        register("VISAMULET", new AspectList()
                .add(Aspect.ENERGY, 12)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.DESIRE, 8));
        register("VISBATTERY", new AspectList()
                .add(Aspect.ENERGY, 16)
                .add(Aspect.CRYSTAL, 8)
                .add(Aspect.MECHANISM, 8));
        register("WORKBENCHCHARGER", new AspectList()
                .add(Aspect.ENERGY, 12)
                .add(Aspect.MECHANISM, 8)
                .add(Aspect.MAGIC, 8)
                .add(Aspect.TOOL, 4));
    }

    private DiscoveredResearchAspects() {
    }

    public static void register(String key, AspectList required) {
        if (key != null && required != null) {
            MAP.put(key, required);
        }
    }

    public static AspectList get(String key) {
        AspectList list = MAP.get(key);
        return list == null ? null : list.copy();
    }

    /**
     * @deprecated no current equivalent; use {@link #get(String)} with known keys.
     */
    @Deprecated
    public static List<String> keys() {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, AspectList> e : MAP.entrySet()) {
            if (e.getValue() != null && e.getValue().size() > 0) {
                out.add(e.getKey());
            }
        }
        return out;
    }
}
