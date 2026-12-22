import re
P='/home/claude/port/src/main/java/com/example/scapeandrunparasites/client/model/entity/misc/'
for name in ('ModelOrbScary','ModelOrbVoid'):
    p=P+name+'.java'; t=open(p).read()
    m=re.search(r'mainbody\.(?:func_78793_a|setPos)\(([-\d.]+)F?, ?([-\d.]+)F?, ?([-\d.]+)F?\)',t)
    by=float(m.group(2)) if m else 0.0
    render='''    @Override
    public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        float scale = 0.5F;
        float pivotX = this.mainbody.x / 16.0F;
        float pivotY = this.mainbody.y / 16.0F;
        float pivotZ = this.mainbody.z / 16.0F;
        matrixStackIn.pushPose();
        matrixStackIn.translate(pivotX, pivotY, pivotZ);
        matrixStackIn.scale(scale, scale, scale);
        matrixStackIn.translate(-pivotX, -pivotY, -pivotZ);
        this.mainbody.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
        matrixStackIn.popPose();
    }
'''
    t,n=re.subn(r'\n[ \t]*(?:@Override\s*)?public void renderToBuffer\(.*?\n[ \t]*\}\n','\n'+render.replace('\\','\\\\'),t,1,re.S)
    t,n2=re.subn(r'this\.mainbody\.(?:field_82908_p|y) = ([\d.]+)F;(?=\s*\n\s*\})',lambda x:f'this.mainbody.y = {by}F + {x.group(1)}F * 16.0F;',t)
    open(p,'w').write(t); print(name,n,n2,'left',sorted(set(re.findall(r'(?:func|field)_\d+_\w+',t))))
