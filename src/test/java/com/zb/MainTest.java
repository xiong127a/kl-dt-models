package com.zb;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.KlDtModelsApplication;
import com.zb.kl.util.tree.MenuUtils;
import com.zb.kl.util.tree.Node;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest(classes = KlDtModelsApplication.class)
@RunWith(SpringRunner.class)
public class MainTest {

    @Resource
    private PermissionDirectoryService permissionDirectoryService;

    @Test
    public void test8(){
        List<PermissionDirectory> menuList=this.permissionDirectoryService.list();

        List<Node> nodeList = menuList.stream().map(v -> {
            Node nd = Node.builder()
                    .id(v.getId())
                    .label(v.getMenuName())
                    .parentNodeId(v.getParentId())
                    .checked(true)
                    .build();
            return nd;

        }).collect(Collectors.toList());

//        Node allTreeNode = permissionDirectoryService.getAllTreeNode(nodeList, "0");
//
//        System.out.println(JSONObject.toJSONString(allTreeNode));

        System.out.println(")))))))))))))))))))))");

        MenuUtils menuTree=new MenuUtils(nodeList);
        Node node = menuTree.getAllTreeNode("6");
        System.out.println(JSONObject.toJSONString(node));
        System.out.println("********8888888888888888888888");
        Node allTreeNodes = menuTree.getAllTreeNodes("14", nodeList);
        System.out.println(JSONObject.toJSONString(allTreeNodes));
    }
}
