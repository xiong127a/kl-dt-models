package com.zb.kl.busi.twinArrange.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体编排性属性表 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:46
 */
@ApiModel(value = "孪生体编排属性表请求对象",description = "孪生体编排属性表请求对象")
@Data
public class ArrangeDigitalTwinPropertyVo extends ArrangeDigitalTwinProperty implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
