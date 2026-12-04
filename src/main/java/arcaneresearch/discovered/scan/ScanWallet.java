package arcaneresearch.discovered.scan;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import arcaneresearch.api.aspects.Aspect;

public final class ScanWallet {
    private static final String ROOT = "HexScanWallet";
    private static final String ASPECTS = "aspects";
    private static final String SCANNED = "scanned";

    private ScanWallet() {
    }

    /**
     * Stores the wallet in Forge's {@link Player#PERSISTED_NBT_TAG} section, which is copied
     * to the new player instance on respawn/dimension clone and saved with the player.
     * Legacy saves kept {@code HexScanWallet} directly under the Forge data root; those are
     * migrated on first access. Never loses data if {@code getCompound} returns a fresh tag.
     */
    private static CompoundTag persisted(Player player) {
        CompoundTag persistent = player.getPersistentData();
        CompoundTag persisted = persistent.getCompound(Player.PERSISTED_NBT_TAG);
        migrateLegacyWallet(persistent, persisted);
        persistent.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    private static void migrateLegacyWallet(CompoundTag persistent, CompoundTag persisted) {
        if (!persisted.contains(ROOT, Tag.TAG_COMPOUND) && persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            persisted.put(ROOT, persistent.getCompound(ROOT).copy());
            persistent.remove(ROOT);
        }
    }

    private static CompoundTag root(Player player) {
        CompoundTag persisted = persisted(player);
        if (!persisted.contains(ROOT, Tag.TAG_COMPOUND)) {
            persisted.put(ROOT, new CompoundTag());
        }
        return persisted.getCompound(ROOT);
    }

    /**
     * Clone fallback for old saves. Vanilla {@code restoreFrom} copies {@code PlayerPersisted}
     * before {@code PlayerEvent.Clone}; it does not copy legacy root-level wallet data. Never
     * overwrites a wallet already present on {@code newPlayer}, and never aliases old NBT.
     */
    public static void copyAcrossClone(Player oldPlayer, Player newPlayer) {
        if (oldPlayer == null || newPlayer == null || oldPlayer == newPlayer) {
            return;
        }

        CompoundTag oldPersistent = oldPlayer.getPersistentData();
        CompoundTag oldPersisted = oldPersistent.getCompound(Player.PERSISTED_NBT_TAG);

        CompoundTag wallet = null;
        if (oldPersisted.contains(ROOT, Tag.TAG_COMPOUND)) {
            wallet = oldPersisted.getCompound(ROOT);
        } else if (oldPersistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            wallet = oldPersistent.getCompound(ROOT); // legacy format
        }
        if (wallet == null || wallet.isEmpty()) {
            return;
        }

        CompoundTag newPersistent = newPlayer.getPersistentData();
        CompoundTag newPersisted = newPersistent.getCompound(Player.PERSISTED_NBT_TAG);
        if (!newPersisted.contains(ROOT, Tag.TAG_COMPOUND)) {
            newPersisted.put(ROOT, wallet.copy());
            newPersistent.put(Player.PERSISTED_NBT_TAG, newPersisted);
        }
    }

    /**
     * Full wallet snapshot used by death persistence: both aspect amounts and scanned keys.
     * The returned tag is a copy and is safe to store in another NBT compound.
     */
    public static CompoundTag serialize(Player player) {
        CompoundTag tag = new CompoundTag();
        if (player == null) {
            return tag;
        }
        tag.put(ASPECTS, aspectsTag(player).copy());
        ListTag scanned = root(player).getList(SCANNED, Tag.TAG_STRING);
        tag.put(SCANNED, scanned.copy());
        return tag;
    }

    /** Restores a wallet snapshot produced by {@link #serialize(Player)}. */
    public static void restore(Player player, CompoundTag tag) {
        if (player == null || tag == null) {
            return;
        }
        CompoundTag root = root(player);
        if (tag.contains(ASPECTS, Tag.TAG_COMPOUND)) {
            root.put(ASPECTS, tag.getCompound(ASPECTS).copy());
        }
        if (tag.contains(SCANNED, Tag.TAG_LIST)) {
            root.put(SCANNED, tag.getList(SCANNED, Tag.TAG_STRING).copy());
        }
    }

    private static CompoundTag aspectsTag(Player player) {
        CompoundTag root = root(player);
        if (!root.contains(ASPECTS, Tag.TAG_COMPOUND)) {
            root.put(ASPECTS, new CompoundTag());
        }
        return root.getCompound(ASPECTS);
    }

    public static int getAmount(Player player, Aspect aspect) {
        if (player == null || aspect == null) {
            return 0;
        }
        String key = aspect.getTag();
        if (key == null) {
            return 0;
        }
        return aspectsTag(player).getInt(key);
    }

    public static void add(Player player, Aspect aspect, int amount) {
        if (player == null || aspect == null || amount <= 0) {
            return;
        }
        String key = aspect.getTag();
        if (key == null) {
            return;
        }
        CompoundTag tags = aspectsTag(player);
        tags.putInt(key, WalletMath.add(tags.getInt(key), amount));
    }

    public static int remove(Player player, Aspect aspect, int amount) {
        if (player == null || aspect == null || amount <= 0) {
            return 0;
        }
        String key = aspect.getTag();
        if (key == null) {
            return 0;
        }
        CompoundTag tags = aspectsTag(player);
        int have = tags.getInt(key);
        int take = WalletMath.take(have, amount);
        if (take > 0) {
            int left = WalletMath.remaining(have, take);
            if (left > 0) {
                tags.putInt(key, left);
            } else {
                tags.remove(key);
            }
        }
        return take;
    }

    public static boolean hasScanned(Player player, String key) {
        if (player == null || key == null) {
            return true;
        }
        CompoundTag root = root(player);
        if (!root.contains(SCANNED, Tag.TAG_LIST)) {
            return false;
        }
        for (Tag tag : root.getList(SCANNED, Tag.TAG_STRING)) {
            if (key.equals(tag.getAsString())) {
                return true;
            }
        }
        return false;
    }

    public static ListTag scannedKeys(Player player) {
        if (player == null) {
            return new ListTag();
        }
        try {
            CompoundTag root = root(player);
            if (root.contains(SCANNED, Tag.TAG_LIST)) {
                return root.getList(SCANNED, Tag.TAG_STRING);
            }
        } catch (Exception ignored) {
        }
        return new ListTag();
    }

    public static void markScanned(Player player, String key) {
        if (player == null || key == null) {
            return;
        }
        CompoundTag root = root(player);
        ListTag list;
        if (root.contains(SCANNED, Tag.TAG_LIST)) {
            list = root.getList(SCANNED, Tag.TAG_STRING);
            for (Tag tag : list) {
                if (key.equals(tag.getAsString())) {
                    return;
                }
            }
        } else {
            list = new ListTag();
        }
        list.add(StringTag.valueOf(key));
        root.put(SCANNED, list);
    }

    public static java.util.Map<String, Integer> snapshot(Player player) {
        java.util.LinkedHashMap<String, Integer> out = new java.util.LinkedHashMap<>();
        if (player == null) {
            return out;
        }
        try {
            CompoundTag tags = aspectsTag(player);
            for (String key : tags.getAllKeys()) {
                int amount = tags.getInt(key);
                if (amount > 0) {
                    out.put(key, amount);
                }
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    private static final java.util.Map<String, Integer> VIEW = new java.util.HashMap<>();
    private static final java.util.Map<String, Integer> VIEW_BONUS = new java.util.HashMap<>();

    public static synchronized void applyView(java.util.Map<String, Integer> wallet,
                                              java.util.Map<String, Integer> bonus) {
        VIEW.clear();
        VIEW_BONUS.clear();
        if (wallet != null) {
            VIEW.putAll(wallet);
        }
        if (bonus != null) {
            VIEW_BONUS.putAll(bonus);
        }
    }

    public static synchronized int viewAmount(Aspect aspect) {
        if (aspect == null) {
            return 0;
        }
        String key = aspect.getTag();
        if (key == null) {
            return 0;
        }
        Integer amount = VIEW.get(key);
        return amount == null ? 0 : amount;
    }

    public static synchronized int viewBonus(Aspect aspect) {
        if (aspect == null) {
            return 0;
        }
        String key = aspect.getTag();
        if (key == null) {
            return 0;
        }
        Integer amount = VIEW_BONUS.get(key);
        return amount == null ? 0 : amount;
    }
}