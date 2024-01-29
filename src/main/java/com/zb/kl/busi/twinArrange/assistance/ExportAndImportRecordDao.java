//package com.zb.kl.busi.twinArrange.assistance;
//
//import org.sql2o.Connection;
//import org.sql2o.Sql2o;
//
//import java.util.List;
//
//
///**
// *
// *
// * @author demo2
// * @since 2019-12-21
// */
//public class ExportAndImportRecordDao {
//
//  private static final String SAVE_STATMENT = "insert into dt_exim_record(fileName, export, serverVer, fileId, tenantId, projectId, userId) VALUES (:fileName, :export, :serverVer, :fileId, :tenantId, :projectId, :userId)";
//
//  private static final String QUERY_ALL_STATMENT= "select * from dt_exim_record where tenantId = :tenantId and projectId = :projectId";
//
//  private static final String QUERY_STATMENT= "select * from dt_exim_record where id = :recordId and tenantId = :tenantId and projectId = :projectId";
//
//  private Sql2o sql2o;
//
//  public ExportAndImportRecordDao(Sql2o sql2o) {
//    this.sql2o = sql2o;
//  }
//
//  public void save(ExportAndImportRecord record) {
//    try (Connection conn = sql2o.beginTransaction()) {
//
//      conn.createQuery(SAVE_STATMENT)
//        .addParameter("fileName", record.getFileName())
//        .addParameter("export", record.isExport())
//        .addParameter("serverVer", record.getServerVer())
//        .addParameter("fileId", record.getFileId())
//        .addParameter("tenantId", record.getTenantId())
//        .addParameter("projectId", record.getProjectId())
//        .addParameter("userId", record.getUserId())
//        .executeUpdate();
//
//      conn.commit();
//    }
//  }
//
//  public List<ExportAndImportRecord> queryAll(long tenantId, long projectId) {
//
//    try (Connection conn = sql2o.open()) {
//
//      return conn.createQuery(QUERY_ALL_STATMENT)
//        .addParameter("tenantId", tenantId)
//        .addParameter("projectId", projectId)
//        .executeAndFetch(ExportAndImportRecord.class);
//    }
//  }
//
//  public ExportAndImportRecord query(long tenantId, long projectId, long recordId) {
//
//    try (Connection conn = sql2o.open()) {
//
//      return conn.createQuery(QUERY_STATMENT)
//        .addParameter("tenantId", tenantId)
//        .addParameter("projectId", projectId)
//        .addParameter("recordId", recordId)
//        .executeAndFetchFirst(ExportAndImportRecord.class);
//    }
//  }
//
//}
