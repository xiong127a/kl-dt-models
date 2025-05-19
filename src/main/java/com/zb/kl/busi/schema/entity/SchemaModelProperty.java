package com.zb.kl.busi.schema.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 自定义模型中的模型定义表对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-13 14:26:44
 */
@Data
@TableName("schema_model_property")
@Schema(title = "自定义模型中的模型定义表对象", description = "自定义模型中的模型定义表对象")
public class SchemaModelProperty extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 数据类型
    */
    
    @Schema(description = "数据类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 数据长度
    */
    
    @Schema(description = "数据长度")
    @TableField("data_length")
    private String dataLength;

    /**
     * 扩展信息，其中包括数据长度:存取一个json
    */
    
    @Schema(description = "扩展信息（JSON）")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 数据示例
    */
    
    @Schema(description = "数据示例")
    @TableField("data_example")
    private String dataExample;

    /**
     * 显示顺序
    */
    
    @Schema(description = "显示顺序")
    @TableField("ordinal")
    private Integer ordinal;

//    /**
//     * 基本信息的id(aspect_model_information表的主键id)
//    */
//
//    @Schema(description = "基本信息的id(schema_model_information表的主键id)")
//    @TableField("schema_id")
//    private String modelId;

    /**
     * 实体唯一标识，1：是；0否
    */
    
    @Schema(description = "实体唯一标识，1：是；0否")
    @TableField("entity_key")
    private String entityKey;

    /**
     * 单位
    */
    
    @Schema(description = "单位")
    @TableField("unit")
    private String unit;

    /**
     * 是否储存历史数据,1:是；0:否
    */
    
    @Schema(description = "是否储存历史数据,1:是；0:否")
    @TableField("store_historical_data")
    private String storeHistoricalData;

    /**
     * 是否持久化,1:是;0:否
    */
    
    @Schema(description = "是否持久化,1:是;0:否")
    @TableField("persistence")
    private String persistence;


}