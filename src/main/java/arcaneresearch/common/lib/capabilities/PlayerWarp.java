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
import arcaneresearch.api.capabilities.IPlayerWarp;
import arcaneresearch.common.lib.utils.WholeTagCodec;

import javax.annotation.Nonnull;

public class PlayerWarp {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Arcaneresearch.MODID, "warp");






    public static final AttachmentType<DefaultImpl> ATTACHMENT = AttachmentType.<DefaultImpl>builder(DefaultImpl::new)
            .serialize(new IAttachmentSerializer<>() {
                @Override
                public DefaultImpl read(IAttachmentHolder holder, ValueInput input) {
                    DefaultImpl warp = new DefaultImpl();
                    input.read(WholeTagCodec.MAP_CODEC).ifPresent(warp::deserializeNBT);
                    return warp;
                }

                @Override
                public boolean write(DefaultImpl warp, ValueOutput output) {
                    output.store(WholeTagCodec.MAP_CODEC, warp.serializeNBT());
                    return true;
                }
            })
            .copyOnDeath()
            .build();

    public static class DefaultImpl implements IPlayerWarp {
        private int permanentWarp = 0;
        private int normalWarp = 0;
        private int temporaryWarp = 0;
        private int counter = 0;

        @Override
        public void clear() {
            permanentWarp = 0;
            normalWarp = 0;
            temporaryWarp = 0;
            counter = 0;
        }

        @Override
        public int get(@Nonnull EnumWarpType type) {
            return switch (type) {
                case PERMANENT -> permanentWarp;
                case NORMAL -> normalWarp;
                case TEMPORARY -> temporaryWarp;
            };
        }

        @Override
        public void set(@Nonnull EnumWarpType type, int amount) {
            amount = Math.min(500, Math.max(0, amount));
            switch (type) {
                case PERMANENT -> permanentWarp = amount;
                case NORMAL -> normalWarp = amount;
                case TEMPORARY -> temporaryWarp = amount;
            }
        }

        @Override
        public int add(@Nonnull EnumWarpType type, int amount) {
            int current = get(type);
            int newValue = Math.min(500, Math.max(0, current + amount));
            set(type, newValue);
            return newValue;
        }

        @Override
        public void reduce(@Nonnull EnumWarpType type, int amount) {
            set(type, get(type) - amount);
        }

        @Override
        public int getTotalWarp() {
            return permanentWarp + normalWarp + temporaryWarp;
        }

        @Override
        public int getPermanentWarp() {
            return permanentWarp + normalWarp;
        }

        @Override
        public boolean shouldTick() {
            return temporaryWarp > 0;
        }

        @Override
        public int getCounter() {
            return counter;
        }

        @Override
        public void setCounter(int count) {
            this.counter = count;
        }

        @Override
        public void sync(@Nonnull ServerPlayer player) {
            arcaneresearch.common.lib.network.PacketHandler.sendToPlayer(
                    new arcaneresearch.common.lib.network.playerdata.PacketSyncWarp(player),
                    player
            );
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("perm", permanentWarp);
            tag.putInt("norm", normalWarp);
            tag.putInt("temp", temporaryWarp);
            tag.putInt("counter", counter);
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            if (tag == null) {
                return;
            }
            if (!tag.contains("perm") && !tag.contains("norm") && !tag.contains("temp")
                    && tag.contains("warp")) {
                int[] old = tag.getIntArray("warp").orElse(new int[0]);
                permanentWarp = old.length > 0 ? Math.min(500, Math.max(0, old[0])) : 0;
                normalWarp = old.length > 1 ? Math.min(500, Math.max(0, old[1])) : 0;
                temporaryWarp = old.length > 2 ? Math.min(500, Math.max(0, old[2])) : 0;
                counter = tag.getIntOr("counter", 0);
                return;
            }
            permanentWarp = tag.getIntOr("perm", 0);
            normalWarp = tag.getIntOr("norm", 0);
            temporaryWarp = tag.getIntOr("temp", 0);
            counter = tag.getIntOr("counter", 0);
        }
    }





    public static class Provider {
        public static final Identifier NAME = ID;
        private final DefaultImpl warp = new DefaultImpl();

        public DefaultImpl get() {
            return warp;
        }

        public CompoundTag serializeNBT() {
            return warp.serializeNBT();
        }

        public void deserializeNBT(CompoundTag nbt) {
            warp.deserializeNBT(nbt);
        }
    }
}
