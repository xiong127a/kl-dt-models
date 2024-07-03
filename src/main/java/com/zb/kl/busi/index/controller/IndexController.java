package com.zb.kl.busi.index.controller;

import com.zb.kl.busi.index.service.IndexService;
import com.zb.kl.busi.index.vo.IndexVo;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: guo hao
 * @date: 2024/7/3 14:42
 * @description: index controller（智平台首页）
 */
@Api(tags = "智平台首页")
@RestController
@RequestMapping("/index")
@RequiredArgsConstructor
public class IndexController {

    private final IndexService indexService;

    @ApiOperation("数据统计")
    @PostMapping("/countData")
    public APIResponse<IndexVo> countData() {
        return APIResponse.success(this.indexService.countData());
    }
}
