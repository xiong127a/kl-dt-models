package com.zb.kl.busi.table.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.table.entity.TableModelService;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * table_model_service 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:09:25
 */
@Schema(title = "table_model_service请求对象",description = "table_model_service请求对象")
@Data
public class TableModelServiceVo extends TableModelService implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @Schema(description = "服务参数")
    private List<TableModelServiceParamVo> params;

    @TableField(exist = false)
    @Schema(description = "来源类型")
    private String sourceType;

    @TableField(exist = false)
    @Schema(description = "来源者编码")
    private String sourceCode;

}
