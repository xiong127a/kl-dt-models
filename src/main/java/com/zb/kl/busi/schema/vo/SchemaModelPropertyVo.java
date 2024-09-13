package com.zb.kl.busi.schema.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型中的模型定义表 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:26:44
 */
@ApiModel(value = "自定义模型中的模型定义表请求对象",description = "自定义模型中的模型定义表请求对象")
@Data
public class SchemaModelPropertyVo extends SchemaModelProperty implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
