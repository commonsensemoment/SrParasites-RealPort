#!/bin/bash
set -e
cd /home/claude/port && cp src/main/java/com/example/scapeandrunparasites/init/SRPSounds.java /tmp/SRPSounds.keep
git checkout -q -- src/main/java && git clean -fdq src/main/java
cp /tmp/SRPSounds.keep src/main/java/com/example/scapeandrunparasites/init/SRPSounds.java
cd /home/claude
rm -rf port/migration_pending/unapplied
for p in entity block item world util network potion compatibility bestiary tileentity events advancements recipes gui container phase feature client; do
  python3 tools/apply.py $p 2>&1 | head -2 | tr '\n' ' ' | cut -c1-200; echo " <- $p"; done
cd port && git checkout -q HEAD -- src/main/java/com/example/scapeandrunparasites/block/BlockSlabDouble.java src/main/java/com/example/scapeandrunparasites/block/BlockSlabHalf.java 2>/dev/null; cd ..
python3 tools/apply_config.py
python3 tools/gen_entities.py
python3 tools/patch_entities.py
python3 tools/post_gen.py
python3 tools/conv_manual.py
python3 tools/fix_orbs.py
python3 tools/gen_registries.py
python3 tools/renames.py
python3 tools/fix_hitbox.py
python3 tools/msg_convert.py
python3 tools/wire.py
python3 tools/fixups.py
python3 tools/loot.py
python3 tools/fix_blockstates.py
python3 tools/wire_render.py
