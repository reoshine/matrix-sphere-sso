#!/bin/bash
#********************************************************************
#Author: roshine
#Date： 2023-05-02
#FileName： deploy.sh
#Description：
#********************************************************************
imageName="adp-sso-service"
loginSuccess="Login Succeeded"
containerId=`docker ps -a | grep adp-sso-service | awk '{print $1}'`
echo "容器id: " ${containerId}
if [[ -n ${containerId} ]]
  then
    docker rm -f ${containerId}
    echo "容器删除成功"
  else
    echo "没有正在运行的容器"
fi
oldImageID=`docker images -a|grep registry.baidubce.com/roshine/adp-sso-service|awk '{print $3}'`
echo "待删除镜像ID: " ${oldImageID}
if [[ -n ${oldImageID} ]]
  then
    docker rmi -f ${oldImageID}
    echo "删除镜像成功"
  else
    echo "镜像不存在，跳过"
fi
buildImage=`docker build -f Dockerfile -t registry.baidubce.com/roshine/adp-sso-service:1.0.0 .`
result=`docker login --username=1bf06fafd62c4e4da22dcee0e8dc73f7 --password=Lx90150@@ registry.baidubce.com`
echo ${result}
isSuccess=$(echo ${result} | grep "${loginSuccess}")
if [[ "${isSuccess}" != "" ]]
then
  echo "登录镜像仓库成功"
else
  echo "登录镜像仓库失败"
  exit 1
fi