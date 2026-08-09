pipeline {

    agent {
        label 'kubernetes'
    }

    environment {
        DOCKER_IMAGE = 'endeshaw/erp-backend'
        IMAGE_TAG = "jenkins-${BUILD_NUMBER}"
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                container('maven') {
                    sh '''
                        cd apps/backend
                        chmod +x mvnw
                        ./mvnw clean package -DskipTests
                    '''
                }
            }
        }

        stage('Test') {
            steps {
                container('maven') {
                    sh '''
                        cd apps/backend
                        ./mvnw test
                    '''
                }
            }
        }

        stage('Docker Build') {
            steps {
                container('docker') {
                    sh '''
                        docker build \
                          -t ${DOCKER_IMAGE}:${IMAGE_TAG} \
                          apps/backend
                    '''
                }
            }
        }

        stage('Docker Push') {
            steps {
                container('docker') {
                    withCredentials([
                        usernamePassword(
                            credentialsId: 'dockerhub-credentials',
                            usernameVariable: 'DOCKER_USERNAME',
                            passwordVariable: 'DOCKER_PASSWORD'
                        )
                    ]) {
                        sh '''
                            echo "$DOCKER_PASSWORD" | docker login \
                              -u "$DOCKER_USERNAME" \
                              --password-stdin

                            docker push ${DOCKER_IMAGE}:${IMAGE_TAG}

                            docker logout
                        '''
                    }
                }
            }
        }

        stage('Verify') {
            steps {
                sh '''
                    echo "================================"
                    echo "CI Pipeline Successful"
                    echo "Image: ${DOCKER_IMAGE}:${IMAGE_TAG}"
                    echo "================================"
                '''
            }
        }
    }
}
