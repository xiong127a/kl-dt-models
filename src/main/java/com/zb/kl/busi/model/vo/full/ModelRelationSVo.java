package com.zb.kl.busi.model.vo.full;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * .
 *
 * @author qianyue
 * @since 2025-09-24
 */
@Setter
@Getter
public class ModelRelationSVo {

    private String id;
    private String name;
    private String code;
    private String modelId;
    private String relationId;
    private JSONArray extraInfos;
}
