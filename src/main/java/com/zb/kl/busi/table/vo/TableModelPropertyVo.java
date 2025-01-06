package com.zb.kl.busi.table.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.table.entity.TableModelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * table_model_property 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:08:58
 */
@ApiModel(value = "table_model_property请求对象",description = "table_model_property请求对象")
@Data
public class TableModelPropertyVo extends TableModelProperty implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
