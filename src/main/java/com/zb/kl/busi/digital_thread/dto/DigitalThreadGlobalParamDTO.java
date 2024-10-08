package com.zb.kl.busi.digital_thread.dto;

import com.zb.kl.kldtcommons.enums.DataTypeEnum;
import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 数字线程启动参数
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DigitalThreadGlobalParamDTO implements Serializable {

    private static final long serialVersionUID = -4798036829717921872L;
    //参数key
    private String name;
    //参数value
    private DataTypeEnum dataType;
    //参数默认值,结构 extraInfos: { "defaultValue": "11111" }
    private List<Map<String, Object>> extraInfos;

}
