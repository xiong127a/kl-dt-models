package com.zb.kl.busi.aspectmodel.vo;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(title = "分页基类对象",description = "分页基类对象")
@Data
public class BasePageInfo implements Serializable {

    @Schema(description = "当前页数")
    private Long pageNo;

    @Schema(description = "每页显示条数")
    private Long pageSize;

}
