package arcaneresearch.common.lib.warp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Maps a rolled effect strength to a {@link WarpOutcome} using inclusive
 * bands.
 *
 * <p>This replaces the long {@code if (eff <= n)} chain of 1.12.2 while
 * keeping its exact ranges: bands may not overlap and gaps simply produce no
 * outcome.</p>
 */
public final class WarpOutcomeTable {

    /**
     * Inclusive range of strengths handled by one outcome.
     *
     * @param min     lowest strength in the band
     * @param max     highest strength in the band
     * @param outcome outcome applied for the band
     */
    public record Band(int min, int max, WarpOutcome outcome) {

        /**
         * Validates the band.
         *
         * @throws IllegalArgumentException when {@code min > max}
         * @throws NullPointerException     when {@code outcome} is {@code null}
         */
        public Band {
            if (min > max) {
                throw new IllegalArgumentException("Warp band minimum " + min + " is above maximum " + max);
            }
            Objects.requireNonNull(outcome, "outcome");
        }

        /**
         * Checks whether a strength belongs to this band.
         *
         * @param strength rolled effect strength
         * @return {@code true} when {@code min <= strength <= max}
         */
        public boolean contains(int strength) {
            return strength >= min && strength <= max;
        }
    }

    private final List<Band> bands;

    private WarpOutcomeTable(List<Band> bands) {
        this.bands = bands;
    }

    /**
     * Selects the outcome for a strength.
     *
     * @param strength rolled effect strength
     * @return matching outcome, or empty when the strength falls into a gap
     */
    public Optional<WarpOutcome> select(int strength) {
        for (Band band : this.bands) {
            if (band.contains(strength)) {
                return Optional.of(band.outcome());
            }
            if (band.min() > strength) {
                break;
            }
        }
        return Optional.empty();
    }

    /**
     * Creates a builder for a new table.
     *
     * @return an empty builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Collects bands and rejects overlapping ranges on {@link #build()}. */
    public static final class Builder {

        private final List<Band> bands = new ArrayList<>();

        private Builder() {
        }

        /**
         * Adds an inclusive band.
         *
         * @param min     lowest strength in the band
         * @param max     highest strength in the band
         * @param outcome outcome applied for the band
         * @return this builder
         */
        public Builder band(int min, int max, WarpOutcome outcome) {
            this.bands.add(new Band(min, max, outcome));
            return this;
        }

        /**
         * Builds the immutable table.
         *
         * @return the finished table
         * @throws IllegalStateException when two bands overlap
         */
        public WarpOutcomeTable build() {
            List<Band> sorted = new ArrayList<>(this.bands);
            sorted.sort(Comparator.comparingInt(Band::min));
            for (int i = 1; i < sorted.size(); ++i) {
                Band previous = sorted.get(i - 1);
                Band current = sorted.get(i);
                if (previous.max() >= current.min()) {
                    throw new IllegalStateException("Warp bands " + previous.min() + ".." + previous.max()
                            + " and " + current.min() + ".." + current.max() + " overlap");
                }
            }
            return new WarpOutcomeTable(List.copyOf(sorted));
        }
    }
}
