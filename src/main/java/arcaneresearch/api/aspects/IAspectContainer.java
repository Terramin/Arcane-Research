package arcaneresearch.api.aspects;








public interface IAspectContainer {
    AspectList getAspects();

    void setAspects(AspectList aspects);

    boolean doesContainerAccept(Aspect aspect);

    int addToContainer(Aspect aspect, int amount);

    boolean takeFromContainer(Aspect aspect, int amount);

    /**
     * @deprecated use the per-aspect overload {@link #takeFromContainer(Aspect, int)};
     *             no equivalent single call exists.
     */
    @Deprecated
    boolean takeFromContainer(AspectList aspects);

    boolean doesContainerContainAmount(Aspect aspect, int amount);

    /**
     * @deprecated use {@link #doesContainerContainAmount(Aspect, int)} per aspect;
     *             no equivalent single call exists.
     */
    @Deprecated
    boolean doesContainerContain(AspectList aspects);

    int containerContains(Aspect aspect);
}
