from PIL import Image, ImageDraw, ImageFilter, ImageFont
import numpy as np, math
S=1024
def grad(c0,c1,size=S,radial=False,center=(.5,.4)):
    if radial:
        y,x=np.mgrid[0:size,0:size]/size; d=np.clip(np.sqrt((x-center[0])**2+(y-center[1])**2)/0.75,0,1)[...,None]
    else:
        d=np.linspace(0,1,size)[:,None,None]*np.ones((1,size,1))
    c=np.array(c0)*(1-d)+np.array(c1)*d
    return Image.fromarray(c.astype(np.uint8),'RGB').convert('RGBA')
def gold(size=S): return grad((255,232,160),(214,146,48),size)
def paint(base,mask,fill):
    if isinstance(fill,tuple): fill=Image.new('RGBA',base.size,fill+(255,) if len(fill)==3 else fill)
    return Image.composite(fill,base,mask)
def glow(base,mask,color,r,k=.6):
    g=mask.filter(ImageFilter.GaussianBlur(r)).point(lambda v:int(v*k))
    return paint(base,g,color)
def shape(f):
    m=Image.new('L',(S,S),0); f(ImageDraw.Draw(m)); return m
def finish(img,name):
    mask=shape(lambda d:d.rounded_rectangle([0,0,S-1,S-1],radius=S*.22,fill=255))
    out=Image.new('RGBA',(S,S),(0,0,0,0)); out.paste(img,(0,0),mask)
    out.save(name+'.png'); return out
NAVY=((32,48,86),(8,12,28))
# 1 arched window (current)
cur=Image.open('/tmp/icon/icon1024.png').convert('RGBA')
# 2 V monogram that is also an open book, a small cross above
def v_book():
    b=grad(*NAVY,radial=True)
    m=shape(lambda d:(d.polygon([(S*.18,S*.36),(S*.5,S*.80),(S*.5,S*.70),(S*.27,S*.38)],fill=255),
                      d.polygon([(S*.82,S*.36),(S*.5,S*.80),(S*.5,S*.70),(S*.73,S*.38)],fill=255)))
    pages=shape(lambda d:(d.polygon([(S*.30,S*.40),(S*.5,S*.68),(S*.5,S*.50),(S*.33,S*.33)],fill=255),
                          d.polygon([(S*.70,S*.40),(S*.5,S*.68),(S*.5,S*.50),(S*.67,S*.33)],fill=255)))
    b=glow(b,m,(255,180,80),40,.5)
    b=paint(b,pages,(250,238,214)); b=paint(b,m,gold())
    cr=shape(lambda d:(d.rounded_rectangle([S*.485,S*.14,S*.515,S*.33],radius=8,fill=255),d.rounded_rectangle([S*.43,S*.19,S*.57,S*.22],radius=8,fill=255)))
    b=glow(b,cr,(255,200,110),20,.7); b=paint(b,cr,gold())
    return finish(b,'2_vbook')
# 3 home with a lit doorway and dawn rays
def home_dawn():
    b=grad((60,40,90),(250,150,80))
    sun=shape(lambda d:d.ellipse([S*.3,S*.5,S*.7,S*.9],fill=255))
    b=glow(b,sun,(255,220,150),60,.9); b=paint(b,sun,(255,214,140))
    hills=shape(lambda d:d.rectangle([0,S*.72,S,S],fill=255))
    b=paint(b,hills,(40,30,60))
    house=shape(lambda d:d.polygon([(S*.26,S*.50),(S*.5,S*.28),(S*.74,S*.50),(S*.74,S*.76),(S*.26,S*.76)],fill=255))
    b=paint(b,house,(255,250,240))
    door=shape(lambda d:(d.rectangle([S*.44,S*.58,S*.56,S*.76],fill=255),d.ellipse([S*.44,S*.52,S*.56,S*.64],fill=255)))
    b=paint(b,door,(255,170,60))
    roof=shape(lambda d:d.line([(S*.20,S*.53),(S*.5,S*.26),(S*.80,S*.53)],fill=255,width=int(S*.045),joint='curve'))
    b=paint(b,roof,gold())
    return finish(b,'3_homedawn')
# 4 four app tiles; the gaps between them form a cross
def tiles_cross():
    b=grad((250,246,236),(232,222,200))
    g=S*.06; L,T,R,B=S*.2,S*.2,S*.8,S*.8; mx=(L+R)/2; my=T+(B-T)*.42
    def t(d,box,fill): d.rounded_rectangle(box,radius=S*.06,fill=fill)
    for box,col in [([L,T,mx-g/2,my-g/2],(242,182,64)),([mx+g/2,T,R,my-g/2],(36,52,92)),([L,my+g/2,mx-g/2,B],(36,52,92)),([mx+g/2,my+g/2,R,B],(36,52,92))]:
        m=shape(lambda d:t(d,box,255)); b=glow(b,m,(0,0,0),18,.25); b=paint(b,m,col)
    return finish(b,'4_tilescross')
# 5 a candle flame inside an arch: light at home
def flame():
    b=grad(*NAVY,radial=True,center=(.5,.55))
    arch=shape(lambda d:(d.pieslice([S*.24,S*.16,S*.76,S*.68],180,360,fill=255),d.rectangle([S*.24,S*.42,S*.76,S*.84],fill=255)))
    inner=shape(lambda d:(d.pieslice([S*.29,S*.21,S*.71,S*.63],180,360,fill=255),d.rectangle([S*.29,S*.42,S*.71,S*.84],fill=255)))
    ring=Image.fromarray(np.clip(np.array(arch).astype(int)-np.array(inner),0,255).astype(np.uint8))
    b=paint(b,ring,gold())
    fl=Image.new('L',(S,S),0); d=ImageDraw.Draw(fl)
    pts=[]
    for i in range(200):
        t=i/199*2*math.pi; x=math.sin(t)*math.sin(t/2)**1.2*.09; y=-math.cos(t)
        pts.append((S*.5+x*S,S*.52+y*S*.15))
    d.polygon(pts,fill=255)
    b=glow(b,fl,(255,170,60),70,.9); b=paint(b,fl,grad((255,250,220),(255,150,40)))
    core=fl.resize((S//2,S//2)).resize((S,S)).filter(ImageFilter.GaussianBlur(8))
    candle=shape(lambda d:d.rounded_rectangle([S*.44,S*.68,S*.56,S*.84],radius=10,fill=255))
    b=paint(b,candle,(246,238,224))
    return finish(b,'5_flame')
# 6 sunrise behind a hill with a small cross: a window on the day
def sunrise():
    b=grad((40,70,140),(255,190,120))
    sun=shape(lambda d:d.ellipse([S*.28,S*.38,S*.72,S*.82],fill=255))
    b=glow(b,sun,(255,230,170),80,.9); b=paint(b,sun,(255,226,160))
    hill=shape(lambda d:d.ellipse([-S*.3,S*.62,S*1.3,S*1.5],fill=255))
    b=paint(b,hill,grad((52,90,70),(20,40,32)))
    cr=shape(lambda d:(d.rectangle([S*.493,S*.47,S*.507,S*.63],fill=255),d.rectangle([S*.465,S*.51,S*.535,S*.525],fill=255)))
    b=paint(b,cr,(30,40,40))
    return finish(b,'6_sunrise')
outs=[cur,v_book(),home_dawn(),tiles_cross(),flame(),sunrise()]
names=['1  Lit window (now)','2  V + open book','3  Home at dawn','4  Tiles forming a cross','5  Candle in an arch','6  Sunrise & cross']
sheet=Image.new('RGB',(3*380+40,2*480+30),(24,26,32)); d=ImageDraw.Draw(sheet)
try: f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
except: f=None
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+(i%3)*380+30; y=20+(i//3)*480
    t=o.resize((300,300),Image.LANCZOS); sheet.paste(t,(x,y),t)
    sm=o.resize((72,72),Image.LANCZOS); sheet.paste(sm,(x+114,y+370),sm)
    d.text((x,y+318),n,fill=(235,235,240),font=f)
sheet.save('/tmp/icons2/options.png')
