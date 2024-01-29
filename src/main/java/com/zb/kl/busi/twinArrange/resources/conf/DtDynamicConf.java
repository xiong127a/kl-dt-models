//package com.zb.kl.busi.twinArrange.resources.conf;
//
//
//import com.zb.kl.busi.twinArrange.resources.conf.dynamicconf.bean.DynamicConf;
//import com.zb.kl.busi.twinArrange.resources.conf.dynamicconf.dao.DynamicConfDao;
//import org.apache.xmlbeans.ThreadLocalUtil;
//
//public class DtDynamicConf {
//  private DynamicConfDao dynamicConfDao;
//
////  public void initContext(DtPlatformConf conf, Sql2o sql2o) {
////    this.dynamicConfDao = new DynamicConfDao(sql2o);
////  }
////
////  private ProjectContext getCurrentProject() {
////    ProjectContext pj = ThreadLocalUtil.getProjectContext();
////    assert (pj != null);
////
////    return pj;
////  }
//
//  public String getStringConf(String key, String defaultValue) {
//    DynamicConf conf = dynamicConfDao.getDynamicConfInternal(getCurrentProject(), key);
//    if (conf == null || conf.getValue() == null) {
//      return defaultValue;
//    }
//
//    return conf.getValue();
//  }
//
//  public Boolean getBoolConf(String key, Boolean defaultValue) {
//    DynamicConf conf = dynamicConfDao.getDynamicConfInternal(getCurrentProject(), key);
//    if (conf == null || conf.getValue() == null) {
//      return defaultValue;
//    }
//
//    return Boolean.valueOf(conf.getValue());
//  }
//
//  public Long getBoolConf(String key, Long defaultValue) {
//    DynamicConf conf = dynamicConfDao.getDynamicConfInternal(getCurrentProject(), key);
//    if (conf == null || conf.getValue() == null) {
//      return defaultValue;
//    }
//
//    return Long.valueOf(conf.getValue());
//  }
//
//  public Integer getIntegerConf(String key, Integer defaultValue) {
//    DynamicConf conf = dynamicConfDao.getDynamicConfInternal(getCurrentProject(), key);
//    if (conf == null || conf.getValue() == null) {
//      return defaultValue;
//    }
//
//    return Integer.valueOf(conf.getValue());
//  }
//
//  public void setStringConf(String key, String value) {
//    dynamicConfDao.setDynamicConfInternal(getCurrentProject(), key, value == null ? "" : value);
//  }
//
//  public void setBoolConf(String key, Boolean value) {
//    dynamicConfDao.setDynamicConfInternal(getCurrentProject(), key, value == null ? "false" : String.valueOf(value));
//  }
//
//  public void setLongConf(String key, Long value) {
//    dynamicConfDao.setDynamicConfInternal(getCurrentProject(), key, value == null ? "0" : String.valueOf(value));
//  }
//
//  public void setIntegerConf(String key, Integer value) {
//    dynamicConfDao.setDynamicConfInternal(getCurrentProject(), key, value == null ? "0" : String.valueOf(value));
//  }
//
//  public void removeDynamicConf(String key) {
//    dynamicConfDao.removeDynamicConf(getCurrentProject(), key);
//  }
//}
