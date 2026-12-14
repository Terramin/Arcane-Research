package arcaneresearch.api.aspects;

import net.minecraft.core.Direction;

import javax.annotation.Nullable;

/**
 * TODO: document the Direction parameters (null is passed for internal
 * access) and give the common no-op implementations defaults.
 */
public interface IEssentiaTransport {
    boolean isConnectable(Direction direction);

    boolean canInputFrom(Direction direction);

    boolean canOutputTo(Direction direction);

    void setSuction(Aspect aspect, int amount);

    @Nullable
    Aspect getSuctionType(Direction direction);

    int getSuctionAmount(Direction direction);

    int takeEssentia(Aspect aspect, int amount, Direction direction);

    int addEssentia(Aspect aspect, int amount, Direction direction);

    @Nullable
    Aspect getEssentiaType(Direction direction);

    int getEssentiaAmount(Direction direction);

    int getMinimumSuction();

    default boolean isBlocked() {
        return false;
    }
}
