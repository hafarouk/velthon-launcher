exec(open('gen4.py').read().split('def grid_tall')[0])
import random
def mixgrid(name,seed,greys,bg=((18,22,34),(6,8,14))):
    b=grad(*bg); step=.125; r=.045; rnd=random.Random(seed)
    for i in range(5):
        for j in range(5):
            lit=(j,i) in TALLV
            b=dot(b,S*(.25+step*j),S*(.25+step*i),S*r,lit,None if lit else tuple(int(v*.72) for v in rnd.choice(greys)),i/4)
    return finish(b,name)
G1=[(92,98,110),(128,134,146),(66,80,112),(84,100,138)]          # grey and slate blue, mixed
G2=[(110,114,122),(150,154,162),(80,84,92)]                       # greys only, three tones
G3=[(70,86,120),(96,112,150),(120,126,138)]                       # mostly blue with some grey
a=mixgrid('fx_a',3,G1); b=mixgrid('fx_b',5,G2); c=mixgrid('fx_c',11,G3)
outs=[a,b,c]; names=['1  Grey + blue mix','2  Greys only','3  Blue, touch of grey']
sheet=Image.new('RGB',(3*340+40,470),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',22)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+i*340+20; y=20
    t=o.resize((280,280),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+296),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+60+k*95,y+345+(72-sz)//2),sm)
sheet.save('/tmp/icons2/v_mix.png')
