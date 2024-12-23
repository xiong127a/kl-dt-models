package com.zb.kl.enumerate;

/**
 * 执行（操作）状态
 *
 * @author qianyue
 * @since 2024-12-13
 */
public enum ExecStatus {

    UNDERWAY(0, "进行中"),
    SUCCESS(1, "完成"),
    FAILED(-1, "失败");

    ExecStatus(Integer code, String note) {
        this.code = code;
        this.note = note;
    }
    private final Integer code;
    private final String note;


}
