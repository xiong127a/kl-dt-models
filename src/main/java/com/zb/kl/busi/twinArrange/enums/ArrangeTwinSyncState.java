package com.zb.kl.busi.twinArrange.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * The synchronization status of arranged digital twin definition and management-center.
 *
 * @author wangxy
 * @since 2024-04-02
 */
public enum ArrangeTwinSyncState {

    SYNCED(0, "已同步"),
    UNSYNC(1, "待同布");

    @EnumValue
    private final Integer code;

    private final String name;

    ArrangeTwinSyncState(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
