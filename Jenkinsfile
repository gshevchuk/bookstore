pipeline {
  agent any

  options {
    timestamps()
    ansiColor('xterm')
    buildDiscarder(logRotator(numToKeepStr: '20'))
    disableConcurrentBuilds()
  }

  parameters {
    string(name: 'BASE_URL', defaultValue: 'https://fakerestapi.azurewebsites.net', description: 'Base URL for API under test')
  }

  environment {
    IMAGE = 'bookstore-tests:jenkins'
    CONTAINER_NAME = 'bookstore-tests-runner'
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Build test image') {
      steps {
        sh 'docker build -t ${IMAGE} .'
      }
    }

    stage('Run tests in container') {
      steps {
        sh '''
          set -euxo pipefail
          rm -rf target || true
          docker rm -f ${CONTAINER_NAME} || true
          docker run --name ${CONTAINER_NAME} -e BASE_URL=${BASE_URL} ${IMAGE} || true

          # Ensure workspace target directory exists
          mkdir -p target
          # Copy surefire reports out of the container even if tests failed
          docker cp ${CONTAINER_NAME}:/app/target/surefire-reports ./target/surefire-reports || true
          # Also copy the whole target for convenience (may include test-classes, etc.)
          docker cp ${CONTAINER_NAME}:/app/target/testng-results.xml ./target/testng-results.xml || true
          # Remove container
          docker rm -f ${CONTAINER_NAME} || true
        '''
      }
      post {
        always {
          script {
            def surefirePath = 'target/surefire-reports/*.xml'
            def hasReports = fileExists('target/surefire-reports')
            if (hasReports) {
              junit testResults: surefirePath, allowEmptyResults: true
              archiveArtifacts artifacts: 'target/surefire-reports/**', fingerprint: true, onlyIfSuccessful: false
            } else {
              echo "No surefire-reports found at ${pwd()}/target/surefire-reports"
            }
          }
        }
      }
    }
  }

  post {
    always {
      echo 'Pipeline finished.'
    }
  }
}
