package com.zb.kl.busi.digitaltwin.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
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
public class DigitalTwinPropertyVo extends DigitalTwinProperty2 implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
