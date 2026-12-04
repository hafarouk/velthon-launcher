exec(open('gen4.py').read().split('def grid_tall')[0])
import random
G=[(92,98,110),(128,134,146),(66,80,112),(84,100,138)]
def g(name,cols,rows,V,cs,rs,r,seed=3,greys=True):
    b=grad((18,22,34),(6,8,14)); rnd=random.Random(seed)
    x0=.5-cs*(cols-1)/2; y0=.5-rs*(rows-1)/2
    for i in range(rows):
        for j in range(cols):
            lit=(j,i) in V
            if not lit and not greys: continue
            col=None if lit else tuple(int(v*.72) for v in rnd.choice(G))
            b=dot(b,S*(x0+cs*j),S*(y0+rs*i),S*r,lit,col,i/max(1,rows-1))
    return finish(b,name)
V5={(0,0),(1,1),(2,2),(3,1),(4,0)}
a=g('st_a',5,3,V5,.13,.19,.05)                 # 15 dots, straight V
b=g('st_b',3,3,{(0,0),(1,1),(2,0)},.2,.2,.068,seed=7)   # 9 dots, V in the top two rows
c=g('st_c',5,3,V5,.13,.19,.055,greys=False)    # the V alone, 5 dots
outs=[a,b,c]; names=['1  15 dots, straight V','2  9 dots, small V','3  Just the V, 5 dots']
sheet=Image.new('RGB',(3*340+40,470),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',22)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+i*340+20; y=20
    t=o.resize((280,280),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+296),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+60+k*95,y+345+(72-sz)//2),sm)
sheet.save('/tmp/icons2/v_straight.png')
