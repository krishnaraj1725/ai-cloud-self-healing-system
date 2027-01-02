pipeline {
    agent any

    environment {
        JAVA_HOME = '/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home'

        PATH = '/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home/bin:/opt/homebrew/bin:/Users/krishnarajc/.docker/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin'

        IMAGE_NAME = 'ai-cloud-self-healing-backend'
        K8S_NAMESPACE = 'cloud-monitoring'
        K8S_DEPLOYMENT = 'cloud-backend'
        K8S_CONTAINER = 'backend'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Verify Tools') {
            steps {
                sh '''
                    set -eu
                    java -version
                    mvn -version
                    python3 --version
                    docker info
                    minikube status
                    kubectl get nodes
                '''
            }
        }

        stage('Python AI Tests') {
            steps {
                dir('ai-engine') {
                    sh '''
                        set -eu
                        python3 -m venv .venv
                        .venv/bin/python -m pip install -r requirements.txt
                        .venv/bin/python -m pytest tests/ -v
                    '''
                }
            }
        }

        stage('Build and Test') {
            steps {
                dir('backend/backend') {
                    sh 'mvn clean package'
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh '''
                    docker build \
                      -t "$IMAGE_NAME:$BUILD_NUMBER" \
                      backend/backend
                '''
            }
        }

        stage('Load Image into Minikube') {
            steps {
                sh '''
                    minikube image load "$IMAGE_NAME:$BUILD_NUMBER"
                '''
            }
        }

        stage('Deploy to Kubernetes') {
            steps {
                sh '''
                    kubectl -n "$K8S_NAMESPACE" set image \
                      deployment/"$K8S_DEPLOYMENT" \
                      "$K8S_CONTAINER=$IMAGE_NAME:$BUILD_NUMBER"

                    kubectl -n "$K8S_NAMESPACE" rollout status \
                      deployment/"$K8S_DEPLOYMENT" \
                      --timeout=180s
                '''
            }
        }
    }

    post {
        success {
            echo 'AI Cloud Self-Healing System deployed successfully!'
        }

        failure {
            echo 'Pipeline failed. Check the Jenkins console output.'
        }
    }
}
