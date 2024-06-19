package com.zb.kl.util;


import com.zb.util.generatorcrud.GenUtils;
import com.zb.util.generatorcrud.GeneratorBuilder;
import com.zb.util.generatorcrud.TemplateConfig;

public class CrudTemplateUtils {

    public static void main(String[] args){

        //构建配置属性
        GeneratorBuilder builder = GeneratorBuilder.builder()
                .driverName(TemplateConfig.DRIVERNAME)
                .url("jdbc:mysql://192.168.5.163:3306/kl_dt_models?useUnicode=true&characterEncoding=UTF-8&useSSL=true&allowMultiQueries=true&&serverTimezone=GMT%2b8")
                .username("root")
                .password("Jd2019")
                .author(TemplateConfig.AUTHOR)
//                .outPutPath(TemplateConfig.OUTPUTPATH)
                .outPutPath("D:\\Project\\new-git_path\\norinaviation-project\\kl-dt-models")
                .classComment("自定义模型的事件订阅信息")
                .packages("com.zb.kl.busi.aspectmodel")
                .tablename("aspect_model_subscription")
                .schema("kl_dt_models")
                .build();

        //生成CRUD以及导入导出文件

        GenUtils genUtils=new GenUtils();
        genUtils.generatorCrud(builder);

    }
}
