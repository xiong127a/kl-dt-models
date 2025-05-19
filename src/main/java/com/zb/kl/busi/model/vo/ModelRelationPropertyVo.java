package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelRelationProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 关系（孪生体）属性 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:26:26
 */
@Schema(title = "关系（孪生体）属性请求对象",description = "关系（孪生体）属性请求对象")
@Data
public class ModelRelationPropertyVo extends ModelRelationProperty implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
