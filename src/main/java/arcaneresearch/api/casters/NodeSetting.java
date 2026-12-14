package arcaneresearch.api.casters;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class NodeSetting {
    int value;
    public String key;
    String description;
    INodeSettingType type;
    String research;

    public NodeSetting(String key, String description, INodeSettingType setting, String research) {
        this.key = key;
        this.type = setting;
        this.value = setting.getDefault();
        this.description = description;
        this.research = research;
    }

    public NodeSetting(String key, String description, INodeSettingType setting) {
        this(key, description, setting, null);
    }

    public int getValue() {
        return type.getValue(value);
    }

    public void setValue(int trueValue) {
        // TODO: silently settles on the closest reachable value when trueValue
        // is not representable; report the failure instead.
        int lastValue = -1;
        value = 0;
        while (getValue() != trueValue && lastValue != value) {
            lastValue = value;
            increment();
        }
    }

    public int getRawValue() {
        return value;
    }

    public void setRawValue(int raw) {
        this.value = type.clamp(raw);
    }

    public String getResearch() {
        return research;
    }

    public String getValueText() {
        return Component.translatable(type.getValueText(value)).getString();
    }

    public void increment() {
        value++;
        value = getType().clamp(value);
    }

    public void decrement() {
        value--;
        value = getType().clamp(value);
    }

    public INodeSettingType getType() {
        return type;
    }

    public String getLocalizedName() {
        return Component.translatable(description).getString();
    }

    public interface INodeSettingType {
        int getDefault();

        int clamp(int i);

        int getValue(int value);

        String getValueText(int value);
    }

    public static class NodeSettingIntList implements INodeSettingType {
        int[] values;
        String[] descriptions;

        public NodeSettingIntList(int[] values, String[] descriptions) {
            // TODO: validate that values is non-empty and matches
            // descriptions.length; clamp() otherwise produces -1 and AIOOBE.
            this.values = values;
            this.descriptions = descriptions;
        }

        @Override
        public int getDefault() {
            return 0;
        }

        @Override
        public int clamp(int old) {
            return Mth.clamp(old, 0, values.length - 1);
        }

        @Override
        public int getValue(int value) {
            return values[clamp(value)];
        }

        @Override
        public String getValueText(int value) {
            return descriptions[clamp(value)];
        }
    }

    public static class NodeSettingIntRange implements INodeSettingType {
        int min, max;

        public NodeSettingIntRange(int min, int max) {
            this.min = min;
            this.max = max;
        }

        @Override
        public int getDefault() {
            return min;
        }

        @Override
        public int clamp(int old) {
            return Mth.clamp(old, min, max);
        }

        @Override
        public int getValue(int value) {
            return clamp(value);
        }

        @Override
        public String getValueText(int value) {
            return String.valueOf(getValue(value));
        }
    }
}
