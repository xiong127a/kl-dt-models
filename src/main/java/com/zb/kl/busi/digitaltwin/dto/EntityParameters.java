package com.zb.kl.busi.digitaltwin.dto;

import com.zb.kl.kldtskeleton.skeleton.DigitalTwinProperty;

import java.util.List;

/**
 * 实体任务节点参数
 */
public class EntityParameters {

    /**
     * dt id
     */
    private String dtCode;

    /**
     * 工作流id
     */
    private String flowId;

    /**
     * 孪生体定义(json字符串)
     */
    //private String dtDefine;
    private EntityDefine dtDefine;

    /**
     * 实体服务名
     */
    private String serviceName;

    public String getDtCode() {
        return dtCode;
    }

    public void setDtCode(String dtCode) {
        this.dtCode = dtCode;
    }
}
