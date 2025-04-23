node {
    properties([
            parameters([
                    gitParameter(
                            name: 'branch',
                            type: 'PT_BRANCH',
                            defaultValue: 'main',
                            description: 'Git 分支',
                            // branchFilter: '.*',
                            sortMode: 'NONE',
                            // quickFilterEnabled: false,
                            selectedValue: 'DEFAULT',
                            useRepository: 'http://192.168.0.91:8088/matrixsphere/matrix-sphere-sso.git'
                    ),
                    choice(name: 'deployEnv', choices: ['dev', 'prod'], description: '部署环境')
            ])
    ])

    String selectedBranch = params.branch.replaceAll('origin/', '')
    String imageTag = "${selectedBranch}"
    String registry = "192.168.0.91:5100"
    String imageName = "matrixsphere/matrix-sso-service"
    String fullImageName = "${registry}/${imageName}:${imageTag}"

    stage("Hello") {
        echo "Hello World"
    }

    stage("git pull") {
        echo "本次构建选择的分支是：${params.branch}"
        checkout([$class: "GitSCM",
                  branches: [[name: "${params.branch}"]],
                  userRemoteConfigs: [[
                                              url: "http://192.168.0.91:8088/matrixsphere/matrix-sphere-sso.git",
                                              credentialsId: "e2804a17-90fa-4c8c-8f30-5985b4e5bb4c"
                                      ]]])
    }

    stage("build images") {
        sh "mvn clean install -U -P${params.deployEnv} -Dmaven.test.skip=true"
        echo "maven打包成功"

        // 构建Docker镜像
        sh "docker build -t ${fullImageName} ."
    }

    stage("push image") {
        withCredentials([usernamePassword(
                credentialsId: 'harbor-credentials',
                usernameVariable: 'DOCKER_USER',
                passwordVariable: 'DOCKER_PASS')]) {
            sh """
                docker login -u ${DOCKER_USER} -p ${DOCKER_PASS} http://${registry}
                docker push ${fullImageName}
            """
        }
    }

    stage("deploy service") {
        sshPublisher(
                publishers: [sshPublisherDesc(
                        configName: 'matrix-server',
                        transfers: [sshTransfer(
                                cleanRemote: false,
                                execCommand: """
                        cd /usr/local/docker/project/matrix-sso
                        chmod +x deploy.sh
                        sh deploy.sh ${registry} ${imageName} ${imageTag}
                    """,
                                execTimeout: 120000,
                                remoteDirectory: 'matrix-sso',
                                sourceFiles: 'deploy.sh'
                        )],
                        verbose: true
                )]
        )
        echo "容器启动成功"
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