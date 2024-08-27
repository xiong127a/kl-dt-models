package com.zb.kl.enumerate;

import lombok.Data;

/**
 * 孪生体状态
 *
 *
 * @author qianyue
 * @since 2024-08-27
 */
public enum TwinningStatus {

    RELEASE(2, "发布"),
    /**
     * 保存即发布
     */
    SAVE(1, "保存");

    TwinningStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private final Integer code;

    private final String name;

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
