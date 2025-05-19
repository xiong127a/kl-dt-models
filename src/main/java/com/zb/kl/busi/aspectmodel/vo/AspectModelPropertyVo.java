package com.zb.kl.busi.aspectmodel.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型中的属性定义表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 17:40:45
 */
@Schema(title = "自定义模型中的属性定义表请求对象",description = "自定义模型中的属性定义表请求对象")
@Data
public class AspectModelPropertyVo extends AspectModelProperty implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
