package com.zb.kl.busi.digitaltwin.dto;

import com.zb.kl.kldtskeleton.skeleton.DigitalTwinProperty;

import java.util.List;

/**
 *
 *
 * @author wangxy
 * @since 2023-11-20
 */
public class DigitalTwinParameters {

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
    private DigitalTwinDefine dtDefine;

    /**
     * 孪生体服务名
     */
    private String serviceName;
    /**
     * 实体code
     */
    private String entityCode;
    /**
     * 数字系统id
     */
    private String digitalSystemId;;

    /**
     *  http params
     */
    private List<DigitalTwinProperty> dtParams;

    public void setDtCode(String dtCode) {
        this.dtCode = dtCode;
    }
    public String getDtCode() {
        return dtCode;
    }

    public String getFlowId() {
        return flowId;
    }

    public void setFlowId(String flowId) {
        this.flowId = flowId;
    }

    public void setDtDefine(DigitalTwinDefine dtDefine) {
        this.dtDefine = dtDefine;
    }

    public DigitalTwinDefine getDtDefine() {
        return dtDefine;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public List<DigitalTwinProperty> getDtParams() {
        return dtParams;
    }

    public void setDtParams(List<DigitalTwinProperty> dtParams) {
        this.dtParams = dtParams;
    }

    public String getEntityCode() {
        return entityCode;
    }

    public void setEntityCode(String entityCode) {
        this.entityCode = entityCode;
    }

    public String getDigitalSystemId() {
        return digitalSystemId;
    }

    public void setDigitalSystemId(String digitalSystemId) {
        this.digitalSystemId = digitalSystemId;
    }
}
