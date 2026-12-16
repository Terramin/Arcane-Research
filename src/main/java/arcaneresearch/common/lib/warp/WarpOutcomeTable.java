package arcaneresearch.common.lib.warp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;









public final class WarpOutcomeTable {








    public record Band(int min, int max, WarpOutcome outcome) {







        public Band {
            if (min > max) {
                throw new IllegalArgumentException("Warp band minimum " + min + " is above maximum " + max);
            }
            Objects.requireNonNull(outcome, "outcome");
        }







        public boolean contains(int strength) {
            return strength >= min && strength <= max;
        }
    }

    private final List<Band> bands;

    private WarpOutcomeTable(List<Band> bands) {
        this.bands = bands;
    }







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






    public static Builder builder() {
        return new Builder();
    }

     
    public static final class Builder {

        private final List<Band> bands = new ArrayList<>();

        private Builder() {
        }









        public Builder band(int min, int max, WarpOutcome outcome) {
            this.bands.add(new Band(min, max, outcome));
            return this;
        }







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
