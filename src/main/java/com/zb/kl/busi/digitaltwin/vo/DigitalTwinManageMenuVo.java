package com.zb.kl.busi.digitaltwin.vo;

import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.vo.BasePageInfo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体管理的树形菜单 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 14:44:23
 */
@ApiModel(value = "孪生体管理的树形菜单请求对象",description = "孪生体管理的树形菜单请求对象")
@Data
public class DigitalTwinManageMenuVo extends BasePageInfo {

    @ApiModelProperty("上位孪生体的id，即父菜单的主键id")
    private String parentId;

    @ApiModelProperty("菜单名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String showName;

    @ApiModelProperty("发布撤回状态: 1:未发布 2:已撤回 3:已发布 4:待更新")
    private String twinState;

    @ApiModelProperty("操作类型: 1:创建时间 2:修改时间 3:顺序字段")
    private String createOrUpdateTime;

    @ApiModelProperty("操作类型: desc:降序 asc:升序")
    private String orderOperate;

}
