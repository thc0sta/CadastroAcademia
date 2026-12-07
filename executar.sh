#!/bin/sh
cd "$(dirname "$0")"
mkdir -p lib out
JAR=lib/mysql-connector-j-8.4.0.jar
if [ ! -f "$JAR" ]; then
    echo "Baixando o driver do MySQL..."
    curl -L -o "$JAR" https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar || exit 1
fi
javac -encoding UTF-8 -cp "lib/*" -d out src/academia/*.java || exit 1
java -cp "out:lib/*" academia.TelaCadastroAluno
