package com.zb.kl.util;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.busi.aspectmodel.vo.DigitalTwinAspectModelServiceInfoVo;
import com.zb.kl.busi.aspectmodel.request.AspectModelServersRequest;
import com.zb.kl.busi.aspectmodel.vo.DigitalTwinAspectModelServiceVo;
import com.zb.kl.busi.aspectmodel.vo.ServerInfoVo;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtskeleton.functions.EncryptionUtilsLibrary;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class Test2 {

    public static void main(String[] args) {

        List<ServerInfoVo> serverInfoVoList = new ArrayList<>();
        List<ServerInfoVo> serverList = new ArrayList<>();
        DigitalTwinAspectModelServiceVo service = DigitalTwinAspectModelServiceVo.builder().code("zhangsan").name("李四").responseType("String").build();
        Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramList = new HashMap<>();
        //ServerInfoVo serverInfoVo = ServerInfoVo.builder().digitalTwinService(service).paramList(paramList).build();


        /*DigitalTwinAspectModelServiceVo service2 = DigitalTwinAspectModelServiceVo.builder().name("张三").showName("wangwu").responseType("Long").build();
        Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramList2 = new HashMap<>();
        ServerInfoVo serverInfoVo2 = ServerInfoVo.builder().digitalTwinService(service2).paramList(paramList2).build();


        DigitalTwinAspectModelServiceVo service3 = DigitalTwinAspectModelServiceVo.builder().name("张三").showName("李四2").responseType("String").build();
        Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramList3 = new HashMap<>();
        ServerInfoVo serverInfoVo3 = ServerInfoVo.builder().digitalTwinService(service3).paramList(paramList3).build();

        DigitalTwinAspectModelServiceVo service4 = DigitalTwinAspectModelServiceVo.builder().name("张飞").showName("张三爷").responseType("String").build();
        Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramList4 = new HashMap<>();
        ServerInfoVo serverInfoVo4 = ServerInfoVo.builder().digitalTwinService(service4).paramList(paramList4).build();

        DigitalTwinAspectModelServiceVo service5 = DigitalTwinAspectModelServiceVo.builder().name("关羽").showName("关二爷").responseType("String").build();
        Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramList5 = new HashMap<>();
        ServerInfoVo serverInfoVo5 = ServerInfoVo.builder().digitalTwinService(service5).paramList(paramList5).build();

        DigitalTwinAspectModelServiceVo service6 = DigitalTwinAspectModelServiceVo.builder().name("赵云").showName("赵爷").responseType("String").build();
        Map<String, List<DigitalTwinAspectModelServiceInfoVo>> paramList6 = new HashMap<>();
        ServerInfoVo serverInfoVo6 = ServerInfoVo.builder().digitalTwinService(service6).paramList(paramList6).build();

        serverInfoVoList.add(serverInfoVo);
        serverInfoVoList.add(serverInfoVo2);
        serverInfoVoList.add(serverInfoVo3);
        serverInfoVoList.add(serverInfoVo4);
        serverInfoVoList.add(serverInfoVo5);
        serverInfoVoList.add(serverInfoVo6);*/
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
           /* System.out.println("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&:");
            System.out.println(JSON.toJSONString(pageList));


            System.out.println("****************************");
            PageInfo<ServerInfoVo> pageList1 = PageUtils.getPageList(list, pageNum, pageSize);

            System.out.println(JSON.toJSONString(pageList1));*/
        }

        long l = DateUtil.dateToTimestamp(new Date());
        System.out.println(l);

        try{
            String encode = EncryptionUtilsLibrary.encode("zhangsan", StandardCharsets.UTF_8);
            System.out.println(encode);
        }catch (Exception e){
            e.printStackTrace();
        }

////
////            int currentPage=1;
////            int pageSize=2;
////
////            int pageStart=currentPage*pageSize;
////
////            List<ServerInfoVo> serverInfoVoList1 = result.subList(pageStart, 2);
////            System.out.println(JSON.toJSONString(serverInfoVoList1));
//
    }



    public static List<ServerInfoVo> getServerList(List<ServerInfoVo> serverInfoVoList, AspectModelServersRequest request) {
        List<ServerInfoVo> result = serverInfoVoList;
        try {
            if (CharSequenceUtil.isNotBlank(request.getName())) {
                result = result.stream().filter(v -> request.getName().equals(v.getDigitalTwinService().getName())).collect(Collectors.toList());

            }
            System.out.println(JSON.toJSONString(result));


            if (CharSequenceUtil.isNotBlank(request.getCode())) {
                result = result.stream().filter(v -> request.getCode().equals(v.getDigitalTwinService().getCode())).collect(Collectors.toList());

            }
            System.out.println(JSON.toJSONString(result));

            if (CharSequenceUtil.isNotBlank(request.getDataType())) {
                result = result.stream().filter(v -> request.getDataType().equals(v.getDigitalTwinService().getResponseType())).collect(Collectors.toList());

            }
            System.out.println(JSON.toJSONString(result));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
