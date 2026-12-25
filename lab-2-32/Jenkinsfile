pipeline {
    agent any
    options { disableConcurrentBuilds(); skipDefaultCheckout(true) }
    triggers { githubPush() }
    parameters {
        string(name: 'SONAR_HOST_URL', defaultValue: 'http://sonarqube:9000', description: 'SonarQube address reachable from Jenkins')
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script {
                    env.LAB_DIR = fileExists('lab-2-32/pom.xml') ? 'lab-2-32' : '.'
                }
            }
        }
        stage('Build and test') {
            steps {
                dir(env.LAB_DIR) {
                    sh 'mvn -B -ntp clean verify'
                }
            }
            post {
                always {
                    dir(env.LAB_DIR) {
                        junit testResults: '**/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                    }
                }
            }
        }
        stage('SonarQube') {
            environment {
                LAB_SONAR_URL = "${params.SONAR_HOST_URL ?: 'http://sonarqube:9000'}"
            }
            steps {
                dir(env.LAB_DIR) {
                    withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                        sh '''
                            for module in server_eureka client car gateway; do
                              mvn -B -ntp -f "$module/pom.xml" verify \
                                org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                                -Dsonar.host.url="$LAB_SONAR_URL" -Dsonar.token="$SONAR_TOKEN" \
                                -Dsonar.projectKey="lab32-$module" -Dsonar.qualitygate.wait=true || exit 1
                            done
                        '''
                    }
                }
            }
        }
        stage('Build images') {
            steps {
                dir(env.LAB_DIR) {
                    sh 'docker compose build'
                }
            }
        }
        stage('Deploy') {
            steps {
                dir(env.LAB_DIR) {
                    sh 'docker compose up -d --wait'
                }
            }
        }
    }
}
