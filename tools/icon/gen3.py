exec(open('gen.py').read().split('# 1 arched window')[0])
V={(0,0),(4,0),(1,1),(3,1),(2,2)}
def dotgrid(name,show_grid=True,cols=5,rows=3,lit_shades=False,r=.052,step=.13,dim=(66,78,104),bg=((18,22,34),(6,8,14))):
    b=grad(*bg)
    x0=.5-step*(cols-1)/2; y0=.5-step*(rows-1)/2
    for i in range(rows):
        for j in range(cols):
            cx=S*(x0+step*j); cy=S*(y0+step*i); rr=S*r
            m=shape(lambda d:d.ellipse([cx-rr,cy-rr,cx+rr,cy+rr],fill=255))
            if (j,i) in V:
                if lit_shades:   # brighter toward the point of the V
                    k=i/2
                    col=grad((255,int(214+26*k),int(120+60*k)),(int(226-10*k),int(150+40*k),48))
                    b=glow(b,m,(255,170,60),30+20*k,.55+.35*k); b=paint(b,m,col)
                else:
                    b=glow(b,m,(255,176,64),36,.7); b=paint(b,m,gold())
            elif show_grid: b=paint(b,m,dim)
    return finish(b,name)
a=dotgrid('v_a')                                   # the grid, the V lit in gold
b=dotgrid('v_b',show_grid=False,r=.06,step=.14)    # only the V, bigger dots
c=dotgrid('v_c',lit_shades=True)                    # grid, V brightening to its point
d=dotgrid('v_d',bg=((250,246,238),(226,218,202)),dim=(208,200,186))   # light version
outs=[a,b,c,d]; names=['A  Grid, V lit','B  V of dots only','C  V glows to its point','D  Light version']
sheet=Image.new('RGB',(4*340+40,470),(24,26,32)); dr=ImageDraw.Draw(sheet)
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',22)
for i,(o,n) in enumerate(zip(outs,names)):
    x=20+i*340+20; y=20
    t=o.resize((280,280),Image.LANCZOS); sheet.paste(t,(x,y),t)
    dr.text((x,y+296),n,fill=(235,235,240),font=f)
    for k,sz in enumerate([72,48]):
        sm=o.resize((sz,sz),Image.LANCZOS); sheet.paste(sm,(x+60+k*95,y+345+(72-sz)//2),sm)
sheet.save('/tmp/icons2/v_dots.png')
