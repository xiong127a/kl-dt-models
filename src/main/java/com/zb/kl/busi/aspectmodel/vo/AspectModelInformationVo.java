package com.zb.kl.busi.aspectmodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 自定义模型列表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:16:28
 */
@Schema(title = "自定义模型列表请求对象",description = "自定义模型列表请求对象")
@Data
public class AspectModelInformationVo extends BasePageInfo {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "发布撤回状态: 1:发布 2:撤回 3:已发布 4:待更新")
    private String modelState;

    @Schema(description = "操作类型: all:全部 other:其它")
    private String operateType;

    @Schema(description = "模型分类(来源于aspect_model_type表的id字段)")
    private String modelTypeId;

    @Schema(description = "操作类型: 1:创建时间 2:修改时间")
    private String createOrUpdateTime;

    @Schema(description = "操作类型: desc:降序 asc:升序")
    private String orderOperate;


    @Schema(description = "数字模型类型：时空模型 、几何模型、地理模型、气象模型、AI模型、LLM模型")
    private String aspectModelType;
   

}
