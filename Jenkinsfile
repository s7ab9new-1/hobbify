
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
                echo 'Building all four microservices'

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
                echo 'Running SonarCloud analysis'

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
                echo 'Building Docker images'

                sh '''
                    set -e

                    for service in identity-service profile-service discovery-service connection-service
                    do
                        echo "Building $service"

                        docker build \
                          -t "$ECR_REGISTRY/$service:$IMAGE_TAG" \
                          -t "$ECR_REGISTRY/$service:latest" \
                          "./$service"
                    done

                    echo "All Docker images built successfully"
                '''
            }
        }

        stage('AWS ECR Login') {
            steps {
                echo 'Logging in to Amazon ECR'

                sh '''
                    set -e

                    aws ecr get-login-password \
                      --region "$AWS_REGION" |
                    docker login \
                      --username AWS \
                      --password-stdin "$ECR_REGISTRY"
                '''
            }
        }

        stage('Push Images to ECR') {
            steps {
                echo 'Pushing all four images to ECR'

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

        stage('EKS Preflight Check') {
            steps {
                echo 'Connecting Jenkins to Amazon EKS'

                sh '''
                    set -e

                    if ! command -v kubectl >/dev/null 2>&1; then
                        echo "ERROR: kubectl is not installed"
                        exit 1
                    fi

                    aws eks update-kubeconfig \
                      --region "$AWS_REGION" \
                      --name "$EKS_CLUSTER"

                    echo "Checking namespace..."

                    kubectl get namespace "$K8S_NAMESPACE"

                    echo "Checking deployment permissions..."

                    kubectl auth can-i create deployments -n "$K8S_NAMESPACE"
                    kubectl auth can-i patch deployments -n "$K8S_NAMESPACE"

                    echo "EKS connection successful"
                '''
            }
        }

        stage('Deploy to EKS') {
            steps {
                echo 'Deploying Hobbify microservices'

                sh '''
                    set -e

                    for service in identity-service profile-service discovery-service connection-service
                    do
                        case "$service" in
                            identity-service) port=8081 ;;
                            profile-service) port=8082 ;;
                            discovery-service) port=8083 ;;
                            connection-service) port=8084 ;;
                        esac

                        echo "Deploying $service with tag $IMAGE_TAG"

                        kubectl create deployment "$service" \
                          --image="$ECR_REGISTRY/$service:$IMAGE_TAG" \
                          --port="$port" \
                          --namespace="$K8S_NAMESPACE" \
                          --dry-run=client -o yaml | kubectl apply -f -

                        kubectl set image deployment/"$service" \
                          "$service=$ECR_REGISTRY/$service:$IMAGE_TAG" \
                          --namespace="$K8S_NAMESPACE"
                    done

                    echo "All four deployment updates submitted"
                '''
            }
        }

        stage('Verify EKS Deployment') {
            steps {
                echo 'Verifying deployed image versions'

                sh '''
                    set -e

                    for service in identity-service profile-service discovery-service connection-service
                    do
                        EXPECTED_IMAGE="$ECR_REGISTRY/$service:$IMAGE_TAG"

                        ACTUAL_IMAGE=$(kubectl get deployment "$service" \
                          --namespace="$K8S_NAMESPACE" \
                          -o jsonpath='{.spec.template.spec.containers[0].image}')

                        echo "$service expected: $EXPECTED_IMAGE"
                        echo "$service actual:   $ACTUAL_IMAGE"

                        if [ "$ACTUAL_IMAGE" != "$EXPECTED_IMAGE" ]; then
                            echo "ERROR: Image verification failed for $service"
                            exit 1
                        fi
                    done

                    echo "Deployment image verification successful"

                    echo "Current pod status:"
                    kubectl get pods -n "$K8S_NAMESPACE" -o wide

                    echo "Note: Pod application health is not validated in this stage."
                '''
            }
        }
    }

    post {
        success {
            echo '''
            ==========================================
            HOBBIFY CI/CD PIPELINE COMPLETED
            ==========================================
            Maven Build       : SUCCESS
            SonarCloud        : SUCCESS
            Docker Build      : SUCCESS
            AWS ECR Push      : SUCCESS
            EKS Deployment    : SUCCESS
            Image Verification: SUCCESS

            Application pod health requires
            separate verification.
            '''
        }

        failure {
            echo '''
            ==========================================
            HOBBIFY CI/CD PIPELINE FAILED
            ==========================================
            Check Jenkins Console Output
            for the failed stage.
            '''
        }

        always {
            echo 'Hobbify pipeline execution completed.'
        }
    }
}
