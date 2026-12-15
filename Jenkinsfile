
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        AWS_REGION    = 'ap-south-1'
        AWS_ACCOUNT   = '970785193974'
        ECR_REPO      = 'akhileshsinghrepo'
        ECR_REGISTRY  = '970785193974.dkr.ecr.ap-south-1.amazonaws.com'

        SONAR_ORG     = 'akhileshsinghgr88'
        SONAR_PROJECT = 'akhileshsinghgr888'
    }

    stages {

        stage('Git Checkout') {
            steps {
                echo 'Checking out Hobbify source code'

                checkout scm

                sh '''
                    echo "Current branch:"
                    git branch --show-current

                    echo "Latest commit:"
                    git log -1 --oneline
                '''
            }
        }

        stage('Maven Build') {
            steps {
                echo 'Building all four microservices'

                sh '''
                    mvn -B clean package -DskipTests

                    echo "Checking generated JAR files"

                    for service in identity-service \
                                  profile-service \
                                  discovery-service \
                                  connection-service
                    do
                        echo "========== $service =========="
                        ls -lh "$service"/target/*.jar
                    done
                '''
            }
        }

        stage('SonarCloud Analysis') {
            steps {
                echo 'Starting SonarCloud code analysis'

                withCredentials([
                    string(
                        credentialsId: 'sonarcloud-token',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    sh '''
                        mvn -B sonar:sonar \
                          -Dsonar.organization=${SONAR_ORG} \
                          -Dsonar.projectKey=${SONAR_PROJECT} \
                          -Dsonar.host.url=https://sonarcloud.io \
                          -Dsonar.token=${SONAR_TOKEN}
                    '''
                }
            }
        }

        stage('Docker Build') {
            steps {
                script {
                    env.IMAGE_TAG = "${env.BUILD_NUMBER}-" +
                        sh(
                            script: 'git rev-parse --short=7 HEAD',
                            returnStdout: true
                        ).trim()
                }

                sh '''
                    set -e

                    echo "Building Docker images"

                    for service in identity-service \
                                  profile-service \
                                  discovery-service \
                                  connection-service
                    do
                        echo "Building $service"

                        docker build \
                          -t ${ECR_REGISTRY}/${ECR_REPO}:${service}-${IMAGE_TAG} \
                          -t ${ECR_REGISTRY}/${ECR_REPO}:${service}-latest \
                          ./$service
                    done

                    echo "Docker images created successfully"

                    docker images | grep ${ECR_REPO}
                '''
            }
        }

        stage('AWS ECR Login') {
            steps {
                echo 'Authenticating with AWS ECR'

                sh '''
                    aws ecr get-login-password \
                      --region ${AWS_REGION} |
                    docker login \
                      --username AWS \
                      --password-stdin ${ECR_REGISTRY}
                '''
            }
        }

        stage('Push Images to AWS ECR') {
            steps {
                sh '''
                    set -e

                    for service in identity-service \
                                  profile-service \
                                  discovery-service \
                                  connection-service
                    do
                        echo "Pushing $service to AWS ECR"

                        docker push \
                          ${ECR_REGISTRY}/${ECR_REPO}:${service}-${IMAGE_TAG}

                        docker push \
                          ${ECR_REGISTRY}/${ECR_REPO}:${service}-latest
                    done

                    echo "All four images pushed successfully"
                '''
            }
        }
    }

    post {
        success {
            echo '''
            ==========================================
              HOBBIFY CI/CD PIPELINE SUCCESSFUL
              Maven Build       : SUCCESS
              SonarCloud        : SUCCESS
              Docker Build      : SUCCESS
              AWS ECR Push      : SUCCESS
            ==========================================
            '''
        }

        failure {
            echo 'HOBBIFY PIPELINE FAILED. Check the failed stage.'
        }

        always {
            echo "Pipeline execution completed: ${env.BUILD_NUMBER}"
        }
    }
}

