package com.zb.kl.busi.table.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.schema.entity.SchemaModelProperty;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.entity.TableModelProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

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
@ApiModel(value = "table_model_information请求对象",description = "table_model_information请求对象")
@Data
public class TableModelInformationVo extends TableModelInformation implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @ApiModelProperty("分类名称")
    private String categoryName;

    @TableField(exist = false)
    @ApiModelProperty("模型属性列表")
    private List<TableModelProperty> propertyList;

}
