package com.zb.kl.busi.model.vo;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zb.kl.busi.model.entity.ModelVisual;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * .
 *
 * @author qianyue
 * @since 2025-08-04
 */
@Schema(title = "模型可视化请求对象",description = "模型可视化请求对象")
@Data
public class ModelVisualVo extends ModelVisual {

    @TableField(exist = false)
    @Schema(description = "页号 默认 1")
    private int current = 1;

    @TableField(exist = false)
    @Schema(description = "页面大小 默认10")
    private int size = 10;

    @TableField(exist = false)
    @Schema(description = "领域分类ids")
    private List<String> mcIds;

    @TableField(exist = false)
    @Schema(description = "发布状态")
    private int publishStatus;

    @TableField(exist = false)
    @Schema(description = "发布状态")
    private String imageUrl;

    @JsonIgnore
    @JSONField(serialize = false)
    @TableField(exist = false)
    @Schema(description = "上传文件")
    private MultipartFile multipartFile;
}
