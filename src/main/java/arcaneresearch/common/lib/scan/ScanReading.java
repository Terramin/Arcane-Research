package arcaneresearch.common.lib.scan;

import arcaneresearch.api.aspects.AspectList;
import org.jetbrains.annotations.Nullable;

/**
 * The single result model of one resolved scan: what was aimed at, the
 * deterministic wallet key, the primary research key, the aspects and the
 * display name.
 *
 * <p>This is what both the client display (hand lens, HUD) and the server
 * reward path consume, so what the player sees is by construction the same
 * data a note is created from.</p>
 *
 * <p>Invariants:</p>
 * <ul>
 *   <li>{@code aspects} is an owned copy (or null), never a shared registry
 *       entry: callers may mutate it.</li>
 *   <li>{@code key} is empty for sky/none: those are handled by the research
 *       registry, not by the aspect wallet.</li>
 *   <li>{@code researchKey} is the celestial key for the sky, otherwise the
 *       first non-empty key of the matching scan things (possibly empty).</li>
 * </ul>
 */
public record ScanReading(ScanTarget target,
                          String key,
                          String researchKey,
                          @Nullable AspectList aspects,
                          String name) {

    public ScanReading {
        target = target == null ? ScanTarget.none() : target;
        key = key == null ? "" : key;
        researchKey = researchKey == null ? "" : researchKey;
        name = name == null ? "" : name;
    }

    public boolean hasAspects() {
        return aspects != null && !aspects.isEmpty();
    }

    public boolean isNone() {
        return target.isNone();
    }
}
