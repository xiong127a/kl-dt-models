package com.zb.kl.busi.digitaltwin.vo;

import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <p>
 * 孪生体管理的树形菜单 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 14:44:23
 */
@Schema(title = "孪生体管理的树形菜单请求对象",description = "孪生体管理的树形菜单请求对象")
@Data
public class DigitalTwinManageMenuVo extends BasePageInfo {

    @Schema(description = "上位孪生体的id，即父菜单的主键id")
    private String parentId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "编码")
    private String code;

    @Schema(description = "发布撤回状态: 1:未发布 2:已撤回 3:已发布 4:待更新")
    private String twinState;

    @Schema(description = "操作类型: 1:创建时间 2:修改时间 3:顺序字段")
    private String createOrUpdateTime;

    @Schema(description = "操作类型: desc:降序 asc:升序")
    private String orderOperate;

}
