pipeline {
    agent any

    parameters {
        choice(name: 'SRODOWISKO', choices: ['dev', 'prod'], description: 'Gdzie wdrozyc aplikacje')
        booleanParam(name: 'SYMULUJ_BLAD', defaultValue: false, description: 'Celowo psuje wdrozenie zeby pokazac rollback')
    }

    environment {
        IMAGE = 'biblioteka'
        // wersja = 1.0.numer_builda
        WERSJA = "1.0.${BUILD_NUMBER}"
        // dev na 8081, prod na 8082 (8080 zajmuje jenkins)
        APP_PORT = "${params.SRODOWISKO == 'prod' ? '8082' : '8081'}"
        PROJEKT = "biblioteka-${params.SRODOWISKO}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Testy') {
            steps {
                // testy w kontenerze z mavenem, nie trzeba instalowac mavena na komputerze
                sh 'mkdir -p "$HOME/.m2" && docker run --rm -v "$WORKSPACE":/app -v "$HOME/.m2":/root/.m2 -w /app maven:3.9-eclipse-temurin-17 mvn -B test'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Budowanie obrazu') {
            steps {
                script {
                    def obraz = docker.build("${IMAGE}:${WERSJA}")
                    obraz.tag('latest')
                }
            }
        }

        stage('Wdrozenie') {
            steps {
                script {
                    // zapamietujemy jaka wersja dziala teraz, zeby moc do niej wrocic
                    env.POPRZEDNIA_WERSJA = sh(
                        script: "docker inspect -f '{{.Config.Image}}' ${PROJEKT}-app-1 2>/dev/null | cut -d: -f2",
                        returnStdout: true
                    ).trim() ?: 'brak'
                    echo "Poprzednia wersja: ${env.POPRZEDNIA_WERSJA}"

                    def port = params.SYMULUJ_BLAD ? '9999' : '8080'
                    sh "APP_VERSION=${WERSJA} APP_ENV=${params.SRODOWISKO} APP_PORT=${APP_PORT} SERVER_PORT=${port} docker compose -p ${PROJEKT} up -d"
                }
            }
        }

        stage('Sprawdzenie (smoke test)') {
            steps {
                sh '''
                    for i in $(seq 1 20); do
                        if curl -s http://localhost:$APP_PORT/actuator/health | grep -q UP; then
                            echo "Aplikacja dziala na porcie $APP_PORT"
                            exit 0
                        fi
                        echo "czekam na aplikacje... ($i)"
                        sleep 3
                    done
                    echo "Aplikacja nie odpowiada!"
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo "Wdrozono wersje ${WERSJA} na ${params.SRODOWISKO}: http://localhost:${APP_PORT}"
        }
        failure {
            script {
                // rollback - wracamy do poprzedniej wersji jesli jakas byla
                if (env.POPRZEDNIA_WERSJA && env.POPRZEDNIA_WERSJA != 'brak') {
                    echo "Blad! Przywracam poprzednia wersje: ${env.POPRZEDNIA_WERSJA}"
                    sh "APP_VERSION=${env.POPRZEDNIA_WERSJA} APP_ENV=${params.SRODOWISKO} APP_PORT=${APP_PORT} docker compose -p ${PROJEKT} up -d"
                } else {
                    echo 'Blad, ale nie ma poprzedniej wersji do przywrocenia'
                }
            }
        }
    }
}
