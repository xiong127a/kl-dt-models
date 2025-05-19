package com.zb.kl.busi.digitaltwin.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


/**
 * <p>
 * 孪生体关系的表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 17:35:15
 */
@Schema(title = "孪生体关系的表请求对象",description = "孪生体关系的表请求对象")
@Data
public class DigitalTwinRelationVo extends BasePageInfo {

    @Schema(description = "孪生体树节点id")
    private String twinId;

    @Schema(description = "关系名称")
    private String name;

    @Schema(description = "相关孪生体的id")
    private String twinRelationId;

    @Schema(description = "操作类型: 1:创建时间 2:修改时间")
    private String createOrUpdateTime;

    @Schema(description = "操作类型: desc:降序 asc:升序")
    private String orderOperate;

    @Schema(description = "相关孪生体")
    private String twinRelation;

    @JsonIgnore
    @Schema(description = "相关孪生体的名称")
    private String twinName;

    @JsonIgnore
    @Schema(description = "相关孪生体的显示名称")
    private String twinShowName;

   

}
