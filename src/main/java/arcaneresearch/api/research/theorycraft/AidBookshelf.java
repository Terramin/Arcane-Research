package arcaneresearch.api.research.theorycraft;

import net.minecraft.world.level.block.Blocks;

// TODO: Unused duplicate of arcaneresearch.common.lib.research.theorycraft.AidBookshelf -
// TheoryRegistry only registers the common copy. Delete this one or keep both in sync.
public class AidBookshelf implements ITheorycraftAid {
    @Override
    public Object getAidObject() {
        return Blocks.BOOKSHELF;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<? extends TheorycraftCard>[] getCards() {
        return new Class[]{
                CardBalance.class,
                CardNotation.class,
                CardNotation.class,
                CardStudy.class,
                CardStudy.class,
                CardStudy.class
        };
    }
}