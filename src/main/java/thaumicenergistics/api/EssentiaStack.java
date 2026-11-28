package thaumicenergistics.api;

// EN: Value object: an Arcane Research aspect plus an integer amount.
// RU: Объект-значение: аспект Arcane Research плюс целое количество.
// EN: NOTE(API-02): the old class stored the aspect tag as a String; we keep a live Aspect reference.
// RU: NOTE(API-02): старый класс хранил строку-тег аспекта; здесь храним живую ссылку на Aspect.
// EN: NOTE(API-02B): adapt equals/hashCode for KeyCounter use if an AEKey is not created for every stack.
// RU: NOTE(API-02B): адаптировать equals/hashCode для KeyCounter, если не каждый стек становится AEKey.

import arcaneresearch.api.aspects.Aspect;
import net.minecraft.nbt.CompoundTag;

public final class EssentiaStack {
    private final Aspect aspect;
    private int amount;

    public EssentiaStack(Aspect aspect, int amount) {
        if (aspect == null) {
            // EN: NOTE(API-02C): throw a descriptive exception or use the "_unknown" aspect instead.
            // RU: NOTE(API-02C): бросать понятное исключение или использовать аспект "_unknown".
            throw new IllegalArgumentException("aspect must not be null");
        }
        this.aspect = aspect;
        this.amount = amount;
    }

    public Aspect getAspect() {
        return aspect;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public CompoundTag toNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Aspect", aspect.getTag());
        tag.putInt("Amount", amount);
        return tag;
    }

    public static EssentiaStack fromNBT(CompoundTag tag) {
        // EN: NOTE(API-02D): handle unknown aspect tags gracefully (old code lost requestable/craftable fields).
        // RU: NOTE(API-02D): мягко обрабатывать неизвестные теги аспектов (старый код терял поля requestable/craftable).
        Aspect aspect = Aspect.getAspect(tag.getString("Aspect"));
        return new EssentiaStack(aspect, tag.getInt("Amount"));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof EssentiaStack stack)) return false;
        return amount == stack.amount && aspect == stack.aspect;
    }

    @Override
    public int hashCode() {
        return 31 * aspect.hashCode() + amount;
    }

    @Override
    public String toString() {
        return amount + "x " + aspect.getTag();
    }
}
