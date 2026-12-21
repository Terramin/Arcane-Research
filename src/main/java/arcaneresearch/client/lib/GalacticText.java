package arcaneresearch.client.lib;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

/**
 * Draws hidden ("unknown") text with the Standard Galactic Alphabet of the
 * enchanting table ({@code minecraft:alt}) instead of the vanilla obfuscated
 * glyph jitter.
 *
 * <p>Vanilla obfuscation swaps every character for a random glyph of the same
 * width on every frame, which is what made the Thaumonomicon and the discovery
 * notes flicker. Here each visible position is mapped to a fixed SGA letter
 * derived from the text seed, the position and an optional slow cycle, so a
 * line keeps its shape across frames while still being unreadable (SGA is a
 * plain substitution cipher, the source text must never be used directly).</p>
 *
 * <p>Every SGA letter glyph of {@code minecraft:alt} advances exactly 9
 * pixels, so cycling the glyphs never changes line metrics.</p>
 */
public final class GalacticText {
    /** Ticks between two galactic re-rolls when a slow cycle is used. */
    public static final int CYCLE_TICKS = 10;

    private static final FontDescription ALT_FONT =
            new FontDescription.Resource(Identifier.withDefaultNamespace("alt"));
    private static final String GLYPHS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int[] LEGACY_COLORS = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA,
            0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF,
            0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private GalacticText() {
    }

    /** Adds the enchanting table font on top of the given style. */
    public static Style galacticStyle(Style base) {
        return (base == null ? Style.EMPTY : base).withFont(ALT_FONT);
    }

    /** Stable seed for a piece of text: Java's specified String hash. */
    public static int seedOf(String plain) {
        return plain == null ? 0 : plain.hashCode();
    }

    /**
     * Deterministic SGA glyph for one visible position.
     *
     * @param seed     seed of the whole text, see {@link #seedOf(String)}
     * @param position visible position in the text (spaces included)
     * @param cycle    slow re-roll counter, 0 keeps the text static
     */
    public static char glyph(int seed, int position, int cycle) {
        int x = seed + 0x9E3779B9 * (position + 1) + 0x85EBCA6B * cycle;
        x ^= x >>> 16;
        x *= 0x7FEB352D;
        x ^= x >>> 15;
        x *= 0x846CA68B;
        x ^= x >>> 16;
        return GLYPHS.charAt(Math.floorMod(x, GLYPHS.length()));
    }

    /** Maps the visible characters of a plain string, keeping whitespace. */
    public static String scramble(String plain, int seed, int cycle) {
        if (plain == null || plain.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(plain.length());
        int position = 0;
        for (int i = 0; i < plain.length(); ) {
            int codepoint = plain.codePointAt(i);
            i += Character.charCount(codepoint);
            if (Character.isWhitespace(codepoint) || Character.isSpaceChar(codepoint)) {
                out.append(' ');
            } else {
                out.append(glyph(seed, position, cycle));
            }
            position++;
        }
        return out.toString();
    }

    /**
     * Returns a copy of the component whose text is galactic and whose root
     * style uses the enchanting table font. The resolved text is used, so the
     * result is a plain literal with the root style of the input.
     */
    public static Component scramble(Component in, int cycle) {
        if (in == null) {
            return Component.empty();
        }
        String plain = in.getString();
        return Component.literal(scramble(plain, seedOf(plain), cycle))
                .withStyle(galacticStyle(in.getStyle().withObfuscated(false)));
    }

    /** Visible text of a legacy formatted string ({@code §} codes removed). */
    public static String plain(String legacy) {
        if (legacy == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(legacy.length());
        for (int i = 0; i < legacy.length(); ) {
            char c = legacy.charAt(i);
            if (c == '\u00a7' && i + 1 < legacy.length()) {
                i += 2;
                continue;
            }
            int codepoint = legacy.codePointAt(i);
            out.appendCodePoint(codepoint);
            i += Character.charCount(codepoint);
        }
        return out.toString();
    }

    /**
     * Converts a legacy formatted string into a component. Obfuscated runs
     * ({@code §k}) become galactic letters in the enchanting table font, all
     * other codes keep their usual colour/format meaning.
     */
    public static Component fromLegacy(String legacy, int cycle) {
        return build(legacy, cycle, false);
    }

    /**
     * Converts a fully hidden line: every visible character becomes a
     * galactic letter, {@code §r} and colour codes only reset the colours,
     * never the hiding. Used by the Thaumonomicon for unknown pages.
     */
    public static Component hiddenFromLegacy(String legacy, int cycle) {
        return build(legacy, cycle, true);
    }

    private static Component build(String legacy, int cycle, boolean forceHidden) {
        if (legacy == null || legacy.isEmpty()) {
            return Component.empty();
        }
        int seed = seedOf(plain(legacy));
        MutableComponent root = Component.empty();
        StringBuilder run = new StringBuilder();
        Style style = Style.EMPTY;
        boolean obfuscated = forceHidden;
        int position = 0;
        for (int i = 0; i < legacy.length(); ) {
            char c = legacy.charAt(i);
            if (c == '\u00a7' && i + 1 < legacy.length()) {
                flush(root, run, style, obfuscated);
                char code = Character.toLowerCase(legacy.charAt(i + 1));
                i += 2;
                if (code == 'k') {
                    obfuscated = true;
                } else if (code == 'r') {
                    if (!forceHidden) {
                        obfuscated = false;
                    }
                    style = Style.EMPTY;
                } else {
                    style = applyLegacy(style, code);
                }
                continue;
            }
            int codepoint = legacy.codePointAt(i);
            i += Character.charCount(codepoint);
            if (Character.isWhitespace(codepoint) || Character.isSpaceChar(codepoint)) {
                run.append(' ');
            } else if (obfuscated) {
                run.append(glyph(seed, position, cycle));
            } else {
                run.appendCodePoint(codepoint);
            }
            position++;
        }
        flush(root, run, style, obfuscated);
        return root;
    }

    /** Wraps a hidden legacy formatted line as galactic text to the given width. */
    public static List<FormattedCharSequence> wrapHidden(Font font, String legacy, int width, int cycle) {
        if (font == null || legacy == null || legacy.isEmpty()) {
            return List.of();
        }
        return font.split(hiddenFromLegacy(legacy, cycle), width);
    }

    private static void flush(MutableComponent root, StringBuilder run, Style style, boolean obfuscated) {
        if (run.length() == 0) {
            return;
        }
        root.append(Component.literal(run.toString())
                .withStyle(obfuscated ? galacticStyle(style) : style));
        run.setLength(0);
    }

    private static Style applyLegacy(Style style, char code) {
        if (code >= '0' && code <= '9') {
            return Style.EMPTY.withColor(LEGACY_COLORS[code - '0']);
        }
        if (code >= 'a' && code <= 'f') {
            return Style.EMPTY.withColor(LEGACY_COLORS[10 + code - 'a']);
        }
        return switch (code) {
            case 'l' -> style.withBold(true);
            case 'm' -> style.withStrikethrough(true);
            case 'n' -> style.withUnderlined(true);
            case 'o' -> style.withItalic(true);
            default -> style;
        };
    }
}
