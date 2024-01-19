package com.zb.kl.busi.twinArrange.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体编排表 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:44:19
 */
@ApiModel(value = "孪生体编排表请求对象",description = "孪生体编排表请求对象")
@Data
public class ArrangeDigitalTwinManageMenuVo extends ArrangeDigitalTwinManageMenu implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
