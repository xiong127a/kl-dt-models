//package com.zb.kl.busi.twinArrange.resources;
//
//import com.google.common.collect.Lists;
//import com.zb.kl.busi.digital_thread.entity.BaseEntity;
//import com.zb.kl.busi.twinArrange.functions.StringUtilities;
//import com.zb.kl.kldtcommons.common.RESTAPIConstants;
//import com.zb.kl.kldtcommons.common.utils.DataSetInstanceFactory;
//import com.zb.kl.kldtcommons.common.utils.EntityUtilities;
//import com.zb.kl.kldtcommons.metadata.annotations.KLServiceDefinition;
//import com.zb.kl.kldtcommons.metadata.annotations.KLServiceParameter;
//import com.zb.kl.kldtcommons.metadata.annotations.KLServiceResult;
//import com.zb.kl.kldtcommons.skeleton.Resource;
//import com.zb.kl.kldtcommons.types.DataSet;
//import com.zb.kl.kldtcommons.types.basictypes.BasicString;
//import com.zb.kl.kldtcommons.types.collections.KVCollection;
//import org.apache.commons.lang3.StringUtils;
//import org.json.JSONObject;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.concurrent.ConcurrentMap;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//public class EntityServices extends Resource {
//  private static final Logger LOG = LoggerFactory.getLogger(EntityServices.class);
////  private static final Gson GSON = new Gson();
//
//  @KLServiceDefinition(name = "getThingList", description = "Get the list of things")
//  @KLServiceResult(name = "result", description = "List of things", dataType = "DATASET")
//  public DataSet getThingList(@KLServiceParameter(name = "templateName", description = "The template name", dataType = "STRING") final String templateName,
//                              @KLServiceParameter(name = "namePattern", description = "The regex name pattern", dataType = "STRING") final String namePattern,
//                              @KLServiceParameter(name = "maxItems", description = "Maximum items and -1 for all", dataType = "INT", extraInfos = {"defaultValue:500"}) final Integer maxItems
//  ) throws Exception {
//    Pattern np = null;
//    if (StringUtilities.isNonEmpty(namePattern)) {
//      np = Pattern.compile(namePattern);
//    }
//
//    boolean checkTemplateName = StringUtilities.isNonEmpty(templateName);
//
//    int tempCount = 500;
//    if (maxItems != null) {
//      if (maxItems < 0) {
//        tempCount = Integer.MAX_VALUE;
//      } else {
//        tempCount = maxItems;
//      }
//    }
//
//    final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.SHAPE_ENTITY_LIST);
//
//    ConcurrentMap<String, BaseEntity> things = ThingManager.getInstance().getEntityCollection();
//    for (BaseEntity entity : things.values()) {
//      if (tempCount < 1) {
//        break;
//      }
//
//      Thing thing = (Thing) entity;
//      if (checkTemplateName) {
//        if (!templateName.equals(thing.getTemplateName())) {
//          continue;
//        }
//      }
//
//      if (np != null) {
//        Matcher matcher = np.matcher(thing.getName());
//        if (!matcher.matches()) {
//          continue;
//        }
//      }
//
//      final KVCollection row = new KVCollection();
//      row.put("name", new BasicString(thing.getName()));
//      row.put("description", new BasicString(thing.getDescription()));
//      row.put("baseTemplate", new BasicString(thing.getTemplateName()));
//
//      dataSet.addRow(row);
//
//      tempCount--;
//    }
//
//    return dataSet;
//  }
//
//
//  @KLServiceDefinition(name = "createThing", description = "Create thing")
//  @KLServiceResult(name = "result", description = "Create thing", dataType = "BOOLEAN")
//  public boolean createThing(@KLServiceParameter(name = "thingName", description = "The Thing name", dataType = "STRING") final String thingName,
//                              @KLServiceParameter(name = "baseTemplate", description = "The Thing inheritance Templage", dataType = "STRING") final String baseTemplate,
//                              @KLServiceParameter(name = "description", description = "The Thing description", dataType = "STRING") final String description) throws Exception {
//    if (StringUtilities.isBlank(thingName)) {
//      LOG.error("Thing name can not be null !");
//      throw new InvalidRequestException("Thing name cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    if (StringUtils.isNoneBlank(thingName)) {
//      try {
//        EntityUtilities.validateEntityName(thingName);
//      } catch (InvalidRequestException e) {
//        throw new InvalidRequestException(e.getMessage(), RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//    }
//
//    if (StringUtilities.isBlank(baseTemplate)) {
//      LOG.error("BaseTemplate can not be null !");
//      throw new InvalidRequestException("BaseTemplate cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    InputDefinition input = new InputDefinition();
//    input.setName(thingName);
//    input.setDtTemplate(baseTemplate);
//    input.setDescription(description);
//    input.setEntityType(EntityType.Thing);
//    OutputDefinition output = new OutputDefinition();
//    input.setOutput(output);
//
//    try {
//      MergerEntities.CreateEntityFromAPI(input, output);
//      DtPlatformContext.getDefinitionService().saveThing(input, output);
//    } catch (Exception e) {
//      LOG.error("Create Thing by Api Exception : Thing [" + thingName + "],Template[" + baseTemplate + "],Desc[" + description + "]", e);
//      return false;
//    }
//    return true;
//  }
//
//  @KLServiceDefinition(name = "addProperty", description = "add Property for target Thing")
//  @KLServiceResult(name = "result", description = "List of things", dataType = "BOOLEAN")
//  public boolean addProperty(@KLServiceParameter(name = "thingName", description = "The Thing name", dataType = "STRING") final String thingName,
//                              @KLServiceParameter(name = "propertyName", description = "The Property Name", dataType = "STRING") final String propertyName,
//                              @KLServiceParameter(name = "description", description = "The Property description", dataType = "STRING") final String description,
//                              @KLServiceParameter(name = "dataType", description = "The Property dataType", dataType = "STRING") final String dataType,
//                              @KLServiceParameter(name = "logged", description = "The Property logged", dataType = "STRING") final String logged,
//                              @KLServiceParameter(name = "logpoliy", description = "The Property logpoliy", dataType = "STRING") final String logpoliy,
//                              //@KLServiceParameter(name = "persistent", description = "The Property persistent", dataType = "STRING") final String persistent,
//                              @KLServiceParameter(name = "readOnly", description = "The Property readOnly", dataType = "STRING") final String readOnly,
//                              @KLServiceParameter(name = "unit", description = "The Property readOnly", dataType = "STRING") final String unit,
//                              @KLServiceParameter(name = "defaultValue", description = "The Property defaultValue", dataType = "STRING") final String defaultValue,
//                              @KLServiceParameter(name = "propertyTemplate", description = "The Property propertyTemplate", dataType = "STRING") final String propertyTemplate,
//                              @KLServiceParameter(name = "dataPointBind", description = "The DataPoint Bind", dataType = "JSON") final JSONObject dataPointBind
//  ) throws Exception {
//    if (StringUtilities.isBlank(thingName)) {
//      LOG.error("Thing name can not be null !");
//      throw new InvalidRequestException("Thing name cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    if (StringUtils.isNoneBlank(thingName)) {
//      try {
//        EntityUtilities.validateEntityName(thingName);
//      } catch (InvalidRequestException e) {
//        throw new InvalidRequestException(e.getMessage(), RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//    }
//
//    //校验thing是否存在
//    Thing thing = ThingManager.getInstance().getEntity(thingName);
//    if (null == thing) {
//      LOG.error("Thing [{}] no instantiation!", thingName);
//      throw new InvalidRequestException(String.format("Thing [%s] no instantiation!", thingName),  RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//    //根据名字和类型 项目变好取json 对象
//    DtModelIndexDocument dtModelIndexDocument = DtPlatformContext.getDefinitionService().queryDefinitonModelByThingName(thingName);
//    if (null == dtModelIndexDocument || StringUtilities.isBlank(dtModelIndexDocument.getDefinition())) {
//      LOG.error("Thing [{}] Undefined", thingName);
//      throw new InvalidRequestException(String.format("Thing [%s] Undefined!", thingName),  RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//
//
//    if (StringUtilities.isBlank(propertyName)) {
//      LOG.error("PropertyName can not be null !");
//      throw new InvalidRequestException("PropertyName cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//
//    if (StringUtils.isNoneBlank(propertyName)) {
//      try {
//        EntityUtilities.validateMemberName(propertyName);
//      } catch (InvalidRequestException e) {
//        throw new InvalidRequestException(e.getMessage(), RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//    }
//
//    ThingDTO thingDTO = GSON.fromJson(dtModelIndexDocument.getDefinition(), ThingDTO.class);
//    InputDefinition input = new InputDefinition();
//
//    //List<PropertyDocument> tdProperties =  thingDTO.getProperties();
//    //List<PropertyDocument> sameProperties  = tdProperties.stream().filter(property -> (property.getName().equals(propertyName))).collect(Collectors.toList());
//    PropertyDefinition propertyDefinition = thing.getFamilyPropertyDefinition(propertyName);
//    if (null != propertyDefinition) {
//      LOG.error("TThere are arguments with the same name！Input PropertyName : [{}] -> Exist PropertyName :[{}] ", propertyName, propertyDefinition.getName());
//      throw new InvalidRequestException(String.format("There are arguments with the same name！Input PropertyName : [%s] Exist PropertyName :[%s] ", propertyName, propertyDefinition.getName()), RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    if (StringUtilities.isBlank(dataType)) {
//      LOG.error("dataType can not be null !");
//      throw new InvalidRequestException("dataType cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    try {
//      input.setDataType(DataType.valueOf(dataType));
//    } catch (Exception e) {
//      throw new InvalidRequestException("DataType error", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    //属性状态
//    if (StringUtilities.isBlank(logged)) {
//      LOG.error("Logged can not be null !");
//      throw new InvalidRequestException("Logged cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    try {
//      input.setLogged(Boolean.valueOf(logged));
//    } catch (Exception e) {
//      throw new InvalidRequestException("Logged type conversion error", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//
//    if (StringUtilities.isBlank(logpoliy)) {
//      LOG.error("Logpoliy can not be null !");
//      throw new InvalidRequestException("Logpoliy cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//
//    if (input.isLogged()) {
//      if (logpoliy.equals(PropertyValueLogPolicy.NEVER.name())) {
//        throw new InvalidRequestException("Logged is true,  logpoliy must be [ALWAYS] or [VALUE]", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//
//    } else if (!input.isLogged()) {
//      if (!logpoliy.equals(PropertyValueLogPolicy.NEVER.name())) {
//        throw new InvalidRequestException("Logged is false, logpoliy must be [NEVER] ", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//    }
//
//    try {
//      //  默认值 ：always or value
//      input.setLogpoliy(PropertyValueLogPolicy.valueOf(logpoliy));
//    } catch (Exception e) {
//      throw new InvalidRequestException("Logpoliy value:[" + logpoliy + "] paseing  error ! [ALWAYS, VALUE, NEVER]", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    input.setPersistent(true);
//
//    if (StringUtilities.isBlank(readOnly)) {
//      LOG.error("ReadOnly can not be null !");
//      throw new InvalidRequestException("ReadOnly cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    try {
//      input.setReadOnly(Boolean.valueOf(readOnly));
//    } catch (Exception e) {
//      throw new InvalidRequestException("Logged type conversion error", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//
//    if (null != dataPointBind) {
//      try {
//       // DataPoint dataPoint = GSON.fromJson(dataPointBind, DataPoint.class);
//        DataPoint dataPoint = GSON.fromJson(dataPointBind.toString(), DataPoint.class);
//        if (dataPoint != null) {
//          if (StringUtilities.isBlank(dataPoint.getName())) {
//            LOG.error("Name can not be null !");
//            throw new InvalidRequestException("Name cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//          }
//
//          if (StringUtilities.isBlank(dataPoint.getDataPointType())) {
//            LOG.error("DataPointType can not be null !");
//            throw new InvalidRequestException("DataPointType cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//          }
//
//          if (StringUtilities.isBlank(dataPoint.getDataPointId())) {
//            LOG.error("DataPointId can not be null !");
//            throw new InvalidRequestException("DataPointId cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//          }
//
//          if (StringUtilities.isBlank(dataPoint.getDataPointAddress())) {
//            LOG.error("DataPointAddress can not be null !");
//            throw new InvalidRequestException("DataPointAddress cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//          }
//          input.getDataPoints().add(dataPoint);
//          input.setName(propertyName);
//        }
//      } catch (Exception e) {
//        throw new InvalidRequestException(
//            "DpBinding Json parsing error ! The sample:[\"dataPoints\":[{\"name\":\"Abc\",\"dataPointType\":\"STRING\",\"dataPointId\":\"713337896119177216\",\"dataPointAddress\":\"/联调环境/id_abc_001\",\"dataPointReadOnly\":true}]]",
//            RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//    }
//
//
//    input.setEntityName(thingName);
//    input.setEntityType(EntityType.Thing);
//    input.setPropertyName(propertyName);
//    input.setDescription(description);
//    input.setUnit(StringUtilities.isNullOrEmpty(unit) ? "" : unit);
//    input.setDefaultValue(StringUtilities.isNullOrEmpty(defaultValue) ? "" : defaultValue);
//    input.setPropertyTemplate(StringUtilities.isNullOrEmpty(propertyTemplate) ? "" : propertyTemplate);
//    OutputDefinition output = new OutputDefinition();
//    output.setBaseDocument(thingDTO);
//    input.setOutput(output);
//
//    try {
//      MergerEntities.addPropertyFromAPI(input, output);
//      MergerEntities.addDataPointBindingFromAPI(input, output);
//      DtPlatformContext.getDefinitionService().updateThing(input, output);
//    } catch (Exception e) {
//      LOG.error(String.format("Add Property by Api Exception : thingName [%s], propertyName [%s], description [%s], dataType [%s], logged [%s], logpoliy [%s], persistent [%s], readOnly [%s], unit [%s], defaultValue [%s]", thingName, propertyName, description, dataType, logged, logpoliy, true, readOnly, unit, defaultValue), e);
//      return false;
//    }
//    return true;
//  }
//
//
//  @KLServiceDefinition(name = "dataPointBind", description = "DataPointBind for target Property")
//  @KLServiceResult(name = "result", description = "List of things", dataType = "BOOLEAN")
//  public boolean dataPointBind(@KLServiceParameter(name = "thingName", description = "The Thing name", dataType = "STRING") final String thingName,
//                             @KLServiceParameter(name = "dataPointBind", description = "The DataPoint Bind", dataType = "STRING") final String dataPointBind
//  ) throws Exception {
//
//    if (StringUtilities.isBlank(thingName)) {
//      LOG.error("Thing name can not be null !");
//      throw new InvalidRequestException("Thing name cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//    if (StringUtils.isNotBlank(thingName)) {
//      try {
//        EntityUtilities.validateEntityName(thingName);
//      } catch (InvalidRequestException e) {
//        throw new InvalidRequestException(e.getMessage(), RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//    }
//    //校验thing是否存在
//    Thing thing = ThingManager.getInstance().getEntity(thingName);
//    if (null == thing) {
//      LOG.error("Thing [{}] no instantiation!", thingName);
//      throw new InvalidRequestException(String.format("Thing [%s] no instantiation!", thingName),  RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    if (null == dataPointBind) {
//      throw new InvalidRequestException(
//          "DpBinding not null ! Json sample:[{\"name\":\"tp1_th2_int1\",\"propertyName\":\"int2\",\"dataPointType\":\"INT\",\"dataPointId\":\"718119183543570438\",\"dataPointAddress\":\"/开发联调环境/mxj1/Simulator_test1/tp1_th2_int1\"}]]",
//          RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//    List<DataPoint> dataPoints;
//    try {
//      dataPoints = GSON.fromJson(dataPointBind, new TypeToken<List<DataPoint>>() { }.getType());
//    } catch (JsonSyntaxException e) {
//      throw new InvalidRequestException(
//          "DpBinding Json parsing error ! The sample:[{\"name\":\"tp1_th2_int1\",\"propertyName\":\"int2\",\"dataPointType\":\"INT\",\"dataPointId\":\"718119183543570438\",\"dataPointAddress\":\"/开发联调环境/mxj1/Simulator_test1/tp1_th2_int1\"}]]",
//          RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    if (null == dataPoints || dataPoints.isEmpty()) {
//      throw new InvalidRequestException(
//              "Not Found dataPoints need to bind", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//
//    //根据名字和类型 项目编号取json 对象
//    DtModelIndexDocument dtModelIndexDocument = DtPlatformContext.getDefinitionService().queryDefinitonModelByThingName(thingName);
//    if (null == dtModelIndexDocument || StringUtilities.isBlank(dtModelIndexDocument.getDefinition())) {
//      LOG.error("Thing [{}] Undefined", thingName);
//      throw new InvalidRequestException(String.format("Thing [%s] Undefined!", thingName),  RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//    }
//
//    ThingDTO thingDTO = GSON.fromJson(dtModelIndexDocument.getDefinition(), ThingDTO.class);
//    InputDefinition input = new InputDefinition();
//    OutputDefinition output = new OutputDefinition();
//    output.setBaseDocument(thingDTO);
//
//    for (DataPoint dataPoint : dataPoints) {
//      if (StringUtilities.isBlank(dataPoint.getPropertyName())) {
//        LOG.error("PropertyName can not be null !");
//        throw new InvalidRequestException("PropertyName cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//
//      if (StringUtils.isNotBlank(dataPoint.getPropertyName())) {
//        try {
//          EntityUtilities.validateMemberName(dataPoint.getPropertyName());
//        } catch (InvalidRequestException e) {
//          throw new InvalidRequestException(e.getMessage(), RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//        }
//      }
//
//      PropertyDefinition propertyDefinition = thing.getFamilyPropertyDefinition(dataPoint.getPropertyName());
//      if (null == propertyDefinition) {
//        LOG.error("Property does not exist！Input PropertyName : [{}] ", dataPoint.getPropertyName());
//        throw new InvalidRequestException(String.format("Property does not exist！Input PropertyName : [%s]", dataPoint.getPropertyName()), RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//
//      //检测点位信息
//
//      if (StringUtilities.isBlank(dataPoint.getName())) {
//        LOG.error("Name can not be null !");
//        throw new InvalidRequestException("Name cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//
//      if (StringUtilities.isBlank(dataPoint.getDataPointType())) {
//        LOG.error("DataPointType can not be null !");
//        throw new InvalidRequestException("DataPointType cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//
//      if (StringUtilities.isBlank(dataPoint.getDataPointId())) {
//        LOG.error("DataPointId can not be null !");
//        throw new InvalidRequestException("DataPointId cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//
//      if (StringUtilities.isBlank(dataPoint.getDataPointAddress())) {
//        LOG.error("DataPointAddress can not be null !");
//        throw new InvalidRequestException("DataPointAddress cannot be empty or null", RESTAPIConstants.StatusCode.STATUS_NOT_ACCEPTABLE);
//      }
//      ArrayList<DataPoint> dp = Lists.newArrayList();
//      dp.add(dataPoint);
//      input.setDataPoints(dp);
//      input.setName(dataPoint.getPropertyName());
//      input.setEntityName(thingName);
//      input.setEntityType(EntityType.Thing);
//      input.setOutput(output);
//      MergerEntities.addDataPointBindingFromAPI(input, output);
//    }
//
//
//    //List<PropertyDocument> tdProperties =  thingDTO.getProperties();
//    //List<PropertyDocument> sameProperties  = tdProperties.stream().filter(property -> (property.getName().equals(propertyName))).collect(Collectors.toList());
//
//    try {
//      DtPlatformContext.getDefinitionService().updateThing(input, output);
//    } catch (Exception e) {
//      LOG.error(String.format("DataPointBind by Api Exception : thingName [%s], dataPoint [%s]", thingName, dataPointBind), e);
//      return false;
//    }
//    return true;
//  }
//
//
//
//}
