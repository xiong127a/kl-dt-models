package com.zb.kl.busi.model.vo;

import com.zb.kl.busi.model.entity.ModelInformation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * .
 *
 * @author qianyue
 * @since 2024-08-27
 */
@EqualsAndHashCode(callSuper = true)
@Schema(title = "模型（孪生体）请求对象", description = "模型（孪生体）请求对象")
@Data
public class TwinningInformationVo extends ModelInformation implements Serializable {

    /**
     * 图片Base64字符串
     */
    private String iconStr;
}
