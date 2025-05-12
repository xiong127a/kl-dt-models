package com.zb.kl.busi.digitaltwin.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinService;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;



/**
 * <p>
 * 孪生体服务的表 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-23 10:57:52
 */
@Schema(title = "孪生体服务的表请求对象",description = "孪生体服务的表请求对象")
@Data
public class DigitalTwinServiceVo extends DigitalTwinService implements Serializable {

    @TableField(exist = false)
    @Schema(description = "当前页数")
    private Long pageNo;

    @TableField(exist = false)
    @Schema(description = "每页显示条数")
    private Long pageSize;

   

}
