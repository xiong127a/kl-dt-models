package com.zb.kl.busi.aspectmodel.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 自定义模型的服务定义表对象
 * </p>
 *
 * @author hhw
 * @since 2024-04-17 15:24:38
 */
@Data
@TableName("aspect_model_service")
@Schema(title = "自定义模型的服务实现表对象", description = "自定义模型的服务实现表对象")
public class AspectModelService implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */

    @Schema(description = "主键id")
    @TableId("id")
    private String id;

    @Schema(description = "自定义模型id")
    @TableField("ami_id")
    private String amiId;

    /**
     * 名称
     */

    @Schema(description = "编码")
    @TableField("code")
    private String code;

    /**
     * 请求地址的前缀(例如:http://10.11.3.14/kl-special/specialDisposition/)
     */

    @Schema(description = "请求地址的前缀(例如:http://10.11.3.14/kl-special/specialDisposition/)")
    @TableField("url_prefix")
    private String urlPrefix;

    /**
     * 显示名称
     */

    @Schema(description = "名称")
    @TableField("name")
    private String name;

    /**
     * 服务描述
     */

    @Schema(description = "服务描述")
    @TableField("description")
    private String description;

    /**
     * 响应名称
     */

    @Schema(description = "响应名称")
    @TableField("response_name")
    private String responseName;

    /**
     * 响应类型
     */

    @Schema(description = "响应类型")
    @TableField("response_type")
    private String responseType;

    /**
     * 响应描述
     */

    @Schema(description = "响应描述")
    @TableField("response_describe")
    private String responseDescribe;

    /**
     * 创建时间
     */

    @Schema(description = "创建时间")
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */

    @Schema(description = "修改时间")
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建者的id
     */

    @Schema(description = "创建者的id")
    @TableField("create_user_id")
    private String createUserId;

    /**
     * 更新者的id
     */

    @Schema(description = "更新者的id")
    @TableField("update_user_id")
    private String updateUserId;

    /**
     * 接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE
     */

    @Schema(description = "接口的请求方法，例如: GET,HEAD,POST,PUT,PATCH,DELETE,OPTIONS,TRACE")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 类型: 1:自定义模型 2:孪生体服务 3:其他
     */

    @Schema(description = "类型: 1:自定义模型 2:孪生体服务 3:其他")
    @TableField("model")
    private String model;

    /**
     * 代码
     */

    @Schema(description = "代码")
    @TableField("source")
    private String source;

    /**
     * 辅助代码类型
     */

    @Schema(description = "辅助代码类型")
    @TableField("process_type")
    private String processType;

    /**
     * 额外信息
     */

    @Schema(description = "额外信息")
    @TableField("extra_info")
    private String extraInfo;


    /**
     * 额外信息
     */
    @Schema(description = "额外信息")
    @TableField(exist = false)
    private JSONObject extraInfos;

    /**
     * 对外服务，1：是，2不是
     */

    @Schema(description = "对外服务，1：是，2不是")
    @TableField("external_service")
    private Integer externalService;

    /**
     * 能力id
     */

    @Schema(description = "能力id")
    @TableField("ability_id")
    private String abilityId;

    /**
     * 逻辑删除状态 1：未删除；2：已删除
     */

    @Schema(description = "逻辑删除状态 1：未删除；2：已删除")
    @TableField("delete_flag")
    private String deleteFlag;

    /**
     * 自定义模型的服务请求参数 list
     */
    @Schema(description = "自定义模型服务请求参数 list")
    @TableField(exist = false)
    private List<AspectModelServiceParam> aspectModelServiceInfoEntities; // TODO 跟前端同步改名

}