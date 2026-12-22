import os,re
R='/home/claude/port/src/main/java'; n=0
for r,_,fs in os.walk(R):
    for f in fs:
        if f.endswith('.java'):
            p=os.path.join(r,f); t=open(p).read()
            if 'apply manually' in t:
                open(p,'w').write(re.sub(r'// <<<<<<< SRP-1\.10\.9.*?// >>>>>>>\n?','',t,flags=re.S)); n+=1
print('stripped unresolved hunk blocks in',n,'files (port logic kept)')
