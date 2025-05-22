package com.zb.kl.busi.index.controller;

import com.zb.kl.busi.index.service.IndexService;
import com.zb.kl.busi.index.vo.IndexVo;
import com.zb.kl.common.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: guo hao
 * @date: 2024/7/3 14:42
 * @description: index controller（智平台首页）
 */
@Tag(name = "智平台首页")
@RestController("zbIndexController")
@RequestMapping("/index")
@RequiredArgsConstructor
public class IndexController {

    private final IndexService indexService;

    @Operation(summary = "数据统计")
    @PostMapping("/countData")
    public APIResponse<IndexVo> countData() {
        return APIResponse.success(this.indexService.countData());
    }
}
