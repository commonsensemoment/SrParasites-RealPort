# SRP 1.9.21 -> 1.10.9 port, checkpoint 2

Not compiled or run. All Java files parse, and every mod-internal import resolves.

## Done
- Resources migrated; block loot tables generated; slab/wall/button blockstates converted to 1.16.5 properties.
- New and changed 1.10.9 classes brought over. Method-level merge: unchanged methods keep the port's 1.16.5 code, changed/new methods use the 1.10.9 logic.
- Registries (entities, blocks, items, potions, sounds, sound types, tile entity types), renderer and event-handler registration.
- Packets moved to SimpleChannel. Most models converted. Config fields added/updated.

## Known gaps (expect compile errors here)
- 2656 obfuscated 1.12.2 names (func_/field_) remain in 344 files.
- Client GUI, bestiary screens, sky/celestial/weather rendering, shaders and ModelMobilityArmor need real 1.16.5 rewrites.
- Block/item classes still use many 1.12.2 method signatures (use, canSurvive, getShape, placement); block render layers are not registered.
- Containers/screens, particle factories, commands, world generation and biome/spawn registration are not ported to 1.16.5 APIs.
- Custom block drops were replaced with self-drop loot tables; 1.12.2 metadata lookups (getStateFromMeta) need review.
- recipes/: 66 recipes held back (metadata variants / unmapped ore tags).

## tools/
The migration scripts, for reference (paths are sandbox-specific).
