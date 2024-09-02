package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelRelationProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 关系（孪生体）属性 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:26:26
 */
@ApiModel(value = "关系（孪生体）属性请求对象",description = "关系（孪生体）属性请求对象")
@Data
public class ModelRelationPropertyVo extends ModelRelationProperty implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
