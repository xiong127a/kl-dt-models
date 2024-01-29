package com.zb.kl.busi.twinArrange.resources.aicinternal;

import lombok.Data;

@Data
abstract class AbstAICmdRsp implements IAIRsp {
  private int code;
  private String msg;
  private Object data;

  abstract AbstAICmdRsp parseResponse(String response);
}
