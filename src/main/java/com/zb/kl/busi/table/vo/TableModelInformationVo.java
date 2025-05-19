package com.zb.kl.busi.table.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.entity.TableModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * table_model_information 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:07:47
 */
@Schema(title = "table_model_information请求对象",description = "table_model_information请求对象")
@Data
public class TableModelInformationVo extends TableModelInformation implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @Schema(description = "分类名称")
    private String categoryName;

    @TableField(exist = false)
    @Schema(description = "模型属性列表")
    private List<TableModelProperty> propertyList;

}
