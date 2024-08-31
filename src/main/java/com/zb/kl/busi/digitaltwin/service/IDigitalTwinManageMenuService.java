package com.zb.kl.busi.digitaltwin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zb.kl.busi.digitaltwin.entity.DigitalTwinManageMenu;
import com.zb.kl.busi.digitaltwin.vo.DigitalTwinManageMenuVo;
import com.zb.kl.util.tree.Node;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.PageInfo;
import java.util.List;


/**
 * <p>
 * 孪生体管理的树形菜单 服务类
 * </p>
 *
 * @author hhw
 * @since 2024-01-25 14:44:23
 */
public interface IDigitalTwinManageMenuService extends IService<DigitalTwinManageMenu> {

    /**
     * 获取树形菜单
     * @param id
     * @param operationType 操作类型: all:全部节点 part:部分节点（只加载已发布和待更新的）
     * @return
     */
    APIResponse<List<Node>> getTreeNode(String id,String operationType);

    /**
     * 分页查询列表
     * @param digitalTwinManageMenu 查询条件,包括当前页数的key: page,以及每页显示的条数的key: size
     * @return
     */
    APIResponse<PageInfo<DigitalTwinManageMenu>> getDigitalTwinManageMenuPageList(DigitalTwinManageMenuVo digitalTwinManageMenu);

    /**
     * 编辑回显
     * @param id 主键id
     * @return
     */
    APIResponse<DigitalTwinManageMenu> getDigitalTwinManageMenuById(String id);

    /**
     * 按条件查询列表
     * @param digitalTwinManageMenu 查询的数据的字段名和字段值
     * @return
     */
    APIResponse<List<DigitalTwinManageMenu>> getDigitalTwinManageMenuList(DigitalTwinManageMenu digitalTwinManageMenu);

    /**
     * 新增或者更新
     * @param digitalTwinManageMenu 需要处理的对象
     * @return
     */
    APIResponse saveOrUpdateDigitalTwinManageMenu(DigitalTwinManageMenu digitalTwinManageMenu);

    /**
     * 按条件进行删除
     * @param ids 主键id,多个之间用逗号分隔
     * @return
     */
    APIResponse deleteDigitalTwinManageMenu(String ids);


    /**
     * 孪生体发布和撤回
     * @param ids  孪生体的主键id,多个之间以逗号分隔
     * @param operateType 发布和撤回类型: publish:发布  revocation:撤回
     * @return
     */
    APIResponse twinPublishOrRevocation(String ids,String operateType);

    DigitalTwinManageMenu getTwinByName(String name);
   
}