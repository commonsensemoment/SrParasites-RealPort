import os,re,sys,collections
sys.path.insert(0,'/home/claude/tools'); from member_merge import split_class,key
R='/home/claude/port/src/main/java'
REMOVE={'func_149686_d','func_149662_c','func_180664_k','func_180660_a','func_149745_a','func_180651_a','func_176201_c','func_190946_v','func_149721_r'}
NAMES={'func_178787_e':'add','field_82339_as':'alpha','field_70552_h':'rCol','field_70553_i':'gCol','field_70551_j':'bCol','field_70544_f':'quadSize','field_70547_e':'lifetime','field_70546_d':'age','field_70545_g':'gravity',
'field_187129_i':'xd','field_187130_j':'yd','field_187131_k':'zd','field_187126_f':'x','field_187127_g':'y','field_187128_h':'z','field_187123_c':'xo','field_187124_d':'yo','field_187125_e':'zo','func_189213_a':'tick','func_187112_i':'remove',
'field_146129_i':'y','field_146128_h':'x','field_146120_f':'width','field_146121_g':'height','field_146125_m':'visible','field_146123_n':'isHovered','field_146124_l':'active',
'field_71474_y':'options','field_74351_w':'keyUp','field_74368_y':'keyDown','field_74370_x':'keyLeft','field_74366_z':'keyRight','field_74314_A':'keyJump','field_74311_E':'keyShift','field_71466_p':'font',
'func_174887_a_':'getField','func_174885_b':'setField','func_174890_g':'getFieldCount','field_75645_e':'speedModifier','func_146180_a':'setValue','func_146179_b':'getValue','func_147706_e':'currentEffect',
'func_147118_V':'getSoundManager','func_188566_a':'exists','func_191745_a':'renderButton','func_146276_q_':'renderBackground','func_73729_b':'blit','func_73733_a':'fillGradient','func_175065_a':'drawShadow','field_78288_b':'lineHeight',
'field_147000_g':'imageHeight','field_146999_f':'imageWidth','field_147003_i':'leftPos','field_147009_r':'topPos','field_71460_t':'gameRenderer','func_75146_a':'addSlot',
'func_192039_O':'getAdvancements','func_192747_a':'getOrStartProgress','func_184102_h':'getServer','func_191949_aK':'getAdvancements','func_192778_a':'getAdvancement',
'func_70301_a':'getItem','func_70302_i_':'getContainerSize','func_70299_a':'setItem','func_70298_a':'removeItem','func_70304_b':'removeItemNoUpdate','func_191420_l':'isEmpty','func_70441_a':'add','func_71019_a':'drop','func_190916_E':'getCount',
'func_176210_f':'getId','func_176220_d':'stateById','func_177227_a':'getProperties','func_185188_a':'setPotion','func_180632_j':'registerDefaultState','field_176227_L':'stateDefinition','func_177621_b':'any',
'field_181709_i':'POSITION_TEX_COLOR','field_181707_g':'POSITION_TEX','field_181706_f':'POSITION_COLOR','field_181705_e':'POSITION','func_146283_a':'renderTooltip','field_146126_j':'getMessage()',
}
NAMES.update({'func_72431_c': 'cross', 'func_110139_bj': 'getAbsorptionAmount', 'func_151237_a': 'clamp', 'func_77626_a': 'getUseDuration', 'func_185334_h': 'immutable', 'func_192750_a': 'award', 'func_78326_a': 'getGuiScaledWidth', 'func_78328_b': 'getGuiScaledHeight', 'func_78325_e': 'getGuiScale', 'func_187428_a': 'blendFuncSeparate', 'func_179143_c': 'depthFunc', 'func_152125_a': 'blit', 'func_185514_i': 'mayPlaceOn', 'func_75135_a': 'moveItemStackTo', 'field_148161_k': 'minecraft', 'func_150307_f': 'getString', 'field_151100_aR': 'BONE_MEAL', 'field_151068_bn': 'POTION', 'field_151045_i': 'DIAMOND', 'field_151042_j': 'IRON_INGOT', 'field_151043_k': 'GOLD_INGOT', 'field_151069_bo': 'GLASS_BOTTLE', 'field_151131_as': 'WATER_BUCKET', 'field_151133_ar': 'BUCKET', 'field_151103_aS': 'BONE', 'field_151054_z': 'BOWL', 'field_151055_y': 'STICK', 'field_151078_bh': 'ROTTEN_FLESH', 'field_151070_bp': 'SPIDER_EYE', 'field_151007_F': 'STRING', 'field_151008_G': 'FEATHER', 'field_151016_H': 'GUNPOWDER', 'field_151166_bC': 'EMERALD', 'field_151079_bi': 'ENDER_PEARL', 'field_151031_f': 'BOW', 'field_151032_g': 'ARROW', 'field_151044_h': 'COAL', 'field_150350_a': 'AIR', 'field_150340_R': 'GOLD_BLOCK', 'field_150343_Z': 'OBSIDIAN', 'field_150322_A': 'SANDSTONE', 'field_150342_X': 'BOOKSHELF', 'field_150321_G': 'COBWEB', 'field_150395_bd': 'VINE', 'field_150460_al': 'FURNACE', 'field_150486_ae': 'CHEST', 'field_150478_aa': 'TORCH', 'field_150480_ab': 'FIRE', 'field_150434_aF': 'CACTUS', 'field_150424_aL': 'NETHERRACK', 'field_150425_aM': 'SOUL_SAND', 'field_150426_aN': 'GLOWSTONE', 'field_190931_a': 'EMPTY', 'func_77973_b': 'getItem', 'func_82840_a': 'getMaxStackSize'})
NAMES.update({'func_77960_j': 'getDamageValue', 'func_77661_b': 'getUseAnimation', 'func_184598_c': 'startUsingItem', 'func_185141_a': 'isOnCooldown', 'field_71135_a': 'connection', 'func_147364_a': 'teleport', 'field_150403_cj': 'PACKED_ICE', 'field_185512_D': 'FACING', 'func_77654_b': 'finishUsingItem', 'func_71112_a': 'setContainerData', 'func_70003_b': 'hasPermission', 'func_70051_ag': 'isSprinting', 'func_147359_a': 'send', 'func_184592_cb': 'getOffhandItem', 'func_184614_ca': 'getMainHandItem', 'func_176208_a': 'playerWillDestroy', 'func_149739_a': 'getDescriptionId', 'func_82580_o': 'remove', 'func_72942_c': 'addFreshEntity', 'func_72940_L': 'getHeight', 'func_76348_h': 'bypassArmor', 'func_151518_m': 'bypassMagic', 'func_193369_a': 'of', 'func_76220_a': 'isSolid', 'func_94041_b': 'canPlaceItem', 'func_82142_c': 'setInvisible', 'func_74510_a': 'set', 'func_184587_cr': 'isUsingItem', 'func_184607_cu': 'getUseItem', 'func_150309_d': 'getDouble', 'func_186855_b': 'hasUUID', 'func_185473_a': 'getCloneItemStack'})
RX=[
 (r'(\\b[\\w.]+)\\.field_71093_bK\\b',r'SRPSaveData.getDimId(\\1.level)'),
 (r'\\b(?:\\w+)\\.func_72900_e\\((\\w+)\\)',r'\\1.remove()'),
 (r'(?:\b\w+Slab\w*\.)?\bfield_176554_a\b','SlabBlock.TYPE'),
 (r'(?:\b\w+\.)?\bfield_176492_b\) (==|!=) (?:\w+\.)?(?:SlabType|EnumBlockHalf)\.(UPPER|LOWER)',r'DoublePlantBlock.HALF) \1 net.minecraft.state.properties.DoubleBlockHalf.\2'),
 (r'(\w+)\.getItem\(\) == Items\.field_151100_aR && \1\.func_77960_j\(\) == 15',r'\1.getItem() == Items.BONE_MEAL'),
 (r'Item\.func_111206_d\(((?:[^()\[\]]|\[(?:[^\[\]]|\[[^\]]*\])*\])+)\)',r'ForgeRegistries.ITEMS.getValue(new ResourceLocation(\1))'),
 (r'\.field_72313_a\b','.getType()'),
 (r'(?:net\.minecraft\.util\.text\.translation\.)?\bI18n\.func_74838_a\(((?:[^()]|\([^()]*\))*)\)',r'new net.minecraft.util.text.TranslationTextComponent(\1).getString()'),
 (r'new (?:MainWindow|ScaledResolution)\(([\w.]+(?:\(\))?)\)',r'\1.getWindow()'),
 (r'protected boolean func_185514_i\((?:final )?BlockState (\w+)\)',r'protected boolean mayPlaceOn(BlockState \1, net.minecraft.world.IBlockReader worldIn, BlockPos pos)'),
 (r'(\w+)\.func_147117_R\(\)\.func_110572_b\(((?:[^()]|\((?:[^()]|\([^()]*\))*\))*)\)',r'\1.getTextureAtlas(net.minecraft.inventory.container.PlayerContainer.BLOCK_ATLAS).apply(new ResourceLocation(\2))'),
 (r':\s*([\w.]+)\.field_72996_f\)',r': ((net.minecraft.world.server.ServerWorld)\1).getAllEntities())'),
 (r'OpenGlHelper\.field_77476_b\b','33985'),(r'OpenGlHelper\.field_77478_a\b','33984'),
 (r'\.field_73011_w\.natural\(\)','.dimensionType().natural()'),
 (r'(\w+)\.field_71440_d\b',r'\1.getWindow().getScreenHeight()'),(r'(\w+)\.field_71443_c\b',r'\1.getWindow().getScreenWidth()'),
 (r'\.func_77637_a\([\w.]*\)(?=[.;,)])',''),
 (r'(?m)^[ \t]*this\.(?:func_77637_a|func_77625_d|func_149713_g|func_77627_a)\([^;\n]*\);\n',''),
 (r'(\w+)\.func_175684_a\(',r'\1.getBlockTicks().scheduleTick('),
 (r'Minecraft\.func_71386_F\(\)','net.minecraft.util.Util.getMillis()'),
 (r'(?:CommandBase\.)?func_175764_a\(([^,()]+(?:\[[^\]]*\])?), ([^,()]+), ([^()]+?)\)',r'net.minecraft.util.math.MathHelper.clamp(Integer.parseInt(\1), \2, \3)'),
 (r'(?:CommandBase\.)?func_175756_a\(([^,()]+(?:\[[^\]]*\])?), ([^,()]+)\)',r'Math.max(Integer.parseInt(\1), \2)'),
 (r'(?:CommandBase\.)?func_175755_a\(([^,()]+(?:\[[^\]]*\])?)\)',r'Integer.parseInt(\1)'),
 (r'Block\.field_149771_c\.func_148741_d\(',"ForgeRegistries.BLOCKS.containsKey("),(r'Block\.field_149771_c\.func_82594_a\(',"ForgeRegistries.BLOCKS.getValue("),
 (r'Item\.field_150901_e\.func_148741_d\(',"ForgeRegistries.ITEMS.containsKey("),(r'Item\.field_150901_e\.func_82594_a\(',"ForgeRegistries.ITEMS.getValue("),
 (r'\b(?:BlockSlab\.|SlabBlock\.)?field_176554_a, (?:SlabBlock\.)?SlabType\.',"SlabBlock.TYPE, SlabType."),
 (r'(?<![\w.])EnumBlockHalf\b','SlabType'),(r'(?<![\w.])IProperty\b','Property'),
]
IMPS={'SRPSaveData':'com.example.scapeandrunparasites.world.SRPSaveData','DoublePlantBlock':'net.minecraft.block.DoublePlantBlock','ForgeRegistries':'net.minecraftforge.registries.ForgeRegistries','SlabType':'net.minecraft.state.properties.SlabType','Property':'net.minecraft.state.Property','SlabBlock':'net.minecraft.block.SlabBlock',
      'StateContainer':'net.minecraft.state.StateContainer','ResourceLocation':'net.minecraft.util.ResourceLocation','BlockState':'net.minecraft.block.BlockState','Block':'net.minecraft.block.Block','BlockPos':'net.minecraft.util.math.BlockPos','World':'net.minecraft.world.World'}
STATE=re.compile(r'(?:protected|public) BlockStateContainer \w+\(\) \{\s*return new BlockStateContainer\((?:\([\w]+\))?this, (?:new (?:I?Property)(?:<[^>\[\]]*>)?\[\]\{([^{}]*)\}|([^;]*?))\);\s*\}')
PLACE=re.compile(r'public void func_176213_c\((?:final )?World (\w+), (?:final )?BlockPos (\w+), (?:final )?BlockState (\w+)\)')
def fix(t):
    s=split_class(t)
    if s:
        head,mems,tail,end=s
        keep=[m for m in mems if not (key(m)[0]=='method' and key(m)[1] in REMOVE)]
        if len(keep)!=len(mems): t=head+''.join(keep)+tail+end
    t=STATE.sub(lambda m:'protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {\n      builder.add('+(m.group(1) if m.group(1) is not None else m.group(2)).strip()+');\n   }',t)
    pm=PLACE.search(t)
    if pm:
        w,p,st=pm.groups()
        t=PLACE.sub(f'public void onPlace(BlockState {st}, World {w}, BlockPos {p}, BlockState oldState, boolean isMoving)',t)
        t=re.sub(r'super\.func_176213_c\((\w+), (\w+), (\w+)\)',r'super.onPlace(\3, \1, \2, oldState, isMoving)',t)
    for rx,rep in RX: t=re.sub(rx,rep,t)
    t=re.sub(r'\b(?:func|field)_\d+_\w+',lambda m:NAMES.get(m.group(0),m.group(0)),t)
    return t
if __name__=='__main__':
    n=0
    for r,_,fs in os.walk(R):
        for f in fs:
            if not f.endswith('.java'): continue
            p=os.path.join(r,f); o=open(p).read(); t=fix(o)
            if t!=o:
                body=re.sub(r'(?m)^(package|import)[^\n]*\n','',t)
                for name,fq in IMPS.items():
                    if re.search(r'(?<![\w.])'+name+r'\b',body) and not re.search(r'(?m)^import [\w.]+\.'+name+';',t) and f[:-5]!=name:
                        t=re.sub(r'(package [^\n]+;\n)',r'\1\nimport '+fq+';',t,1)
                open(p,'w').write(t); n+=1
    print('fixups applied to',n,'files')
