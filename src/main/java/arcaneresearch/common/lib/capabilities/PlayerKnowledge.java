package arcaneresearch.common.lib.capabilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.capabilities.IPlayerKnowledge;
import arcaneresearch.api.research.ResearchCategories;
import arcaneresearch.api.research.ResearchCategory;
import arcaneresearch.api.research.ResearchEntry;
import arcaneresearch.api.research.knowledge.KnowledgeDataSerializer;
import arcaneresearch.api.research.knowledge.PlayerKnowledgeData;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;









public class PlayerKnowledge {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "knowledge");






    public static final AttachmentType<DefaultImpl> ATTACHMENT = AttachmentType.<DefaultImpl>builder(DefaultImpl::new)
            .serialize(new IAttachmentSerializer<>() {
                @Override
                public DefaultImpl read(IAttachmentHolder holder, ValueInput input) {
                    DefaultImpl knowledge = new DefaultImpl();
                    input.read(WholeTagCodec.MAP_CODEC).ifPresent(knowledge::deserializeNBT);
                    return knowledge;
                }

                @Override
                public boolean write(DefaultImpl knowledge, ValueOutput output) {
                    output.store(WholeTagCodec.MAP_CODEC, knowledge.serializeNBT());
                    return true;
                }
            })
            .copyOnDeath()
            .build();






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

        /**
         * Imports a 1.20.1 knowledge capability payload (the value stored
         * under {@code ForgeCaps/arcaneresearch:knowledge}) into this model.
         * Anything already present wins over the legacy value, so a repeat
         * import cannot roll back newer progress.
         *
         * @param legacyTag 1.20.1 capability tag
         * @return {@code true} when something was imported
         */
        public boolean migrateLegacy(@Nullable CompoundTag legacyTag) {
            PlayerKnowledgeData merged = new PlayerKnowledgeData();
            merged.copyFrom(data);
            if (!KnowledgeMigration.merge(merged, legacyTag)) {
                return false;
            }
            data = merged;
            addAutoUnlockResearch();
            return true;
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





    public static class Provider {
        public static final Identifier NAME = ID;
        private final DefaultImpl knowledge = new DefaultImpl();

        public DefaultImpl get() {
            return knowledge;
        }

        public CompoundTag serializeNBT() {
            return knowledge.serializeNBT();
        }

        public void deserializeNBT(CompoundTag nbt) {
            knowledge.deserializeNBT(nbt);
        }
    }
}
