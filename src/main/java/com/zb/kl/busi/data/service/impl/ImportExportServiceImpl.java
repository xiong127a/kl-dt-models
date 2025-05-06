package com.zb.kl.busi.data.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.extra.compress.CompressUtil;
import cn.hutool.extra.compress.archiver.Archiver;
import cn.hutool.extra.compress.extractor.Extractor;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zb.kl.busi.aspectmodel.entity.AspectModelInformation;
import com.zb.kl.busi.aspectmodel.service.IAspectModelInformationService;
import com.zb.kl.busi.data.service.IImportExportService;
import com.zb.kl.busi.digital_thread.service.IExecutorService;
import com.zb.kl.busi.model.entity.ModelInformation;
import com.zb.kl.busi.model.entity.ModelProperty;
import com.zb.kl.busi.model.service.IModelInformationService;
import com.zb.kl.busi.schema.entity.SchemaModelInformation;
import com.zb.kl.busi.schema.service.ISchemaModelInformationService;
import com.zb.kl.busi.table.entity.TableModelInformation;
import com.zb.kl.busi.table.service.ITableModelInformationService;
import com.zb.kl.client.RelationClient;
import com.zb.kl.common.APIResponse;
import com.zb.kl.common.ResponseCode;
import com.zb.kl.exception.GlobalException;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.RelationshipType;
import com.zb.kl.kldtmetadata.types.relation.RelationNode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 导入导出服务实现
 *
 * @author qianyue
 * @since 2024-12-26
 */
@Slf4j
@Component
@Transactional
public class ImportExportServiceImpl implements IImportExportService {

    @Value("${import-export.root-dir:/tmp/L_8e026d35a9d64fbf91d1e48e8514649f}")
    private String packRootDir;
    @Value("${import-export.temp-package-dir:/tmp}")
    private String tempPackageDir;

    // 模型关系文件前缀（用来标识这是关系文件）
    private final String RELATION_PREFIX = "___RELATION___";
    // 导出包扩展名
    protected final static String EXTENSION = ".klm";
    // 模型文件扩展名、模型关系文件扩展名
    protected final static String MODEL_EXTENSION = ".json";

    @Resource
    private RelationClient relationClient;

    @Resource
    private IModelInformationService modelInformationService;
    @Resource
    private IAspectModelInformationService aspectModelInformationService;
    @Resource
    private ITableModelInformationService tableModelInformationService;
    @Resource
    private ISchemaModelInformationService schemaModelInformationService;
    @Resource
    private IExecutorService executorService;

    @Override
    public APIResponse<Object> mainImport(MultipartFile multipartFile) {
        return modelImport(multipartFile);
    }

    @Override
    public APIResponse<Object> modelImport(MultipartFile multipartFile) {
        String currDateFormat = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        //获取文件名称
        String filename =  multipartFile.getOriginalFilename();
        String newFilename = "IMPORT" + currDateFormat + "__" + filename;
//        String tmpNewFilename = "TEMP" + System.currentTimeMillis() + "__" + newFilename;
        String tmpNewFilePath = tempPackageDir +newFilename;

        InputStream inputStream = null;
        try {
            inputStream = multipartFile.getInputStream();
            FileUtil.writeFromStream(inputStream, tmpNewFilePath);
            String md5 = getMD5(filename);
            FileInputStream fileInputStream = new FileInputStream(tmpNewFilePath);
            String tempMD5 = SecureUtil.md5(fileInputStream);
            fileInputStream.close();
            if (!tempMD5.equals(md5)) {
                return APIResponse.failure(1, "文件异常，请检查文件来源！");
            }
            // 解压
            File tmpNewFile = new File(tmpNewFilePath);
            File targetDir = handlePackage(tmpNewFile);
            if (targetDir == null) {
                return APIResponse.failure(ResponseCode.FAILED.getCode(), "备份文件解压失败！");
            }
            FileUtil.del(tmpNewFilePath);
            return modelImport(targetDir);
        } catch (IOException e) {
            throw new GlobalException(e.getMessage());
        }
    }

    private String getMD5(String filename) {
        if (StrUtil.isNotEmpty(filename)) {
            String mainName = FileUtil.mainName(filename);
            String[] s = mainName.split("_");
            return s[s.length - 1];
        }
        return null;
    }

    private File handlePackage(File file) {
        try (Extractor extractor = CompressUtil.createExtractor(CharsetUtil.CHARSET_UTF_8, ArchiveStreamFactory.ZIP, file)) {
            File targetDir = new File(tempPackageDir + FileUtil.mainName(file));
            extractor.extract(targetDir);
            return targetDir;
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return null;
    }

    public APIResponse<Object> modelImport(File rootDir) {
        APIResponse<Object> checkResp = checkIntegrity(rootDir);
        if (!ResponseCode.SUCCESS.getCode().equals(checkResp.getCode())) {
            return checkResp;
        }
        File[] files = FileUtil.ls(rootDir.getPath());
        for (File file : files) {
            coreImport(file);
        }
        return APIResponse.success();
    }

    private void coreImport(File modelFile) {
        coreImport(modelFile, null);
    }

    private void coreImport(File modelFile, List<String> opeChain) {
        if (opeChain == null) {
            opeChain = new ArrayList<>();
        }
        String modelName = FileUtil.mainName(modelFile);
        if (modelName.startsWith(RELATION_PREFIX)) {
            return;
        }
        if (opeChain.contains(modelName)) {
            return;
        }
        if (ModelType.DigitalTwin.name().equals(modelName)) {
            return;
        }
        opeChain.add(modelName);
        if (modelName.startsWith("DT_")) {
            /* --- 查询当前模型的依赖文件是否存在 --- */
            String parentFilePath = modelFile.getParent() + "/";
            String relationFilename = RELATION_PREFIX + modelFile.getName();
            File relationFile = new File(parentFilePath + relationFilename);
            if (!relationFile.exists()) {
                throw new GlobalException("[错误]模型数据包内孪生体关系依赖缺失！");
            }
            String relationContent = FileUtil.readUtf8String(relationFile);
            List<RelationNode> relationNodeList = JSON.parseArray(relationContent, RelationNode.class);
            for (RelationNode node : relationNodeList) {
                if (ModelType.DigitalTwin.equals(node.getModelType())) {
                    coreImport(FileUtil.newFile(parentFilePath + node.getCode() + MODEL_EXTENSION), opeChain);
                } else if (ModelType.AspectModel.equals(node.getModelType())) {
                    coreImport(FileUtil.newFile(parentFilePath + node.getCode() + MODEL_EXTENSION), opeChain);
                }
            }
            // 孪生体处理
            // 判断平台内是否存在此关联的孪生体，若有则不导入，没有则导入导出包内的当前关联的孪生体模型
            JSONObject modelObj = modelInformationService.definitionGenOriginalByCode(modelName);
            if (modelObj == null) {
                // 获取模型内容并发布
                String modelContent = FileUtil.readUtf8String(modelFile);
                ModelInformation modelInformation = modelInformationService.definitionGenOriginalResolve(modelContent);
                APIResponse<Object> releaseResp = modelInformationService.release(modelInformation.getId());
                if (!ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
                    log.error(String.format("孪生体模型[%s]导入失败！", modelInformation.getCode()));
                    throw new GlobalException(releaseResp.getMsg());
                } else {
                    log.info(String.format("孪生体模型[%s]导入成功！", modelInformation.getCode()));
                    Response<Object> objectResponse = executorService.initTwinServiceByTwinCodeV2(modelInformation.getCode());
                    if (ResponseCode.SUCCESS.getCode() != objectResponse.getCode()) {
                        log.error("ImportExportServiceImpl.coreImport:initTwinServiceByTwinCodeV2:{}", "响应结果未成功！");
                        throw new GlobalException(objectResponse.getMessage());
                    }
                    log.info("ImportExportServiceImpl.coreImport:initTwinServiceByTwinCodeV2:{}", "孪生体模型发布创建成功！");
                }
            }
        } else {
            // 数字模型处理
            String modelContent = FileUtil.readUtf8String(modelFile);
            if (modelName.startsWith("ASPECT_")) {
                JSONObject jsonObject = aspectModelInformationService.definitionGenOriginalByCode(modelName);
                if (jsonObject == null) {
                    AspectModelInformation modelInformation = aspectModelInformationService.definitionGenOriginalResolve(modelContent);
                    APIResponse<Object> releaseResp = aspectModelInformationService.release(modelInformation.getId());
                    if (!ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
                        log.error(String.format("数字模型[%s]导入失败！", modelInformation.getCode()));
                        throw new GlobalException(releaseResp.getMsg());
                    } else {
                        log.info(String.format("数字模型[%s]导入成功！", modelInformation.getCode()));
                    }
                }
            } else if (modelName.startsWith("DS_")) {
                JSONObject jsonObject = schemaModelInformationService.definitionGenOriginalByCode(modelName);
                if (jsonObject == null) {
                    SchemaModelInformation modelInformation = schemaModelInformationService.definitionGenOriginalResolve(modelContent);
                    APIResponse<Object> releaseResp = schemaModelInformationService.release(modelInformation.getId());
                    if (!ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
                        log.error(String.format("数据模型[%s]导入失败！", modelInformation.getCode()));
                        throw new GlobalException(releaseResp.getMsg());
                    } else {
                        log.info(String.format("数据模型[%s]导入成功！", modelInformation.getCode()));
                    }
                }
            } else if (modelName.startsWith("DTB_")) {
                JSONObject jsonObject = tableModelInformationService.definitionGenOriginalByCode(modelName);
                if (jsonObject == null) {
                    TableModelInformation modelInformation = tableModelInformationService.definitionGenOriginalResolve(modelContent);
                    APIResponse<Object> releaseResp = tableModelInformationService.release(modelInformation.getId());
                    if (!ResponseCode.SUCCESS.getCode().equals(releaseResp.getCode())) {
                        log.error(String.format("数据表模型[%s]导入失败！", modelInformation.getCode()));
                        throw new GlobalException(releaseResp.getMsg());
                    } else {
                        log.info(String.format("数据表模型[%s]导入成功！", modelInformation.getCode()));
                    }
                }
            }

        }
    }

    /**
     * 检查导入包内的数据是否缺失
     * @param rootDir 导入包解压根目录
     * @return 响应
     *
     */
    private APIResponse<Object> checkIntegrity(File rootDir) {
        File[] files = FileUtil.ls(rootDir.getPath());
        for (File file : files) {
            String modelName = FileUtil.mainName(file);
            if (modelName.startsWith("DT_")) {
                String relationFilename = RELATION_PREFIX + file.getName();
                File relationFile = new File(file.getParent() + "/" + relationFilename);
                if (!relationFile.exists()) {
                    log.warn(String.format("[错误]模型数据包内孪生体(%s)关系依赖缺失！", modelName));
                    return APIResponse.failure(ResponseCode.FAILED.getCode(), String.format("[错误]模型数据包内孪生体(%s)关系依赖缺失！", modelName));
                }
                String relationContent = FileUtil.readUtf8String(relationFile);
                List<RelationNode> relationNodeList = JSON.parseArray(relationContent, RelationNode.class);
                for (RelationNode node : relationNodeList) {
                    if (ModelType.DigitalTwin.equals(node.getModelType())) {
                        // 判断平台内是否存在
                        JSONObject jsonObject = modelInformationService.definitionGenOriginalByCode(node.getCode());
                        if (jsonObject == null) {
                            // 判断导入包内是否存在
                            long count = count(rootDir, node.getCode());
                            if (count == 0) {
                                return APIResponse.failure(ResponseCode.FAILED.getCode(), String.format("[错误]关联的孪生体模型(%s)缺失！", node.getCode()));
                            }
                        }

                    } else if (ModelType.AspectModel.equals(node.getModelType())) {
                        // 判断导入包内是否存在
                        long count = count(rootDir, node.getCode());
                        if (count == 0) {
                            JSONObject jsonObject = null;
                            if (node.getCode().startsWith("ASPECT_")) {
                                jsonObject = aspectModelInformationService.definitionGenOriginalByCode(node.getCode());
                            } else if (node.getCode().startsWith("DS_")) {
                                jsonObject = schemaModelInformationService.definitionGenOriginalByCode(node.getCode());
                            } else if (node.getCode().startsWith("DTB_")) {
                                jsonObject = tableModelInformationService.definitionGenOriginalByCode(node.getCode());
                            }
                            if (jsonObject == null) {
                                return APIResponse.failure(ResponseCode.FAILED.getCode(), String.format("[错误]关联的数字模型(%s)缺失！", node.getCode()));
                            }
                        }
                    }
                }
            }
        }
        return APIResponse.success();
    }

    private long count(File rootDir, String code) {
        List<String> fileNameList = FileUtil.listFileNames(rootDir.getPath());
        return fileNameList.stream().filter(e -> e.startsWith(code)).count();
    }

    @Override
    public File mainExport(List<String> codeList, boolean isRelation) {
        return modelExport(codeList, isRelation);
    }

    @Override
    public File modelExport(List<String> codeList, boolean isRelation) {
//        for (String code : codeList) {
//            // 孪生体模型原始定义
//            JSONObject modelObj = modelInformationService.definitionGenOriginal(code);
//            log.info("模型原始定义（拼装）：{}", JSON.toJSONString(modelObj));
//            ModelInformation modelInformation = JSON.parseObject(modelObj.getJSONObject("base").toJSONString(), ModelInformation.class);
//            // 写原始定义到文件
//            FileUtil.writeUtf8String(modelObj.toJSONString(), importExportDir + "/" + modelInformation.getCode() + modelExtension);
//            // 孪生体模型属性关联的私有模型
//            JSONArray propertyArr = modelObj.getJSONArray("properties");
//            for (int i = 0; i <propertyArr.size(); i++) {
//                JSONObject o = propertyArr.getJSONObject(i);
//                ModelProperty modelProperty = JSON.parseObject(o.toJSONString(), ModelProperty.class);
//                boolean personal = modelProperty.isPersonal();
//                if (personal || isRelation) {
//                    String aspectType = modelProperty.getAspectType();
//                    String aspectId = modelProperty.getAspectId();
//                    if (AspectType.DATA_TABLE.getName().equals(aspectType)) {
//                        // 数据表
////                        tableModelInformationService.getTableModelInformationDetailById()
//                    } else if (AspectType.DATA_SCHEMA.getName().equals(aspectType)) {
//                        // 数据模型
//                    } else {
//                        // 其它数字模型
//                    }
//                }
//            }
//
//            // 孪生体模型依赖关系写入文件
//            List<RelationNode> relationNodeList = relationClient.detailRefers(ModelType.valueOf(modelInformation.getModelType()), modelInformation.getCode());
//            // 排除父孪生体
//            for (RelationNode node : relationNodeList) {
//                if (RelationshipType.GENERALIZATION.equals(node.getRelationshipType())) {
//                    relationNodeList.remove(node);
//                    break;
//                }
//            }
//            FileUtil.writeUtf8String(JSON.toJSONString(relationNodeList, JSONWriter.Feature.WriteEnumUsingToString), importExportDir + "/" + RELATION_PREFIX + modelInformation.getCode() + modelExtension);
//        }
        List<RelationNode> nodeList = new ArrayList<>();
        for (String code : codeList) {
            RelationNode node = new RelationNode();
            node.setCode(code);
            if (code.startsWith("DT_")) {
                node.setModelType(ModelType.DigitalTwin);
                LambdaQueryWrapper<ModelInformation> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(ModelInformation::getCode, code);
                ModelInformation modelInformation = modelInformationService.getOne(wrapper);
                if (modelInformation != null) {
                    node.setId(modelInformation.getId());
                }
            } else {
                node.setModelType(ModelType.AspectModel);
                LambdaQueryWrapper<AspectModelInformation> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(AspectModelInformation::getCode, code);
                AspectModelInformation modelInformation = aspectModelInformationService.getOne(wrapper);
                if (modelInformation != null) {
                    node.setId(modelInformation.getId());
                } else {
                    LambdaQueryWrapper<SchemaModelInformation> wrapper2 = new LambdaQueryWrapper<>();
                    wrapper2.eq(SchemaModelInformation::getCode, code);
                    SchemaModelInformation schemaModelInformation = schemaModelInformationService.getOne(wrapper2);
                    if (schemaModelInformation != null) {
                        node.setId(schemaModelInformation.getId());
                    } else {
                        LambdaQueryWrapper<TableModelInformation> wrapper3 = new LambdaQueryWrapper<>();
                        wrapper3.eq(TableModelInformation::getCode, code);
                        TableModelInformation tableModelInformation = tableModelInformationService.getOne(wrapper3);
                        if (tableModelInformation != null) {
                            node.setId(tableModelInformation.getId());
                        }
                    }
                }
            }
            nodeList.add(node);
        }
        FileUtil.clean(packRootDir);
        modelExport2(nodeList, isRelation);
        // 打包
        return pack();
    }

    private File pack() {
        String pkgFileStr = tempPackageDir + "导出模型" + DateUtil.format(new Date(), new SimpleDateFormat("yyyyMMddHHmmss")) + EXTENSION;
        File pkgFile = FileUtil.file(pkgFileStr);
        Archiver archiver = CompressUtil.createArchiver(CharsetUtil.CHARSET_UTF_8, ArchiveStreamFactory.ZIP, pkgFile);
        File rootFile = new File(packRootDir);
        if (rootFile.exists()) {
            if (rootFile.isDirectory()) {
                File[] fileList = rootFile.listFiles();
                if (fileList == null) {
                    log.error("打包内容为空！");
                    return null;
                }
                for (File file : fileList) {
                    archiver.add(file);
                }
                archiver.finish();
            }
        }
        archiver.close();
        if (pkgFile.exists()) {
            String md5 = SecureUtil.md5(pkgFile);
            String rename = pkgFileStr.substring(0, pkgFileStr.lastIndexOf(".")) + "_%s" + EXTENSION;
            File renameFile = new File(String.format(rename, md5));
            boolean b = pkgFile.renameTo(renameFile);
            if (!b) {
                log.error("备份文件重命名失败！");
                return null;
            }
            return renameFile;
        }
        return null;
    }

    public void modelExport2(List<RelationNode> nodes, boolean isRelation) {
        for (RelationNode node : nodes) {
            if (ModelType.DigitalTwin.equals(node.getModelType())) {
                List<RelationNode> relationNodeList = twinExport(node.getId(), isRelation);
                if (relationNodeList != null && !relationNodeList.isEmpty()) {
                    modelExport2(relationNodeList, isRelation);
                }
            } else if (ModelType.AspectModel.equals(node.getModelType())) {
                aspectExport(node.getId());
            }
        }
    }

    private List<RelationNode> retainPersonal(List<RelationNode> nodeList, List<ModelProperty> propertyList) {
        List<String> personalCodeList = propertyList.stream().filter(ModelProperty::isPersonal).map(ModelProperty::getAspectId).toList();
        return nodeList.stream().filter(e -> personalCodeList.contains(e.getCode())).toList();
    }

    private boolean checkLoopRelation(String code) {
        if (!FileUtil.exist(packRootDir)) {
            FileUtil.mkdir(packRootDir);
        }
        List<String> fileNameList = FileUtil.listFileNames(packRootDir);
        for (String name : fileNameList) {
            if (name.startsWith(code)) {
                return true;
            }
        }
        return false;
    }

    private List<RelationNode> twinExport(String id, boolean isRelation) {
        // 孪生体模型原始定义
        JSONObject modelObj = modelInformationService.definitionGenOriginal(id);
        if (modelObj == null) {
            return null;
        }
        log.info("模型原始定义（拼装）：{}", JSON.toJSONString(modelObj));
        ModelInformation modelInformation = JSON.parseObject(modelObj.getJSONObject("base").toJSONString(), ModelInformation.class);
        if (checkLoopRelation(modelInformation.getCode())) {
            log.warn("存在循环关系依赖！code:" + modelInformation.getCode());
            return null;
        }

        // 写原始定义到文件
        FileUtil.writeUtf8String(modelObj.toJSONString(), packRootDir + "/" + modelInformation.getCode() + MODEL_EXTENSION);
        // 孪生体模型依赖关系写入文件
        List<RelationNode> relationNodeList = relationClient.detailRefers(ModelType.valueOf(modelInformation.getModelType()), modelInformation.getCode());
        if (CollectionUtil.isEmpty(relationNodeList)) {
            return null;
        }
//        // 排除父孪生体
//        for (RelationNode node : relationNodeList) {
//            if (RelationshipType.GENERALIZATION.equals(node.getRelationshipType())) {
//                relationNodeList.remove(node);
//                break;
//            }
//        }
//        // 排除自己
//        for (RelationNode node : relationNodeList) {
//            if (node.getId().equals(id)) {
//                relationNodeList.remove(node);
//                break;
//            }
//        }
        if (!isRelation) {
            List<ModelProperty> modelPropertyList = JSON.parseArray(JSON.toJSONString(modelObj.get("properties")), ModelProperty.class);
            relationNodeList = retainPersonal(relationNodeList, modelPropertyList);
        }

        FileUtil.writeUtf8String(JSON.toJSONString(relationNodeList, JSONWriter.Feature.WriteEnumUsingToString), packRootDir + "/" + RELATION_PREFIX + modelInformation.getCode() + MODEL_EXTENSION);
        // 排除父孪生体
        for (RelationNode node : relationNodeList) {
            if (RelationshipType.GENERALIZATION.equals(node.getRelationshipType())) {
                relationNodeList.remove(node);
                break;
            }
        }
        return relationNodeList;
    }

    private void aspectExport(String id) {
        JSONObject modelObj = aspectModelInformationService.definitionGenOriginal(id);
        if (modelObj != null) {
            log.info("数字模型原始定义（拼装）：{}", JSON.toJSONString(modelObj));
            AspectModelInformation modelInformation = JSON.parseObject(modelObj.getJSONObject("base").toJSONString(), AspectModelInformation.class);
            // 写原始定义到文件
            FileUtil.writeUtf8String(modelObj.toJSONString(), packRootDir + "/" + modelInformation.getCode() + MODEL_EXTENSION);
        }
        JSONObject schemaModelObj = schemaModelInformationService.definitionGenOriginal(id);
        if (schemaModelObj != null) {
            log.info("数据模型原始定义（拼装）：{}", JSON.toJSONString(schemaModelObj));
            SchemaModelInformation modelInformation = JSON.parseObject(schemaModelObj.getJSONObject("base").toJSONString(), SchemaModelInformation.class);
            // 写原始定义到文件
            FileUtil.writeUtf8String(schemaModelObj.toJSONString(), packRootDir + "/" + modelInformation.getCode() + MODEL_EXTENSION);
        }
        JSONObject tableModelObj = tableModelInformationService.definitionGenOriginal(id);
        if (tableModelObj != null) {
            log.info("数据表模型原始定义（拼装）：{}", JSON.toJSONString(tableModelObj));
            TableModelInformation modelInformation = JSON.parseObject(tableModelObj.getJSONObject("base").toJSONString(), TableModelInformation.class);
            // 写原始定义到文件
            FileUtil.writeUtf8String(tableModelObj.toJSONString(), packRootDir + "/" + modelInformation.getCode() + MODEL_EXTENSION);
        }
    }
}
