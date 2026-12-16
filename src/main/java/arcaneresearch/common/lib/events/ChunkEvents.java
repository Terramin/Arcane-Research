package arcaneresearch.common.lib.events;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import arcaneresearch.Arcaneresearch;
import arcaneresearch.api.golems.seals.ISealEntity;
import arcaneresearch.common.golems.seals.SealEntity;
import arcaneresearch.common.golems.seals.SealHandler;
import arcaneresearch.common.lib.network.PacketHandler;
import arcaneresearch.common.lib.network.misc.PacketSealToClient;
import arcaneresearch.common.lib.utils.WholeTagCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = Arcaneresearch.MODID)
public class ChunkEvents {
    private static final String ARCANERESEARCH_DATA_KEY = "Arcaneresearch";
    private static final String SEALS_KEY = "seals";

     
    public static final AttachmentType<CompoundTag> ARCANERESEARCH_DATA =
            AttachmentType.<CompoundTag>builder(() -> new CompoundTag())
                    .serialize(new IAttachmentSerializer<>() {
                        @Override
                        public CompoundTag read(IAttachmentHolder holder, ValueInput input) {
                            return input.read(WholeTagCodec.MAP_CODEC).orElseGet(CompoundTag::new);
                        }

                        @Override
                        public boolean write(CompoundTag data, ValueOutput output) {
                            output.store(WholeTagCodec.MAP_CODEC, data);
                            return !data.isEmpty();
                        }
                    })
                    .build();

    @SubscribeEvent
    public static void registerAttachments(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "chunk_data"),
                () -> ARCANERESEARCH_DATA);
    }

    @SubscribeEvent
    public static void onChunkSave(ChunkDataEvent.Save event) {
        if (event.getLevel() instanceof Level level && !level.isClientSide()) {
            ChunkPos chunkPos = event.getChunk().getPos();
            CompoundTag arcaneresearchData = new CompoundTag();
            ListTag sealList = new ListTag();
            for (ISealEntity seal : SealHandler.getSealsInChunk(level, chunkPos)) {
                if (seal.getSeal() != null) {
                    CompoundTag sealNbt = seal.writeNBT();
                    sealList.add(sealNbt);
                }
            }
            if (!sealList.isEmpty()) {
                arcaneresearchData.put(SEALS_KEY, sealList);
            }
            if (!arcaneresearchData.isEmpty()) {
                event.getChunk().setData(ARCANERESEARCH_DATA, arcaneresearchData);
            }
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkDataEvent.Load event) {
        if (event.getLevel() instanceof Level level && !level.isClientSide()) {
            CompoundTag data = event.getChunk().getData(ARCANERESEARCH_DATA);
            if (data.isEmpty()) {

                CompoundTag raw = event.getData().write();
                if (raw.contains(ARCANERESEARCH_DATA_KEY)) {
                    data = raw.getCompoundOrEmpty(ARCANERESEARCH_DATA_KEY);
                    event.getChunk().setData(ARCANERESEARCH_DATA, data);
                }
            }
            {
                CompoundTag arcaneresearchData = data;
                if (arcaneresearchData.contains(SEALS_KEY)) {
                    ListTag sealList = arcaneresearchData.getListOrEmpty(SEALS_KEY);
                    for (int i = 0; i < sealList.size(); i++) {
                        CompoundTag sealNbt = sealList.getCompoundOrEmpty(i);
                        try {
                            SealEntity seal = new SealEntity();
                            seal.readNBT(sealNbt);
                            if (seal.getSeal() != null && seal.getSealPos() != null) {
                                if (!SealHandler.addSealEntity(level, seal)) {
                                    SealHandler.removeSealEntity(level, seal.getSealPos(), true);
                                    SealHandler.addSealEntity(level, seal);
                                }
                            }
                        } catch (Exception e) {
                            Arcaneresearch.LOGGER.error("Failed to load seal from chunk data", e);
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onChunkWatch(ChunkWatchEvent.Watch event) {
        ServerPlayer player = event.getPlayer();
        Level level = player.level();
        ChunkPos chunkPos = event.getPos();
        for (ISealEntity seal : SealHandler.getSealsInChunk(level, chunkPos)) {
            if (seal.getSeal() != null) {
                PacketHandler.sendToPlayer(new PacketSealToClient(seal), player);
            }
        }
    }

    @SubscribeEvent
    public static void onChunkUnWatch(ChunkWatchEvent.UnWatch event) {
    }
}
