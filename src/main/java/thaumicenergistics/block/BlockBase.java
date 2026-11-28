package thaumicenergistics.block;

// EN: Modern replacement for the RV6 BlockBase (registry name, translation, creative tab and hardness
// RU: Современная замена RV6 BlockBase (registry name, перевод, креативный таб и твёрдость
// EN: are now handled by DeferredRegister, lang JSON and BlockBehaviour.Properties respectively).
// RU: теперь обрабатываются DeferredRegister, lang JSON и BlockBehaviour.Properties соответственно).
// EN: TODO(BLK-01): only the block-entity-capable base is kept; plain blocks can extend Block directly.
// RU: TODO(BLK-01): оставлена только база для блоков с block entity; обычные блоки могут наследовать Block.

import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public abstract class BlockBase extends BaseEntityBlock {
    protected BlockBase(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
