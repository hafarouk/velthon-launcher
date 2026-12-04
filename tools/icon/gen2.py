exec(open('gen.py').read().split('# 1 arched window')[0])
import math
def ring(d,box,w,fill=255):
    d.ellipse(box,fill=fill); x0,y0,x1,y1=box; d.ellipse([x0+w,y0+w,x1-w,y1-w],fill=0)
# 1 V monogram: two rounded strokes, one gold, one soft blue, overlapping at the base
def v_mono():
    b=grad((30,44,84),(10,14,30),radial=True)
    l=shape(lambda d:d.line([(S*.28,S*.27),(S*.5,S*.73)],fill=255,width=int(S*.13)))
    l=Image.composite(l,Image.new('L',(S,S),0),shape(lambda d:d.rectangle([0,0,S,S],fill=255)))
    r=shape(lambda d:d.line([(S*.72,S*.27),(S*.5,S*.73)],fill=255,width=int(S*.13)))
    caps=shape(lambda d:[d.ellipse([x-S*.065,y-S*.065,x+S*.065,y+S*.065],fill=255) for x,y in [(S*.28,S*.27),(S*.72,S*.27),(S*.5,S*.73)]])
    from PIL import ImageChops
    L=ImageChops.lighter(l,shape(lambda d:[d.ellipse([x-S*.065,y-S*.065,x+S*.065,y+S*.065],fill=255) for x,y in [(S*.28,S*.27),(S*.5,S*.73)]]))
    R=ImageChops.lighter(r,shape(lambda d:[d.ellipse([x-S*.065,y-S*.065,x+S*.065,y+S*.065],fill=255) for x,y in [(S*.72,S*.27),(S*.5,S*.73)]]))
    b=glow(b,ImageChops.lighter(L,R),(255,190,90),40,.45)
    b=paint(b,R,grad((140,200,255),(70,120,230)))
    b=paint(b,L,gold())
    return finish(b,'n1_vmono')
# 2 grid of nine dots, one lit: "open what you need"
def dots():
    b=grad((18,22,34),(6,8,14))
    for i in range(3):
        for j in range(3):
            cx=S*(.3+.2*j); cy=S*(.3+.2*i); r=S*.065
            m=shape(lambda d:d.ellipse([cx-r,cy-r,cx+r,cy+r],fill=255))
            if (i,j)==(1,1):
                b=glow(b,m,(255,180,70),50,.9); b=paint(b,m,gold())
            else: b=paint(b,m,(70,84,110))
    return finish(b,'n2_dots')
# 3 a window on a calm horizon: sky, sun, water — no frame cross
def horizon():
    b=grad((255,170,120),(110,90,170))
    sun=shape(lambda d:d.ellipse([S*.34,S*.32,S*.66,S*.64],fill=255))
    b=glow(b,sun,(255,230,180),70,.8); b=paint(b,sun,(255,236,200))
    water=shape(lambda d:d.rectangle([0,S*.56,S,S],fill=255))
    b=paint(b,water,grad((70,80,150),(24,30,70)))
    for k in range(5):
        y=S*(.62+k*.06); w=S*(.18-k*.025)
        m=shape(lambda d:d.rounded_rectangle([S*.5-w,y,S*.5+w,y+S*.012],radius=6,fill=255))
        b=paint(b,m,(255,220,180,160))
    return finish(b,'n3_horizon')
# 4 an orbit: a ring with a bright moon on it — quick, alive
def orbit():
    b=grad((24,30,60),(6,8,20),radial=True)
    m=shape(lambda d:ring(d,[S*.22,S*.22,S*.78,S*.78],S*.045))
    b=paint(b,m,(90,110,170))
    core=shape(lambda d:d.ellipse([S*.40,S*.40,S*.60,S*.60],fill=255))
    b=glow(b,core,(120,170,255),40,.7); b=paint(b,core,grad((190,220,255),(90,140,240)))
    a=-.7; px=S*.5+math.cos(a)*S*.255; py=S*.5+math.sin(a)*S*.255
    moon=shape(lambda d:d.ellipse([px-S*.065,py-S*.065,px+S*.065,py+S*.065],fill=255))
    b=glow(b,moon,(255,190,90),40,.9); b=paint(b,moon,gold())
    return finish(b,'n4_orbit')
# 5 three home pages stacked, the front one with a tiny app grid
def pages():
    b=grad((238,242,250),(200,210,230))
    cols=[(160,176,210),(110,130,180),(36,52,92)]
    for k in range(3):
        o=S*(.08*(2-k))
        box=[S*.28+o*.0-o*.3,S*.20+o*.0+(2-k)*0,S*.72-o*.3,S*.80-o*.0]
        box=[S*.30-(2-k)*S*.0+ (2-k)*S*.06, S*.22-(2-k)*S*.05, S*.70+(2-k)*S*.06, S*.78-(2-k)*S*.05]
        m=shape(lambda d:d.rounded_rectangle([S*.26+k*S*.0,S*.24,S*.66,S*.80],radius=S*.07,fill=255))
        m=m.transform((S,S),Image.AFFINE,(1,0,-(2-k)*S*.055+S*.04,0,1,(2-k)*S*.045-S*.035))
        b=glow(b,m,(0,0,0),24,.2); b=paint(b,m,cols[k])
    for i in range(3):
        for j in range(3):
            x=S*(.32+.11*j)+S*.0; y=S*(.33+.11*i)
            dm=shape(lambda d:d.rounded_rectangle([x,y,x+S*.07,y+S*.07],radius=S*.02,fill=255))
            dm=dm.transform((S,S),Image.AFFINE,(1,0,S*.04,0,1,-S*.035))
            b=paint(b,dm,(242,182,64) if (i,j)==(0,0) else (90,110,160))
    return finish(b,'n5_pages')
# 6 a swipe up: an upward stroke that turns into a V-shaped arrow
def swipe():
    b=grad((255,190,80),(232,120,60))
    m=shape(lambda d:(d.line([(S*.5,S*.78),(S*.5,S*.32)],fill=255,width=int(S*.09)),
                      d.line([(S*.3,S*.5),(S*.5,S*.3),(S*.7,S*.5)],fill=255,width=int(S*.09),joint='curve'),
                      d.ellipse([S*.455,S*.735,S*.545,S*.825],fill=255),
                      d.ellipse([S*.255,S*.455,S*.345,S*.545],fill=255),d.ellipse([S*.655,S*.455,S*.745,S*.545],fill=255)))
    b=glow(b,m,(120,40,0),30,.35); b=paint(b,m,(255,252,244))
    return finish(b,'n6_swipe')
outs=[v_mono(),dots(),horizon(),orbit(),pages(),swipe()]
names=['1  V monogram','2  Nine dots, one lit','3  Calm horizon','4  Orbit','5  Home pages','6  Swipe up']
sheet=Image.new('RGB',(3*380+40,2*480+30),(24,26,32)); d=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+(i%3)*380+30; y=20+(i//3)*480
    t=o.resize((300,300),Image.LANCZOS); sheet.paste(t,(x,y),t)
    sm=o.resize((72,72),Image.LANCZOS); sheet.paste(sm,(x+114,y+370),sm)
    d.text((x,y+318),n,fill=(235,235,240),font=f)
sheet.save('/tmp/icons2/options2.png')
