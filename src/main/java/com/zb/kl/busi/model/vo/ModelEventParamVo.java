package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelEventParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型（孪生体模型）事件参数 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-09-12 11:07:33
 */
@ApiModel(value = "模型（孪生体模型）事件参数",description = "模型（孪生体模型）事件参数")
@Data
public class ModelEventParamVo extends ModelEventParam implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
