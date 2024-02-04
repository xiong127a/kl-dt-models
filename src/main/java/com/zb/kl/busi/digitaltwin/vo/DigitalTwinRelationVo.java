package com.zb.kl.busi.digitaltwin.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinRelation;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体关系的表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
@ApiModel(value = "孪生体关系的表请求对象",description = "孪生体关系的表请求对象")
@Data
public class DigitalTwinRelationVo extends BasePageInfo {

    @ApiModelProperty("孪生体树节点id")
    private String twinId;

    @ApiModelProperty("关系名称")
    private String name;

    @ApiModelProperty("相关孪生体的id")
    private String twinRelationId;

    @ApiModelProperty("操作类型: 1:创建时间 2:修改时间")
    private String createOrUpdateTime;

    @ApiModelProperty("操作类型: desc:降序 asc:升序")
    private String orderOperate;

    @ApiModelProperty("相关孪生体")
    private String twinRelation;

    @JsonIgnore
    @ApiModelProperty("相关孪生体的名称")
    private String twinName;

    @JsonIgnore
    @ApiModelProperty("相关孪生体的显示名称")
    private String twinShowName;

   

}
