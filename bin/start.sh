#!/bin/bash

pid=`ps -ef |grep java|grep kl-dt-models.jar |awk '{print $2}'`
if [ ! $pid  ]; then
    echo "server is not start"
else 
    kill -9  ${pid}
 
fi
rm -rf kl-dt-builder.log
JAVA_MEM_OPTS=" -XX:+PrintClassHistogram -XX:+UseZGC -XX:+UseStringDeduplication -Xms2G -Xmx4G "

#不生成启动日志
nohup java -jar $JAVA_MEM_OPTS ./lib/kl-dt-models.jar > /dev/null 2>&1 &
