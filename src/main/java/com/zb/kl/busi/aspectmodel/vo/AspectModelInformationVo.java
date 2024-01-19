package com.zb.kl.busi.aspectmodel.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型列表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:16:28
 */
@ApiModel(value = "自定义模型列表请求对象",description = "自定义模型列表请求对象")
@Data
public class AspectModelInformationVo implements Serializable {

    @ApiModelProperty("当前页数")
    private Long pageNo;

    @ApiModelProperty("每页显示条数")
    private Long pageSize;

    @ApiModelProperty("模型类型的主键id")
    private String id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String showName;

   

}
