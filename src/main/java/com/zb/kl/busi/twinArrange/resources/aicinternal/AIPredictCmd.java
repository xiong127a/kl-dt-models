package com.zb.kl.busi.twinArrange.resources.aicinternal;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class AIPredictCmd extends AbstAICmd {
  private static final Logger LOG = LoggerFactory.getLogger(AIPredictCmd.class);

  private CmdRequest cmdRequest;

  @Data
  private static class CmdRequest {
    private String model_name;
    private String model_version;
    private Long timeout;
    private Map args;
    private Boolean async;
    private String callback_url;

    public void addArg(String key, Object value) {
      if (args == null) {
        args = new HashMap<>();
      }

      args.put(key, value);
    }
  }

  public AIPredictCmd(AIClient aiClient) {
    super(aiClient);
    cmdRequest = new CmdRequest();
  }

  public AIPredictCmd withModelName(String name) {
    this.cmdRequest.setModel_name(name);
    return this;
  }

  public AIPredictCmd withModelVersion(String version) {
    this.cmdRequest.setModel_version(version);
    return this;
  }
  public AIPredictCmd withTimeout(Long ms) {
    this.cmdRequest.setTimeout(ms);
    return this;
  }

  public AIPredictCmd withArg(String name, Object value) {
    this.cmdRequest.addArg(name, value);
    return this;
  }

  public AIPredictCmd withArgs(Map args) {
    this.cmdRequest.setArgs(args);
    return this;
  }

  public AIPredictCmd withAsync(Boolean async) {
    this.cmdRequest.setAsync(async);
    return this;
  }

  public AIPredictCmd withCallback(String callback) {
    this.cmdRequest.setCallback_url(callback);
    return this;
  }

  @Override
  protected String getSubUrl() {
    return "internal/api/model/predict";
  }

  @Override
  public AIPredictRsp exec() throws Exception {
    throw new RuntimeException("执行异常");
  }
//    ProjectContext pj = ThreadLocalUtil.getProjectContext();
//    if (pj == null || pj.isSystemProject()) {
//      throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Invalid project " + pj, null);
//    }
//
//    Map<String, String> auth = new HashMap<>();
//    auth.put("tenantId", "" + pj.getTenantId());
//    auth.put("projectId", "" + pj.getProjectId());
//
//    HttpUtils.HttpResponseData data = HttpUtils.httpPostRequest(getUrl(), auth, new Gson().toJson(this.cmdRequest));
//
//    AIPredictRsp response;
//    if (data.getHttpCode() >= 200 && data.getHttpCode() < 300) {
//      response = new Gson().fromJson(data.getData(), AIPredictRsp.class);
//
//      if (response.getCode() == StatusCode.SUCCESS.getCode()) {
//        response.setData(convertToString(response.getData()));
//        return response;
//      }
//
//      throw new StatusCodeException(StatusCode.E_BAD_REQUEST, response.getMsg(), null);
//    }
//
//    throw new StatusCodeException(StatusCode.E_BAD_REQUEST,
//        String.format("Access model failed. modelName: %s; modelVersion:%s", this.cmdRequest.getModel_name(),
//        this.cmdRequest.getModel_version()), null);
//  }
//
//  private Object convertToString(Object obj) {
//    LOG.debug("obj instance: {}, value = {}", obj.getClass().getName(), obj.toString());
//
//    if (obj instanceof Map) {
//      return new Gson().toJson(obj);
//    }
//
//    return obj;
//  }
//
//  @Override
//  public String toString() {
//    return this.cmdRequest == null ? "NULL" : (new Gson().toJson(this.cmdRequest));
//  }
}
