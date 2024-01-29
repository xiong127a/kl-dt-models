package com.zb.kl.busi.twinArrange.resources.aicinternal;

public class AIClient {
  private String aicUrl;

  public AIClient(String aicUrl) {
    this.aicUrl = aicUrl;
  }

  public String getAicUrl() {
    return this.aicUrl;
  }

  public AIPredictCmd aiPredictCmd() {
    return new AIPredictCmd(this);
  }
}
