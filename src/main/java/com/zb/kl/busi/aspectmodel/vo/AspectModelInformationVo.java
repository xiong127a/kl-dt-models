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
public class AspectModelInformationVo extends BasePageInfo {

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("编码")
    private String code;

    @ApiModelProperty("发布撤回状态: 1:发布 2:撤回 3:已发布 4:待更新")
    private String modelState;

    @ApiModelProperty("操作类型: all:全部 other:其它")
    private String operateType;

    @ApiModelProperty("模型分类(来源于aspect_model_type表的id字段)")
    private String modelTypeId;

    @ApiModelProperty("操作类型: 1:创建时间 2:修改时间")
    private String createOrUpdateTime;

    @ApiModelProperty("操作类型: desc:降序 asc:升序")
    private String orderOperate;


    @ApiModelProperty("数字模型类型：1(时空模型) 、2(几何模型)、3(地理模型)、4(气象模型)")
    private String aspectModelType;
   

}
