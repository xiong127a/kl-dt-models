package com.zb.kl.busi.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.model.entity.ModelRelation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 关系（孪生体） 请求参数对象
 * </p>
 *
 * @author qianyue
 * @since 2024-08-31 10:25:53
 */
@Schema(title = "关系（孪生体）请求对象",description = "关系（孪生体）请求对象")
@Data
public class ModelRelationVo extends ModelRelation implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
