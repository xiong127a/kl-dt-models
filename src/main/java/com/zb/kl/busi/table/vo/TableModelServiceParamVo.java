package com.zb.kl.busi.table.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.table.entity.TableModelServiceParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * table_model_service_param 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:10:07
 */
@ApiModel(value = "table_model_service_param请求对象",description = "table_model_service_param请求对象")
@Data
public class TableModelServiceParamVo extends TableModelServiceParam implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
