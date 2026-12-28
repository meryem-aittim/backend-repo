pipeline {
    agent any

    environment {
        // Remplacez par votre nom d'utilisateur Docker Hub
        DOCKERHUB_USER = 'meryemaitt'
        IMAGE_NAME     = "${DOCKERHUB_USER}/backend"
        BRANCH_SAFE    = "${(env.BRANCH_NAME ?: 'main').replaceAll('[^a-zA-Z0-9._-]', '-')}"
        COMMIT_SHORT   = "${env.GIT_COMMIT ? env.GIT_COMMIT.take(12) : env.BUILD_NUMBER}"
        IMAGE_TAG      = "${BRANCH_SAFE}-${COMMIT_SHORT}"
    }

    stages {
        stage('Build & Security Scan') {
            steps {
                echo "Building & testing Maven project via Docker build stage"
                sh "docker build --target build -t ${IMAGE_NAME}:build-check ."
            }
        }

        stage('Build Docker Image') {
            steps {
                echo "Building Docker image ${IMAGE_NAME}:${IMAGE_TAG}"
                sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} ."
            }
        }

        stage('Login Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-creds',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    echo "Logging in to Docker Hub"
                    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                }
            }
        }

        stage('Push Docker Image') {
            steps {
                script {
                    echo "Pushing Docker image ${IMAGE_NAME}:${IMAGE_TAG}"
                    sh "docker push ${IMAGE_NAME}:${IMAGE_TAG}"

                    // Tag latest uniquement pour main ou release
                    if (env.BRANCH_NAME == 'main' || env.BRANCH_NAME == 'release' || !env.BRANCH_NAME) {
                        sh "docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${IMAGE_NAME}:latest"
                        sh "docker push ${IMAGE_NAME}:latest"
                    }
                }
            }
        }

        stage('Trigger Deployment') {
            when {
                anyOf {
                    branch 'main'
                    branch 'release'
                    expression { return !env.BRANCH_NAME }
                }
            }
            steps {
                echo "Synchronisation avec le pipeline infra-deploy..."
                // Décommentez une fois le job 'infra-deploy' créé dans Jenkins :
                // build job: 'infra-deploy', wait: false
            }
        }
    }

    post {
        always {
            echo "Cleaning workspace..."
            deleteDir()
        }
        success {
            echo "Pipeline completed successfully!"
        }
        failure {
            echo "Pipeline failed!"
        }
    }
}
