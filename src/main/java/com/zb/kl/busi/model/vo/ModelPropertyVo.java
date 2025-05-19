package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.schema.dto.SchemaModelCmd;
import com.zb.kl.busi.table.vo.TableModelInformationVo;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "模型属性（孪生体、数字模型等）请求对象",description = "模型属性（孪生体、数字模型等）请求对象")
@Data
public class ModelPropertyVo extends ModelProperty implements Serializable {

//    @TableField(exist = false)
//    @Schema(description = "当前页数")
//    private Long pageNo;
//
//    @TableField(exist = false)
//    @Schema(description = "每页显示条数")
//    private Long pageSize;

    @TableField(exist = false)
    @Schema(description = "数据模型")
    private SchemaModelCmd dataSchemaVo;

    @TableField(exist = false)
    @Schema(description = "数据表模型")
    private TableModelInformationVo dataTableVo;

    @Schema(description = "同'aspectType'，兼容")
    @TableField(value = "aspect_parent_category_id", exist = false)
    private String aspectParentCategoryId;

    @Schema(description = "同‘categoryId’，兼容")
    @TableField(value = "aspect_category_id", exist = false)
    private String aspectCategoryId;

}
