package com.zb.kl.busi.table.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.busi.model.entity.ModelBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * table_model_property对象
 * </p>
 *
 * @author qianyue
 * @since 2024-12-27 16:08:58
 */
@Data
@TableName("table_model_property")
@ApiModel(value = "table_model_property对象", description = "table_model_property对象")
public class TableModelProperty extends ModelBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 数据类型
    */
    
    @ApiModelProperty("数据类型")
    @TableField("data_type")
    private String dataType;

    /**
     * 扩展信息
    */
    
    @ApiModelProperty("扩展信息")
    @TableField("extra_info")
    private String extraInfo;

    /**
     * 顺序
    */
    
    @ApiModelProperty("顺序")
    @TableField("ordinal")
    private Integer ordinal;


}