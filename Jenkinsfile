pipeline {
    agent any
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Test and Package') {
            steps { sh 'sh mvnw -B clean package' }
        }
        stage('Archive JAR') {
            steps { archiveArtifacts artifacts: 'target/devops-final-1.0.0.jar', fingerprint: true }
        }
        stage('Publish to Nexus') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'nexus-credentials', usernameVariable: 'NEXUS_USER', passwordVariable: 'NEXUS_PASSWORD')]) {
                    sh '''
                      set +x
                      base=http://nexus:8081/repository/maven-releases/com/sam/devops-final/1.0.0
                      curl --fail --show-error --silent -u "$NEXUS_USER:$NEXUS_PASSWORD" --upload-file target/devops-final-1.0.0.jar "$base/devops-final-1.0.0.jar"
                      curl --fail --show-error --silent -u "$NEXUS_USER:$NEXUS_PASSWORD" --upload-file pom.xml "$base/devops-final-1.0.0.pom"
                      echo "Published JAR and POM to Nexus"
                    '''
                }
            }
        }
    }
}
