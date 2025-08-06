package com.zb.kl.busi.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * <p>
 * 组件管理-基础信息
 * </p>
 *
 * @author qianyue
 * @since 2025-08-04
 */
@Getter
@Setter
@ToString
@TableName("model_visual")
@Schema(title = "模型可视化", description = "模型可视化")
public class ModelVisual implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @Schema(description = "主键")
    @TableId("id")
    private String id;

    /**
     * 组件名称
     */
    @Schema(description = "组件名称")
    @TableField("model_name")
    private String name;

    /**
     * 分类id
     */
    @Schema(description = "分类id")
    @TableField("mc_id")
    private String mcId = "1394343682118778880";

    /**
     * 编号
     */
    @Schema(description = "编号")
    @TableField("number")
    private String number;

    /**
     * 发布地址
     */
    @Schema(description = "发布地址")
    @TableField("publish_url")
    private String publishUrl;

    /**
     * 1：已发布  2：未发布
     */
    @Schema(description = "1：已发布  2：未发布")
    @TableField("status")
    private Integer status;

    /**
     * 上传文件地址
     */
    @Schema(description = "上传文件地址")
    @TableField("file_url")
    private String fileUrl;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField("create_time")
    private String createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField("update_time")
    private String updateTime;

    /**
     * 组件key
     */
    @Schema(description = "组件key")
    @TableField("`key`")
    private String key;

    /**
     * markdown文档
     */
    @Schema(description = "markdown文档")
    @TableField("markdown_doc")
    private String markdownDoc;

    /**
     * markdown文档图片名称
     */
    @Schema(description = "markdown文档图片名称")
    @TableField("image_name")
    private String imageName;

    /**
     * 孪生体编码
     */
    @Schema(description = "孪生体编码")
    @TableField("twin_code")
    private String twinCode;

    /**
     * 孪生体名称
     */
    @Schema(description = "孪生体名称")
    @TableField("twin_name")
    private String twinName;

    /**
     * 孪生体名称
     */
    @Schema(description = "模型id")
    @TableField("model_id")
    private String modelId;

    /**
     * 孪生体名称
     */
    @Schema(description = "逻辑删除状态 0：未删除；1：已删除")
    @TableField("deleted")
    private Boolean deleted;
}
