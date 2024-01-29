package com.zb.kl.busi.twinArrange.resources.aicinternal;

public interface IAICmd<R> {
  R exec() throws Exception;
}
