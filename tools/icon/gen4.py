exec(open('gen.py').read().split('# 1 arched window')[0])
def dot(b,cx,cy,rr,lit,dim,k=1.0):
    m=shape(lambda d:d.ellipse([cx-rr,cy-rr,cx+rr,cy+rr],fill=255))
    if lit: b=glow(b,m,(255,176,64),rr*.9,.55+.35*k); return paint(b,m,gold())
    return paint(b,m,dim) if dim else b
TALLV={(0,0),(4,0),(0,1),(4,1),(1,2),(3,2),(1,3),(3,3),(2,4)}
def grid_tall(name,bg=((18,22,34),(6,8,14)),dim=(60,72,98)):
    b=grad(*bg); step=.125; r=.045
    for i in range(5):
        for j in range(5):
            b=dot(b,S*(.25+step*j),S*(.25+step*i),S*r,(j,i) in TALLV,dim,i/4)
    return finish(b,name)
def v_only(name,grow=False):
    b=grad((18,22,34),(6,8,14),radial=True)
    pts=[]
    for t in range(3):
        f=t/3
        pts.append((.24+(.5-.24)*f,.27+(.73-.27)*f,f)); pts.append((.76-(.76-.5)*f,.27+(.73-.27)*f,f))
    pts.append((.5,.73,1.0))
    for x,y,f in pts:
        r=.048 if not grow else .036+.026*f
        b=dot(b,S*x,S*y,S*r,True,None,f)
    return finish(b,name)
a=grid_tall('vd_a'); bb=v_only('vd_b'); c=v_only('vd_c',grow=True)
d=grid_tall('vd_d',bg=((250,246,238),(226,218,202)),dim=(212,204,190))
outs=[a,bb,c,d]; names=['A  Grid, V lit','B  V of dots','C  Dots grow to the point','D  Light version']
sheet=Image.new('RGB',(4*340+40,470),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',22)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+i*340+20; y=20
    t=o.resize((280,280),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+296),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+60+k*95,y+345+(72-sz)//2),sm)
sheet.save('/tmp/icons2/v_dots.png')
