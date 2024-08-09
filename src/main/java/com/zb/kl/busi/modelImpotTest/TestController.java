package com.zb.kl.busi.modelImpotTest;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.entity.AspectModelProperty;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.kl.busi.aspectmodel.service.IAspectModelPropertyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2024-07-25  17:01
 * @Description: TODO
 */
@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {
    private static Snowflake snowflake = IdUtil.createSnowflake(1, 1);

    @Autowired
    private IAspectModelInformationService informationService;
    @Autowired
    private IAspectModelPropertyService propertyService;
    @RequestMapping(value = "modelImport", method = RequestMethod.POST)
    public String modelImport(@RequestBody MultipartFile multipartFile){
        // 获取文件名
        String fileName = multipartFile.getOriginalFilename();
        if (StrUtil.isEmpty(fileName)) {
            return "失败";
        }
        File file = null;
        int index = fileName.lastIndexOf(".");
        String name = fileName.substring(0, index);
        // 获取文件后缀
        String prefix = fileName.substring(index);
        // 若须要防止生成的临时文件重复,能够在文件名后添加随机码
        try {
            file = File.createTempFile(name, prefix);
            multipartFile.transferTo(file);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(file == null){
            return "失败";
        }
        ExcelReader reader = ExcelUtil.getReader(file);
        List<List<Object>> infoList = reader.read(0,1);
        List<List<Object>> propertyList = reader.read(3);

        AspectModelInformation information = new AspectModelInformation();
        List<Object> infoDataList = infoList.get(1);
        information.setId(snowflake.nextIdStr());
        information.setName(infoDataList.get(0).toString());
        information.setCode(infoDataList.get(1).toString());
        information.setModelTypeId(infoDataList.get(2).toString());
        information.setDigitalSystemCode(infoDataList.get(3).toString());
        information.setDescription(infoDataList.get(4).toString());
        information.setModelState("1");
        information.setModelType("AspectModel");
        information.setOriginType("UserDef");
        information.setCategory("自定义模型");
        information.setVersion("V1");
        information.setCreateTime(LocalDateTime.now());

        List<AspectModelProperty> propertyDataList = new ArrayList<>();
        int i = 1;
        for(List<Object> list : propertyList){
            AspectModelProperty property = new AspectModelProperty();
            property.setId(snowflake.nextIdStr());
            property.setName(list.get(0).toString());
            property.setCode(list.get(1).toString());
            property.setDescription(list.get(2).toString());
            String dataType = list.get(3).toString();
            if("varchar".equals(dataType)){
                dataType = "String";
            }
            property.setDataType(dataType);
            property.setEntityKey(list.get(4).toString());
            property.setModelTypeId(information.getModelTypeId());
            property.setAmiId(information.getId());
            property.setCreateTime(LocalDateTime.now());
            property.setOrdinal(i);
            propertyDataList.add(property);
            i++;
        }
        LambdaQueryWrapper<AspectModelInformation> qw = new LambdaQueryWrapper<>();
        qw.eq(AspectModelInformation::getName, information.getName());
        List<AspectModelInformation> list = informationService.list(qw);
        if(!list.isEmpty()){
            System.out.println("已存在");
            return "名称已存在";
        }
        informationService.saveOrUpdate(information);
        propertyService.saveBatch(propertyDataList);
        System.out.println("保存成功");
        return "保存成功";
    }
}
