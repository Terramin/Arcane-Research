package arcaneresearch.api.golems.seals;

public interface ISealConfigToggles {
    // TODO: Implementations return their internal props array; callers can mutate/replace toggles bypassing setToggle. Return a clone or unmodifiable view.
    SealToggle[] getToggles();

    void setToggle(int index, boolean value);

    class SealToggle {
        // TODO: Public mutable fields duplicate getValue/setValue (key/name have getters only); make fields private and key/name final so state changes go through the setters.
        public boolean value;
        public String key;
        public String name;

        public SealToggle(boolean value, String key, String name) {
            this.value = value;
            this.key = key;
            this.name = name;
        }

        public boolean getValue() {
            return value;
        }

        public void setValue(boolean value) {
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public String getName() {
            return name;
        }
    }
}
