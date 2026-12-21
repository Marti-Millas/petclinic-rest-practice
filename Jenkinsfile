pipeline {
    agent any

    environment {
        SONAR_HOST_URL = 'http://sonarqube:9000'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build, Test & JaCoCo') {
            steps {
                sh 'chmod +x ./mvnw && ./mvnw clean verify jacoco:report'
            }
        }
        stage('SonarQube Scan') {
            steps {
                withCredentials([string(credentialsId: 'sonar-backend-token', variable: 'SONAR_TOKEN')]) {
                    sh '''
                        ./mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                          -Dsonar.projectKey=petclinic-backend \
                          -Dsonar.host.url=${SONAR_HOST_URL} \
                          -Dsonar.token=${SONAR_TOKEN} \
                          -Dsonar.qualitygate.wait=true
                    '''
                }
            }
        }
        stage('Start Backend & Health Check') {
            steps {
                sh '''
                    fuser -k 9966/tcp 2>/dev/null || true
                    sleep 2
                    nohup java -jar target/*.jar > backend.log 2>&1 &
                    for i in $(seq 1 30); do
                        if curl -sf http://localhost:9966/petclinic/actuator/health || curl -sf http://localhost:9966/petclinic/api/owners; then
                            echo "Backend ready"
                            exit 0
                        fi
                        sleep 2
                    done
                    cat backend.log
                    exit 1
                '''
            }
        }
        stage('API Tests (Newman)') {
            steps {
                sh '''
                    mkdir -p api-tests/reports
                    newman run api-tests/PetClinic.postman_collection.json \
                      -e api-tests/Jenkins.postman_environment.json \
                      -r cli,htmlextra \
                      --reporter-htmlextra-export api-tests/reports/newman-report.html
                '''
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/site/jacoco/**,backend.log,api-tests/reports/**', allowEmptyArchive: true
        }
    }
}
