package arcaneresearch.common.entities.ai.misc;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import arcaneresearch.common.blocks.aura.AuraBlocks;
import arcaneresearch.common.entities.monster.cult.EntityCultistCleric;
import java.util.EnumSet;
public class AIAltarFocus extends Goal {
    private final EntityCultistCleric cleric;
    public AIAltarFocus(EntityCultistCleric cleric) {
        this.cleric = cleric;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }
    @Override
    public boolean canUse() {
        return cleric.isRitualist() && cleric.hasHome();
    }
    @Override
    public boolean canContinueToUse() {
        return cleric.isRitualist() && cleric.hasHome();
    }
    @Override
    public void start() {
        // A goal that was running before the cleric became a ritualist can leave
        // a path behind (RangedAttackGoal.stop does not cancel navigation).
        // Lock the cleric in place so the beam channel is truly stationary.
        this.cleric.stopInPlace();
    }
    @Override
    public void tick() {
        BlockPos home = cleric.getHomePos();
        if (home != null && cleric.tickCount % 40 == 0
                && (home.distSqr(cleric.blockPosition()) > 16.0
                || !cleric.level().getBlockState(home).is(AuraBlocks.ELDRITCH_ALTAR.get()))) {
            cleric.setRitualist(false);
        }
    }
}
