exec(open('gen.py').read().split('# 1 arched window')[0])
import math
from PIL import ImageChops
def poly(pts): return shape(lambda d:d.polygon([(S*x,S*y) for x,y in pts],fill=255))
# 1 origami V: folded paper planes in two tones
def origami():
    b=grad((24,32,58),(8,10,22),radial=True)
    b=paint(b,poly([(.18,.26),(.38,.26),(.5,.56),(.5,.78)]),grad((255,226,150),(232,160,60)))
    b=paint(b,poly([(.38,.26),(.5,.56),(.5,.78)]),(196,128,40))
    b=paint(b,poly([(.82,.26),(.62,.26),(.5,.56),(.5,.78)]),grad((150,196,255),(70,120,230)))
    b=paint(b,poly([(.62,.26),(.5,.56),(.5,.78)]),(52,92,190))
    return finish(b,'e1')
# 2 day and night: a circle split, sun half and moon half
def daynight():
    b=grad((236,240,248),(200,208,226))
    L=shape(lambda d:d.pieslice([S*.22,S*.22,S*.78,S*.78],90,270,fill=255))
    R=shape(lambda d:d.pieslice([S*.22,S*.22,S*.78,S*.78],270,90,fill=255))
    b=glow(b,shape(lambda d:d.ellipse([S*.22,S*.22,S*.78,S*.78],fill=255)),(0,0,0),30,.18)
    b=paint(b,L,grad((255,214,110),(246,150,60))); b=paint(b,R,grad((60,80,150),(22,30,70)))
    cut=shape(lambda d:d.ellipse([S*.56,S*.36,S*.70,S*.50],fill=255))
    moon=ImageChops.subtract(shape(lambda d:d.ellipse([S*.53,S*.33,S*.69,S*.49],fill=255)),shape(lambda d:d.ellipse([S*.57,S*.30,S*.73,S*.46],fill=255)))
    b=paint(b,moon,(250,244,226))
    for k in range(3):
        x=S*(.31+.05*k); y=S*(.62-.07*k); r=S*.012
        b=paint(b,shape(lambda d:d.ellipse([x-r,y-r,x+r,y+r],fill=255)),(255,250,230))
    return finish(b,'e2')
# 3 isometric cube made of rounded tiles (a home with its apps)
def cube():
    b=grad((30,36,60),(10,12,24))
    c=(.5,.5); s=.24; h=s*math.sin(math.pi/6)
    top=[(c[0],c[1]-s),(c[0]+s*math.cos(math.pi/6),c[1]-h),(c[0],c[1]),(c[0]-s*math.cos(math.pi/6),c[1]-h)]
    lf=[(c[0]-s*math.cos(math.pi/6),c[1]-h),(c[0],c[1]),(c[0],c[1]+s),(c[0]-s*math.cos(math.pi/6),c[1]+h)]
    rt=[(c[0]+s*math.cos(math.pi/6),c[1]-h),(c[0],c[1]),(c[0],c[1]+s),(c[0]+s*math.cos(math.pi/6),c[1]+h)]
    b=glow(b,poly(top+[lf[3],lf[2],rt[3]]),(255,170,60),50,.35)
    b=paint(b,poly(top),grad((255,232,160),(240,176,70))); b=paint(b,poly(lf),(70,96,160)); b=paint(b,poly(rt),(40,58,110))
    # seams: 2x2 tiles on each face
    for face,col in [(top,(200,140,50)),(lf,(46,66,120)),(rt,(26,40,84))]:
        a,b2,c2,d2=face
        mid1=((a[0]+b2[0])/2,(a[1]+b2[1])/2); mid3=((c2[0]+d2[0])/2,(c2[1]+d2[1])/2)
        mid2=((b2[0]+c2[0])/2,(b2[1]+c2[1])/2); mid4=((d2[0]+a[0])/2,(d2[1]+a[1])/2)
        for p,q in [(mid1,mid3),(mid2,mid4)]:
            b=paint(b,shape(lambda d:d.line([(S*p[0],S*p[1]),(S*q[0],S*q[1])],fill=255,width=int(S*.014))),col)
    return finish(b,'e3')
# 4 two overlapping lenses: soft overlap glows
def lens():
    b=grad((14,18,32),(4,6,12))
    A=shape(lambda d:d.ellipse([S*.18,S*.28,S*.62,S*.72],fill=255)); B=shape(lambda d:d.ellipse([S*.38,S*.28,S*.82,S*.72],fill=255))
    b=paint(b,A,(242,170,70)); b=paint(b,B,(70,120,230))
    o=ImageChops.multiply(A,B); b=glow(b,o,(255,250,230),30,.6); b=paint(b,o,(255,246,224))
    return finish(b,'e4')
# 5 an open door with warm light spilling out: coming home
def compass():
    b=grad((26,34,62),(8,10,22))
    frame=poly([(.34,.20),(.66,.20),(.66,.74),(.34,.74)])
    b=glow(b,frame,(255,170,60),60,.6); b=paint(b,frame,grad((255,236,180),(250,170,70)))
    spill=poly([(.34,.74),(.66,.74),(.86,.90),(.14,.90)]); b=paint(b,spill.filter(ImageFilter.GaussianBlur(6)).point(lambda v:int(v*.55)),(255,190,100))
    door=poly([(.34,.20),(.47,.25),(.47,.79),(.34,.74)]); b=paint(b,door,(40,56,100))
    k=S*.012; b=paint(b,shape(lambda d:d.ellipse([S*.44-k,S*.50-k,S*.44+k,S*.50+k],fill=255)),(255,210,120))
    return finish(b,'e5')
# 6 layered hills with a sun: calm wallpaper as an icon, flat
def hills():
    b=grad((160,210,240),(236,240,226))
    sun=shape(lambda d:d.ellipse([S*.56,S*.22,S*.76,S*.42],fill=255)); b=paint(b,sun,(255,214,120))
    for k,(y,col) in enumerate([(.55,(120,170,150)),(.64,(70,130,110)),(.74,(40,90,80))]):
        m=shape(lambda d:d.ellipse([-S*.4+k*S*.25,S*y,S*1.0+k*S*.25,S*(y+.9)],fill=255))
        b=paint(b,m,col)
    return finish(b,'e6')
outs=[origami(),daynight(),cube(),lens(),compass(),hills()]
names=['1  Folded paper V','2  Day & night','3  Cube of tiles','4  Two lenses','5  Open door','6  Calm hills']
sheet=Image.new('RGB',(3*380+40,2*480+30),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+(i%3)*380+30; y=20+(i//3)*480
    t=o.resize((300,300),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+318),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+70+k*95,y+370+(72-sz)//2),sm)
sheet.save('/tmp/icons2/new_designs.png')
