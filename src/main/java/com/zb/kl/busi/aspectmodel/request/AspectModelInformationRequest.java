package com.zb.kl.busi.aspectmodel.request;

import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


/**
 * <p>
 * 自定义模型的树形菜单 请求参数对象
 * </p>
 *
 * @author hhw
 * @since 2024-01-17 14:34:00
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "模型基本信息和属性的请求对象",description = "模型基本信息和属性的请求对象")
@Data
public class AspectModelInformationRequest implements Serializable {

    @Schema(description = "模型的基本信息")
    private AspectModelInformation modelInformation;


    @Schema(description = "模型定义的属性列表")
    private List<AspectModelProperty> propertyList;
}
