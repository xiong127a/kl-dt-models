package com.zb.kl.busi.twinArrange.controller;


import com.alibaba.fastjson.JSONObject;
import com.zb.kl.common.PageInfo;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.vo.ArrangeDigitalTwinRelationVo;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinRelationService;
import com.zb.kl.common.APIResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;

/**
 * <p>
 * 孪生体编排关系表控制器
 * </p>
 *
 * @author gxc
 * @since 2024-01-18 14:40:27
 */
@Slf4j
@Api(value = "孪生体编排关系表控制器",tags = "孪生体编排关系表控制器")
@RestController
@RequestMapping("/arrangeDigitalTwinRelation")
public class ArrangeDigitalTwinRelationController {
   

}
