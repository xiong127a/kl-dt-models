package com.zb.kl.busi.aspectmodel.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.DigitalTwinServiceInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型中的模型定义表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:58:16
 */
@ApiModel(value = "自定义模型中的模型定义表请求对象",description = "自定义模型中的模型定义表请求对象")
@Data
public class DigitalTwinServiceInfoVo extends DigitalTwinServiceInfo implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
