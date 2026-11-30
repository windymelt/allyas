#!/bin/sh

set -eux

docker build -t ally-builder .
# label=disable: on SELinux hosts the container cannot read the bind mount
# otherwise.
# The build runs as root inside the container. Afterwards the files it created
# are handed to the owner of the working tree as the container sees it, so a
# rootful daemon does not leave root-owned files behind. Under a rootless
# daemon the tree already appears as root-owned and is left untouched.
docker run --rm --security-opt label=disable -v "$PWD":/work \
  -e LINKFLAGS=-static \
  ally-builder:latest \
  sh -c 'status=0
    sh /work/build.sh || status=$?
    owner=$(stat -c %u:%g /work)
    [ "$owner" = 0:0 ] || find /work -user 0 -exec chown -h "$owner" {} +
    exit $status'
