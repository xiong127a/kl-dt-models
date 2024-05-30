#!/bin/bash

pid=`ps -ef |grep java|grep kl-dt-models.jar |awk '{print $2}'`
if [ ! $pid  ]; then
    echo "kl-dt-models is not start"
else 
    kill -9  ${pid}
 
fi
 




 
