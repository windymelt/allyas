FROM alpine:3.24.4@sha256:f59abe656b692d901e184be3445e084786602108599d2a51d229c0f5a48c71bf

# libc++-dev is for exception handling
RUN apk add --no-cache bash curl clang libc++-dev alpine-sdk lld musl-dev openjdk17-jre-headless
ARG COURSIER_VERSION=2.1.27
ARG COURSIER_SHA256=8d1e0d684a55c09828b7afda481139472d87a18e0544bb875e2e5e3e300f64b3
RUN curl -fLo /usr/local/bin/coursier "https://github.com/coursier/coursier/releases/download/v${COURSIER_VERSION}/coursier.jar" \
  && echo "${COURSIER_SHA256}  /usr/local/bin/coursier" | sha256sum -c - \
  && chmod +x /usr/local/bin/coursier
RUN coursier install sbt
ENV PATH="$PATH:/root/.local/share/coursier/bin"
WORKDIR /work
