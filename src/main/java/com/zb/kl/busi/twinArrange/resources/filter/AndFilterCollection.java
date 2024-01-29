package com.zb.kl.busi.twinArrange.resources.filter;

import org.json.JSONException;
import org.json.JSONObject;

public final class AndFilterCollection extends FilterCollection{

  @Override
  public JSONObject toJSON() throws JSONException {
    JSONObject jsonObject = new JSONObject();
    return jsonObject.put("type", "AND");
  }
}

