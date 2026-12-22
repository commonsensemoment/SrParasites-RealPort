#!/bin/bash
# reset Java to checkpoint + sounds, then re-run applies for the given prefixes
cd /home/claude/port && cp src/main/java/com/example/scapeandrunparasites/init/SRPSounds.java /tmp/SRPSounds.keep
git checkout -q -- src/main/java && git clean -fdq src/main/java
cp /tmp/SRPSounds.keep src/main/java/com/example/scapeandrunparasites/init/SRPSounds.java
cd /home/claude
for p in "$@"; do python3 tools/apply.py $p 2>&1 | head -2 | tr '\n' ' ' | cut -c1-110; echo " <- $p"; done
cd /home/claude && python3 tools/apply_config.py
