pipeline {
    agent any
    triggers { pollSCM('H/2 * * * *') }
    options { disableConcurrentBuilds() }
    environment {
        APP    = 'shopcalc-108'
        PORT   = '8108'
        REG_NO = 'FA23-BSE-108'
    }
    stages {
        stage('Build') { steps { sh 'mvn -B clean compile' } }
        stage('Test') {
            steps { sh 'mvn -B test' }
            post { always { junit 'target/surefire-reports/*.xml' } }
        }
        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'
                archiveArtifacts artifacts: 'target/shopcalc.jar', fingerprint: true
            }
        }
        stage('Docker image') { steps { sh 'docker build -t $APP:$BUILD_NUMBER .' } }
        stage('Approve') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    input message: "Deploy build ${env.BUILD_NUMBER}?", ok: 'Deploy'
                }
            }
        }
        stage('Deploy') {
            steps {
                sh '''
                  docker rm -f $APP || true
                  docker run -d --name $APP --restart unless-stopped \
                    -e REG_NO=$REG_NO -p $PORT:8080 $APP:$BUILD_NUMBER
                '''
            }
        }
        stage('Smoke test') {
            steps {
                sh '''
                  curl -fsS --retry 15 --retry-delay 2 --retry-all-errors http://localhost:$PORT/health
                  A=$(curl -fsS "http://localhost:$PORT/score?x=5")
                  B=$(curl -fsS "http://localhost:$PORT/score?x=10")
                  echo "score(5)=$A score(10)=$B"
                  test "$A" = "14"
                  test "$B" = "24"
                '''
            }
        }
    }
    post {
        success { echo "SUCCESS: build ${env.BUILD_NUMBER} deployed and verified" }
        failure { echo "FAILURE: build ${env.BUILD_NUMBER} failed, check the red stage" }
        always  { sh 'docker image prune -af --filter label=app=shopcalc-108' }
    }
}
