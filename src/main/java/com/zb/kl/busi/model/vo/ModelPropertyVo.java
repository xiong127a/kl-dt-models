package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.table.vo.TableModelInformationVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;



/**
 * <p>
 * 模型属性（孪生体、数字模型等） 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-27 17:43:20
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "模型属性（孪生体、数字模型等）请求对象",description = "模型属性（孪生体、数字模型等）请求对象")
@Data
public class ModelPropertyVo extends ModelProperty implements Serializable {

//    @TableField(exist = false)
//    @ApiModelProperty("当前页数")
//    private Long pageNo;
//
//    @TableField(exist = false)
//    @ApiModelProperty("每页显示条数")
//    private Long pageSize;

    @TableField(exist = false)
    @ApiModelProperty("数据模型")
    private SchemaModelCmd dataSchemaVo;

    @TableField(exist = false)
    @ApiModelProperty("数据表模型")
    private TableModelInformationVo dataTableVo;

    @ApiModelProperty("同'aspectType'，兼容")
    @TableField(value = "aspect_parent_category_id", exist = false)
    private String aspectParentCategoryId;

    @ApiModelProperty("同‘categoryId’，兼容")
    @TableField(value = "aspect_category_id", exist = false)
    private String aspectCategoryId;

}
