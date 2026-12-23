package arcaneresearch.api.aspects;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.research.ScanningManager;
import arcaneresearch.api.research.ScanAspect;

/**
 * One magical aspect.
 *
 * <p>Aspects are immutable singletons identified by their tag. Registration
 * and lookup are handled by {@link AspectRegistry}; this class only holds the
 * aspect data and the predefined constants.</p>
 */
public class Aspect {
    private final String tag;
    private final Aspect[] components;
    private final int color;
    private final String chatcolor;
    private final ResourceLocation image;
    private final int blend;

    /** Read-only view of every registered aspect, kept for API compatibility. */
    public static final Map<String, Aspect> aspects = AspectRegistry.liveView();

    /**
     * Registers a compound aspect with an explicit texture.
     *
     * @param tag unique aspect tag
     * @param color display color
     * @param components aspects this one is made of, may be null
     * @param image texture location
     * @param blend blend mode
     * @throws IllegalArgumentException when the tag is already registered
     */
    public Aspect(String tag, int color, Aspect[] components, ResourceLocation image, int blend) {
        this(tag, color, null, components, image, blend);
    }

    private Aspect(String tag, int color, @Nullable String chatcolor, Aspect[] components,
                   ResourceLocation image, int blend) {
        this.tag = Objects.requireNonNull(tag, "tag");
        this.color = color;
        this.chatcolor = chatcolor;
        this.components = components == null ? null : components.clone();
        this.image = image;
        this.blend = blend;
        AspectRegistry.register(this);
        ScanningManager.addScannableThing(new ScanAspect("!" + tag, this));
    }

    /**
     * Registers an aspect with the default texture and blend mode.
     *
     * @param tag unique aspect tag
     * @param color display color
     * @param components aspects this one is made of, may be null
     * @throws IllegalArgumentException when the tag is already registered
     */
    public Aspect(String tag, int color, Aspect[] components) {
        this(tag, color, components, defaultImage(tag), 1);
    }

    /**
     * Registers an aspect with the default texture.
     *
     * @param tag unique aspect tag
     * @param color display color
     * @param components aspects this one is made of, may be null
     * @param blend blend mode
     * @throws IllegalArgumentException when the tag is already registered
     */
    public Aspect(String tag, int color, Aspect[] components, int blend) {
        this(tag, color, components, defaultImage(tag), blend);
    }

    /**
     * Registers a primal aspect with a chat color.
     *
     * @param tag unique aspect tag
     * @param color display color
     * @param chatcolor legacy chat color code
     * @param blend blend mode
     * @throws IllegalArgumentException when the tag is already registered
     */
    public Aspect(String tag, int color, String chatcolor, int blend) {
        this(tag, color, chatcolor, null, defaultImage(tag), blend);
    }

    private static ResourceLocation defaultImage(String tag) {
        return ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID,
                "textures/aspects/" + tag.toLowerCase(Locale.ROOT) + ".png");
    }

    /** @return display color as ARGB */
    public int getColor() {
        return color;
    }

    /** @return capitalized aspect name for display */
    public String getName() {
        if (tag.isEmpty()) {
            return tag;
        }
        return tag.substring(0, 1).toUpperCase(Locale.ROOT) + tag.substring(1).toLowerCase(Locale.ROOT);
    }

    /** @return localized description, or the translation key when no translation exists */
    public String getLocalizedDescription() {
        return Component.translatable("arcaneresearch.aspect." + tag).getString();
    }

    /** @return the unique aspect tag */
    public String getTag() {
        return tag;
    }

    /**
     * Returns the aspects this one is made of.
     *
     * @return a defensive copy of the components, or null for primal aspects
     */
    @Nullable
    public Aspect[] getComponents() {
        return components == null ? null : components.clone();
    }

    /** @return texture location */
    public ResourceLocation getImage() {
        return image;
    }

    /**
     * Looks an aspect up by tag.
     *
     * @param tag aspect tag, may be null
     * @return the aspect, or null when unknown
     */
    @Nullable
    public static Aspect getAspect(@Nullable String tag) {
        return AspectRegistry.byTag(tag);
    }

    /** @return blend mode */
    public int getBlend() {
        return blend;
    }

    /**
     * @return true when this aspect cannot be reduced into two components
     */
    public boolean isPrimal() {
        return components == null || components.length < 2;
    }

    /** @return immutable snapshot of the primal aspects */
    public static List<Aspect> getPrimalAspects() {
        return AspectRegistry.primals();
    }

    /** @return immutable snapshot of the compound aspects */
    public static List<Aspect> getCompoundAspects() {
        return AspectRegistry.compounds();
    }

    /** @return legacy chat color code, or null */
    @Nullable
    public String getChatcolor() {
        return chatcolor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Aspect other && tag.equals(other.tag);
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }

    @Override
    public String toString() {
        return tag;
    }

    public static final Aspect AIR = new Aspect("aer", 0xffff7e, "e", 1);
    public static final Aspect EARTH = new Aspect("terra", 0x56c000, "2", 1);
    public static final Aspect FIRE = new Aspect("ignis", 0xff5a01, "c", 1);
    public static final Aspect WATER = new Aspect("aqua", 0x3cd4fc, "3", 1);
    public static final Aspect ORDER = new Aspect("ordo", 0xd5d4ec, "7", 1);
    public static final Aspect ENTROPY = new Aspect("perditio", 0x404040, "8", 771);
    public static final Aspect VOID = new Aspect("vacuos", 0x888888, new Aspect[]{AIR, ENTROPY}, 771);
    public static final Aspect LIGHT = new Aspect("lux", 0xffffc0, new Aspect[]{AIR, FIRE});
    public static final Aspect MOTION = new Aspect("motus", 0xcdccf4, new Aspect[]{AIR, ORDER});
    public static final Aspect COLD = new Aspect("gelum", 0xe1ffff, new Aspect[]{FIRE, ENTROPY});
    public static final Aspect CRYSTAL = new Aspect("vitreus", 0x80ffff, new Aspect[]{EARTH, AIR});
    public static final Aspect METAL = new Aspect("metallum", 0xb5b5cd, new Aspect[]{EARTH, ORDER});
    public static final Aspect LIFE = new Aspect("victus", 0xde0005, new Aspect[]{EARTH, WATER});
    public static final Aspect DEATH = new Aspect("mortuus", 0x6a0005, new Aspect[]{WATER, ENTROPY});
    public static final Aspect ENERGY = new Aspect("potentia", 0xc0ffff, new Aspect[]{ORDER, FIRE});
    public static final Aspect EXCHANGE = new Aspect("permutatio", 0x578357, new Aspect[]{ENTROPY, ORDER});
    public static final Aspect MAGIC = new Aspect("praecantatio", 0xcf00ff, new Aspect[]{ENERGY, AIR});
    public static final Aspect AURA = new Aspect("auram", 0xffc0ff, new Aspect[]{MAGIC, AIR});
    public static final Aspect ALCHEMY = new Aspect("alkimia", 0x23ac9d, new Aspect[]{MAGIC, WATER});
    public static final Aspect FLUX = new Aspect("vitium", 0x800080, new Aspect[]{ENTROPY, MAGIC});
    public static final Aspect DARKNESS = new Aspect("tenebrae", 0x222222, new Aspect[]{VOID, LIGHT});
    public static final Aspect ELDRITCH = new Aspect("alienis", 0x805080, new Aspect[]{VOID, DARKNESS});
    public static final Aspect FLIGHT = new Aspect("volatus", 0xe7e7d7, new Aspect[]{AIR, MOTION});
    public static final Aspect PLANT = new Aspect("herba", 0x01ac00, new Aspect[]{LIFE, EARTH});
    public static final Aspect TOOL = new Aspect("instrumentum", 0x4040ee, new Aspect[]{METAL, ENERGY});
    public static final Aspect CRAFT = new Aspect("fabrico", 0x809d80, new Aspect[]{EXCHANGE, TOOL});
    public static final Aspect MECHANISM = new Aspect("machina", 0x8080a0, new Aspect[]{MOTION, TOOL});
    public static final Aspect TRAP = new Aspect("vinculum", 0x9a8080, new Aspect[]{MOTION, ENTROPY});
    public static final Aspect SOUL = new Aspect("spiritus", 0xebebfb, new Aspect[]{LIFE, DEATH});
    public static final Aspect MIND = new Aspect("cognitio", 0xf9967f, new Aspect[]{FIRE, SOUL});
    public static final Aspect SENSES = new Aspect("sensus", 0xc0ffc0, new Aspect[]{AIR, SOUL});
    public static final Aspect AVERSION = new Aspect("aversio", 0xc05050, new Aspect[]{SOUL, ENTROPY});
    public static final Aspect PROTECT = new Aspect("praemunio", 0x00c0c0, new Aspect[]{SOUL, EARTH});
    public static final Aspect DESIRE = new Aspect("desiderium", 0xe6be44, new Aspect[]{SOUL, VOID});
    public static final Aspect UNDEAD = new Aspect("exanimis", 0x3a4000, new Aspect[]{MOTION, DEATH});
    public static final Aspect BEAST = new Aspect("bestia", 0x9f6409, new Aspect[]{MOTION, LIFE});
    public static final Aspect MAN = new Aspect("humanus", 0xffd7c0, new Aspect[]{SOUL, LIFE});
}
