pipeline {
    agent any

    tools {
        maven 'maven'
    }

    options {
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
    }

    triggers {
        githubPush()
    }

    stages {
        stage('Git Clone') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                dir('POV-JAVA') {
                    bat 'mvn -B -ntp clean install'
                }
            }
            post {
                always {
                    junit testResults: 'POV-JAVA/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Create Docker Image') {
            steps {
                bat 'docker build -t lab-2-30-pos:local POV-JAVA'
            }
        }

        stage('Run') {
            steps {
                bat 'powershell.exe -NoProfile -ExecutionPolicy Bypass -File deploy.ps1'
            }
        }
    }
}
