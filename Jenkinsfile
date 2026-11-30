pipeline {
    agent {
        label 'windows-java21-agent'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    parameters {
        booleanParam(name: 'RUN_INTEGRATION_TESTS', defaultValue: true, description: 'Выполнять интеграционные тесты (Failsafe)')
        booleanParam(name: 'GENERATE_COVERAGE', defaultValue: true, description: 'Формировать отчет JaCoCo')
        booleanParam(name: 'ARCHIVE_JAR', defaultValue: true, description: 'Архивировать собранный JAR')
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Получение исходного кода из Git'
                checkout scm
            }
        }

        stage('Toolchain') {
            steps {
                echo 'Проверка Java'
                bat 'java -version'
                echo 'Проверка Maven'
                bat 'mvn -version'
                echo 'Проверка Git'
                bat 'git --version'
            }
        }

        stage('Build') {
            steps {
                echo 'Компиляция и упаковка (без тестов)'
                bat 'mvn -B -ntp clean compile'
            }
        }

        stage('Unit Tests') {
            steps {
                echo 'Запуск модульных тестов'
                bat 'mvn -B -ntp test'
            }
        }

        stage('Integration Tests') {
            when {
                expression { params.RUN_INTEGRATION_TESTS }
            }
            steps {
                echo 'Запуск интеграционных тестов'
                bat 'mvn -B -ntp failsafe:integration-test failsafe:verify'
            }
        }

        stage('JaCoCo Coverage') {
            when {
                expression { params.GENERATE_COVERAGE }
            }
            steps {
                echo 'Генерация отчета JaCoCo'
                bat 'mvn -B -ntp jacoco:report'
            }
        }

        stage('Package') {
            steps {
                echo 'Упаковка JAR-файла'
                bat 'mvn -B -ntp package -DskipTests'
            }
        }
    }

    post {
        always {
            junit(
                allowEmptyResults: true,
                testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml'
            )
            archiveArtifacts(
                artifacts: 'target/surefire-reports/**,target/failsafe-reports/**,target/site/**',
                allowEmptyArchive: true
            )
        }

        success {
            script {
                if (params.ARCHIVE_JAR) {
                    archiveArtifacts(
                        artifacts: 'target/task-manager-cicd-1.0.0.jar',
                        fingerprint: true
                    )
                } else {
                    echo 'Архивирование JAR отключено параметром ARCHIVE_JAR'
                }
            }
        }

        failure {
            echo 'Pipeline завершился с ошибкой.'
        }
        unstable {
            echo 'Pipeline имеет статус UNSTABLE.'
        }
    }
}