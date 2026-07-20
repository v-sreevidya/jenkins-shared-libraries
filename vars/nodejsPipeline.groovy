def call(Map config = [:]) {
    def imageName = config.imageName ?: "my-app"
    def registry  = config.registry  ?: "vsreevidya"
    def tag       = config.tag       ?: env.GIT_COMMIT?.take(7) ?: "latest"
    def fullImage = "${registry}/${imageName}:${tag}"

    pipeline {
        agent any
        stages {
            stage('Checkout') {
                steps {
                    checkout scm
                }
            }
            stage('Install') {
                steps {
                    sh 'npm install'
                }
            }
            stage('Test') {
                steps {
                    sh 'npm test'
                }
            }
            stage('Build') {
                steps {
                    sh 'npm run build'
                }
            }
            stage('Docker Build') {
                steps {
                    sh "docker build -t ${fullImage} ."
                }
            }
            stage('Docker Push') {
                steps {
                    withCredentials([usernamePassword(
                        credentialsId: '07b1befe-a0d0-4545-a215-6282beb00a66',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )]) {
                        sh """
                          echo "\$DOCKER_PASS" | docker login -u "\$DOCKER_USER" --password-stdin
                          docker push ${fullImage}
                        """

                        echo "IMAGE PUSHED ${fullImage}"
                    }
                }
            }
        }
    }
}


