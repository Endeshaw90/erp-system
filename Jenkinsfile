pipeline {

    agent {
        label 'kubernetes'
    }

    environment {
        DOCKER_IMAGE = 'endeshaw/erp-backend'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm

                script {
                    env.IMAGE_TAG = sh(
                        script: 'git rev-parse --short=12 HEAD',
                        returnStdout: true
                    ).trim()
                }

                echo "=========================================="
                echo "Git Commit: ${env.GIT_COMMIT}"
                echo "Production Image Tag: ${env.IMAGE_TAG}"
                echo "=========================================="
            }
        }

        stage('Build') {
            steps {
                container('maven') {
                    sh '''
                        set -e

                        cd apps/backend
                        chmod +x mvnw

                        echo "=========================================="
                        echo "Building Spring Boot application"
                        echo "=========================================="

                        ./mvnw clean package -DskipTests

                        echo "Application build successful."
                    '''
                }
            }
        }

        stage('Test') {
            steps {
                container('maven') {
                    sh '''
                        set -e

                        cd apps/backend

                        echo "=========================================="
                        echo "Running application tests"
                        echo "=========================================="

                        ./mvnw test

                        echo "All application tests passed."
                    '''
                }
            }
        }

        stage('Docker Build & Push') {
            steps {
                container('kaniko') {

                    withCredentials([
                        usernamePassword(
                            credentialsId: 'dockerhub-credentials',
                            usernameVariable: 'DOCKER_USERNAME',
                            passwordVariable: 'DOCKER_PASSWORD'
                        )
                    ]) {

                        sh '''
                            set -e

                            echo "=========================================="
                            echo "Preparing Docker Hub authentication"
                            echo "=========================================="

                            mkdir -p /kaniko/.docker

                            AUTH=$(printf '%s:%s' \
                                "$DOCKER_USERNAME" \
                                "$DOCKER_PASSWORD" | base64 -w 0)

                            cat > /kaniko/.docker/config.json <<EOF
{
  "auths": {
    "https://index.docker.io/v1/": {
      "auth": "$AUTH"
    }
  }
}
EOF

                            echo "=========================================="
                            echo "Building production Docker image"
                            echo "=========================================="
                            echo "Image: ${DOCKER_IMAGE}:${IMAGE_TAG}"

                            /kaniko/executor \
                                --context "${WORKSPACE}/apps/backend" \
                                --dockerfile "${WORKSPACE}/apps/backend/Dockerfile" \
                                --destination "${DOCKER_IMAGE}:${IMAGE_TAG}"

                            echo "=========================================="
                            echo "Docker image pushed successfully"
                            echo "=========================================="
                        '''
                    }
                }
            }
        }

        stage('Verify') {
            steps {
                echo "=========================================="
                echo "PRODUCTION CI PIPELINE SUCCESSFUL"
                echo "=========================================="
                echo "Docker Image:"
                echo "${DOCKER_IMAGE}:${IMAGE_TAG}"
                echo "=========================================="
            }
        }
    }

    post {

        always {
            echo "Production CI pipeline finished."
        }

        success {
            echo "Production image successfully built and pushed."
        }

        failure {
            echo "Production CI pipeline failed."
        }
    }
}
