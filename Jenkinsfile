
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        AWS_REGION       = 'ap-south-1'
        AWS_ACCOUNT      = '970785193974'
        ECR_REGISTRY     = '970785193974.dkr.ecr.ap-south-1.amazonaws.com'

        SONAR_ORG        = 'akhileshsinghgr888'
        SONAR_PROJECT    = 'akhileshsinghgr888_pipeline'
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
                '''

                echo 'Checking generated JAR files'

                sh '''
                    set -e

                    for service in identity-service profile-service discovery-service connection-service
                    do
                        echo "Checking $service"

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

                    echo "All Docker images built successfully"
                    docker images
                '''
            }
        }

        stage('AWS ECR Login') {
            steps {
                echo 'Logging in to Amazon ECR'

                sh '''
                    set -e

                    aws ecr get-login-password \
                      --region "$AWS_REGION" | \
                    docker login \
                      --username AWS \
                      --password-stdin "$ECR_REGISTRY"
                '''
            }
        }

        stage('Push Images to ECR') {
            steps {
                echo 'Pushing all four microservice images to ECR'

                sh '''
                    set -e

                    for service in identity-service profile-service discovery-service connection-service
                    do
                        echo "Pushing $service:$IMAGE_TAG"

                        docker push "$ECR_REGISTRY/$service:$IMAGE_TAG"
                        docker push "$ECR_REGISTRY/$service:latest"
                    done

                    echo "All images pushed successfully"
                '''
            }
        }
    }

    post {
        success {
            echo '''
            ==========================================
            HOBBIFY CI PIPELINE COMPLETED SUCCESSFULLY
            ==========================================
            Maven Build       : SUCCESS
            SonarCloud        : SUCCESS
            Docker Build      : SUCCESS
            AWS ECR Push      : SUCCESS
            '''
        }

        failure {
            echo '''
            ==========================================
            HOBBIFY CI PIPELINE FAILED
            ==========================================
            Please check the Jenkins Console Output
            to identify the failed stage.
            '''
        }

        always {
            echo 'Hobbify pipeline execution completed.'
        }
    }
}

