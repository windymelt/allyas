#!/bin/sh

# Build script using sbt. Overwrites `./ally` if exists.
# LINKFLAGS (whitespace-separated) is picked up by build.sbt and appended
# to nativeConfig.linkingOptions (used e.g. for `-static` in the Alpine
# container build).

set -eux

SBT_LAUNCH=${SBT_LAUNCH:-sbt}

# --server forces the JVM launcher and skips sbtn (the thin native client).
# sbt 2's sbtn is glibc-linked and does not run on Alpine/musl.
${SBT_LAUNCH} --server -Dsbt.color=never nativeLink

cp target/out/native0.5/scala-3.10.1/ally/ally ./ally
