```groovy
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        AWS_REGION   = 'ap-south-1'
        AWS_ACCOUNT  = '970785193974'
        ECR_REGISTRY = '970785193974.dkr.ecr.ap-south-1.amazonaws.com'

        EKS_CLUSTER   = 'hobbify-eks'
        K8S_NAMESPACE = 'hobbify'

        SONAR_ORG     = 'akhileshsinghgr888'
        SONAR_PROJECT = 'akhileshsinghgr888_pipeline'
    }

    stages {

        stage('Git Checkout') {
            steps {
                echo 'Checking out Hobbify source code'
                checkout scm

                sh '''
                    set -e
                    echo "Current branch:"
                    git branch --show-current

                    echo "Latest commit:"
                    git log -1 --oneline
                '''
            }
        }

        stage('AWS Preflight Check') {
            steps {
                sh '''
                    set -e

                    echo "Checking AWS identity..."
                    aws sts get-caller-identity

                    ACTUAL_ACCOUNT=$(aws sts get-caller-identity \
                        --query Account --output text)

                    if [ "$ACTUAL_ACCOUNT" != "$AWS_ACCOUNT" ]; then
                        echo "ERROR: Incorrect AWS account"
                        exit 1
                    fi

                    echo "Checking ECR repositories..."

                    aws ecr describe-repositories \
                        --region "$AWS_REGION" \
                        --repository-names \
                        identity-service \
                        profile-service \
                        discovery-service \
                        connection-service

                    echo "AWS preflight check successful"
                '''
            }
        }

        stage('Maven Build') {
            steps {
                echo 'Building all four microservices using Maven'

                sh '''
                    set -e
                    mvn -B clean package -DskipTests

                    for service in identity-service profile-service discovery-service connection-service
                    do
                        echo "Checking $service JAR"
                        ls -lh "$service"/target/*.jar
                        jar tf "$service"/target/*.jar | grep -m 1 'BOOT-INF/'
                    done
                '''
            }
        }

        stage('SonarCloud Analysis') {
            steps {
                echo 'Running SonarCloud code analysis'

                withCredentials([
                    string(
                        credentialsId: 'sonarqube',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    sh '''
                        set -e

                        mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                          -Dsonar.organization="$SONAR_ORG" \
                          -Dsonar.projectKey="$SONAR_PROJECT" \
                          -Dsonar.host.url=https://sonarcloud.io \
                          -Dsonar.token="$SONAR_TOKEN"
                    '''
                }
            }
        }

        stage('Prepare Docker Image Tag') {
            steps {
                script {
                    def commit = sh(
                        script: 'git rev-parse --short=7 HEAD',
                        returnStdout: true
                    ).trim()

                    env.IMAGE_TAG = "${env.BUILD_NUMBER}-${commit}"

                    echo "Docker image tag: ${env.IMAGE_TAG}"
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker images for all microservices'

                sh '''
                    set -e

                    for service in identity-service profile-service discovery-service connection-service
                    do
                        echo "Building Docker image for $service"

                        docker build \
                          -t "$ECR_REGISTRY/$service:$IMAGE_TAG" \
                          -t "$ECR_REGISTRY/$service:latest" \
                          "./$service"
                    done

                    echo "All
