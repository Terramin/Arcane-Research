package arcaneresearch.api.aspects;

/**
 * Legacy 1.12-style aspect container contract.
 *
 * <p>TODO: document replacements for the deprecated methods, split get/set
 * from behavior, and define whether {@link #setAspects(AspectList)} takes
 * ownership of the list.</p>
 */
public interface IAspectContainer {
    AspectList getAspects();

    void setAspects(AspectList aspects);

    boolean doesContainerAccept(Aspect aspect);

    int addToContainer(Aspect aspect, int amount);

    boolean takeFromContainer(Aspect aspect, int amount);

    @Deprecated
    boolean takeFromContainer(AspectList aspects);

    boolean doesContainerContainAmount(Aspect aspect, int amount);

    @Deprecated
    boolean doesContainerContain(AspectList aspects);

    int containerContains(Aspect aspect);
}
