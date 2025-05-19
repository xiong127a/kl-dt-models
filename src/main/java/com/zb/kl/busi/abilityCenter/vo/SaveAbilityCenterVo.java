package com.zb.kl.busi.abilityCenter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 * 保存能力中心 请求参数对象
 * </p>
 *
 * @author gxc
 * @since 2024-01-31 11:16:28
 */
@Schema(title = "保存能力在中心请求对象",description = "保存能力中心对象")
@Data
public class SaveAbilityCenterVo {

    @Schema(description = "项目Code")
    private String code;

    @Schema(description = "项目名称")
    private String projectName;

    @Schema(description = "项目描述")
    private String description;

    @Schema(description = "上传文件")
    private MultipartFile multipartFile;
}
