package com.zb.kl.busi.twinArrange.resources;

import com.zb.kl.busi.twinArrange.resources.aicinternal.AIClient;
import com.zb.kl.busi.twinArrange.resources.aicinternal.AIPredictCmd;
import com.zb.kl.busi.twinArrange.resources.aicinternal.AIPredictRsp;
import com.zb.kl.busi.twinArrange.resources.conf.DtPlatformConf;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtcommons.skeleton.Resource;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

public class AIServices extends Resource {
  private static final Logger LOG = LoggerFactory.getLogger(AIServices.class);

  private static DtPlatformConf conf;
  private static String aidUrl;

  public static void setConf(DtPlatformConf conf) {
    AIServices.conf = conf;
    AIServices.aidUrl = conf.getVar(DtPlatformConf.ConfVars.AIC_SERVER_URL);
  }

  /*
  @KLServiceDefinition(name = "getModelList", description = "Get the list of things")
  @KLServiceResult(name = "result", description = "List of models", dataType = "JSON")
  public JSON getModelList(@KLServiceParameter(name = "namePattern", description = "The regex name pattern", dataType = "STRING") final String namePattern,
                           @KLServiceParameter(name = "maxItems", description = "Maximum items and -1 for all", dataType = "INT", extraInfos = {"defaultValue:500"}) final Integer maxItems
  ) throws Exception {
    Pattern np = null;
    if (StringUtilities.isNonEmpty(namePattern)) {
      np = Pattern.compile(namePattern);
    }

    int tempCount = 500;
    if (maxItems != null) {
      if (maxItems < 0) {
        tempCount = Integer.MAX_VALUE;
      } else {
        tempCount = maxItems;
      }
    }

    JSONObject jsonObject;

    return null;
  } */

  @KLServiceDefinition(name = "predict", description = "Execute the AI API")
  @KLServiceResult(name = "result", description = "List of models", dataType = "STRING")
  public String predict(@KLServiceParameter(name = "modelName", description = "The model name", dataType = "STRING", extraInfos = {"isRequired:true"}) final String modelName,
                      @KLServiceParameter(name = "modelVersion", description = "The model version", dataType = "STRING", extraInfos = {"isRequired:true"}) final String modelVersion,
                      @KLServiceParameter(name = "args", description = "Arguments of predict API", dataType = "JSON", extraInfos = {"isRequired:true"}) final JSONObject args,
                      @KLServiceParameter(name = "timeout", description = "Time out(ms)", dataType = "LONG", extraInfos = {"defaultValue:5000"}) final Long timeout,
                      @KLServiceParameter(name = "async", description = "Asynchronous access", dataType = "BOOLEAN", extraInfos = {"defaultValue:false"}) final Boolean async,
                      @KLServiceParameter(name = "callback", description = "Callback for asynchronous access", dataType = "STRING") final String callback)
      throws Exception {
    AIClient aiClient = new AIClient(aidUrl);
    AIPredictCmd cmd = aiClient.aiPredictCmd();
    cmd.withModelName(modelName).withModelVersion(modelVersion).withTimeout(timeout)
        .withAsync(async).withCallback(callback);

    if (args != null) {
      Set<String> names = args.keySet();
      for (String name: names) {
        cmd.withArg(name, args.get(name));
      }
    }

    try {
      AIPredictRsp rsp = cmd.exec();
      if (rsp == null || rsp.getData() == null) {
        LOG.error("Predict result is null. {}", cmd.toString());
        return null;
      }

      LOG.debug(rsp.getData().toString());

      return rsp.getData().toString();
    } catch (Exception e) {
      LOG.error("Predict error. {}", cmd.toString(), e);
      return null;
    }
  }
}
