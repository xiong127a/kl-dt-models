package com.zb.kl.busi.digitaltwin.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体属性和孪生体关系的表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@ApiModel(value = "孪生体属性和孪生体关系的表请求对象",description = "孪生体属性和孪生体关系的表请求对象")
@Data
public class DigitalTwinPropertyVo extends BasePageInfo{

    @ApiModelProperty("孪生体属性的id")
    private String id;

    @ApiModelProperty("所属孪生体树形菜单id")
    private String dtmmId;

    @ApiModelProperty("(数字模型的ID)对应模型的基本信息的id")
    private String aspectId;

    @ApiModelProperty("菜单名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String showName;

    @ApiModelProperty("操作类型: 1:创建时间 2:修改时间")
    private String createOrUpdateTime;

    @ApiModelProperty("操作类型: desc:降序 asc:升序")
    private String orderOperate;

}
