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

     





    private static CompoundTag persisted(Player player) {
        CompoundTag persistent = player.getPersistentData();
        CompoundTag persisted = persistent.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        migrateLegacyWallet(persistent, persisted);
        persistent.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    private static void migrateLegacyWallet(CompoundTag persistent, CompoundTag persisted) {
        if (!persisted.contains(ROOT) && persistent.contains(ROOT)) {
            persisted.put(ROOT, persistent.getCompoundOrEmpty(ROOT).copy());
            persistent.remove(ROOT);
        }
    }

    private static CompoundTag root(Player player) {
        CompoundTag persisted = persisted(player);
        if (!persisted.contains(ROOT)) {
            persisted.put(ROOT, new CompoundTag());
        }
        return persisted.getCompoundOrEmpty(ROOT);
    }

     




    public static void copyAcrossClone(Player oldPlayer, Player newPlayer) {
        if (oldPlayer == null || newPlayer == null || oldPlayer == newPlayer) {
            return;
        }

        CompoundTag oldPersistent = oldPlayer.getPersistentData();
        CompoundTag oldPersisted = oldPersistent.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);

        CompoundTag wallet = null;
        if (oldPersisted.contains(ROOT)) {
            wallet = oldPersisted.getCompoundOrEmpty(ROOT);
        } else if (oldPersistent.contains(ROOT)) {
            wallet = oldPersistent.getCompoundOrEmpty(ROOT); 
        }
        if (wallet == null || wallet.isEmpty()) {
            return;
        }

        CompoundTag newPersistent = newPlayer.getPersistentData();
        CompoundTag newPersisted = newPersistent.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        if (!newPersisted.contains(ROOT)) {
            newPersisted.put(ROOT, wallet.copy());
            newPersistent.put(Player.PERSISTED_NBT_TAG, newPersisted);
        }
    }

     



    public static CompoundTag serialize(Player player) {
        CompoundTag tag = new CompoundTag();
        if (player == null) {
            return tag;
        }
        tag.put(ASPECTS, aspectsTag(player).copy());
        ListTag scanned = root(player).getListOrEmpty(SCANNED);
        tag.put(SCANNED, scanned.copy());
        return tag;
    }

     
    public static void restore(Player player, CompoundTag tag) {
        if (player == null || tag == null) {
            return;
        }
        CompoundTag root = root(player);
        if (tag.contains(ASPECTS)) {
            root.put(ASPECTS, tag.getCompoundOrEmpty(ASPECTS).copy());
        }
        if (tag.contains(SCANNED)) {
            root.put(SCANNED, tag.getListOrEmpty(SCANNED).copy());
        }
    }

    private static CompoundTag aspectsTag(Player player) {
        CompoundTag root = root(player);
        if (!root.contains(ASPECTS)) {
            root.put(ASPECTS, new CompoundTag());
        }
        return root.getCompoundOrEmpty(ASPECTS);
    }

    public static int getAmount(Player player, Aspect aspect) {
        if (player == null || aspect == null) {
            return 0;
        }
        String key = aspect.getTag();
        if (key == null) {
            return 0;
        }
        return aspectsTag(player).getIntOr(key, 0);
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
        tags.putInt(key, WalletMath.add(tags.getIntOr(key, 0), amount));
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
        int have = tags.getIntOr(key, 0);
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
        if (!root.contains(SCANNED)) {
            return false;
        }
        for (Tag tag : root.getListOrEmpty(SCANNED)) {
            if (tag instanceof net.minecraft.nbt.StringTag stringTag && key.equals(stringTag.value())) {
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
            if (root.contains(SCANNED)) {
                return root.getListOrEmpty(SCANNED);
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
        if (root.contains(SCANNED)) {
            list = root.getListOrEmpty(SCANNED);
            for (Tag tag : list) {
                if (tag instanceof net.minecraft.nbt.StringTag stringTag && key.equals(stringTag.value())) {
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
            for (String key : tags.keySet()) {
                int amount = tags.getIntOr(key, 0);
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