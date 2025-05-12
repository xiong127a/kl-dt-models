package com.zb.kl.busi.schema.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 自定义模型列表 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Schema(title = "自定义模型列表请求对象",description = "自定义模型列表请求对象")
@Data
public class SchemaModelInformationVo extends SchemaModelInformation implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @Schema(description = "模型定义的属性列表")
    private List<SchemaModelProperty> propertyList;
   

}
