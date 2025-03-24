package com.zb.kl.busi.model.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelTag;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 模型（孪生体、数字模型）表 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-26 11:15:32
 */
@ApiModel(value = "模型（孪生体、数字模型）表请求对象",description = "模型（孪生体、数字模型）表请求对象")
@Data
public class ModelInformationVo extends ModelInformation implements Serializable {

    @TableField(exist = false)
    @ApiModelProperty("当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @TableField(exist = false)
    @ApiModelProperty("图片Base64字符串")
    private String iconStr;

    @TableField(exist = false)
    @ApiModelProperty("图片Base64字符串")
    private List<ModelTag> tags;

    @TableField(exist = false)
    @ApiModelProperty("isConf")
    private Boolean isConf;
}
