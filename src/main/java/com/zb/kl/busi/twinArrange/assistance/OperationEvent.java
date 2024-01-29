//package com.zb.kl.busi.twinArrange.assistance;
//
//import com.alibaba.fastjson.JSONObject;
//import lombok.Data;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Data
//public class OperationEvent {
//  // for entity add/remove/update operation
//  private static final String ENTITY_TYPE = "entityType";
//  private static final String ENTITY_NAME = "entityName";
//
//  // for entity import
//  private static final String FILE_MD5 = "fileMD5";
//
//  // for extension add/remove operation
//  private static final String EXTENSION_NAME = "extensionName";
//
//  private Long timestamp;
//  private Long tenantId;
//  private Long projectId;
//  private OperationType operation;
//  private String sourceNodeId;
//
//  private Map<String, Object> extra = new HashMap<>();
//
//  public String serialize() {
//    return JSONObject.toJSONString(this);
//  }
//
//  public static OperationEvent deserialize(String message) throws Exception {
//    OperationEvent messageObject = JSONObject.parseObject(message, OperationEvent.class);
//    validateEvent(message, messageObject);
//
//    return messageObject;
//  }
//
//  private static void validateEvent(String messageString, OperationEvent messageObject) throws Exception {
//    switch (messageObject.operation) {
//      case ENTITY_ADD:
//      case ENTITY_REMOVE:
//      case ENTITY_UPDATE:
//        validateEntityAction(messageString, messageObject);
//        break;
//      case ENTITY_IMPORT:
//        validateEntityImportAction(messageString, messageObject);
//        break;
//      case EXTENSION_LOAD:
//      case EXTENSION_UNLOAD:
//        validateExtensionAction(messageString, messageObject);
//        break;
//      case PROJECT_ADD:
//      case PROJECT_REMOVE:
//      case PROJECT_DISABLE:
//      case PROJECT_START:
//      case PROJECT_STOP:
//        validateProjectAction(messageString, messageObject);
//      default:
//    }
//  }
//
//  private static void validateEntityAction(String messageString, OperationEvent messageObject) throws Exception {
//    validateProjectAction(messageString, messageObject);
//
//    if (messageObject.getEntityType() == null || messageObject.getEntityName() == null) {
//      throw new Exception("Cannot get entity type or name from message: " + messageString);
//    }
//  }
//
//  private static void validateEntityImportAction(String messageString, OperationEvent messageObject) throws Exception {
//    validateProjectAction(messageString, messageObject);
//
//    if (messageObject.getFileMd5() == null) {
//      throw new Exception("Cannot get file md5 from message: " + messageString);
//    }
//  }
//
//  private static void validateExtensionAction(String messageString, OperationEvent messageObject) throws Exception {
//    validateProjectAction(messageString, messageObject);
//
//    if (messageObject.getExtensionName() == null) {
//      throw new Exception("Cannot get extension name from message: " + messageString);
//    }
//  }
//
//  private static void validateProjectAction(String messageString, OperationEvent messageObject) throws Exception {
//    if (messageObject.getTenantId() == null || messageObject.getProjectId() == null) {
//      throw new Exception("Cannot get tenantId or projectId from message: " + messageString);
//    }
//  }
//
//  private Object getExtraInfo(String name) {
//    return extra.get(name);
//  }
//
//  private String getStringExtraInfo(String name) {
//    return (String) extra.get(name);
//  }
//
//  private void addExtraInfo(String name, Object value) {
//    extra.put(name, value);
//  }
//
//  public static OperationEvent createEntityOperation(long timestamp, OperationType operation, String entityType, String entityName) {
//    OperationEvent message = createGenericOperation(timestamp, operation);
//    message.addExtraInfo(ENTITY_TYPE, entityType);
//    message.addExtraInfo(ENTITY_NAME, entityName);
//
//    return message;
//  }
//
//  public static OperationEvent createEntityImportOperation(long timestamp, OperationType operation, String md5) {
//    OperationEvent message = createGenericOperation(timestamp, operation);
//    message.addExtraInfo(FILE_MD5, md5);
//
//    return message;
//  }
//
//  public static OperationEvent createExtensionOperation(long timestamp, OperationType operation, String extensionName) {
//    OperationEvent message = createGenericOperation(timestamp, operation);
//    message.addExtraInfo(EXTENSION_NAME, extensionName);
//
//    return message;
//  }
//
//  public static OperationEvent createProjectOperation(long timestamp, OperationType operation) {
//    OperationEvent message = createGenericOperation(timestamp, operation);
////    message.setProjectInfo(projectContext);
//
//    return message;
//  }
//
//  public static OperationEvent createGenericOperation(long timestamp, OperationType operation) {
//    OperationEvent message = new OperationEvent();
//    message.timestamp = timestamp;
//    message.operation = operation;
//
//    return message;
//  }
//
////  public void setProjectInfo(ProjectContext projectContext) {
////    this.setTenantId(projectContext.getTenantId());
////    this.setProjectId(projectContext.getProjectId());
////  }
//
//  public String getEntityType() {
//    return getStringExtraInfo(ENTITY_TYPE);
//  }
//
//  public String getEntityName() {
//    return getStringExtraInfo(ENTITY_NAME);
//  }
//
//  public String getExtensionName() {
//    return getStringExtraInfo(EXTENSION_NAME);
//  }
//
//  public String getFileMd5() {
//    return getStringExtraInfo(FILE_MD5);
//  }
//}
