#!/usr/bin/env python3
"""SRG/1.12.2 -> 1.16.5 (official) source transpiler for the SRP port. Usage as module: conv(src)->(text, unresolved_names, leftover_srg)"""
import re, os, json, collections, subprocess, sys
HOME='/home/claude'; PORT=HOME+'/port/src/main/java/'; NEWSRC='/tmp/new1109/com/dhanantry/scapeandrunparasites/'
LEARN=json.load(open(HOME+'/tools/learned_map.json'))
exec(open(HOME+'/tools/manual_maps.py').read())   # defines CLS, MAN, FIELD_RX, KEEP_IMPORT
KW={'null','true','false','new','return','if','this','super','int','float','double','boolean','long','void','else','for','while','class'}
SRG={k:v for k,v in LEARN['srg'].items() if v not in KW}; SRG.update(MAN)
# --- import table from port
_imp=collections.defaultdict(collections.Counter)
for r,_,fs in os.walk(PORT):
    for f in fs:
        if not f.endswith('.java'): continue
        for m in re.finditer(r'^import (static )?([\w.]+)\.(\w+);',open(os.path.join(r,f)).read(),re.M):
            if m.group(1): continue
            _imp[m.group(3)][m.group(2)]+=1
IMP={k:v.most_common(1)[0][0] for k,v in _imp.items()}
IMP.update(IMP_EXTRA)
# mod classes (port + 1.10.9 tree)
def modscan(root,base,override=False):
    for r,_,fs in os.walk(root):
        for f in fs:
            if f.endswith('.java'):
                rel=os.path.relpath(r,root).replace('/','.')
                pkg='com.example.scapeandrunparasites'+('' if rel=='.' else '.'+rel)
                (IMP.__setitem__(f[:-5],pkg) if override else IMP.setdefault(f[:-5],pkg))
modscan(NEWSRC,'')
modscan(PORT+'com/example/scapeandrunparasites','',True)
for k,v in list(IMP.items()):
    if v.endswith('.tileentity'): IMP[k]=v[:-11]+'.entity.tile'
for k,v in MOD_OVERRIDE.items(): IMP[k]=v

ATTR={'field_111267_a':'MAX_HEALTH','field_188791_g':'ARMOR','field_111263_d':'MOVEMENT_SPEED','field_111264_e':'ATTACK_DAMAGE','field_111266_c':'KNOCKBACK_RESISTANCE',
 'field_111265_b':'FOLLOW_RANGE','field_188790_f':'ATTACK_SPEED','field_189429_h':'ARMOR_TOUGHNESS','field_193334_e':'FLYING_SPEED','field_188792_h':'LUCK'}
_ENTREG={}
def entreg():
    if _ENTREG: return _ENTREG
    for base in (PORT+'com/example/scapeandrunparasites/init/SRPEntities.java',):
        for m in re.finditer(r'RegistryObject<EntityType<(\w+)>> (\w+) =',open(base).read()): _ENTREG[m.group(1)]=m.group(2)
    p=HOME+'/tools/entity_registry.json'
    if os.path.exists(p): _ENTREG.update(json.load(open(p)))
    return _ENTREG
_SUPERHAS={}
def super_has_attr(name):
    if name in _SUPERHAS: return _SUPERHAS[name]
    r=False
    for root,_,fs in os.walk(NEWSRC+'entity'):
        if name+'.java' in fs:
            r='func_110147_ax' in open(os.path.join(root,name+'.java'),errors='replace').read(); break
    _SUPERHAS[name]=r; return r
def entity_rewrites(t):
    m=re.search(r'public (abstract )?class (Entity\w+) extends (\w+)',t)
    if not m: return t
    abstract,cname,sup=m.group(1),m.group(2),m.group(3)
    # constructor(World)
    def ctor(mm):
        indent,w,body=mm.group(1),mm.group(2),mm.group(3)
        body=re.sub(r'^\s*this\.func_70105_a\([^;]*\);\n','',body,flags=re.M)
        body=re.sub(r'super\('+w+r'\);','super(type, '+w+');',body,1)
        out=f'{indent}public {cname}(EntityType<? extends {cname}> type, World {w}) {{{body}{indent}}}\n'
        if not abstract:
            reg=entreg().get(cname)
            out+=f'{indent}\n{indent}public {cname}(World {w}) {{\n{indent}   this(SRPEntities.{reg or "TODO_"+cname}.get(), {w});\n{indent}}}\n'
        return out
    t=re.sub(r'([ \t]*)public '+cname+r'\(World (\w+)\) \{(\n[^\n]*super\(\2\);.*?\n)\1\}\n',ctor,t,1,re.S)
    # attributes
    def attrs(mm):
        indent,body=mm.group(1),mm.group(2)
        calls=re.findall(r'this\.func_110148_a\(SharedMonsterAttributes\.(field_\d+_\w+)\)\.func_111128_a\(([^;]*)\);',body)
        if sup=='Entity' or not sup.startswith('Entity'): base='MonsterEntity.createMonsterAttributes()'
        elif super_has_attr(sup): base=sup+'.createAttributes()'
        else: base='EntityParasiteBase.createDefaultParasiteAttributes()'
        adds=''.join(f'\n{indent}      .add(Attributes.{ATTR.get(a,a)}, {v})' for a,v in calls)
        return f'{indent}public static AttributeModifierMap.MutableAttribute createAttributes() {{\n{indent}   return {base}{adds};\n{indent}}}\n'
    t=re.sub(r'([ \t]*)(?:protected|public) void func_110147_ax\(\) \{\n[ \t]*super\.func_110147_ax\(\);\n(.*?)\n\1\}\n',attrs,t,1,re.S)
    return t
JAVA_OK=re.compile(r'^(java|javax)\.')
_REGF=None
def regfields():
    global _REGF
    if _REGF is not None: return _REGF
    _REGF={}
    for cls in ('SRPBlocks','SRPItems','SRPPotions','SRPSounds','SRPEntities'):
        names=set()
        p=PORT+'com/example/scapeandrunparasites/init/'+cls+'.java'
        if os.path.exists(p): names|=set(re.findall(r'RegistryObject<[^>]*(?:<[^>]*>)?[^>]*> (\w+) =',open(p).read()))
        q=NEWSRC+'init/'+cls+'.java'
        if os.path.exists(q): names|=set(re.findall(r'public static [\w<>\[\]]+ (\w+)\s*(?:;|=)',open(q).read()))
        extra=HOME+'/tools/regfields_'+cls+'.txt'
        if os.path.exists(extra): names|=set(open(extra).read().split())
        _REGF[cls]=names
    return _REGF
def regget(t):
    rf=regfields()
    def rep(m):
        c,n=m.group(1),m.group(2)
        return f'{c}.{n}.get()' if n in rf[c] else m.group(0)
    return re.sub(r'\b(SRPBlocks|SRPItems|SRPPotions|SRPSounds|SRPEntities)\.(\w+)\b(?!\s*\.get\(\))(?!\s*\()',rep,t)
def conv(src, pkg_hint=None):
    t=src
    m=re.search(r'^package ([\w.]+);',t,re.M)
    pkg=(m.group(1).replace('com.dhanantry','com.example') if m else '')
    pkg=pkg.replace('.tileentity','.entity.tile')
    # strip package/imports; remember java.* imports
    keep=[l for l in re.findall(r'^import [\w.*]+;',t,re.M) if JAVA_OK.match(l[7:])]
    t=re.sub(r'^(package|import) [^\n]*\n','',t,flags=re.M)
    t=t.replace('com.dhanantry','com.example')
    # class renames (word-boundary, but not inside qualified mod names)
    t=re.sub(r'@SideOnly\(Side\.CLIENT\)','@OnlyIn(Dist.CLIENT)',t)
    for a,b in CLS.items(): t=re.sub(r'(?<![\w.])'+re.escape(a)+r'\b',b,t)
    t=entity_rewrites(t)
    # special field rewrites
    for rx,rep in FIELD_RX: t=re.sub(rx,rep,t)
    # srg ids
    def srg(m):
        k=m.group(0); return SRG.get(k,k)
    t=re.sub(r'\b(?:func|field)_\d+_\w+',srg,t)
    # reindent 3->4
    t=regget(t)
    leftover=sorted(set(re.findall(r'\b(?:func|field)_\d+_\w+',t)))
    # imports
    declared=set(re.findall(r'\b(?:class|interface|enum)\s+(\w+)',t))
    used=set(re.findall(r'\b([A-Z][A-Za-z0-9_]*)\b',re.sub(r'"[^"\n]*"','""',t)))
    imps=set(keep); unresolved=[]
    inner=set(re.findall(r'\b([A-Z]\w*)\.\w',t))
    for u in sorted(used):
        if u in declared or u in ('String','Object','Math','Integer','Float','Double','Long','Boolean','Byte','Short','Character','Exception','Override','Deprecated','Runnable','Iterable','Number','Thread','System','Class','Enum','Void','Throwable','RuntimeException','Comparable','StringBuilder','SuppressWarnings','FunctionalInterface','Iterator','Cloneable','Error','Record','CharSequence','InterruptedException','NullPointerException','IllegalArgumentException','IllegalStateException','ClassCastException','ArithmeticException','AutoCloseable','SafeVarargs'): continue
        if u.isupper() and len(u)>1 and u not in IMP: continue    # constants
        if re.fullmatch(r'[A-Z0-9_]+',u): continue
        fq=IMP.get(u)
        if fq is None:
            if any(i.endswith('.'+u+';') for i in keep): continue
            unresolved.append(u); continue
        if fq==pkg: continue
        imps.add(f'import {fq}.{u};')
    head=f'package {pkg};\n\n' + '\n'.join(sorted(imps)) + ('\n\n' if imps else '\n')
    return head+t.lstrip('\n'), unresolved, leftover
if __name__=='__main__':
    o,u,l=conv(open(sys.argv[1]).read()); sys.stdout.write(o); print('UNRESOLVED',u,'LEFT',l,file=sys.stderr)
