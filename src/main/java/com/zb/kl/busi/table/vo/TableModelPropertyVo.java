package com.zb.kl.busi.table.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.table.entity.TableModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "table_model_property请求对象",description = "table_model_property请求对象")
@Data
public class TableModelPropertyVo extends TableModelProperty implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
