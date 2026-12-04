exec(open('gen4.py').read().split('def grid_tall')[0])
def bgdark(): return grad((22,28,46),(6,8,16),radial=True)
def vpts(n=5,top=.30,bot=.72,half=.26):   # straight V: n dots, odd
    k=n//2; pts=[]
    for i in range(k+1):
        f=i/k; y=top+(bot-top)*f
        pts.append((.5-half*(1-f),y,f))
        if i<k: pts.append((.5+half*(1-f),y,f))
    return pts
def line(b,p,q,w,col):
    m=shape(lambda d:d.line([(S*p[0],S*p[1]),(S*q[0],S*q[1])],fill=255,width=int(S*w)))
    return paint(b,m,col)
# 1 constellation: five gold dots joined by thin lines
def d1():
    b=bgdark(); P=vpts()
    L=sorted([p for p in P if p[0]<.5],key=lambda p:p[1])+[P[-1]]; R=sorted([p for p in P if p[0]>.5],key=lambda p:p[1])+[P[-1]]
    for arm in (L,R):
        for a,c in zip(arm,arm[1:]): b=line(b,a,c,.012,(200,150,70))
    for x,y,f in P: b=dot(b,S*x,S*y,S*.045,True,None,f)
    # a few faint stars
    for x,y in [(.2,.2),(.82,.22),(.75,.8),(.25,.78),(.6,.15)]:
        b=dot(b,S*x,S*y,S*.008,False,(120,130,160))
    return finish(b,'d1')
# 2 dots growing toward the point, warm gradient
def d2():
    b=grad((255,196,110),(214,98,60))
    for x,y,f in vpts(7,.26,.74,.28):
        rr=S*(.03+.04*f); m=shape(lambda d:d.ellipse([S*x-rr,S*y-rr,S*x+rr,S*y+rr],fill=255))
        b=glow(b,m,(120,40,10),14,.3); b=paint(b,m,(255,252,244))
    return finish(b,'d2')
# 3 rounded app tiles instead of dots
def d3():
    b=bgdark()
    for x,y,f in vpts(5,.3,.72,.25):
        h=S*.052; m=shape(lambda d:d.rounded_rectangle([S*x-h,S*y-h,S*x+h,S*y+h],radius=S*.022,fill=255))
        b=glow(b,m,(255,176,64),22,.4+.4*f); b=paint(b,m,gold())
    return finish(b,'d3')
# 4 two-tone: left arm gold, right arm blue, point white
def d4():
    b=bgdark()
    for x,y,f in vpts(7,.27,.73,.27):
        rr=S*.05; m=shape(lambda d:d.ellipse([S*x-rr,S*y-rr,S*x+rr,S*y+rr],fill=255))
        if f==1: b=glow(b,m,(255,255,255),30,.5); b=paint(b,m,(250,248,240))
        elif x<.5: b=glow(b,m,(255,176,64),24,.5); b=paint(b,m,gold())
        else: b=glow(b,m,(90,150,255),24,.5); b=paint(b,m,grad((150,200,255),(80,130,235)))
    return finish(b,'d4')
# 5 light: navy dots, gold point, cream background
def d5():
    b=grad((252,248,240),(230,222,206))
    for x,y,f in vpts(7,.27,.73,.27):
        rr=S*.05; m=shape(lambda d:d.ellipse([S*x-rr,S*y-rr,S*x+rr,S*y+rr],fill=255))
        b=glow(b,m,(0,0,0),16,.18)
        b=paint(b,m,gold() if f==1 else (36,52,92))
    return finish(b,'d5')
# 6 a trail: dots fade in from the top and land bright at the point
def d6():
    b=bgdark()
    for x,y,f in vpts(7,.26,.74,.27):
        rr=S*.046; m=shape(lambda d:d.ellipse([S*x-rr,S*y-rr,S*x+rr,S*y+rr],fill=255))
        a=.25+.75*f**1.3
        if f==1: b=glow(b,m,(255,176,64),40,.9)
        b=paint(b,m.point(lambda v:int(v*a)),gold())
    return finish(b,'d6')
outs=[d1(),d2(),d3(),d4(),d5(),d6()]
names=['1  Constellation','2  Grow to the point','3  App tiles','4  Two-tone arms','5  Light & navy','6  Fade to the point']
sheet=Image.new('RGB',(3*380+40,2*480+30),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+(i%3)*380+30; y=20+(i//3)*480
    t=o.resize((300,300),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+318),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+70+k*95,y+370+(72-sz)//2),sm)
sheet.save('/tmp/icons2/v_designs.png')
