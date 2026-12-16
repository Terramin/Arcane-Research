package arcaneresearch.common.lib.research;

 
public final class WrittenBookRules {

    public enum KnowledgeType {
        THEORY, OBSERVATION
    }

    public record KnowledgeKey(KnowledgeType type, String category) {
    }

    private WrittenBookRules() {
    }






    public static KnowledgeKey parseKnowledgeKey(String key) {
        if (key == null || key.length() < 3) {
            return null;
        }
        int split = key.indexOf('_');
        if (split <= 0) {
            return null;
        }
        KnowledgeType type = switch (key.substring(0, split)) {
            case "T" -> KnowledgeType.THEORY;
            case "O" -> KnowledgeType.OBSERVATION;
            default -> null;
        };
        return type == null ? null : new KnowledgeKey(type, key.substring(split + 1));
    }

     
    public static boolean grantsPageFlag(String flags) {
        if (flags == null || flags.isEmpty()) {
            return false;
        }
        for (String token : flags.split(",")) {
            if ("PAGE".equals(token)) {
                return true;
            }
        }
        return false;
    }

     
    public static int positiveDelta(int storedAmount, int currentAmount) {
        return Math.max(0, storedAmount - currentAmount);
    }
}
