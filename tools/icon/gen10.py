exec(open('gen9.py').read().split('# 1 a valley')[0])
def nested_sea(name,levels=3):
    b=grad((20,24,40),(8,10,18))
    cols=[(46,60,104),(80,96,150)]
    for k,c in enumerate(cols[:levels-1]):
        m=.18+k*.08; b=paint(b,shape(lambda d:d.rounded_rectangle([S*m,S*m,S*(1-m),S*(1-m)],radius=S*(.16-k*.03),fill=255)),c)
    m=.18+(levels-1)*.08; rad=S*(.16-(levels-1)*.03)
    win=shape(lambda d:d.rounded_rectangle([S*m,S*m,S*(1-m),S*(1-m)],radius=rad,fill=255))
    # the scene inside: warm sky, the sun sinking behind the sea, its path on the water
    top,bot=S*m,S*(1-m); hz=top+(bot-top)*.60
    scene=grad((255,196,120),(236,120,90))
    sky_to=grad((120,110,190),(255,170,110))
    sun_r=(bot-top)*.24; cx=S*.5
    sun=shape(lambda d:d.ellipse([cx-sun_r,hz-sun_r,cx+sun_r,hz+sun_r],fill=255))
    scene=paint(scene,sun,grad((255,236,160),(250,176,70)))
    sea=shape(lambda d:d.rectangle([0,hz,S,S],fill=255)); scene=paint(scene,sea,grad((60,70,140),(26,32,80)))
    # the reflection: stripes cut from the lower half of the same circle, so together they finish the sun
    import math
    n=5; band=sun_r/n
    for i in range(n):
        y0=hz+band*i+band*.38; y1=hz+band*(i+1)-band*.05
        if y1<=y0: continue
        dy=(y0+y1)/2-hz; w=math.sqrt(max(0,sun_r**2-dy**2))
        scene=paint(scene,shape(lambda d:d.rounded_rectangle([cx-w,y0,cx+w,y1],radius=(y1-y0)/2,fill=255)),(250,186,90))
    b=Image.composite(scene,b,win)
    return finish(b,name)
a=nested_sea('g_a',3); c=nested_sea('g_b',2)
outs=[a,c]; names=['A  Sunset in the centre','B  Bigger sunset']
sheet=Image.new('RGB',(2*380+40,480),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+i*380+30; y=20
    t=o.resize((300,300),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+318),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+70+k*95,y+370+(72-sz)//2),sm)
sheet.save('/tmp/icons2/sea_icon.png')
