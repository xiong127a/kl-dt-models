package com.zb.kl.util;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.aspectmodel.entity.AspectModelType;
import com.zb.kl.busi.aspectmodel.entity.DigitalTwinService;
import com.zb.kl.busi.aspectmodel.entity.DigitalTwinServiceInfo;
import com.zb.kl.busi.aspectmodel.request.AspectModelServersRequest;
import com.zb.kl.busi.aspectmodel.vo.ServerInfoVo;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.util.tree.*;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Test2 {

    public static void main(String[] args) {

        List<ServerInfoVo> serverInfoVoList = new ArrayList<>();
        List<ServerInfoVo> serverList = new ArrayList<>();
        DigitalTwinService service = DigitalTwinService.builder().name("张三").showName("李四").responseType("String").build();
        Map<String, List<DigitalTwinServiceInfo>> paramList = new HashMap<>();
        ServerInfoVo serverInfoVo = ServerInfoVo.builder().digitalTwinService(service).paramList(paramList).build();


        DigitalTwinService service2 = DigitalTwinService.builder().name("张三").showName("wangwu").responseType("Long").build();
        Map<String, List<DigitalTwinServiceInfo>> paramList2 = new HashMap<>();
        ServerInfoVo serverInfoVo2 = ServerInfoVo.builder().digitalTwinService(service2).paramList(paramList2).build();


        DigitalTwinService service3 = DigitalTwinService.builder().name("张三").showName("李四2").responseType("String").build();
        Map<String, List<DigitalTwinServiceInfo>> paramList3 = new HashMap<>();
        ServerInfoVo serverInfoVo3 = ServerInfoVo.builder().digitalTwinService(service3).paramList(paramList3).build();

        DigitalTwinService service4 = DigitalTwinService.builder().name("张飞").showName("张三爷").responseType("String").build();
        Map<String, List<DigitalTwinServiceInfo>> paramList4 = new HashMap<>();
        ServerInfoVo serverInfoVo4 = ServerInfoVo.builder().digitalTwinService(service4).paramList(paramList4).build();

        DigitalTwinService service5 = DigitalTwinService.builder().name("关羽").showName("关二爷").responseType("String").build();
        Map<String, List<DigitalTwinServiceInfo>> paramList5 = new HashMap<>();
        ServerInfoVo serverInfoVo5 = ServerInfoVo.builder().digitalTwinService(service5).paramList(paramList5).build();

        DigitalTwinService service6 = DigitalTwinService.builder().name("赵云").showName("赵爷").responseType("String").build();
        Map<String, List<DigitalTwinServiceInfo>> paramList6 = new HashMap<>();
        ServerInfoVo serverInfoVo6 = ServerInfoVo.builder().digitalTwinService(service6).paramList(paramList6).build();

        serverInfoVoList.add(serverInfoVo);
        serverInfoVoList.add(serverInfoVo2);
        serverInfoVoList.add(serverInfoVo3);
        serverInfoVoList.add(serverInfoVo4);
        serverInfoVoList.add(serverInfoVo5);
        serverInfoVoList.add(serverInfoVo6);
//
        AspectModelServersRequest request = new AspectModelServersRequest();
        request.setName("张三");
//        request.setShowName("wangwu");
//        request.setDataType("Long");
        request.setPageNo(2L);
        request.setPageSize(2L);
        Long pageNum = request.getPageNo();
        Long pageSize = request.getPageSize();
        List<ServerInfoVo> list = getServerList(serverInfoVoList, request);
        if (!CollectionUtils.isEmpty(list)) {
            List<ServerInfoVo> pageList = list.stream().skip((pageNum - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
            System.out.println("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&:");
            System.out.println(JSONObject.toJSONString(pageList));


            System.out.println("****************************");
            PageInfo<ServerInfoVo> pageList1 = PageUtils.getPageList(list, pageNum, pageSize);

            System.out.println(JSONObject.toJSONString(pageList1));
        }

////
////            int currentPage=1;
////            int pageSize=2;
////
////            int pageStart=currentPage*pageSize;
////
////            List<ServerInfoVo> serverInfoVoList1 = result.subList(pageStart, 2);
////            System.out.println(JSONObject.toJSONString(serverInfoVoList1));
//
    }



    public static List<ServerInfoVo> getServerList(List<ServerInfoVo> serverInfoVoList, AspectModelServersRequest request) {
        List<ServerInfoVo> result = serverInfoVoList;
        try {
            if (StrUtil.isNotBlank(request.getName())) {
                result = result.stream().filter(v -> request.getName().equals(v.getDigitalTwinService().getName())).collect(Collectors.toList());

            }
            System.out.println(JSONObject.toJSONString(result));


            if (StrUtil.isNotBlank(request.getShowName())) {
                result = result.stream().filter(v -> request.getShowName().equals(v.getDigitalTwinService().getShowName())).collect(Collectors.toList());

            }
            System.out.println(JSONObject.toJSONString(result));

            if (StrUtil.isNotBlank(request.getDataType())) {
                result = result.stream().filter(v -> request.getDataType().equals(v.getDigitalTwinService().getResponseType())).collect(Collectors.toList());

            }
            System.out.println(JSONObject.toJSONString(result));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
