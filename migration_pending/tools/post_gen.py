import os,re
P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/'
def w(rel,txt):
    os.makedirs(os.path.dirname(P+rel),exist_ok=True); open(P+rel,'w').write(txt)
w('block/IMetaName.java','''package com.example.scapeandrunparasites.block;

public interface IMetaName {
    String getSpecialName(net.minecraft.item.ItemStack stack);
}
''')
w('item/ItemBlockVariant.java','''package com.example.scapeandrunparasites.item;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;

public class ItemBlockVariant extends BlockItem {
    public ItemBlockVariant(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public ItemBlockVariant(Block block) {
        this(block, new Item.Properties());
    }
}
''')
src=open('/tmp/new1109/com/dhanantry/scapeandrunparasites/init/SRPSoundTypes.java').read()
rows=re.findall(r'(\w+) = new SoundType\(([\d.]+F), ([\d.]+F), (\w+\.\w+), (\w+\.\w+), (\w+\.\w+), (\w+\.\w+), (\w+\.\w+)\);',src)
names=re.findall(r'public static final SoundType (\w+);',src)
body=''.join(f'    public static final SoundType {n} = new ForgeSoundType({v}, {p}, {a}, {b}, {c}, {d}, {e});\n' for n,v,p,a,b,c,d,e in rows)
w('init/SRPSoundTypes.java','package com.example.scapeandrunparasites.init;\n\nimport net.minecraft.block.SoundType;\nimport net.minecraftforge.common.util.ForgeSoundType;\n\npublic class SRPSoundTypes {\n'+body+'}\n')
# BlockBase compat ctors
p=P+'block/BlockBase.java'; t=open(p).read()
if 'String name, float hardness' not in t:
    t=t.replace('    protected static AbstractBlock.Properties createProps','''    public BlockBase(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
        this(material, hardness, tickRandom);
    }

    public BlockBase(Material material, String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
        this(material, hardness, tickRandom, resistance);
    }

    protected static AbstractBlock.Properties createProps''',1)
    open(p,'w').write(t)
print('post_gen done; soundtypes',len(rows),'of',len(names))
