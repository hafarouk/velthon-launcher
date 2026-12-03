from PIL import Image, ImageDraw, ImageFilter, ImageChops
import numpy as np
S=1024; K=4; N=S*K
def lin(y0,y1,c0,c1,size):
    a=np.linspace(0,1,size)[:,None,None]; c=np.array(c0)*(1-a)+np.array(c1)*a
    return np.repeat(c,size,1)
# background: deep night blue, a little lighter at the top
bg=lin(0,1,(30,44,78),(10,14,30),N).astype(np.uint8)
img=Image.fromarray(bg,'RGB').convert('RGBA')
# soft warm halo behind the window
halo=Image.new('L',(N,N),0); hd=ImageDraw.Draw(halo)
hd.ellipse([N*.18,N*.16,N*.82,N*.86],fill=150); halo=halo.filter(ImageFilter.GaussianBlur(N*.09))
img=Image.composite(Image.new('RGBA',(N,N),(255,178,72,255)),img,halo.point(lambda v:int(v*.55)))
# the arched window: frame shape
L,R,T,B=N*.27,N*.73,N*.18,N*.80
w=R-L; r=w/2
def arch(d,l,t,rr,b,fill=None,outline=None,width=0):
    d.pieslice([l,t,l+2*rr,t+2*rr],180,360,fill=fill)
    d.rectangle([l,t+rr,l+2*rr,b],fill=fill)
# panes glow (inside)
m=Image.new('L',(N,N),0); md=ImageDraw.Draw(m); fw=N*.045
arch(md,L+fw,T+fw,r-fw,B-fw,fill=255)
glass=lin(0,1,(255,214,140),(214,96,34),N)
# light rays: brighter centre
gl=Image.fromarray(glass.astype(np.uint8),'RGB').convert('RGBA')
cx=np.linspace(-1,1,N)[None,:]; cy=np.linspace(-1,1,N)[:,None]
centre=np.clip(1-np.sqrt(cx**2+(cy-.05)**2)*1.3,0,1)[...,None]
ga=np.array(gl).astype(float); ga[...,:3]=ga[...,:3]*(.62+.55*centre); gl=Image.fromarray(np.clip(ga,0,255).astype(np.uint8))
img=Image.composite(gl,img,m)
# frame in gold
f=Image.new('L',(N,N),0); fd=ImageDraw.Draw(f)
arch(fd,L,T,r,B,fill=255); arch(fd,L+fw,T+fw,r-fw,B-fw,fill=0)
# mullions: a cross that also splits the window into four panes (an app grid)
mx=(L+R)/2; my=T+r+(B-T-r)*.18; mw=N*.034
fd.rectangle([mx-mw/2,T+fw*.5,mx+mw/2,B],fill=255)
fd.rectangle([L,my-mw/2,R,my+mw/2],fill=255)
# sill
fd.rounded_rectangle([L-N*.05,B-N*.005,R+N*.05,B+N*.05],radius=N*.02,fill=255)
gold=lin(0,1,(255,236,170),(226,160,60),N)
goldI=Image.fromarray(gold.astype(np.uint8),'RGB').convert('RGBA')
sh=f.filter(ImageFilter.GaussianBlur(N*.012))
img=Image.composite(Image.new('RGBA',(N,N),(0,0,0,255)),img,sh.point(lambda v:int(v*.45)))
inner=f.filter(ImageFilter.MaxFilter(9)); edge=ImageChops.subtract(inner,f).filter(ImageFilter.GaussianBlur(3))
img=Image.composite(Image.new('RGBA',(N,N),(90,40,10,255)),img,edge.point(lambda v:int(v*.8)))
img=Image.composite(goldI,img,f)
# rounded square mask
mask=Image.new('L',(N,N),0); ImageDraw.Draw(mask).rounded_rectangle([0,0,N-1,N-1],radius=N*.22,fill=255)
out=Image.new('RGBA',(N,N),(0,0,0,0)); out.paste(img,(0,0),mask)
out=out.resize((S,S),Image.LANCZOS)
out.save('icon1024.png')
out.resize((512,512),Image.LANCZOS).save('ic_launcher.png')
prev=Image.new('RGB',(640,300),(40,40,46)); 
for i,sz in enumerate([256,128,64,48]):
    prev.paste(out.resize((sz,sz),Image.LANCZOS),(20+sum([256,128,64,48][:i])+i*20,20),out.resize((sz,sz),Image.LANCZOS))
prev.save('preview.png')
