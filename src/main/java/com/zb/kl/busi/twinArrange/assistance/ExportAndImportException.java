package com.zb.kl.busi.twinArrange.assistance;



/**
 *
 *
 * @author demo2
 * @since 2019-12-19
 */
public class ExportAndImportException extends Exception {

  private int code;

  private Object data;

  public ExportAndImportException(int code, Object data, String message) {
    super(message);

    this.code = code;
    this.data = data;
  }

  public int getCode() {
    return code;
  }

  public Object getData() {
    return data;
  }
}
