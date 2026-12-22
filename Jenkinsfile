pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout()
        buildDiscarder(logRotator(numToKeepStr: '10', artifactNumToKeepStr: '5'))
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        APP_NAME = 'shopcalc-200'
        HOST_PORT = '8200'
        REG_NO = 'FA23-BSE-200'
    }

    stages {
        stage('Build') {
            steps {
                checkout scm
                sh 'mvn -B -DskipTests compile'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml'
                }
            }
        }
        stage('Package') {
            steps {
                sh 'mvn -B -DskipTests package'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }
        stage('Docker image') {
            steps {
                sh 'docker build -t "$APP_NAME:$BUILD_NUMBER" .'
            }
        }
        stage('Manual approval') {
            options {
                timeout(time: 10, unit: 'MINUTES')
            }
            steps {
                input message: 'Deploy this tested Docker image to EC2?', ok: 'Deploy'
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                    set -eu
                    docker rm -f "$APP_NAME" 2>/dev/null || true
                    docker run -d --restart unless-stopped \\
                        --name "$APP_NAME" \\
                        -e REG_NO="$REG_NO" \\
                        -p "$HOST_PORT:8080" \\
                        "$APP_NAME:$BUILD_NUMBER"
                '''
            }
        }
        stage('Smoke test') {
            steps {
                sh '''
                    set -eu
                    base="http://127.0.0.1:$HOST_PORT"
                    for i in $(seq 1 20); do
                        if curl --silent --fail --max-time 2 "$base/health" >/dev/null; then
                            break
                        fi
                        sleep 2
                    done
                    curl --fail --silent --show-error --max-time 5 "$base/health"
                    for pair in 5:25 -3:-7; do
                        x=${pair%%:*}
                        expected=${pair#*:}
                        actual=$(curl --fail --silent --show-error --max-time 5 "$base/score?x=$x")
                        echo "score($x): expected=$expected, actual=$actual"
                        test "$actual" = "$expected" || exit 1
                    done
                '''
            }
        }
    }
    post {
        success {
            echo "SUCCESS: ${env.APP_NAME} build #${env.BUILD_NUMBER} deployed and passed both smoke tests."
        }
        failure {
            echo "FAILURE: build #${env.BUILD_NUMBER} failed; inspect the failed stage."
        }
        always {
            sh 'docker image prune -af --filter label=org.opencontainers.image.title=shopcalc || true'
        }
    }
}
