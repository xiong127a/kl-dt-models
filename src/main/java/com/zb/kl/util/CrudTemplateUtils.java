package com.zb.kl.util;


import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import com.zb.util.generatorcrud.GenUtils;
import com.zb.util.generatorcrud.GeneratorBuilder;
import com.zb.util.generatorcrud.TemplateConfig;

import java.nio.file.Paths;
import java.sql.Types;

public class CrudTemplateUtils {

    public static void main(String[] args){

//        //构建配置属性
//        GeneratorBuilder builder = GeneratorBuilder.builder()
//                .driverName(TemplateConfig.DRIVERNAME)
//                .url("jdbc:mysql://192.168.5.163:3306/kl_dt_models?useUnicode=true&characterEncoding=UTF-8&useSSL=true&allowMultiQueries=true&&serverTimezone=GMT%2b8")
//                .username("kunlun")
//                .password("Jd2019")
//                .author("qianyue")
////                .outPutPath(TemplateConfig.OUTPUTPATH)
//                .outPutPath("D:\\sources2\\kl-dt-models")
////                .classComment("自定义模型的事件订阅信息")
//                .packages("com.zb.kl.busi.model")
//                .tablename("model_visual")
//                .schema("kl_dt_models")
//                .build();
//
//        //生成CRUD以及导入导出文件
//
//        GenUtils genUtils=new GenUtils();
//        genUtils.generatorCrud(builder);


        String url = "jdbc:mysql://192.168.5.163:3306/kl_dt_models?useUnicode=true&characterEncoding=UTF-8&useSSL=true&allowMultiQueries=true&&serverTimezone=GMT%2b8";
        String username = "kunlun";
        String password = "Jd2019";
        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> builder
                        .author("qianyue")
                        .outputDir(Paths.get(System.getProperty("user.dir")) + "/kl-dt-models/src/main/java")
                        .commentDate("yyyy-MM-dd")
                )
//                .dataSourceConfig(builder ->
//                        builder.typeConvertHandler((globalConfig, typeRegistry, metaInfo) -> {
//                            int typeCode = metaInfo.getJdbcType().TYPE_CODE;
//                            if (typeCode == Types.SMALLINT) {
//                                // 自定义类型转换
//                                return DbColumnType.INTEGER;
//                            }
//                            return typeRegistry.getColumnType(metaInfo);
//                        })
//                )
                .packageConfig(builder -> builder
                        .parent("com.zb.kl.busi.model")
                        .controller("controller")
                        .entity("entity")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .xml("mapper")
                )
                .strategyConfig(builder -> builder
                        .addInclude("model_service_bak")
                        .enableSchema()
                        .entityBuilder()
                        .enableLombok()
                        .enableTableFieldAnnotation() // 启用字段注解
                        .controllerBuilder()
                        .enableRestStyle() // 启用 REST 风格
                )
//                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}
