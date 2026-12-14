package arcaneresearch.api.research.knowledge;

import java.util.Objects;

import javax.annotation.Nullable;

import arcaneresearch.api.capabilities.IPlayerKnowledge;

/**
 * Typed key for a knowledge point pool: a knowledge type plus an optional
 * research category.
 *
 * <p>The legacy NBT format stored these as concatenated strings such as
 * {@code "T_BASICS"}; {@link #id()} keeps that wire format, {@link #parse}
 * reads it back.</p>
 *
 * @param type knowledge type
 * @param category research category key, or null for the global pool
 */
public record KnowledgeKey(IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {

    public KnowledgeKey {
        Objects.requireNonNull(type, "type");
        if (category != null && category.isEmpty()) {
            category = null;
        }
    }

    /**
     * Creates a key.
     *
     * @param type knowledge type
     * @param category research category key, or null for the global pool
     * @return the key
     */
    public static KnowledgeKey of(IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {
        return new KnowledgeKey(type, category);
    }

    /** @return legacy string form, for example {@code "T_BASICS"} */
    public String id() {
        return type.getAbbreviation() + "_" + (category == null ? "" : category);
    }

    /**
     * Parses the legacy string form.
     *
     * @param id string such as {@code "T_BASICS"} or {@code "O_"}
     * @return the key, or null when the type is unknown or the input is malformed
     */
    @Nullable
    public static KnowledgeKey parse(@Nullable String id) {
        if (id == null) {
            return null;
        }
        int separator = id.indexOf('_');
        if (separator <= 0) {
            return null;
        }
        String abbreviation = id.substring(0, separator);
        String category = id.substring(separator + 1);
        for (IPlayerKnowledge.EnumKnowledgeType type : IPlayerKnowledge.EnumKnowledgeType.values()) {
            if (type.getAbbreviation().equals(abbreviation)) {
                return new KnowledgeKey(type, category.isEmpty() ? null : category);
            }
        }
        return null;
    }
}
