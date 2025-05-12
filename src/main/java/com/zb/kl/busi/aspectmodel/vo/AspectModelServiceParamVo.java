package com.zb.kl.busi.aspectmodel.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.aspectmodel.entity.AspectModelServiceParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 自定义模型的服务实现表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-04-18 10:37:13
 */
@Schema(title = "自定义模型的服务实现表请求对象",description = "自定义模型的服务实现表请求对象")
@Data
public class AspectModelServiceParamVo extends AspectModelServiceParam implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
