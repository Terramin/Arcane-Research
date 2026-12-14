package arcaneresearch.api.research;

import net.minecraft.world.entity.Entity;

public class ScanResult {
    public byte type = 0;
    public int id;
    public int meta;
    public Entity entity;
    public String phenomena;

    public ScanResult(byte type, int blockId, int blockMeta, Entity entity, String phenomena) {
        this.type = type;
        this.id = blockId;
        this.meta = blockMeta;
        this.entity = entity;
        this.phenomena = phenomena;
    }

    // TODO: equals returns true for any non-ScanResult object and can return false when comparing an
    // instance to itself (type 2/3 with null entity/phenomena). Return false for foreign types, handle
    // nulls, and override hashCode since equals is overridden.
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ScanResult sr) {
            if (this.type != sr.type) {
                return false;
            }
            if (this.type == 1 && (this.id != sr.id || this.meta != sr.meta)) {
                return false;
            }
            if (this.type == 2 && (this.entity == null || sr.entity == null
                    || this.entity.getId() != sr.entity.getId())) {
                return false;
            }
            if (this.type == 3 && (this.phenomena == null
                    || !this.phenomena.equals(sr.phenomena))) {
                return false;
            }
        }
        return true;
    }
}
