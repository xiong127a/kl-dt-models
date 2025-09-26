package com.zb.kl.busi.model.vo;

import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelRelation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * 当前本体和关联本体列表
 */
@Schema(title = "当前本体和关联本体列表",description = "当前本体和关联本体列表")
@Data
public class ModelAndRelationVo implements Serializable {

    @Schema(description = "当前本体")
    private ModelInformation currentModel;

    @Schema(description = "关联本体列表")
    private List<ModelRelation> relationModelList;

}
