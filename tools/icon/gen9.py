exec(open('gen8.py').read().split('# 1 origami')[0])
# 1 a valley: two mountains whose slopes make a V, the sun setting into it
def valley():
    b=grad((255,170,110),(120,80,160))
    sun=shape(lambda d:d.ellipse([S*.38,S*.40,S*.62,S*.64],fill=255)); b=glow(b,sun,(255,220,160),60,.8); b=paint(b,sun,(255,232,180))
    b=paint(b,poly([(-.05,.30),(.5,.78),(-.05,1.05)]),grad((60,50,110),(30,26,60)))
    b=paint(b,poly([(1.05,.30),(.5,.78),(1.05,1.05)]),grad((80,64,130),(36,30,70)))
    b=paint(b,poly([(-.05,.78),(1.05,.78),(1.05,1.05),(-.05,1.05)]),(26,22,52))
    return finish(b,'f1')
# 2 a lighthouse beam across a night sea
def lighthouse():
    b=grad((22,30,60),(6,8,20))
    beam=poly([(.52,.33),(1.05,.12),(1.05,.36)]); b=paint(b,beam.filter(ImageFilter.GaussianBlur(10)).point(lambda v:int(v*.5)),(255,214,130))
    tower=poly([(.44,.36),(.56,.36),(.60,.78),(.40,.78)]); b=paint(b,tower,(242,240,234))
    for y in (.48,.62): b=paint(b,poly([(.44-(y-.36)*.1/.42*0,y),(.56+(y-.36)*.04/.42,y),(.565+(y-.36)*.04/.42,y+.05),(.435-(y-.36)*.04/.42,y+.05)]),(220,80,70))
    lamp=shape(lambda d:d.rounded_rectangle([S*.45,S*.28,S*.55,S*.36],radius=8,fill=255)); b=glow(b,lamp,(255,200,100),30,.9); b=paint(b,lamp,(255,226,150))
    b=paint(b,poly([(.40,.25),(.5,.20),(.60,.25),(.56,.28),(.44,.28)]),(40,50,80))
    sea=poly([(0,.78),(1,.78),(1,1),(0,1)]); b=paint(b,sea,grad((30,50,90),(12,20,40)))
    for k,y in enumerate([.83,.88,.93]):
        b=paint(b,shape(lambda d:d.rounded_rectangle([S*(.2+k*.08),S*y,S*(.8-k*.08),S*y+S*.012],radius=5,fill=255)),(70,100,150))
    return finish(b,'f2')
# 3 honeycomb: seven hexagons, one gold
def honey():
    import math
    b=grad((34,38,52),(14,16,24))
    r=.085
    def hexm(cx,cy):
        return poly([(cx+r*math.cos(math.radians(60*k+30)),cy+r*math.sin(math.radians(60*k+30))) for k in range(6)])
    cells=[(0,0)]+[(math.cos(math.radians(60*k))*r*1.85,math.sin(math.radians(60*k))*r*1.85) for k in range(6)]
    for i,(dx,dy) in enumerate(cells):
        m=hexm(.5+dx,.5+dy)
        if i==0: b=glow(b,m,(255,176,64),40,.8); b=paint(b,m,gold())
        else: b=paint(b,m,(70,84,112) if i%2 else (92,104,132))
    return finish(b,'f3')
# 4 three calm waves
def waves():
    b=grad((40,140,190),(20,60,120))
    import math
    for k in range(3):
        y0=.38+k*.12
        up=[(x/200,y0+math.sin(x/200*2*math.pi*1.3+k)*.035-.022) for x in range(-5,206)]
        lo=[(x,y+.044) for x,y in up][::-1]
        m=poly(up+lo)
        b=paint(b,m,[(255,255,255),(200,236,250),(150,210,240)][k])
    return finish(b,'f4')
# 5 nested rounded squares: pages of home, getting warmer to the centre
def nested():
    b=grad((20,24,40),(8,10,18))
    cols=[(46,60,104),(80,96,150),(150,150,170),(242,182,64)]
    for k,c in enumerate(cols):
        m=.18+k*.08; m2=shape(lambda d:d.rounded_rectangle([S*m,S*m,S*(1-m),S*(1-m)],radius=S*(.16-k*.03),fill=255))
        b=paint(b,m2,c)
    return finish(b,'f5')
# 6 sunrise line-art: half sun with rays over a horizon line, on cream
def sunrise():
    import math
    b=grad((252,246,236),(240,226,204))
    half=shape(lambda d:d.pieslice([S*.32,S*.42,S*.68,S*.78],180,360,fill=255)); b=paint(b,half,grad((255,200,90),(240,130,60)))
    for k in range(7):
        a=math.radians(180+15+k*25); x0=.5+math.cos(a)*.24; y0=.6+math.sin(a)*.24; x1=.5+math.cos(a)*.32; y1=.6+math.sin(a)*.32
        b=paint(b,shape(lambda d:d.line([(S*x0,S*y0),(S*x1,S*y1)],fill=255,width=int(S*.03))),(240,150,60))
    b=paint(b,shape(lambda d:d.rounded_rectangle([S*.2,S*.6,S*.8,S*.64],radius=12,fill=255)),(36,52,92))
    b=paint(b,shape(lambda d:d.rounded_rectangle([S*.3,S*.69,S*.7,S*.72],radius=10,fill=255)),(36,52,92,180))
    return finish(b,'f6')
outs=[valley(),lighthouse(),honey(),waves(),nested(),sunrise()]
names=['1  Valley sunset','2  Lighthouse','3  Honeycomb','4  Calm waves','5  Nested pages','6  Sunrise lines']
sheet=Image.new('RGB',(3*380+40,2*480+30),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+(i%3)*380+30; y=20+(i//3)*480
    t=o.resize((300,300),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+318),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+70+k*95,y+370+(72-sz)//2),sm)
sheet.save('/tmp/icons2/more_designs.png')
