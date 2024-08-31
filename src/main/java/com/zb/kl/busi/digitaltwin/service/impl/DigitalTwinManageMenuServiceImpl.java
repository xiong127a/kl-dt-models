package com.zb.kl.busi.digitaltwin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xxl.sso.core.util.UserInfoUtil;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinProperty2;
import com.zb.kl.busi.digitaltwin.mapper.DigitalTwinManageMenuMapper;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinManageMenuService;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinPropertyService;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinRelationService;
import com.zb.kl.busi.digitaltwin.service.IDigitalTwinServiceService;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinManageMenuVo;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinManageMenu;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinProperty;
import com.zb.kl.busi.twinArrange.entity.ArrangeDigitalTwinRelation;
import com.zb.kl.busi.twinArrange.service.IArrangeDigitalTwinManageMenuService;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.Constent;
import com.zb.kl.common.PageInfo;
import com.zb.kl.kldtcommons.entity.DigitalTwinRelation;
import com.zb.kl.util.DateUtil;
import com.zb.kl.util.tree.MenuUtils;
import com.zb.kl.util.tree.Node;
import com.zb.util.ObjectValue.GetDataByObjectUtill;
import com.zb.util.util.collection.ListOperationUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 孪生体管理的树形菜单 服务实现类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 14:44:23
 */
@Slf4j
@Service
public class DigitalTwinManageMenuServiceImpl extends ServiceImpl<DigitalTwinManageMenuMapper, DigitalTwinManageMenu> implements IDigitalTwinManageMenuService {

    private static final String CREATE_TIME = "create_time";

    private static final String UPDATE_TIME = "update_time";

    private static final String ORDER_NUM = "order_num";

    @Resource
    private  IArrangeDigitalTwinManageMenuService twinModelService;

    @Resource
    private  IDigitalTwinServiceService  twinServiceService;

    @Resource
    private  IDigitalTwinRelationService relationService;

    @Resource
    private  IDigitalTwinPropertyService propertyService;

    @Resource
    private  ObjectMapper objectMapper;

    @Override
    public APIResponse<List<DigitalTwinManageMenu>> getDigitalTwinManageMenuList(DigitalTwinManageMenu digitalTwinManageMenu){
        APIResponse<List<DigitalTwinManageMenu>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuList,孪生体管理的树形菜单查询列表的请求参数为:{}", JSON.toJSONString(digitalTwinManageMenu));
            List<DigitalTwinManageMenu> list=new ArrayList<>();
            if(ObjectUtil.isNotEmpty(digitalTwinManageMenu)){
                Map<String, Object> map = objectMapper.convertValue(digitalTwinManageMenu, new TypeReference<Map<String, Object>>() {
                });
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                list = this.listByMap(columnMap);
                response=APIResponse.success(list);
            }
            log.info("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuList,孪生体管理的树形菜单查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            response=APIResponse.failure(1,e.getMessage());
            log.error("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuList,孪生体管理的树形菜单查询列表异常:{}",e);
        }
        return response;
    }

    @Override
    public APIResponse<List<Node>> getTreeNode(String id, String operationType) {
        APIResponse<List<Node>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinManageMenuServiceImpl.getTreeNode,孪生体管理的树形菜单加载的请求参数id为:{},operationType为:{}",id,operationType);
              String pid=CharSequenceUtil.isNotBlank(id)?id:"0";
              LambdaQueryWrapper<DigitalTwinManageMenu> qw=new LambdaQueryWrapper<>();
//              qw.eq(DigitalTwinManageMenu::getParentId,pid);
              String type=CharSequenceUtil.isNotBlank(operationType)?operationType:Constent.ALL;

              if(Constent.PART.equals(type)){
                  qw.in(DigitalTwinManageMenu::getTwinState,Arrays.asList(Constent.PUBLISH_FINISH_STATE,Constent.UPDATE_STATE));
              }
                List<DigitalTwinManageMenu> menuList=this.list(qw);
                List<Node> nodeList = menuList.stream().map(v -> {
                    Node nd = Node.builder()
                            .id(v.getId())
                            .label(v.getName())
                            .name(v.getName())
                            .code(v.getCode())
                            .parentNodeId(v.getParentId())
                            .orderNum(v.getOrderNum())
                            .checked(true)
                            .build();
                    return nd;

                }).collect(Collectors.toList());
                List<Node> resultList = ListOperationUtil.sortedFieldOperate(nodeList, "asc", "orderNum");
                MenuUtils menuTree=new MenuUtils(resultList);
                Node node = menuTree.getAllTreeNode(pid);
                List<Node> list=new ArrayList<>();
                list.add(node);
                response=APIResponse.success(list);

            log.info("DigitalTwinManageMenuServiceImpl.getTreeNode,孪生体管理的树形菜单加载的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            response=APIResponse.failure(1,e.getMessage());
            log.error("DigitalTwinManageMenuServiceImpl.getTreeNode,孪生体管理的树形菜单加载异常:{}",e);
        }
        return response;
    }

    @Override
    public APIResponse<PageInfo<DigitalTwinManageMenu>> getDigitalTwinManageMenuPageList(DigitalTwinManageMenuVo digitalTwinManageMenu){
        APIResponse<PageInfo<DigitalTwinManageMenu>> response=new APIResponse<>();
        try{
            log.info("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuPageList,孪生体管理的树形菜单分页查询列表的请求参数为:{}",JSON.toJSONString(digitalTwinManageMenu));
            if(ObjectUtil.isNotEmpty(digitalTwinManageMenu)){
                QueryWrapper<DigitalTwinManageMenu> qw=new QueryWrapper<>();
                Map<String, Object> map = objectMapper.convertValue(digitalTwinManageMenu, new TypeReference<Map<String, Object>>() {
                });
                map.remove("createOrUpdateTime");
                map.remove("orderOperate");
                String current = GetDataByObjectUtill.getStringToObject(map, Constent.PAGE_NO_KEY);
                current=CharSequenceUtil.isNotBlank(current)?current: Constent.PAGE_NO;
                String size=GetDataByObjectUtill.getStringToObject(map,Constent.PAGE_SIZE_KEY);
                size=CharSequenceUtil.isNotBlank(size)?size:Constent.PAGE_SIZE;
                Long pageNo = Long.parseLong(current); //开始页
                Long pageSize = Long.parseLong(size);  //每页显示多少条
                Map<String, Object> columnMap = map.entrySet().stream().filter(v -> ObjectUtil.isNotEmpty(v.getValue())&&!v.getKey().equals(Constent.PAGE_NO_KEY)&&!v.getKey().equals(Constent.PAGE_SIZE_KEY)).collect(Collectors.toMap(k -> CharSequenceUtil.toUnderlineCase(k.getKey()), v -> v.getValue()));
                for(Map.Entry<String,Object> mp:columnMap.entrySet()){
                    String key = mp.getKey();
                    Object value= mp.getValue();
                    if(ObjectUtil.isNotEmpty(value)){
//                        qw.like(key,value);
                        qw.like("LOWER("+key+")", String.valueOf(value).toLowerCase());
                    }
                }
                String createOrUpdateTime = digitalTwinManageMenu.getCreateOrUpdateTime();
                String orderOperate = digitalTwinManageMenu.getOrderOperate();
                if(CharSequenceUtil.isNotBlank(createOrUpdateTime)){
                    if(Constent.CREATE_TIME_FLAG.equals(createOrUpdateTime)){
                        if(CharSequenceUtil.isNotBlank(orderOperate)&&Constent.DESC.equals(orderOperate)){
                            qw.orderByDesc(CREATE_TIME);
                        }else if(CharSequenceUtil.isNotBlank(orderOperate)&&Constent.ASC.equals(orderOperate)){
                            qw.orderByAsc(CREATE_TIME);
                        }else {
                            qw.orderByDesc(CREATE_TIME);
                        }
                    }else if(Constent.UPDATE_TIME_FLAG.equals(createOrUpdateTime)){
                        if(CharSequenceUtil.isNotBlank(orderOperate)&&Constent.DESC.equals(orderOperate)){
                            qw.orderByDesc(UPDATE_TIME);
                        }else if(CharSequenceUtil.isNotBlank(orderOperate)&&Constent.ASC.equals(orderOperate)){
                            qw.orderByAsc(UPDATE_TIME);
                        }else {
                            qw.orderByDesc(UPDATE_TIME);
                        }
                    }else {
                        if(CharSequenceUtil.isNotBlank(orderOperate)&&Constent.DESC.equals(orderOperate)){
                            qw.orderByDesc(ORDER_NUM);
                        }else if(CharSequenceUtil.isNotBlank(orderOperate)&&Constent.ASC.equals(orderOperate)){
                            qw.orderByAsc(ORDER_NUM);
                        }else {
                            qw.orderByAsc(ORDER_NUM);
                        }
                    }
                }else {
                    qw.orderByDesc(UPDATE_TIME);
                }

                IPage<DigitalTwinManageMenu> page = new Page<>(pageNo, pageSize);
                IPage<DigitalTwinManageMenu> pageInfo = this.page(page, qw);
                PageInfo<DigitalTwinManageMenu> result = PageInfo.page(pageInfo);
                response=APIResponse.success(result);
            }
            log.info("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuPageList,孪生体管理的树形菜单分页查询列表的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuPageList,孪生体管理的树形菜单分页查询列表的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse<DigitalTwinManageMenu> getDigitalTwinManageMenuById(String id) {
        APIResponse<DigitalTwinManageMenu> response=new APIResponse<>();
        try{
            log.info("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuById,孪生体管理的树形菜单详情的请求参数为:{}", id);
            DigitalTwinManageMenu twin=this.getById(id);
            if(ObjectUtil.isNotEmpty(twin)){
                String parentId = twin.getParentId();
                if(CharSequenceUtil.isNotBlank(parentId)){
                    DigitalTwinManageMenu pMenu = this.getById(parentId);
                    if(ObjectUtil.isNotEmpty(pMenu)){
                        twin.setParentName(pMenu.getName());
                    }
                }
            }
            response=APIResponse.success(twin);
            log.info("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuById,孪生体管理的树形菜单详情的响应参数为:{}", JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinManageMenuServiceImpl.getDigitalTwinManageMenuById,孪生体管理的树形菜单详情查询异常:{}", e);
            response=APIResponse.failure(1,e.getMessage());
        }
        return response;
    }

    @Override
    public APIResponse saveOrUpdateDigitalTwinManageMenu(DigitalTwinManageMenu digitalTwinManageMenu){
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinManageMenuServiceImpl.saveOrUpdateDigitalTwinManageMenu,孪生体管理的树形菜单新增或者修改的请求参数为:{}",JSON.toJSONString(digitalTwinManageMenu));

                //保存或者更新孪生体管理
                if (ObjectUtil.isNotEmpty(digitalTwinManageMenu)) {
                    String twinId = digitalTwinManageMenu.getId();
                    if (CharSequenceUtil.isNotBlank(twinId)) {
                        String code = digitalTwinManageMenu.getCode();
                        LambdaQueryWrapper<DigitalTwinManageMenu> qw = new LambdaQueryWrapper<>();
                        qw.eq(DigitalTwinManageMenu::getCode, code);
                        List<DigitalTwinManageMenu> list = this.list(qw);
                        List<DigitalTwinManageMenu> result = list.stream().filter(v -> !v.getId().equals(digitalTwinManageMenu.getId())).collect(Collectors.toList());
                        if (result.size() > 0) {
                            response = APIResponse.failure(1, "孪生体编码已经存在,请重新输入!");
                        } else {
                            boolean twinStateBoo;
                            DigitalTwinManageMenu twinManageMenu = this.getById(twinId);
                            if (ObjectUtil.isNotEmpty(twinManageMenu)) {
                                twinStateBoo = Constent.PUBLISH_FINISH_STATE.equals(twinManageMenu.getTwinState());
                            } else {
                                twinStateBoo = Constent.PUBLISH_FINISH_STATE_CN.equals(digitalTwinManageMenu.getTwinState());
                            }
                            if (twinStateBoo) {
                                digitalTwinManageMenu.setTwinState(Constent.UPDATE_STATE); //待更新(更新)
                            } else {
                                digitalTwinManageMenu.setTwinState(Constent.NO_PUBLISH_STATE);
                            }
                            digitalTwinManageMenu.setLastModifiedTimestamp(DateUtil.dateToTimestamp(new Date()));
                            digitalTwinManageMenu.setUpdateTime(LocalDateTime.now());
                            if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                                digitalTwinManageMenu.setUpdateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                            }
                            boolean flag = this.saveOrUpdate(digitalTwinManageMenu);
                            if (flag) {
                                response = APIResponse.success(0, "更新成功!", twinId);
                            } else {
                                response = APIResponse.failure(1, "更新失败!");
                            }
                        }
                    } else {
                        String code = digitalTwinManageMenu.getCode();
                        LambdaQueryWrapper<DigitalTwinManageMenu> qw = new LambdaQueryWrapper<>();
                        qw.eq(DigitalTwinManageMenu::getCode, code);
                        List<DigitalTwinManageMenu> list = this.list(qw);

                        if (!CollectionUtils.isEmpty(list)) {
                            response = APIResponse.failure(1, "孪生体编码已经存在,请重新输入!");
                        } else {
                            twinId = IdUtil.simpleUUID();
                            //此处后期需要调用刘成的接口获取版本号
                            digitalTwinManageMenu.setTwinState(Constent.NO_PUBLISH_STATE); //未发布(新增)
                            digitalTwinManageMenu.setLastModifiedTimestamp(DateUtil.dateToTimestamp(new Date()));
                            digitalTwinManageMenu.setVersion(Constent.ASPECT_MODEL_VERSION);
                            digitalTwinManageMenu.setOriginType(Constent.ORIGIN_TYPE);
                            digitalTwinManageMenu.setModelType(Constent.DIGITAL_TWIN);
                            digitalTwinManageMenu.setId(twinId);
                            digitalTwinManageMenu.setCreateTime(LocalDateTime.now());
                            if (ObjectUtil.isNotEmpty(UserInfoUtil.getUser())) {
                                digitalTwinManageMenu.setCreateUserId(String.valueOf(UserInfoUtil.getUser().getUserId()));
                            }
                            digitalTwinManageMenu.setDeleteFlag(Constent.DELETE_NO_FLAG);
                            boolean flag = this.saveOrUpdate(digitalTwinManageMenu);
                            if (flag) {
                                response = APIResponse.success(0, "新增成功!", twinId);
                            } else {
                                response = APIResponse.failure(1, "新增失败!");
                            }
                        }
                    }

                }
            log.info("DigitalTwinManageMenuServiceImpl.saveOrUpdateDigitalTwinManageMenu,孪生体管理的树形菜单新增或者修改的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinManageMenuServiceImpl.saveOrUpdateDigitalTwinManageMenu,孪生体管理的树形菜单新增或者修改的异常:",e);
        }
        return response;
    }

    @Override
    public APIResponse deleteDigitalTwinManageMenu(String ids) {
        APIResponse response=new APIResponse();
        try{
            log.info("DigitalTwinManageMenuServiceImpl.deleteDigitalTwinManageMenu,孪生体管理的树形菜单删除的请求参数为:{}",ids);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<String> idList = CharSequenceUtil.split(ids, ",");
                LambdaQueryWrapper<DigitalTwinManageMenu> wrapper=new LambdaQueryWrapper<>();
                wrapper.in(DigitalTwinManageMenu::getId,idList);
                wrapper.in(DigitalTwinManageMenu::getTwinState, Arrays.asList(Constent.PUBLISH_FINISH_STATE,Constent.UPDATE_STATE));
                List<DigitalTwinManageMenu> list = this.list(wrapper);
                if(!CollectionUtils.isEmpty(list)){
                    response = APIResponse.failure(1, "该记录的状态为“已发布”或“待更新”，不可删除!");
                }else {
                    //判断该孪生体是否有子集孪生体，如果有则提示："该孪生体有下位孪生体，请先删除或者移出下位孪生体。"
                    LambdaQueryWrapper<DigitalTwinManageMenu> qw=new LambdaQueryWrapper<>();
                    qw.in(DigitalTwinManageMenu::getParentId,idList);
                    List<DigitalTwinManageMenu> childrenList = this.list(qw);
                    if(!CollectionUtils.isEmpty(childrenList)){
                        response = APIResponse.failure(1, "该孪生体有下位孪生体，请先删除或者移出下位孪生体。");
                    }else {
                        //若该孪生体有属性/关系/服务数据，提示信息为“该孪生体有属性/关系/服务数据，请先删除或者移出该孪生体的属性/关系/服务数据。”
                        LambdaQueryWrapper<DigitalTwinProperty2> propertyQw=new LambdaQueryWrapper<>();
                        propertyQw.in(DigitalTwinProperty2::getDtmmId,idList);
                        List<DigitalTwinProperty2> property2List = propertyService.list(propertyQw);
                        if(!CollectionUtils.isEmpty(property2List)){
                           response = APIResponse.failure(1, "该孪生体有属性数据，请先删除或者移出该孪生体的属性。");
                        }else {
                            LambdaQueryWrapper<DigitalTwinRelation> relationQw=new LambdaQueryWrapper<>();

                            relationQw.and(condition -> condition.in(DigitalTwinRelation::getTwinId, idList)
                                    .or()
                                    .in(DigitalTwinRelation::getTwinRelationId, idList));

                            List<DigitalTwinRelation> relationList = relationService.list(relationQw);

                            if(!CollectionUtils.isEmpty(relationList)){
                                response = APIResponse.failure(1, "该孪生体有关系数据，请先删除或者移出该孪生体的关系。");
                            }else {
                                //此处需要调用新潮的：通过孪生体id，查询服务列表的方法，如果列表不为空则需要代表该孪生体没有绑定服务，可以正常删除
                               //否则则不能删除，需要提示前端
                                 //todo 待调用方法
                                 List serverList=new ArrayList();
                                 if(!CollectionUtils.isEmpty(serverList)){
                                     response = APIResponse.failure(1, "该孪生体有服务数据，请先删除或者移出该孪生体的服务。");
                                 }else {
                                     //此处表示孪生体下没有关联的孪生体、属性、关系、服务，因此可以正常被删除

                                     boolean flag = this.removeByIds(idList);
                                     if (flag) {
                                         response = APIResponse.success(0, "删除成功!");
                                     } else {
                                         response = APIResponse.failure(1, "删除失败!");

                                     }
                                 }
                            }

                        }


                    }
                }
            }
            log.info("DigitalTwinManageMenuServiceImpl.deleteDigitalTwinManageMenu,孪生体管理的树形菜单删除的响应参数为:{}",JSON.toJSONString(response));
        }catch (Exception e){
            e.printStackTrace();
            log.error("DigitalTwinManageMenuServiceImpl.deleteDigitalTwinManageMenu,孪生体管理的树形菜单删除异常:",e);
        }
        return response;
    }



    @Override
    public APIResponse twinPublishOrRevocation(String ids, String operateType) {
        APIResponse response = new APIResponse();
        try {
            log.info("DigitalTwinManageMenuServiceImpl.twinPublishOrRevocation,孪生体管理的树形菜单的发布的请求参数id为:{},操作类型:{}", ids, operateType);
            if (CharSequenceUtil.isNotBlank(ids)) {
                List<String> idList = CharSequenceUtil.split(ids, ",");

                LambdaQueryWrapper<DigitalTwinManageMenu> lqw = new LambdaQueryWrapper<>();
                lqw.in(DigitalTwinManageMenu::getId, idList);
                List<DigitalTwinManageMenu> list = this.list(lqw);

                LambdaUpdateWrapper<DigitalTwinManageMenu> qw = new LambdaUpdateWrapper<>();
                qw.in(DigitalTwinManageMenu::getId, idList);

                String msg = "";
                String type = "";
                if (Constent.PUBLISH.equals(operateType)) {   //模型定义发布
                    type = Constent.PUBLISH_FINISH_STATE;//已发布
                    msg = Constent.PUBLISH_MSG;
                } else if (Constent.REVOCATION.equals(operateType)) {    //模型定义撤回
                    type = Constent.REVOCATION_STATE;//已撤回
                    msg = Constent.REVOCATION_MSG;
                } else if (Constent.RENEWAL.equals(operateType)) {  //更新
                    type = Constent.PUBLISH_FINISH_STATE;//已发布
                    msg = Constent.RENEWAL_MSG;
                } else if (Constent.EDIT.equals(operateType)) {  //编辑
                    if (!CollUtil.isEmpty(list)) {
                        for (DigitalTwinManageMenu v : list) {
                            if (!Constent.NO_PUBLISH_STATE.equals(v.getTwinState())) {
                                type = Constent.UPDATE_STATE;
                            } else {
                                type = Constent.NO_PUBLISH_STATE;
                            }
                        }
                    } else {
                        type = Constent.UPDATE_STATE;
                    }
                    msg = Constent.EDIT_MSG;
                    qw.set(DigitalTwinManageMenu::getUpdateTime, LocalDateTime.now());
                }
                qw.set(DigitalTwinManageMenu::getTwinState, type); //待更新

                boolean flag = this.update(qw);
                if (flag) {
                    if (!CollectionUtils.isEmpty(idList)) {
                        String finalType = type;
                        idList.forEach(v -> {
                            publishOrRevocation(v, finalType);  //此处发布或者撤回的时候，提供给孪生体元数据的模型
                        });
                    }
                    response = APIResponse.success(0, msg + "成功!");
                } else {
                    response = APIResponse.success(1, msg + "失败!");
                }
            }
            log.info("DigitalTwinManageMenuServiceImpl.twinPublishOrRevocation,孪生体管理的树形菜单的发布或者撤回的响应参数为:{}", JSON.toJSONString(response));
        } catch (Exception e) {
            e.printStackTrace();
            response = APIResponse.success(1, e.getMessage());
        }
        return response;
    }

    @Override
    public DigitalTwinManageMenu getTwinByName(String name) {
        LambdaQueryWrapper<DigitalTwinManageMenu> lqw = new LambdaQueryWrapper<>();
        lqw.eq(DigitalTwinManageMenu::getName, name);
        List<DigitalTwinManageMenu> list = this.list(lqw);
        if(list.isEmpty()){
            return null;
        }
        return list.get(0);
    }

    /**
     * 孪生体发布或者撤回元数据的方法
     * @param id   孪生体的id
     * @param publishState  1:未发布 2:已撤回 3:已发布 4:待更新
     */
    private void publishOrRevocation(String id,String publishState) {
        try {
            if (CharSequenceUtil.isNotBlank(id)) {
                if (Constent.PUBLISH_FINISH_STATE.equals(publishState)) {
                    DigitalTwinManageMenu twinMenu = this.getById(id);
                    if (ObjectUtil.isNotEmpty(twinMenu)) {
                        LambdaQueryWrapper<DigitalTwinProperty2> qw = new LambdaQueryWrapper<>();
                        qw.eq(DigitalTwinProperty2::getDtmmId, id);

                        //查询孪生体绑定的属性的信息
                        List<ArrangeDigitalTwinProperty> proList = new ArrayList<>();
                        List<DigitalTwinProperty2> propertyList = propertyService.list(qw);
                        if (!CollectionUtils.isEmpty(propertyList)) {
                            proList = propertyList.stream().filter(v -> ObjectUtil.isNotEmpty(v)).map(k -> {
                                ArrangeDigitalTwinProperty pro = ArrangeDigitalTwinProperty.builder()
                                        .twinPropertyId(k.getId())
                                        .name(k.getName())
                                        .code(k.getCode())
                                        .description(k.getDescription())
                                        .dtmmId(k.getDtmmId())
                                        .deleteFlag(k.getDeleteFlag())
                                        .createTime(k.getCreateTime())
                                        .updateTime(k.getUpdateTime())
                                        .aspectId(k.getAspectId())
                                        .model(k.getModel())
                                        .build();
                                return pro;
                            }).collect(Collectors.toList());
                        }

                        //查询孪生体绑定的关系的信息
                        List<ArrangeDigitalTwinRelation> relationList = new ArrayList<>();
                        LambdaQueryWrapper<DigitalTwinRelation> wrapper = new LambdaQueryWrapper<>();
                        wrapper.eq(DigitalTwinRelation::getTwinId, id);
                        List<DigitalTwinRelation> relations = relationService.list(wrapper);
                        if (!CollectionUtils.isEmpty(relations)) {
                            relationList = relations.stream().filter(v -> ObjectUtil.isNotEmpty(v)).map(r -> {
                                ArrangeDigitalTwinRelation relation = ArrangeDigitalTwinRelation.builder()
                                        .id(r.getId())
                                        .code(r.getCode())
                                        .name(r.getName())
                                        .twinId(r.getTwinId())
                                        .twinRelationId(r.getTwinRelationId())
                                        .description(r.getDescription())
                                        .createTime(r.getCreateTime())
                                        .updateTime(r.getUpdateTime())
                                        .build();
                                return relation;
                            }).collect(Collectors.toList());
                        }

                        //组装孪生体模型的元数据
                        ArrangeDigitalTwinManageMenu twin = ArrangeDigitalTwinManageMenu.builder()
                                .twinId(twinMenu.getId())
                                .parentId(twinMenu.getParentId())
                                .code(twinMenu.getCode())
                                .name(twinMenu.getName())
                                .description(twinMenu.getDescription())
                                .deleteFlag(twinMenu.getDeleteFlag())
                                .createTime(twinMenu.getCreateTime())
                                .updateTime(twinMenu.getUpdateTime())
                                .lastModifiedTimestamp(String.valueOf(twinMenu.getLastModifiedTimestamp()))
                                .version(twinMenu.getVersion())
                                .orderNum(twinMenu.getOrderNum())
                                .originType(twinMenu.getOriginType())
                                .twinState(publishState)
                                .modelType(twinMenu.getModelType())
                                .arrangeDigitalTwinPropertyList(proList)
                                .arrangeDigitalTwinRelationList(relationList)
                                .build();
                        twinModelService.publishDigitalTwin(twin); /*PUBLISH & RENEWAL*/
                        log.info("最终提供给孪生体模型的json:{}", objectMapper.writeValueAsString(twin));
                    }
                } else if (Constent.REVOCATION_STATE.equals(publishState)) {
                    twinModelService.updateTwinState(id, publishState);
                }
            }
        } catch (Exception e) {
            log.error("孪生体模型发布调用元数据方法失败，失败原因:{}", e);
        }
    }

}
