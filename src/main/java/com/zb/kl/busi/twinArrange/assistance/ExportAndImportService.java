//package com.zb.kl.busi.twinArrange.assistance;
//
//import com.zb.kl.busi.digital_thread.entity.BaseEntity;
//import org.apache.commons.codec.digest.DigestUtils;
//import org.apache.commons.io.FileUtils;
//import org.apache.xmlbeans.ThreadLocalUtil;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.yaml.snakeyaml.Yaml;
//import org.yaml.snakeyaml.constructor.Constructor;
//
//import java.io.File;
//import java.nio.ByteBuffer;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.concurrent.locks.Lock;
//import java.util.concurrent.locks.ReentrantLock;
//
///**
// *
// *
// *
// * @author demo2
// * @since 2019-12-18
// */
//public final class ExportAndImportService implements IOperationListener {
//
//  private static final Logger LOG = LoggerFactory.getLogger(ExportAndImportService.class);
//
//  private static final Lock LOCK = new ReentrantLock();
//  private static ExportAndImportService INSTANCE;
//
//  private DtPlatformContext platformContext;
//  private Yaml yaml;
//  private DtEntityManager entityManager;
//  private IDefinitionService definitionService;
//  private DistributionManager clusterManager;
//
//  private ExportAndImportService() {
//
//    Constructor constructor = YamlConstructorFactory.getExportPackageConstructor();
//    yaml = new Yaml(constructor);
//    entityManager = DtEntityManager.getInstance();
//    platformContext = ThingsBootstrap.getContext();
//    definitionService = platformContext.getDefinitionService();
//
//    clusterManager = DistributionManager.getInstance();
//    clusterManager.addEntityImportOperationListener(this);
//  }
//
//  static ExportAndImportService getInstance() {
//
//    if (null != INSTANCE) {
//      return INSTANCE;
//    }
//
//    LOCK.lock();
//    try {
//
//      if (null != INSTANCE) {
//        return INSTANCE;
//      }
//
//      INSTANCE = new ExportAndImportService();
//      return INSTANCE;
//
//    } finally {
//      LOCK.unlock();
//    }
//  }
//
//  @Override
//  public void handleMessage(OperationEvent event) throws Exception {
//
//    if (null == event) {
//      throw new IllegalArgumentException("Cluster sync entity operation event is null.");
//    }
//
//    String fileId = event.getFileMd5();
//    LOG.info("Receive [{}] operation event from[{}]: fileId[{}]", event.getOperation().name(),
//        event.getSourceNodeId(), fileId);
//
//    if (OperationType.ENTITY_IMPORT != event.getOperation()) {
//        throw new IllegalStateException("Unsupport [" + event.getOperation().name() + "] at entity import operation listener.");
//    }
//
//    AccountContext userContext = ThreadLocalUtil.getAccountContext();
//    File distFile = FileUtils.getFile(
//        platformContext.getConf().getVar(ConfVars.IMPORT_FILE_UPLOAD_REPOSITORY),
//        userContext.getTenantId() + "_" + userContext.getProjectId() + "_" + fileId);
//
//    if (!distFile.exists()) {
//      throw new IllegalStateException("Import package install file:[" + distFile.getPath() + "] not exists.");
//    }
//
//    ExportAndImportPackage packageInfo = parserImportFile(distFile);
//    importPackage(packageInfo, true);
//  }
//
//  ExportAndImportPackage generatePackage(Set<String> thingNames,
//      Set<String> templateNames, boolean needParents) throws ExportAndImportException {
//
//    Map<String, Object> result = new HashMap<String, Object>();
//
//    if ((null == thingNames || thingNames.isEmpty())
//        && (null == templateNames || templateNames.isEmpty()))
//    {
//      throw new ExportAndImportException(500001, null, "No entity to export.");
//    }
//
//    AccountContext userContext = ThreadLocalUtil.getAccountContext();
//
//    ExportAndImportPackage exportPkg = new ExportAndImportPackage();
//    //exportPkg.setUserName();
//    exportPkg.setUser(userContext.toString());
//    exportPkg.setDtVersion(DtPlatformContext.VERSION);
//
//    Map<String, ExportBeReferences> refers = new HashMap<String, ExportBeReferences>();
//
//    if (null != thingNames && !thingNames.isEmpty()) {
//
//      BaseManager thingManager = DtEntityManager.getInstance().getEntityManager(EntityType.Thing);
//      List<ThingDocument> things = new ArrayList<ThingDocument>();
//      for (String thingName : thingNames) {
//
//        BaseEntity entity = thingManager.getEntity(thingName.trim());
//        if (null == entity) {
//          throw new ExportAndImportException(500010, thingName, "Thing[" + thingName + "] not exists.");
//        }
//
//        if (EntityOriginType.FRONTEND != entity.getOrigin()) {
//
//          throw new ExportAndImportException(500011, thingName, "Thing[" + thingName + "] is [" + entity.getOrigin().name() + "] entity.");
//        }
//
//        //ThingDocument document = (ThingDocument) entity.toDocument();
//        ThingDocument document = definitionService.queryThing(userContext.getTenantId(), userContext.getProjectId(), thingName.trim());
//        document.setPropertyBindings(null);
//        things.add(document);
//
//        String baseTemplate = document.getBaseTemplate();
//        assert null != baseTemplate : "Thing's base template is null.";
//        if (null != templateNames && templateNames.contains(baseTemplate)) {
//          continue;
//        }
//
//        ExportBeReferences refer = refers.get(baseTemplate);
//        if (null == refer) {
//          refer = new ExportBeReferences(baseTemplate);
//          refers.put(baseTemplate, refer);
//        }
//
//        ExportReferenceEntity referEntity = new ExportReferenceEntity();
//        referEntity.setEntityName(document.getName());
//        referEntity.setEntityType(document.getType().name());
//
//        refer.getRefers().add(referEntity);
//      }
//
//      exportPkg.setThings(things);
//    }
//
//    if (null != templateNames && !templateNames.isEmpty()) {
//
//      BaseManager templateManager = DtEntityManager.getInstance().getEntityManager(EntityType.DTTemplate);
//      List<DTTemplateDocument> templates = new ArrayList<DTTemplateDocument>();
//      for (String templateName : templateNames) {
//
//        BaseEntity entity = templateManager.getEntity(templateName.trim());
//        if (null == entity) {
//          throw new ExportAndImportException(500012, templateName, "DTTemplate[" + templateName + "] not exists.");
//        }
//
//        if (EntityOriginType.FRONTEND != entity.getOrigin()) {
//
//          throw new ExportAndImportException(500013, templateName, "DTTemplate[" + templateName + "] is [" + entity.getOrigin().name() + "] entity.");
//        }
//
//        //DTTemplateDocument document = (DTTemplateDocument) entity.toDocument();
//        DTTemplateDocument document = definitionService.queryDTTemplate(userContext.getTenantId(), userContext.getProjectId(), templateName.trim());
//        templates.add(document);
//
//        String baseTemplate = document.getBaseTemplate();
//        assert null != baseTemplate : "Template's base template is null.";
//        if (null != templateNames && templateNames.contains(baseTemplate)) {
//          continue;
//        }
//
//        ExportBeReferences refer = refers.get(baseTemplate);
//        if (null == refer) {
//          refer = new ExportBeReferences(baseTemplate);
//          refers.put(baseTemplate, refer);
//        }
//
//        ExportReferenceEntity referEntity = new ExportReferenceEntity();
//        referEntity.setEntityName(document.getName());
//        referEntity.setEntityType(document.getType().name());
//
//        refer.getRefers().add(referEntity);
//      }
//
//      exportPkg.setTemplates(templates);
//    }
//
//    exportPkg.setReferences(new ArrayList(refers.values()));
//
//    return exportPkg;
//  }
//
//  String generateExportFile(ExportAndImportPackage exportPkg) throws Exception {
//
//    if (null == exportPkg) {
//      return null;
//    }
//
//    String dumpStr = yaml.dump(exportPkg);
//
//    String md5sum = DigestUtils.md5Hex(dumpStr);
//    exportPkg.setIdentifier(md5sum);
//
//    AccountContext userContext = ThreadLocalUtil.getAccountContext();
//
//    File downloadDir = FileUtils.getFile(platformContext.getConf().getVar(ConfVars.EXPORT_FILE_DOWNLOAD_REPOSITORY));
//    if (!downloadDir.exists()) {
//      FileUtils.forceMkdir(downloadDir);
//    }
//
//    File outFile = FileUtils.getFile(downloadDir, userContext.getTenantId() + "_" + userContext.getProjectId() + "_" + md5sum);
//    if (!outFile.exists()) {
//      byte[] body = dumpStr.getBytes("UTF-8");
//      byte[] header = md5sum.getBytes("UTF-8");
//      ByteBuffer buffer = ByteBuffer.allocate(body.length + header.length + 4);
//      buffer.putInt(header.length).put(header).put(body).flip();
//      Base64Encoder encoder = new Base64Encoder(buffer.array());
//      FileUtils.writeStringToFile(outFile, encoder.processString(), "UTF-8");
//    }
//
//    return md5sum;
//  }
//
//  ExportAndImportPackage parserImportFile(File importFile) throws Exception {
//
//    if (null == importFile || !importFile.exists() || importFile.isDirectory()) {
//      return null;
//    }
//
//    String encodeStr = FileUtils.readFileToString(importFile, "UTF-8");
//    byte[] decodeBytes = null;
//    try {
//      decodeBytes = new Base64Decoder(encodeStr).processBytes();
//    } catch (IllegalArgumentException e) {
//      throw new ExportAndImportException(500022, null, "Upload file check failed.");
//    }
//
//    ByteBuffer buffer = ByteBuffer.wrap(decodeBytes);
//    if (buffer.remaining() <= 4) {
//      throw new ExportAndImportException(500022, null, "Upload file check failed.");
//    }
//
//    int headerLen = buffer.getInt();
//    if (headerLen <= 0 || buffer.remaining() <= headerLen) {
//      throw new ExportAndImportException(500022, null, "Upload file check failed.");
//    }
//
//    byte[] headerBytes = new byte[headerLen];
//    buffer.get(headerBytes);
//    String header = new String(headerBytes, "UTF-8");
//
//    byte[] bodyBytes = new byte[buffer.remaining()];
//    buffer.get(bodyBytes);
//    String body = new String(bodyBytes, "UTF-8");
//
//    String md5sum = DigestUtils.md5Hex(body);
//    if (!header.equals(md5sum)) {
//      throw new ExportAndImportException(500022, null, "Upload file check failed.");
//    }
//
//    ExportAndImportPackage importPkg = yaml.load(body);
//    importPkg.setIdentifier(md5sum);
//    return importPkg;
//  }
//
//  void verfiyImportPackage(ExportAndImportPackage importPkg) throws Exception {
//
//    if (null == importPkg.getDtVersion() || !DtPlatformContext.VERSION.equals(importPkg.getDtVersion())) {
//      throw new ExportAndImportException(500023, null, "The server version is not suitable.");
//    }
//
//    /*AccountContext userContext = ThreadLocalUtil.getAccountContext();
//    File distFile = FileUtils.getFile(
//        platformContext.getConf().getVar(ConfVars.IMPORT_FILE_UPLOAD_REPOSITORY),
//        userContext.getTenantId() + "_" + userContext.getProjectId() + "_" + importPkg.getIdentifier());
//    if (distFile.exists()) {
//      throw new ExportAndImportException(500008, null, "This file aleardy imported.");
//    }*/
//
//
//    BaseManager templateManager = DtEntityManager.getInstance().getEntityManager(EntityType.DTTemplate);
//    List<ExportBeReferences> references = importPkg.getReferences();
//    if (null != references && !references.isEmpty()) {
//
//      for (ExportBeReferences refer : references) {
//
//        BaseEntity entity = templateManager.getEntity(refer.getTemplate());
//        if (null == entity) {
//          throw new ExportAndImportException(500024, refer, "Reference template not exists.");
//        }
//      }
//    }
//    AccountContext userContext = ThreadLocalUtil.getAccountContext();
//    List<DTTemplateDocument> templates = importPkg.getTemplates();
//    if (null != templates && !templates.isEmpty()) {
//
//      for (DTTemplateDocument template : templates) {
//
//        BaseEntity entity = templateManager.getEntity(template.getName());
//        if (null != entity) {
//          throw new ExportAndImportException(500025, template, "Import template already exists.");
//        }
//
//        template.setTenantId(userContext.getTenantId());
//        template.setProjectId(userContext.getProjectId());
//      }
//    }
//
//    List<ThingDocument> things = importPkg.getThings();
//    if (null != things && !things.isEmpty()) {
//
//      BaseManager thingManager = DtEntityManager.getInstance().getEntityManager(EntityType.Thing);
//      for (ThingDocument thing : things) {
//
//        BaseEntity entity = thingManager.getEntity(thing.getName());
//        if (null != entity) {
//
//          throw new ExportAndImportException(500026, thing, "Import thing already exists.");
//        }
//
//        thing.setTenantId(userContext.getTenantId());
//        thing.setProjectId(userContext.getProjectId());
//      }
//    }
//  }
//
//  void importPackage(ExportAndImportPackage importPkg, boolean isRemoteSync) throws Exception {
//
//    LOCK.lock();
//
//    try {
//
//      verfiyImportPackage(importPkg);
//
//      DtEntityManager.getInstance().loadImportEntity(importPkg, true);
//
//      if (!isRemoteSync) {
//        AccountContext uc = ThreadLocalUtil.getAccountContext();
//        definitionService.batchSaveDocument(uc.getTenantId(), uc.getProjectId(),
//            uc.getGroupId(), uc.getUserId(), importPkg.getAllEntities());
//      }
//    } finally {
//      LOCK.unlock();
//    }
//  }
//
//}
