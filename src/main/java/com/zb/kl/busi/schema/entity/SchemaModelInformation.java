package com.zb.kl.busi.schema.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.kldtmetadata.types.ModelType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 自定义模型列表对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:22:05
 */
@Data
@TableName("schema_model_information")
@Schema(title = "自定义模型列表对象", description = "自定义模型列表对象")
public class SchemaModelInformation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
    */
    
    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    /**
     * 编码
    */
    
    @Schema(description = "编码")
    @TableField("code")
    private String code;

    /**
     * 名称
    */
    
    @Schema(description = "名称")
    @TableField("name")
    private String name;

    /**
     * 模型描述
    */
    
    @Schema(description = "模型描述")
    @TableField("description")
    private String description;

    /**
     * 模型类型：AspectModel(数字模型); DigitalTwin(孪生体模型); DataSchema(数据模型)
    */
    
    @Schema(description = "模型类型：AspectModel(数字模型、默认); DigitalTwin(孪生体模型);")
    @TableField("model_type")
    private ModelType modelType = ModelType.AspectModel;

    /**
     * 分类id（对应aspect_model_type表id）
     */

    @Schema(description = "分类id（对应aspect_model_type表id）")
    @TableField("category_id")
    private String categoryId;

    /**
     * 是否私有
     */

    @Schema(description = "是否私有, true:私有；false:公共")
    @TableField("personal")
    private Boolean personal = false;

    /**
     * 创建时间
    */
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
    */
    
    @Schema(description = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
    */
    
    @Schema(description = "创建者的id")
    @TableField("creator_id")
    private String creatorId;

    /**
     * 更新者的id
    */
    
    @Schema(description = "更新者的id")
    @TableField("updater_id")
    private String updaterId;

}