node {
    stage("Hello") {
        echo "Hello World"
    }

    stage("git pull") {
        echo "本次构建选择的分支是：$branch"
        checkout([$class: "GitSCM", branches: [[name: "$branch"]], extensions: [], userRemoteConfigs: [[credentialsId: "367740e9-1c41-49e5-9ecc-c2be9cde5fbb",
                                                                                                        url: "https://gitee.com/bokehip/bk-ywrh-api.git"]]])
    }

    stage("maven build") {
        sh "mvn clean package -P${params.deployEnv} -Dmaven.test.skip=true"
    }

    stage("deploy service") {
        def configName = '90.119'
        if (params.deployEnv == 'ywstaging') {
            configName = 'ywrh_prod'
        }
        sshPublisher(publishers: [sshPublisherDesc(
                configName: configName,
                transfers: [sshTransfer(
                        cleanRemote: false,
                        excludes: '',
                        execCommand: '''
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
                        buildImage=`docker build -f Dockerfile -t http://192.168.0.91:5100/matrixpshere/adp-sso-service:1.0.0 .`
                        result=`docker login -u admin -p Harbor12345 http://192.168.0.91:5100`
                        echo ${result}
                        isSuccess=$(echo ${result} | grep "${loginSuccess}")
                        if [[ "${isSuccess}" != "" ]]
                        then
                          echo "登录镜像仓库成功"
                        else
                          echo "登录镜像仓库失败"
                          exit 1
                        fi
                        docker run -d -p 7001:7001 -p 5432:5432 --restart=always --network matrix-server --name adp-sso-service http://192.168.0.91:5100/matrixpshere/adp-sso-service:1.0.0
            
                        ''',
                        execTimeout: 120000,
                        flatten: false,
                        makeEmptyDirs: false,
                        noDefaultExcludes: false,
                        patternSeparator: '[, ]+',
                        remoteDirectory: '',
                        remoteDirectorySDF: false,
                        removePrefix: 'yw-business/yw-execute/target/',
                        sourceFiles: 'yw-business/yw-execute/target/yw-execute-1.0.jar'
                )],
                usePromotionTimestamp: false,
                useWorkspaceInPromotion: false,
                verbose: true
        )])
    }
    stage("clean workspace") {
        deleteDir()
        dir("${workspace}@tmp") {
            deleteDir()
        }
        dir("${workspace}@script") {
            deleteDir()
        }
    }
}
