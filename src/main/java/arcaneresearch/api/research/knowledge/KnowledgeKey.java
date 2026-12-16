package arcaneresearch.api.research.knowledge;

import java.util.Objects;

import javax.annotation.Nullable;

import arcaneresearch.api.capabilities.IPlayerKnowledge;












public record KnowledgeKey(IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {

    public KnowledgeKey {
        Objects.requireNonNull(type, "type");
        if (category != null && category.isEmpty()) {
            category = null;
        }
    }








    public static KnowledgeKey of(IPlayerKnowledge.EnumKnowledgeType type, @Nullable String category) {
        return new KnowledgeKey(type, category);
    }

     
    public String id() {
        return type.getAbbreviation() + "_" + (category == null ? "" : category);
    }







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
