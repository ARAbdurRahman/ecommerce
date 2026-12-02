
pipeline {
    agent any

    tools {
        nodejs 'NodeJS-22'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(
            numToKeepStr: '10'
        ))
    }

    environment {
        // Keep this identical to the Compose project
        // name used when you initially deployed the app.
        COMPOSE_PROJECT_NAME = 'springreactecommerce'
        COMPOSE_FILE = 'docker-compose.yml'
        DB_HOST='ecommerce-mysql',
        DB_PORT='3306',
        DB_ NAME='hrm',
        DB_USER='root'
        JWT_SECRET='4CuFig8kPB1WKEKs2Nk+nhjnWJhXuH0ttTMbB5199c8='
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out e-commerce source code...'
                checkout scm

                sh '''
                    echo "Project directory:"
                    pwd

                    echo "Project files:"
                    ls -la
                '''
            }
        }

        stage('Backend Build and Test') {
            steps {
                dir('backend/ecommerce-backend') {
                    sh '''
                        chmod +x mvnw
                        ./mvnw clean verify
                    '''
                }
            }
            post {
                always {
                    junit(
                        allowEmptyResults: true,
                        testResults: 'backend/ecommerce-backend/target/surefire-reports/*.xml'
                    )
                }
            }
        }

        stage('Frontend Build and Test') {
            steps {
                dir('frontend') {
                    sh '''
                        npm ci
                        npm run build
                    '''
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker --version
                    docker compose version

                    docker compose \
                      -p "$COMPOSE_PROJECT_NAME" \
                      -f "$COMPOSE_FILE" \
                      build backend frontend
                '''
            }
        }

        stage('Deploy Application') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'ecommerce-db-password',
                        variable: 'DB_PASSWORD'
                    ),
                    string(
                        credentialsId: 'ecommerce-jwt-secret',
                        variable: 'JWT_SECRET'
                    )
                ]) {
                    sh '''
                        docker compose \
                          -p "$COMPOSE_PROJECT_NAME" \
                          -f "$COMPOSE_FILE" \
                          up -d --no-deps backend frontend
                    '''
                }
            }
        }

        stage('Deployment Verification') {
            steps {
                sh '''
                    echo "Running application containers:"
                    docker ps

                    echo "Checking frontend response:"
                    curl --retry 10 \
                         --retry-delay 3 \
                         --retry-connrefused \
                         -fsS http://localhost:5173/ \
                         -o /dev/null

                    echo "Frontend is responding."
                '''
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: E-commerce application deployed!'
        }

        failure {
            echo 'FAILED: Check the Jenkins Console Output.'
        }

        always {
            echo 'Jenkins pipeline execution completed.'
        }
    }
}
