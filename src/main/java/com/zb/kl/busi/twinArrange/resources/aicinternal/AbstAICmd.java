package com.zb.kl.busi.twinArrange.resources.aicinternal;

public abstract class AbstAICmd<R> implements IAICmd<R> {
  private AIClient aiClient;

  public AbstAICmd(AIClient client) {
    this.aiClient = client;
  }

  public void setAiClient(AIClient runtimeClient) {
    this.aiClient = runtimeClient;
  }

  public AIClient getAiClient() {
    return this.aiClient;
  }

  public String getUrl() {
    return aiClient.getAicUrl() + "/" + getSubUrl();
  }

  protected abstract String getSubUrl();
}
