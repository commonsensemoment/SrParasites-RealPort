import os,re,json
P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/init/SRPBlocks.java'
D='/home/claude/port/src/main/resources/data/srparasites/loot_tables/blocks/'
os.makedirs(D,exist_ok=True); n=0
for name,cls in re.findall(r'(?:registerWithItem|register)\("([a-z0-9_.]+)",\s*\(\) -> new (\w+)',open(P).read()):
    f=D+name+'.json'
    if os.path.exists(f): continue
    entry={"type":"minecraft:item","name":"srparasites:"+name}
    if 'Slab' in cls:
        entry["functions"]=[{"function":"minecraft:set_count","count":2,"conditions":[{"condition":"minecraft:block_state_property","block":"srparasites:"+name,"properties":{"type":"double"}}]},{"function":"minecraft:explosion_decay"}]
        pool={"rolls":1,"entries":[entry]}
    else:
        pool={"rolls":1,"entries":[entry],"conditions":[{"condition":"minecraft:survives_explosion"}]}
    json.dump({"type":"minecraft:block","pools":[pool]},open(f,'w'),indent=2); n+=1
print('loot tables written',n)
