package com.zb.kl.busi.aspectmodel.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.DigitalTwinService;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体服务的表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:57:52
 */
@ApiModel(value = "孪生体服务的表请求对象",description = "孪生体服务的表请求对象")
@Data
public class DigitalTwinServiceVo extends DigitalTwinService implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
