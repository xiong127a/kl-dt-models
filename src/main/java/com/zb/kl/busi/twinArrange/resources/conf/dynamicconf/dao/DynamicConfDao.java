//package com.zb.kl.busi.twinArrange.resources.conf.dynamicconf.dao;
//
//import com.demo.iot.conf.dynamicconf.bean.DynamicConf;
//import com.demo.iot.context.ProjectContext;
//import com.zb.kl.busi.twinArrange.resources.conf.dynamicconf.bean.DynamicConf;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.sql2o.Connection;
//import org.sql2o.Query;
//import org.sql2o.Sql2o;
//
//public class DynamicConfDao {
//  private static final Logger LOG = LoggerFactory.getLogger(DynamicConfDao.class);
//
//  private static final String GET_PROJECT_CONF = "select `key`, value from dt_config"
//      + " where tenantId = :tenantId and projectId = :projectId and `key` = :key";
//
//  private static final String INSERT_PROJECT_CONF = "insert into dt_config (tenantId, projectId, `key`, value, updateTime)"
//      + " values(:tenantId, :projectId, :key, :value, CURRENT_TIMESTAMP)";
//
//  private static final String UPDATE_PROJECT_CONF = "update dt_config value = :value, updateTime = CURRENT_TIMESTAMP"
//      + " where tenantId = :tenantId and projectId = :project and `key` = :key";
//
//  private static final String DELETE_PROJECT_CONF = "delete from dt_config"
//      + " where tenantId = :tenantId and projectId = :projectId and `key` = :key";
//
//  private final Sql2o sql2o;
//
//  public DynamicConfDao(Sql2o sql2o) {
//    this.sql2o = sql2o;
//  }
//
//  public DynamicConf getDynamicConfInternal(ProjectContext pj, String key) {
//    try (Connection conn = sql2o.open()) {
//      Query query = conn.createQuery(GET_PROJECT_CONF);
//      query.addParameter("tenantId", pj.getTenantId())
//          .addParameter("projectId", pj.getProjectId())
//          .addParameter("key", key);
//
//      return query.executeAndFetchFirst(DynamicConf.class);
//    }
//  }
//
//  public void setDynamicConfInternal(ProjectContext pj, String key, String value) {
//    DynamicConf dynamicConf = null;
//    try {
//      dynamicConf = getDynamicConfInternal(pj, key);
//    } catch (Exception e) {
//      // do nothing
//    }
//
//    try (Connection conn = sql2o.beginTransaction()) {
//      if (dynamicConf == null) {
//        conn.createQuery(INSERT_PROJECT_CONF)
//            .addParameter("tenantId", pj.getTenantId())
//            .addParameter("projectId", pj.getProjectId())
//            .addParameter("key", key)
//            .addParameter("value", value)
//            .executeUpdate();
//      } else {
//        conn.createQuery(UPDATE_PROJECT_CONF)
//            .addParameter("tenantId", pj.getTenantId())
//            .addParameter("projectId", pj.getProjectId())
//            .addParameter("key", key)
//            .addParameter("value", value)
//            .executeUpdate();
//      }
//      conn.commit();
//    }
//  }
//
//  public void removeDynamicConf(ProjectContext pj, String key) {
//    try (Connection conn = sql2o.beginTransaction()) {
//      conn.createQuery(DELETE_PROJECT_CONF)
//          .addParameter("tenantId", pj.getTenantId())
//          .addParameter("projectId", pj.getProjectId())
//          .addParameter("key", key);
//
//      conn.commit();
//    } catch (Exception ex) {
//      LOG.error("Remove dynamic conf error. pj = {}, key = {}", pj, key);
//    }
//  }
//}
