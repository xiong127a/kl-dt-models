package com.zb.kl.busi.digitaltwin.vo;

import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 孪生体属性和孪生体关系的表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:34:35
 */
@Schema(title = "孪生体属性和孪生体关系的表请求对象",description = "孪生体属性和孪生体关系的表请求对象")
@Data
public class DigitalTwinPropertyVo extends BasePageInfo{

    @Schema(description = "孪生体属性的id")
    private String id;

    @Schema(description = "所属孪生体树形菜单id")
    private String dtmmId;

    @Schema(description = "(数字模型的ID)对应模型的基本信息的id")
    private String aspectId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "操作类型: 1:创建时间 2:修改时间")
    private String createOrUpdateTime;

    @Schema(description = "操作类型: desc:降序 asc:升序")
    private String orderOperate;

}
