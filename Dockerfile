FROM icr.io/appcafe/open-liberty:full-java21-openj9-ubi

# アプリケーションとサーバー設定をコピー
COPY --chown=1001:0 target/api-exp.war /config/apps/
COPY --chown=1001:0 src/main/liberty/config/server.xml /config/

# OpenLiberty設定を実行
RUN configure.sh
