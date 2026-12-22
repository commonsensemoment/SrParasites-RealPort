import sys,re,os,subprocess
sys.path.insert(0,'/home/claude/tools'); import jport
SRC='/home/claude/srp12'; O='com/dhanantry/scapeandrunparasites/util/config/'; P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/util/config/'
def git(*a): return subprocess.run(['git','-C',SRC]+list(a),capture_output=True,text=True).stdout
FIELD=re.compile(r'^(\s*)public static ([\w<>\[\], ]+?) (\w+)(?: = (.*))?;\s*$')
def fields(t):
    d={}; order=[]
    for l in t.split('\n'):
        m=FIELD.match(l)
        if m: d[m.group(3)]=(m.group(2),m.group(4),l.strip()); order.append(m.group(3))
    return d,order
norm=lambda v: re.sub(r'\s+','',re.sub(r'\((?:double|float|int)\)','',re.sub(r'(\d\.\d+)[fFdD]\b',r'\1',v or '')))
tot=dict(added=0,changed=0,removed=0)
for name in ('SRPConfig','SRPConfigBlockConversions','SRPConfigMobs','SRPConfigSystems','SRPConfigWorld'):
    rel=O+name+'.java'
    base,_,_=jport.conv(git('show','e96c4bb:'+rel)); new,_,_=jport.conv(git('show','64c3c4a:'+rel))
    bf,_=fields(base); nf,norder=fields(new)
    pth=P+name+'.java'
    port=open(pth).read().split('\n') if os.path.exists(pth) else ['package com.example.scapeandrunparasites.util.config;','','public class '+name+' {','}','']
    pf={}
    for i,l in enumerate(port):
        m=FIELD.match(l)
        if m: pf[m.group(3)]=i
    out=port[:]
    # changed / removed
    for k,(ty,val,line) in bf.items():
        if k in nf and k in pf and norm(nf[k][1])!=norm(val):
            out[pf[k]]='   '+nf[k][2]; tot['changed']+=1
        elif k not in nf and k in pf:
            out[pf[k]]=None; tot['removed']+=1
    # additions: insert after the previous field (in new order) that exists in port
    ins={}
    last=None
    for k in norder:
        if k in pf: last=k
        elif k not in bf:
            ins.setdefault(last,[]).append('   '+nf[k][2]); tot['added']+=1
        # fields in base but missing from port are skipped
    res=[]
    first=[ins.get(None,[])]
    res+=ins.get(None,[]) if False else []
    inv={v:k for k,v in pf.items()}
    for i,l in enumerate(out):
        if l is None: continue
        res.append(l)
        if i in inv and inv[i] in ins: res+=ins[inv[i]]
    if None in ins:   # fields before first existing port field: put right after class header
        j=next(i for i,l in enumerate(res) if re.match(r'public class',l))
        res[j+1:j+1]=ins[None]
    open(P+name+'.java','w').write('\n'.join(res))
print(tot)
