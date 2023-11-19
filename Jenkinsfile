pipeline {
    agent any
    stages {
        stage("Hello") {
            steps {
                echo "Hello World"
            }
        }
        stage("git pull") {
            steps {
                checkout([$class: "GitSCM", branches: [[name: "${branch}"]], extensions: [], userRemoteConfigs: [[credentialsId: "e2804a17-90fa-4c8c-8f30-5985b4e5bb4c", url: "http://192.168.0.110:8088/adp/adp-sso.git"]]])            }
        }
        stage("build images") {
            steps {
                sh "mvn clean install -Pdev -Dmaven.test.skip=true"
                sh "pwd"
                echo "maven打包成功"
            }
        }
        stage("deploy service") {
            steps {
                sshPublisher(publishers: [sshPublisherDesc(configName: 'adp-server', transfers: [sshTransfer(cleanRemote: false, excludes: '', execCommand: '''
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
                cd /usr/local/docker/project/adp-sso
                pwd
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
                docker run -d -p 7001:7001 -p 5432:5432 --restart=always --network adp-server --name adp-sso-service registry.baidubce.com/roshine/adp-sso-service:1.0.0
                ''', execTimeout: 120000,
                        flatten: false, makeEmptyDirs: false, noDefaultExcludes: false, patternSeparator: '[, ]+', remoteDirectory: 'adp-sso', remoteDirectorySDF: false,
                        removePrefix: 'adp-sso-app/target/', sourceFiles: '*/target/adp-sso-app.jar')], usePromotionTimestamp: false, useWorkspaceInPromotion: false,
                        verbose: true)])
                echo "容器启动成功"
            }
        }
    }
    post {
        cleanup {
            deleteDir()
            dir("${workspace}@tmp") {
                deleteDir()
            }
            dir("${workspace}@script") {
                deleteDir()
            }
        }
    }
}
