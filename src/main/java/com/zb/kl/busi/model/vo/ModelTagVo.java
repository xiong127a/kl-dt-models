package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelTag;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型标签（别名） 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-11-26 17:29:33
 */
@ApiModel(value = "模型标签（别名）请求对象",description = "模型标签（别名）请求对象")
@Data
public class ModelTagVo extends ModelTag implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

   

}
