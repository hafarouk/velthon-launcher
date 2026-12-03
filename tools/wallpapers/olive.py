import sys; sys.path.insert(0,'/tmp/wp2')
from lib import *
# Olive grove on a gentle hillside at golden afternoon, distant hills, warm haze
img=grad([(0,(96,140,196)),(.3,(170,196,222)),(.48,(246,226,196)),(1,(246,226,196))])
img=glow(img,W*.15,H*.30,600,col(255,214,150),.16,1.4)
cm,cn=clouds(81,H*.08,H*.36,.45,.3,4,2)
cm=gaussian_filter(cm,2)
img=blend(img,cm,col(255,248,236),.6)
for i,(cy,amp,c,hz_) in enumerate([(H*.46,120,(150,160,150),.45),(H*.52,140,(130,146,104),.3)]):
    prof=cy-gaussian_filter(fbm1(W,5,1.3+i*.4,400+i),25)*amp*1.6+amp*.5
    img=blend(img,ridge_mask(prof,.8),lerp(col(*c),col(240,226,200),hz_),1)
gy0=H*.58
ground=gy0-gaussian_filter(fbm1(W,5,1.2,410),40)*100
gm=ridge_mask(ground,.8)
gt=fbm2((H,W),6,20,411,.5,aspect=3)
gc=lerp(col(150,128,80)[None,None,:],col(206,182,122)[None,None,:],np.clip((gt-.5)*2.5+.5,0,1)[...,None])
gc=gc*(1-np.clip((Y-ground[None,:])/H,0,1)*.35)[...,None]
img=blend(img,gm,gc,1)
# olive trees in rows with perspective: gnarled trunk + silvery-green canopy of many blobs
r=np.random.default_rng(12)
trees=[]
for row in range(6):
    t=row/5; yb=gy0+40+t**1.6*H*.40; sc=.18+t**1.5*1.25
    n=max(2,int(7-row*1.0))
    for k in range(n):
        x=(k+.5+r.uniform(-.35,.35)+(row%2)*.5)/n*W*1.1-W*.05
        trees.append((yb+r.uniform(-10,10)*sc,x,sc))
trees.sort()
canopy_tex=fbm2((H,W),6,60,420,.55)
for yb,x,sc in trees:
    # shadow on the ground
    sh=np.exp(-(((X-x-60*sc)/(150*sc))**2+((Y-yb-4*sc)/(22*sc))**2))
    img*=(1-sh*.35)[...,None]
    # trunk
    th=150*sc; tw=18*sc
    bend=np.sin((Y-yb)/max(th,1)*2.2)*12*sc
    trunk=(np.abs(X-x-bend)<tw*(1+.5*np.clip((Y-yb+th)/th,0,1)))&(Y<yb)&(Y>yb-th)
    img=blend(img,gaussian_filter(trunk.astype(np.float32),.8),col(70,58,46),1)
    # canopy blobs
    m=np.zeros((H,W),np.float32)
    for _ in range(14):
        cx=x+r.normal(0,70*sc); cy=yb-th-r.normal(20,35)*sc; rr=r.uniform(40,70)*sc
        y0,y1=int(max(0,cy-rr*1.2)),int(min(H,cy+rr*1.2)); x0,x1=int(max(0,cx-rr*1.5)),int(min(W,cx+rr*1.5))
        if y1<=y0 or x1<=x0: continue
        yy,xx=np.mgrid[y0:y1,x0:x1]
        m[y0:y1,x0:x1]=np.maximum(m[y0:y1,x0:x1],np.clip(1-(((xx-cx)/(rr*1.4))**2+((yy-cy)/rr)**2),0,1))
    leafy=np.clip((m*1.6+canopy_tex-.9)*4,0,1)*np.clip(m*8,0,1)
    light=np.clip(1-(Y-(yb-th-60*sc))/(140*sc),0,1)
    side=np.clip(.6-(X-x)/(260*sc),0,1)
    cc=lerp(col(44,56,40)[None,None,:],col(168,178,140)[None,None,:],np.clip(light*.55+side*.45+(canopy_tex-.5)*1.4,0,1)[...,None])
    haze=max(0,.35-sc*.3)
    cc=lerp(cc,col(236,224,198)[None,None,:],haze)
    img=blend(img,leafy,cc,1)
finish(img,'olive',.25,.35,2.6)
