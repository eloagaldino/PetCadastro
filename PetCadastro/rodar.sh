#!/bin/sh
# Executa o Sistema de Cadastro de Clientes e Animais.
# Uso:  sh rodar.sh      (rode no terminal do sistema, dentro desta pasta)
cd "$(dirname "$0")" || exit 1
mkdir -p lib relatorios

versao_java() {
    "$1" -version 2>&1 | grep -m1 ' version "' | sed -E 's/.*"([0-9]+)\.?([0-9]*).*/\1 \2/' |
        { read a b; if [ "$a" = "1" ]; then echo "$b"; else echo "$a"; fi; }
}

achar_java() {
    for c in "$HOME/jdk17/bin/java" "${JAVA_HOME:+$JAVA_HOME/bin/java}" "$(command -v java 2>/dev/null)"; do
        [ -n "$c" ] && [ -x "$c" ] || continue
        v=$(versao_java "$c")
        if [ -n "$v" ] && [ "$v" -ge 11 ] 2>/dev/null; then echo "$c"; return 0; fi
    done
    return 1
}

JAVA=$(achar_java) || {
    echo ">> Java 11 ou superior não encontrado. Baixando o JDK 17 para ~/jdk17 (uma vez só)..."
    curl -L --fail -o /tmp/jdk17.tar.gz \
        "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse" || {
        echo "Falha ao baixar o JDK. Verifique a internet e tente de novo."; exit 1; }
    mkdir -p "$HOME/jdk17" && tar -xzf /tmp/jdk17.tar.gz -C "$HOME/jdk17" --strip-components=1
    JAVA="$HOME/jdk17/bin/java"
}

# Driver oficial do MySQL (baixa uma vez, confere o SHA-1 do Maven Central)
if ! ls lib/mysql-connector-j-*.jar >/dev/null 2>&1; then
    echo ">> Baixando o driver oficial do MySQL (uma vez só)..."
    URL="https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar"
    if curl -sL --fail -m 120 -o /tmp/mcj.jar "$URL" && curl -sL --fail -m 30 -o /tmp/mcj.sha1 "$URL.sha1" &&
       [ "$(sha1sum /tmp/mcj.jar | cut -d' ' -f1)" = "$(cut -d' ' -f1 /tmp/mcj.sha1 | tr -d '[:space:]')" ]; then
        mv /tmp/mcj.jar lib/mysql-connector-j-8.4.0.jar
    else
        rm -f /tmp/mcj.jar /tmp/mcj.sha1
        echo "   (não foi possível baixar; usando o driver incluído em lib/)"
    fi
fi

echo ">> Iniciando com: $JAVA"
exec "$JAVA" -cp "PetCadastro.jar:lib/*" gui.MainFrame
