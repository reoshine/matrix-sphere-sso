#!/bin/bash
#********************************************************************
#Author: roshine
#Date： 2023-05-02
#FileName： deploy.sh
#Description：
#********************************************************************
# 严格错误处理
set -euo pipefail
# 参数接收
REGISTRY=$1
IMAGE_NAME=$2
IMAGE_TAG=$3
FULL_IMAGE="${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
CONTAINER_NAME="matrix-sso-service"

# 函数定义
cleanup_old_container() {
    local container_id
    container_id=$(docker ps -aqf "name=${CONTAINER_NAME}")
    if [ -n "$container_id" ]; then
        echo "正在删除旧容器: $container_id"
        docker rm -f "$container_id"
    fi
}

cleanup_old_images() {
    local image_ids
    image_ids=$(docker images -q "${REGISTRY}/${IMAGE_NAME}")
    if [ -n "$image_ids" ]; then
        echo "正在删除旧镜像: $image_ids"
        docker rmi -f "$image_ids"
    fi
}

pull_new_image() {
    echo "正在拉取新镜像: $FULL_IMAGE"
    docker pull "$FULL_IMAGE"
}

start_new_container() {
    echo "正在启动新容器: $CONTAINER_NAME"
    docker run -d -p 7001:7001 -p 5001:5001 --restart=always --name "$CONTAINER_NAME" --network matrix-server -e JAVA_TOOL_OPTIONS="-XX:TieredStopAtLevel=1" "$FULL_IMAGE"
}

# 执行流程
cleanup_old_container
cleanup_old_images
pull_new_image
start_new_container

echo "部署成功完成"
