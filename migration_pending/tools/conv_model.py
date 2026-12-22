#!/usr/bin/env python3
"""Convert decompiled 1.12.2 (SRG) ModelBase subclasses into 1.16.5 official-mapped EntityModel subclasses (port conventions)."""
import re, sys
TOK = {
 'func_78790_a':'addBox','func_78793_a':'setPos','func_78792_a':'addChild',
 'field_78795_f':'xRot','field_78796_g':'yRot','field_78808_h':'zRot',
 'field_78800_c':'x','field_78797_d':'y','field_78798_e':'z',
 'func_76134_b':'cos','func_76126_a':'sin','field_78090_t':'texWidth','field_78089_u':'texHeight',
 'field_78809_i':'mirror','field_78806_j':'visible','func_78784_a':'texOffs','func_76131_a':'clamp',
 'field_70173_aa':'tickCount','field_70181_x':'yd',
}

OFF={'field_82906_o':'x','field_82908_p':'y','field_82907_q':'z'}
def fix_offsets(t,flags):
    # initial rotation points from setPos in constructor
    init={}
    for m in re.finditer(r'this\.(\w+)\.func_78793_a\(([-\d.Ff]+), ?([-\d.Ff]+), ?([-\d.Ff]+)\);',t):
        init[m.group(1)]={'x':m.group(2),'y':m.group(3),'z':m.group(4)}
    def rep(m):
        tgt,fld,expr=m.group(1),m.group(2),m.group(3).strip()
        ax=OFF[fld]; base=tgt.split('.')[-1]
        b=init.get(base,{}).get(ax)
        if b is None: flags.append('offset-no-base:'+tgt); return m.group(0)
        b=b if b.endswith(('F','f')) else b+'F'
        e=expr if re.fullmatch(r'[\w.]+',expr) else '('+expr+')'
        if re.fullmatch(r'0(\.0)?[Ff]?',expr): return f'{tgt}.{ax} = {b};'
        if re.fullmatch(r'0(\.0)?[Ff]?',b): return f'{tgt}.{ax} = {e} * 16.0F;'
        return f'{tgt}.{ax} = {b} + {e} * 16.0F;'
    t=re.sub(r'([\w.]+)\.(field_8290[678]_[op0q])\s*=\s*([^;]+);',lambda m:rep(m) if m.group(2) in OFF else m.group(0),t)
    t=re.sub(r'([\w.]+)\.field_78807_k\s*=\s*(true|false);',lambda m:f'{m.group(1)}.visible = {"false" if m.group(2)=="true" else "true"};',t)
    t=re.sub(r'([\w.]+)\.field_78807_k\s*=\s*([^;]+);',r'\1.visible = !(\2);',t)
    t=re.sub(r'([\w.]+)\.field_78807_k\b',r'(!\1.visible)',t)
    t=re.sub(r'([\w.]+)\.(field_8290[678]_[op0q])\s*([+-])=\s*([^;]+);',lambda m:f'{m.group(1)}.{OFF.get(m.group(2),"y")} {m.group(3)}= ({m.group(4)}) * 16.0F;',t)
    return t

import os
ENT=set()
for r,_,fs in os.walk('/tmp/new1109/com/dhanantry/scapeandrunparasites/entity'):
    for f in fs:
        if f.endswith('.java'): ENT.add(f[:-5])
def conv(src,name=None):
    flags=[]
    CLASSNAME=(re.search(r'class (\w+)',src) or [0,None])[1]
    t=src.replace('com.dhanantry.scapeandrunparasites','com.example.scapeandrunparasites')
    t=t.replace('import net.minecraft.client.model.ModelRenderer;','import net.minecraft.client.renderer.model.ModelRenderer;')
    # --- render method
    m=re.search(r'\n([ \t]*)public void func_78088_a\([^)]*\) \{\n((?:.*?\n)?)\1\}\n',t,re.S)
    if m:
        body=[l.strip() for l in m.group(2).splitlines() if l.strip()]
        stm=[]
        for l in body:
            if l.startswith('super.func_78088_a') or l.startswith('this.func_78087_a('): continue
            mm=re.fullmatch(r'(.+)\.func_78785_a\(\w+\);',l)
            gl=l.replace('GlStateManager.func_179094_E()','matrixStackIn.pushPose()').replace('GlStateManager.func_179121_F()','matrixStackIn.popPose()')
            gl=re.sub(r'GlStateManager\.(?:func_179139_a|func_179152_a)\(([^,]+), ([^,]+), ([^)]+)\)',r'matrixStackIn.scale((float)(\1), (float)(\2), (float)(\3))',gl)
            gl=re.sub(r'GlStateManager\.(?:func_179109_b|func_179137_b)\(([^,]+), ([^,]+), ([^)]+)\)',r'matrixStackIn.translate(\1, \2, \3)',gl)
            if gl!=l or l.startswith(('double ','float ')): stm.append('        '+gl); continue
            if 'GlStateManager' in l: continue
            if mm: stm.append('        '+mm.group(1)+'.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);')
            else: flags.append('render-stmt:'+l[:60]); stm.append('        '+l)
        new=('\n    @Override\n    public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {\n'+'\n'.join(stm)+'\n    }\n')
        t=t[:m.start()]+new+t[m.end():]
    ent='Entity'
    # --- anim / prepare methods
    def anim(name, newname, sigf):
        nonlocal t, ent
        m=re.search(r'\n([ \t]*)public void '+name+r'\(([^)]*)\) \{\n((?:.*?\n)?)\1\}\n',t,re.S)
        if not m: return None
        params=[p.strip().split() for p in m.group(2).split(',')]
        body=m.group(3).rstrip('\n').split('\n') if m.group(3) else []
        last=params[-1][1] if name=='func_78087_a' else params[0][1]   # entity param name
        cast=None; nb=[]
        for l in body:
            c=re.fullmatch(r'\s*(\w+) (\w+) = \(\1\)'+last+';',l)
            if c: cast=(c.group(1),c.group(2)); continue
            if re.match(r'\s*super\.'+name,l): continue
            nb.append(l)
        typ,var=(cast if cast else ('Entity' if name=='func_78087_a' else 'LivingEntity',last))
        if name=='func_78087_a':
            ent=typ
            nm=CLASSNAME
            if typ in ('EntityParasiteBase','Entity') and nm and nm.startswith('Model') and 'Entity'+nm[5:] in ENT: ent=typ='Entity'+nm[5:]
        txt='\n'.join(nb)
        if not cast: txt=txt
        floats=[p[1] for p in params if p[0]=='float']
        if name=='func_78087_a' and re.search(r'\b'+floats[-1]+r'\b',txt): flags.append('uses-scaleFactor')
        if re.search(r'\b'+last+r'\b',txt) and cast: flags.append('still-refs-entityIn')
        sig=sigf(typ,var,floats)
        new='\n    @Override\n    public void '+newname+'('+sig+') {\n'+re.sub(r'(?m)^   ','    ',txt)+'\n    }\n'
        t=t[:m.start()]+new+t[m.end():]
        return typ
    anim('func_78087_a','setupAnim',lambda ty,v,f:f'{ty} {v}, float {f[0]}, float {f[1]}, float {f[2]}, float {f[3]}, float {f[4]}')
    anim('func_78086_a','prepareMobModel',lambda ty,v,f:f'{ty} {v}, float {f[0]}, float {f[1]}, float {f[2]}')
    # --- class header generic
    t=re.sub(r'(class \w+ extends )(ModelSRP|SRPModelBiped|ModelBase)\b(?!<)',lambda m:m.group(1)+m.group(2)+('<'+ent+'>' if m.group(2)=='ModelSRP' else ''),t,1)
    t=fix_offsets(t,flags)
    for k,v in TOK.items(): t=re.sub(r'\b'+k+r'\b',v,t)
    # imports
    imps=[]
    if 'MatrixStack' in t: imps.append('import com.mojang.blaze3d.matrix.MatrixStack;')
    if 'IVertexBuilder' in t: imps.append('import com.mojang.blaze3d.vertex.IVertexBuilder;')
    if 'LivingEntity' in t and 'import net.minecraft.entity.LivingEntity;' not in t: imps.append('import net.minecraft.entity.LivingEntity;')
    t=t.replace('import net.minecraft.entity.EntityLivingBase;\n','')
    t=re.sub(r'import net\.minecraftforge\.fml\.relauncher\.\w+;\n','',t); t=re.sub(r'[ \t]*@SideOnly\(Side\.CLIENT\)\n','',t)
    if imps:
        t=re.sub(r'(package [^\n]+;\n\n)',lambda m:m.group(1)+'\n'.join(imps)+'\n',t,1)
    # custom render helpers: (Entity .., float f5) { X.func_78785_a(f5); }
    def helper(m):
        body=re.sub(r'([\w.]+)\.func_78785_a\(\w+\);',r'\1.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);',m.group(3))
        return f'{m.group(1)}public void {m.group(2)}(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {{\n{body}{m.group(1)}}}\n'
    t=re.sub(r'([ \t]*)public void (\w+)\(Entity \w+, (?:float \w+, )+float \w+\) \{\n((?:[ \t]*[\w.]+\.func_78785_a\(\w+\);\n)+)\1\}\n',helper,t)
    if 'uses-scaleFactor' in flags:
        t=re.sub(r'(public void setupAnim\([^)]*\) \{\n)',r'\1        float scaleFactor = 0.0625F;\n',t,1); flags.remove('uses-scaleFactor')
    if 'still-refs-entityIn' in flags:
        m2=re.search(r'public void setupAnim\(\w+ (\w+),',t)
        if m2:
            a=t.index('public void setupAnim'); t=t[:a]+re.sub(r'\bentityIn\b',m2.group(1),t[a:]); flags.remove('still-refs-entityIn')
    if 'MatrixStack' in t and 'import com.mojang.blaze3d.matrix.MatrixStack;' not in t:
        t=re.sub(r'(package [^\n]+;\n\n)',r'\1import com.mojang.blaze3d.matrix.MatrixStack;\nimport com.mojang.blaze3d.vertex.IVertexBuilder;\n',t,1)
    left=sorted(set(re.findall(r'\b(?:func|field)_\d+_\w+',t)))
    if left: flags.append('unmapped:'+','.join(left))
    # reindent 3->4 spaces (decompiler indent)
    t='\n'.join(re.sub(r'^((?:   )+)',lambda m:'    '*(len(m.group(1))//3),l) for l in t.split('\n'))
    return t,flags
if __name__=='__main__':
    s=open(sys.argv[1]).read(); o,f=conv(s); sys.stdout.write(o); print('FLAGS',f,file=sys.stderr)
