package com.zb.kl.busi.digitaltwin.dto;

import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;

import java.util.List;
import java.util.Map;

/**
 * 孪生体参数定义
 */
public class DigitalTwinDefine {

    /**
     * 孪生体信息
     */
    private TwinningDefinition twin;

    /**
     *  模型信息
     */
    private List<Map> aspect;

    /**
     * 数据系统连接信息
     */
    private List<Map> system;

    public TwinningDefinition getTwin() {
        return twin;
    }

    public void setTwin(TwinningDefinition twin) {
        this.twin = twin;
    }

    public List<Map> getAspect() {
        return aspect;
    }

    public void setAspect(List<Map> aspect) {
        this.aspect = aspect;
    }

    public List<Map> getSystem() {
        return system;
    }

    public void setSystem(List<Map> system) {
        this.system = system;
    }

    public DigitalTwinDefine() {
    }

    public DigitalTwinDefine(TwinningDefinition twin, List<Map> aspect, List<Map> system) {
        this.twin = twin;
        this.aspect = aspect;
        this.system = system;
    }
}
