package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelServiceInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 模型（孪生体、数字模型等）服务参数（输入） 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-29 14:27:47
 */
@ApiModel(value = "模型（孪生体、数字模型等）服务参数（输入）请求对象",description = "模型（孪生体、数字模型等）服务参数（输入）请求对象")
@Data
public class ModelServiceInfoVo extends ModelServiceInfo implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

}
