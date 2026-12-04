exec(open('gen9.py').read().split('# 1 a valley')[0])
import math
GOLD_L,GOLD,GOLD_D=(255,216,70),(252,198,2),(200,142,1)     # the gold of the VELTHON logo
def icon(name,sky,sea,sunc,stripe,sq=((52,54,60),(88,91,98)),bg=((26,27,31),(10,10,12))):
    b=grad(*bg)
    for k,c in enumerate(sq):
        m=.18+k*.08; b=paint(b,shape(lambda d:d.rounded_rectangle([S*m,S*m,S*(1-m),S*(1-m)],radius=S*(.16-k*.03),fill=255)),c)
    m=.34; win=shape(lambda d:d.rounded_rectangle([S*m,S*m,S*(1-m),S*(1-m)],radius=S*.10,fill=255))
    top,bot=S*m,S*(1-m); hz=top+(bot-top)*.60; cx=S*.5; r=(bot-top)*.24
    sc=grad(*sky)
    sc=paint(sc,shape(lambda d:d.ellipse([cx-r,hz-r,cx+r,hz+r],fill=255)),sunc)
    sc=paint(sc,shape(lambda d:d.rectangle([0,hz,S,S],fill=255)),grad(*sea))
    n=5; band=r/n
    for i in range(n):
        y0=hz+band*i+band*.38; y1=hz+band*(i+1)-band*.05
        dy=(y0+y1)/2-hz; w=math.sqrt(max(0,r*r-dy*dy))
        sc=paint(sc,shape(lambda d:d.rounded_rectangle([cx-w,y0,cx+w,y1],radius=(y1-y0)/2,fill=255)),stripe)
    b=Image.composite(sc,b,win)
    return finish(b,name)
a=icon('h_a',((184,186,192),(132,135,142)),((64,66,72),(38,40,46)),grad(GOLD_L,GOLD),GOLD)   # grey sky, gold sun
c=icon('h_b',(GOLD_L,GOLD_D),((70,72,78),(40,42,48)),(255,236,150),GOLD_L)                # gold sky, grey sea
outs=[a,c]; names=['1  Grey sky, gold sun','2  Gold sky, grey sea']
sheet=Image.new('RGB',(2*380+40,480),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+i*380+30; y=20
    t=o.resize((300,300),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+318),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+70+k*95,y+370+(72-sz)//2),sm)
sheet.save('/tmp/icons2/gold_grey.png')
