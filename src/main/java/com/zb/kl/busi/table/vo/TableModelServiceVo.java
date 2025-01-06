package com.zb.kl.busi.table.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.table.entity.TableModelService;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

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
@ApiModel(value = "table_model_service请求对象",description = "table_model_service请求对象")
@Data
public class TableModelServiceVo extends TableModelService implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @ApiModelProperty("服务参数")
    private List<TableModelServiceParamVo> params;

    @TableField(exist = false)
    @ApiModelProperty("来源类型")
    private String sourceType;

    @TableField(exist = false)
    @ApiModelProperty("来源者编码")
    private String sourceCode;

}
