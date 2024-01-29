package com.zb.kl.busi.twinArrange.resources.conf;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 *
 *
 * @author demo2
 * @since 2019-08-26
 */
public class DtPlatformConf {

  private static final Logger LOG = LoggerFactory.getLogger(DtPlatformConf.class);
  private static final Properties USER_SETTING_PROPS = new Properties();
  private static final Map<String, ConfVars> CONF_META = new HashMap<String, ConfVars>(); 

  public DtPlatformConf(String confDirPath) {

    String confFilePath = StringUtils.joinWith(File.separator, confDirPath, "server.properties");
    File confFile = new File(confFilePath);
    if (!confFile.exists() || confFile.isDirectory()) {
      System.out.println("Error looking for platform config file: " + confFilePath);
      System.exit(3);
    }

    InputStream in = null;
    InputStreamReader reader = null;
    try {

      in = new FileInputStream(confFile);
      reader = new InputStreamReader(in, "UTF-8");
      USER_SETTING_PROPS.load(reader);

      initAndVerify();
    } catch (IOException e) {
      LOG.error("Read configure from file[" + confFilePath + "] exception.", e);
      System.exit(4);
    } finally {

      try {
      
        if (null != reader) {
          reader.close();
        }

        if (null != in) {
          in.close();
        }
      } catch (IOException e) {
        LOG.error("Close file[" + confFilePath + "] input stream exception.", e);
        System.exit(5);
      }
    }
  }

  public String getVar(ConfVars var) {

    assert (String.class == var.valClass) : var.varName; 

    return USER_SETTING_PROPS.getProperty(var.varName, var.defStringVal);
  }

  public int getIntVar(ConfVars var) {

    assert (Integer.class == var.valClass) : var.varName; 

    String val = USER_SETTING_PROPS.getProperty(var.varName);
    if (null == val) {
      return var.defIntVal;
    }

    return Integer.valueOf(val);
  }

  public float getFloatVar(ConfVars var) {

    assert (Float.class == var.valClass) : var.varName; 

    String val = USER_SETTING_PROPS.getProperty(var.varName);
    if (null == val) {
      return var.defFloatVal;
    }

    return Float.valueOf(val);
  }
  
  public long getLongVar(ConfVars var) {

    assert (Long.class == var.valClass) : var.varName; 

    String val = USER_SETTING_PROPS.getProperty(var.varName);
    if (null == val) {
      return var.defLongVal;
    }

    return Long.valueOf(val);
  }
  
  public boolean getBoolVar(ConfVars var) {

    assert (Boolean.class == var.valClass) : var.varName; 

    String val = USER_SETTING_PROPS.getProperty(var.varName);
    if (null == val) {
      return var.defBoolVal;
    }

    return Boolean.valueOf(val);
  }

  public enum ConfVars {

    /* Model database jdbc section */
    MODEL_DB_JDBC_URL("model.db.jdbc.url", "dt", ""),
    MODEL_DB_JDBC_USER("model.db.jdbc.user", "", ""), 
    MODEL_DB_JDBC_PASSWD("model.db.jdbc.passwd", "", ""), 

    /* API http server section */
    API_HTTP_SERVER_HOST("api.http.server.host", "localhost", "The host address the api http server listen on."), 
    API_HTTP_SERVER_PORT("api.http.server.port", 80, "Port number of Spark Thrift interface"), 
    API_HTTP_SERVER_RESP_COMPRESSED("api.http.server.resp.compressed", false, "GZIP the response when the value is true."),
    API_HTTP_SERVER_REQUEST_MAX_FORM_CONTENT_SIZE("api.http.server.request.max.form.content.size", 2 * 1024 * 1024, "Http request max form content size."),
    API_HTTP_SERVER_REQUEST_MAX_FORM_KEYS("api.http.server.request.max.form.keys", 1000, "Http request max form content size."),

    /*HBase OpenTSDB Zookeeper for thing property value persistence */
//    HBASE_ZOOKEEPER_ZNODE_PARENT("hbase.zookeeper.znode.parent", "/hbase", "The parent node for HBase in Zookeeper "),
//    HBASE_ZOOKEEPER_QUORUM("hbase.zookeeper.quorum", "localhost", "The zookeeper information"),
    OPENTSDB_URL("opentsdb.url", "http://localhost:4242", "The base url of OpenTSDB"),

    OPENTSDB_CONNECT_POOL_SIZE("opentsdb.connect.pool.size", 10, "Max http connect pool size"),
    OPENTSDB_WRITER_BUFFER_NUMBER("opentsdb.writer.buffer.number", 8, "Writer buffer's number"),
    OPENTSDB_WRITER_BUFFER_MAX_CACHE_COUNT("opentsdb.writer.buffer.max.cache.count", 500, "Max cache count of buffer"),
    OPENTSDB_WRITER_BUFFER_MAX_CACHE_TIME_MS("opentsdb.writer.buffer.max.cache.time.ms", 1000, "Max cache time of buffer"),

    OPENTSDB_WRITER_POOL_CORE_SIZE("opentsdb.writer.pool.core.size", 8, "Core size of writer pool"),
    OPENTSDB_WRITER_POOL_MAX_SIZE("opentsdb.writer.pool.max.size", 256, "Max size of writer pool"),
    OPENTSDB_WRITER_POOL_KEEP_ALIVE_SECOND("opentsdb.writer.pool.keep.alive.second", 60, "Keep alive time of writer pool"),
    OPENTSDB_WRITER_POOL_QUEUE_SIZE("opentsdb.writer.pool.queue.size", 16, "Work queue size of writer pool"),

    OPENTSDB_WRITER_RETRY_COUNT("opentsdb.writer.retry.count", 3, "Retry count for tsdb writing"),
    OPENTSDB_WRITER_RETRY_INTERVAL_MS("opentsdb.writer.retry.interval.ms", 3000, "Retry interval(ms) tsdb writing"),

    // redis
    // common configuration
    REDIS_MODE("redis.mode", "standalone", "redis distribution mode, standalone or cluster"),
    REDIS_SSL("redis.ssl", false, "use ssl for redis connection"),
    REDIS_NODES("redis.nodes", "localhost:6379", "node list of redis with 'host1:port,host2:port' format"),
    REDIS_PASSWORD("redis.password", "", "password of redis"),
    REDIS_CONNECT_TIMEOUT("redis.connect.timeout", 10000, "connect timeout ms"),
    REDIS_TIMEOUT("redis.timeout", 10000, "Redis server response timeout."),
    REDIS_RETRY_ATTEMPTS("redis.retry.attempts", 5, "Error will be thrown if Redis command can't be sent to Redis server after retryAttempts."),
    REDIS_RETRY_INTERVAL("redis.retry.interval", 3000, "Defines time interval for another one attempt send Redis command if it hasn't been sent already."),

    // standalone mode configuration
    REDIS_CONNECTION_POOL_SIZE("redis.connection.pool.size", 64, "Redis connection pool size."),

    // cluster mode configuration
    REDIS_READMODE("redis.readmode", "MASTER", "Set node type used for read operation. MASTER, SLAVE, MASTERSLAVE"),
    REDIS_MASTER_CONNECTION_POOL_SIZE("redis.master.connection.pool.size", 64, "Redis 'master' server connection pool size."),
    REDIS_SLAVE_CONNECTION_POOL_SIZE("redis.slave.connection.pool.size", -1, "Redis 'slave' servers connection pool size for each slave node."),
    REDIS_FAILED_SLAVE_CHECK_INTERVAL("redis.failed.slave.check.interval", -1, "Interval for remove from internal available nodes list when failing"),
    REDIS_SCAN_INTERVAL("redis.scan.interval", -1, "Redis cluster scan interval in milliseconds"),

    REDIS_THING_PROPERTY_PREFIX("redis.thing.property.prefix", "dt_prop", "key prefix of redis for thing property in redis"),
    REDIS_THING_ALERT_PREFIX("redis.thing.alert.prefix", "dt_alert", "key prefix of redis for thing alert in redis"),
    REDIS_LOCK_PREFIX("redis.lock.prefix", "dt_lock", "lock prefix of redis"),

    // kafka
    KAFKA_BOOTSTRAP_SERVERS("kafka.bootstrap.servers", "localhost:9092", "addresses of kafka server"),
    KAFKA_AUTO_COMMIT_INTERVAL_MS("kafka.auto.commit.interval.ms", -1, "The frequency in milliseconds that the consumer offsets are auto-committed to Kafka"),
    KAFKA_MAX_POLL_RECORDS("kafka.max.poll.records", 100, "The maximum number of records returned in a single call to poll()."),
    KAFKA_MAX_POLL_INTERVAL_MS("kafka.max.poll.interval.ms", -1, "The maximum delay between invocations of poll() when using consumer group management."),
    KAFKA_FETCH_MAX_BYTES("kafka.fetch.max.bytes", -1, "The maximum number of bytes we will return for a fetch request. Must be at least 1024."),
    KAFKA_SESSION_TIMEOUT_MS("kafka.session.timeout.ms", -1, "The timeout used to detect client failures when using Kafka's group management facility."),
    KAFKA_HEARTBEAT_INTERVAL_MS("kafka.heartbeat.interval.ms", -1, "The expected time between heartbeats to the consumer coordinator when using Kafka's group management facilities."),

    KAFKA_CONSUMER_START_OFFSET("kafka.consumer.start.offset", "latest", "where to read the kafka partition when the service start"),

    // kafka topic for internal event publish and distribute
    KAFKA_EVENT_TOPIC_NAME("kafka.event.topic.name", "dt_event", "topic for internal event publish and distribute"),
    KAFKA_EVENT_TOPIC_PARTITION_NUM("kafka.event.topic.partition.num", 2, "event topic's partition number"),
    KAFKA_EVENT_TOPIC_REPLICATION_FACTOR("kafka.event.topic.replication.factor", 1, "event topic's replication factor"),

    // kafka topic for aggregate internal property value and event detection
    KAFKA_PROP_STREAM_TOPIC_NAME("kafka.prop.stream.topic.name", "dt_prop_stream", "topic for aggregate internal property value and event detection"),
    KAFKA_PROP_STREAM_TOPIC_PARTITION_NUM("kafka.prop.stream.topic.partition.num", 2, "topic's partition number"),
    KAFKA_PROP_STREAM_TOPIC_REPLICATION_FACTOR("kafka.prop.stream.topic.replication.factor", 1, "topic's replication factor"),

    // kafka consumer group name prefix for situation that different dt platform use the same kafka
    KAFKA_CONSUMER_GROUP_PREFIX("kafka.consumer.group.prefix", "dt_group", "consumer group prefix"),

    APPSUB_DP_TO_DT_IDENTIFY("appsub.dp.to.dt.identity", "appsub_dp_to_dt", "redis key or kafka topic prefix for dp to dt subscription"),
    APPSUB_DT_TO_OS_TOPIC_PARTITION_NUM("appsub.dp.to.dt.topic.partition.num", 10, "sub topic's partition number"),
    APPSUB_DT_TO_OS_TOPIC_REPLICATION_FACTOR("appsub.dp.to.dt.topic.replication.factor", 1, "sub topic's replication factor"),
    APPSUB_DT_TO_OS_TOPIC_PARTITION_POOL_THREAD("appsub.dp.to.dt.topic.partition.pool.thread", 32, "sub topic's replication factor"),

    APPSUB_DT_TO_OS_IDENTIFY("appsub.dt.to.os.identity", "appsub_dt_to_os", "redis key or kafka topic prefix for dt to ocean stream subscription"),
    APPSUB_DT_TO_TM_IDENTIFY("appsub.dt.to.transmit.identity", "appsub_dt_to_transmit", "redis key or kafka topic prefix for dt to transmit subscription"),

    // attention: the follow configuration only for make appsub_dp_to_transmit-index eviction work when transmit(liuma) and ocean stream
    // service module is down abnormal.
    APPSUB_DP_TO_OS_IDENTIFY("appsub.dp.to.os.identity", "appsub_dp_to_os", "redis key or kafka topic prefix for dp to ocean stream subscription"),
    APPSUB_DP_TO_TM_IDENTIFY("appsub.dp.to.transmit.identity", "appsub_dp_to_transmit", "redis key or kafka topic prefix for dp to transmit subscription"),

    APPSUB_KEEPLIVE_SECOND("appsub.keepalive.second", 300, "subscription's keep alive time in seconds"),
    APPSUB_KEEPLIVE_BUCKET("appsub.keepalive.bucket", 100, "subscription's keep alive bucket size"),

    // Third party extension
    EXTENSION_UPLOAD_FILE_SIZE_THRESHOLD("extension.upload.file.size.threshold", 5 * 1024 * 1024, "Sets the size threshold beyond which file are written directly to disk."),
    EXTENSION_UPLOAD_FILE_REPOSITORY("extension.upload.file.repository", System.getProperty("java.io.tmpdir"), "Sets the directory used to temporarily store files that are larger than the configured size threshold."),
    EXTENSION_UPLOAD_FILE_SIZE_MAX("extension.upload.file.size.max", 100 * 1024 * 1024, "Sets the maximum allowed size of a single uploaded file."),
    EXTENSION_UPLOAD_FILE_EXTRACT_REPOSITORY("extension.upload.file.extract.repository", FileUtils.getFile(System.getProperty("user.dir"), "tmp").getPath(), "Sets the directory used to save and extract the upload zip files."),
    EXTENSION_UPLOAD_FILE_INSTALL_REPOSITORY("extension.upload.file.install.repository", FileUtils.getFile(System.getProperty("user.dir"), "extensions").getPath(), "Sets the directory used to save the extensions files."),
    //Export and Import
    EXPORT_FILE_DOWNLOAD_REPOSITORY("export.file.download.repository", FileUtils.getFile(System.getProperty("user.dir"), "exim", "export").getPath(), "Sets the directory used to save the export files."),
    IMPORT_FILE_UPLOAD_REPOSITORY("import.file.upload.repository", FileUtils.getFile(System.getProperty("user.dir"), "exim", "import").getPath(), "Sets the directory used to save the import files."),

    //User Authentication
    USER_AUTHENTICATION_SERVER_URL("user.authentication.server.url", "http://localhost:8098", "Sets the user authentication server url"),

    // data point service
    DP_SERVER_URL("dp.server.url", "http://localhost:8300", "The server url of data point service"),

    // for tracking service execution
    SERVICE_TRACKING_LIMIT_METRIC("service.tracking.limit.metric", 200, "Maximum level of stack for service -> [event -> subscription ->] service execution"),
    SERVICE_TRACKING_LIMIT_TIMEOUT("service.tracking.limit.timeout", 300000L, "Maximum time for service -> [event -> subscription ->] service execution"),

    // for thing service distribution
    ZOOKEEPER_CONNECTION("zookeeper.connection", "localhost:2181", "Zookeeper server's address"),
    ZOOKEEPER_NAMESPACE("zookeeper.namespace", "dt", "Namespace of dt service in zookeeper"),
    CLUSTER_NODE_ID("cluster.node.id", "node1", "Cluster node id of dt service"),
    NODE_RUNNING_MODE("node.running.mode", "standalone", "Set the node running mode"),

    // Script and extension logger
    SCRIPT_AND_EXTENSION_LOGGER_HOME("script.extension.logger.home", FileUtils.getFile(System.getProperty("user.dir"), "logs").getPath(), "Script and extension logger home dir."),

    // ai computing
    AIC_SERVER_URL("aic.server.url", "http://localhost:7601", "AI computing url address"),

    // thing service
    THING_EXECUTOR_THREAD_NUM("thing.executor.thread.num", 100, "thread number for execution subscription"),
    THING_EXECUTOR_QUEUE_CAPACITY("thing.executor.queue.capacity", 100, "queue length of thing executor"),

    THING_DPBIND_THREAD_NUM("thing.dpbind.thread.num", 100, "thread number for dp bind setValue"),
    THING_DPBIND_QUEUE_CAPACITY("thing.dpbind.queue.capacity", 500, "queue length of dp bind processor"),
    THING_DPBIND_MAX_BATCH_SIZE("thing.dpbind.max.batch.size", 100, "max batch size of dp bind processor"),
    THING_DPBIND_RETRY_COUNT("thing.dpbind.retry.count", 3, "retry count for dpbind write"),
    THING_DPBIND_RETRY_INTERVAL_MS("thing.dpbind.retry.interval.ms", 3000, "retry interval for dpbind write"),

    THING_EVENT_DETECT_THREAD_NUM("thing.event.detect.thread.num", 10, "thread number for event detect"),
    THING_EVENT_DETECT_QUEUE_CAPACITY("thing.event.detect.queue.capacity", 100, "queue length of event detect"),

    THING_SYNC_WITH_DPSERVER("thing.sync.with.dpserver", true, "Sync current with dp server when dt's thing start"),

    // for communication between components (ocean stream, digital twins, data point service)
    NOTIFY_CHANNEL_DT_NAME("notify.channel.dt.name", "dt_notify", "notify channel name of digital twins service"),
    NOTIFY_CHANNEL_DT_REPLICATION_FACTOR("notify.channel.dt.replication.factor", 1, "notify channel replication factor"),
    NOTIFY_CHANNEL_DT_PARTITION_NUM("notify.channel.dt.partition.num", 1, "notify channel partition num"),

    NOTIFY_CHANNEL_OS_NAME("notify.channel.os.name", "os_notify", "notify channel name of ocean stream service"),
    NOTIFY_CHANNEL_TM_NAME("notify.channel.transmit.name", "transmit_notify", "notify channel name of transmit service"),

    AUDIT_LOG_FILENAME("audit.log.filename", "DemoIoTAuditLog", "audit log filename"),
    MONITOR_LOG_FILENAME("monitor.log.filename", "DemoIoTMonitorLog", "monitor log filename"),
    AUDIT_LOG_ENABLE("audit.log.enable", "false", "audit log.on/off"),
    MONITOR_LOG_ENABLE("monitor.log.enable", "false", "monitor log on/off"),

    /* The end */
    NULL("NULL", "NULL", "The end");

    public final String varName;
    private final String description;
    private final ValType valType;
    private final Class<?> valClass;

    public final String defStringVal;
    public final int defIntVal;
    public final float defFloatVal;
    public final long defLongVal;
    public final boolean defBoolVal;

    ConfVars(String varName, Object defVal, String description) {
      this.varName = varName;
      this.description = description;

      if (defVal instanceof String) {
        defStringVal = (String) defVal;
        valType = ValType.STRING; 
        valClass = String.class;

        defIntVal = -1; 
        defFloatVal = -1; 
        defLongVal = -1; 
        defBoolVal = false; 
      } else if (defVal instanceof Integer) {
        defIntVal = (Integer) defVal; 
        valType = ValType.INT; 
        valClass = Integer.class;

        defStringVal = null;
        defFloatVal = -1; 
        defLongVal = -1; 
        defBoolVal = false; 
      } else if (defVal instanceof Float) {
        defFloatVal = (Float) defVal; 
        valType = ValType.FLOAT; 
        valClass = Float.class;

        defStringVal = null;
        defIntVal = -1; 
        defLongVal = -1; 
        defBoolVal = false; 
      } else if (defVal instanceof Long) {
        defLongVal = (Long) defVal; 
        valType = ValType.LONG; 
        valClass = Long.class;

        defStringVal = null;
        defIntVal = -1; 
        defFloatVal = -1; 
        defBoolVal = false; 
      } else if (defVal instanceof Boolean) {
        defBoolVal = (Boolean) defVal; 
        valType = ValType.BOOLEAN; 
        valClass = Boolean.class;

        defStringVal = null;
        defIntVal = -1; 
        defFloatVal = -1; 
        defLongVal = -1; 
      } else {
        throw new IllegalArgumentException(String.format("Not supported type value [%s] for name [%s].",
            defVal.getClass(), varName));
      
      }
    } 

    public boolean isType(String value) {
      return valType.isType(value);
    }

    public String getDescription() {
      return description;
    }

    @Override
    public String toString() {
      return varName; 
    }

    enum ValType {

      STRING {
        @Override
        void checkType(String value) throws Exception { }
      },
      INT {
        @Override
        void checkType(String value) throws Exception {
          Integer.valueOf(value);
        }
      },
      LONG {
        @Override
        void checkType(String value) throws Exception {
          Long.valueOf(value);
        }
      },
      FLOAT {
        @Override
        void checkType(String value) throws Exception {
          Float.valueOf(value);
        }
      },
      BOOLEAN {
        @Override
        void checkType(String value) throws Exception {
          Boolean.valueOf(value);
        }
      };


      String typeString() {
        return name().toUpperCase();
      }

      boolean isType(String value) {

        try {
          checkType(value);
        } catch (Exception e) {
          return false;
        }

        return true;
      }

      abstract void checkType(String value) throws Exception;
    }

  }

  private void initAndVerify() {

    for (ConfVars var : ConfVars.values()) {
      CONF_META.put(var.varName, var);
    }

    for (String propName : USER_SETTING_PROPS.stringPropertyNames()) {

      ConfVars varMeta = CONF_META.get(propName);
      if (null == varMeta) {
        LOG.warn("Unrecognized properties[{}]", propName);
        continue;
      }

      assert (varMeta.isType(USER_SETTING_PROPS.getProperty(propName))) : varMeta.varName;
      LOG.debug("Customer setting properties[{}:{}]", propName, 
          USER_SETTING_PROPS.getProperty(propName));
//      DemoIoTAuditLogThreadLocalUtil.getDemoIoTAuditLogContext().getExtension().put(propName, USER_SETTING_PROPS.getProperty(propName));
    }
  }
}
