package arcaneresearch.common.lib.capabilities;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.api.research.knowledge.KnowledgeDataSerializer;
import arcaneresearch.api.research.knowledge.PlayerKnowledgeData;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Forge capability storing a player's research knowledge.
 *
 * <p>The capability is a thin adapter: the data lives in
 * {@link PlayerKnowledgeData} and its persistence in
 * {@link KnowledgeDataSerializer}. The NBT format is versioned and still
 * reads legacy saves.</p>
 */
public class PlayerKnowledge {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Arcaneresearch.MODID, "knowledge");

    /**
     * Capability implementation backed by {@link PlayerKnowledgeData}.
     * Every method delegates to the model; only registry-dependent status
     * lookup and network sync stay here.
     */
    public static class DefaultImpl implements IPlayerKnowledge {
        private PlayerKnowledgeData data = new PlayerKnowledgeData();

        @Override
        public boolean addPresentedDiscovery(@Nonnull String key) {
            return data.addPresentedDiscovery(key);
        }

        @Override
        public boolean hasPresentedDiscovery(@Nonnull String key) {
            return data.hasPresentedDiscovery(key);
        }

        @Override
        public boolean consumePresentedDiscovery(@Nonnull String key) {
            return data.consumePresentedDiscovery(key);
        }

        @Override
        public void clearPresentedDiscoveries() {
            data.clearPresentedDiscoveries();
        }

        @Override
        public void clear() {
            data.clear();
        }

        @Override
        public EnumResearchStatus getResearchStatus(@Nonnull String res) {
            if (!data.isResearchKnown(res)) {
                return EnumResearchStatus.UNKNOWN;
            }
            ResearchEntry entry = ResearchCategories.getResearch(res);
            if (entry == null || entry.getStages() == null || data.getResearchStage(res) > entry.getStages().length) {
                return EnumResearchStatus.COMPLETE;
            }
            return EnumResearchStatus.IN_PROGRESS;
        }

        @Override
        public boolean isResearchKnown(String res) {
            return data.isResearchKnown(res);
        }

        @Override
        public boolean isResearchComplete(String res) {
            return getResearchStatus(res) == EnumResearchStatus.COMPLETE;
        }

        @Override
        public int getResearchStage(@NotNull String res) {
            return data.getResearchStage(res);
        }

        @Override
        public boolean setResearchStage(@NotNull String res, int stage) {
            return data.setResearchStage(res, stage);
        }

        @Override
        public boolean addResearch(@Nonnull String res) {
            return data.addResearch(res);
        }

        @Override
        public boolean removeResearch(@Nonnull String res) {
            return data.removeResearch(res);
        }

        @Nonnull
        @Override
        public java.util.Set<String> getResearchList() {
            return data.getResearchList();
        }

        @Override
        public boolean setResearchFlag(@Nonnull String res, @Nonnull EnumResearchFlag flag) {
            return data.setResearchFlag(res, flag);
        }

        @Override
        public boolean clearResearchFlag(@Nonnull String res, @Nonnull EnumResearchFlag flag) {
            return data.clearResearchFlag(res, flag);
        }

        @Override
        public boolean hasResearchFlag(@Nonnull String res, @Nonnull EnumResearchFlag flag) {
            return data.hasResearchFlag(res, flag);
        }

        @Override
        public boolean addKnowledge(@NotNull EnumKnowledgeType type, @Nullable String category, int amount) {
            return data.addKnowledge(type, category, amount);
        }

        @Override
        public int getKnowledge(@NotNull EnumKnowledgeType type, @Nullable String category) {
            return data.getKnowledge(type, category);
        }

        @Override
        public int getKnowledgeRaw(@NotNull EnumKnowledgeType type, @Nullable String category) {
            return data.getKnowledgeRaw(type, category);
        }

        @Override
        public void sync(@Nonnull ServerPlayer player) {
            arcaneresearch.common.lib.network.PacketHandler.sendToPlayer(
                    new arcaneresearch.common.lib.network.playerdata.PacketSyncKnowledge(player),
                    player
            );
        }

        @Override
        public CompoundTag serializeNBT() {
            return KnowledgeDataSerializer.write(data);
        }

        @Override
        public void deserializeNBT(CompoundTag rootTag) {
            data = KnowledgeDataSerializer.read(rootTag);
            addAutoUnlockResearch();
        }

        private void addAutoUnlockResearch() {
            for (ResearchCategory cat : ResearchCategories.researchCategories.values()) {
                for (ResearchEntry ri : cat.research.values()) {
                    if (ri.hasMeta(ResearchEntry.EnumResearchMeta.AUTOUNLOCK)) {
                        data.addResearch(ri.getKey());
                    }
                }
            }
        }
    }

    /**
     * Forge capability provider exposing one {@link DefaultImpl} instance.
     */
    public static class Provider implements ICapabilitySerializable<CompoundTag> {
        public static final ResourceLocation NAME = ID;
        private final DefaultImpl knowledge = new DefaultImpl();
        private final LazyOptional<IPlayerKnowledge> optional = LazyOptional.of(() -> knowledge);

        @Nonnull
        @Override
        public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
            if (cap == ArcaneresearchCapabilities.KNOWLEDGE) {
                return optional.cast();
            }
            return LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            return knowledge.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            knowledge.deserializeNBT(nbt);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}
