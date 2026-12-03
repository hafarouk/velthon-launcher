import sys; sys.path.insert(0,'/tmp/wp2')
from lib import *
# Rolling green hills in spring morning, soft cumulus, a lone tree line, mist in the valleys
img=grad([(0,(70,130,200)),(.35,(150,196,232)),(.5,(220,232,240)),(1,(220,232,240))])
img=glow(img,W*.8,H*.18,600,col(255,240,200),.35,1.4)
cm,cn=clouds(41,H*.06,H*.42,.5,.18,2.2,3)
sh=np.clip((cn-gaussian_filter(np.roll(cn,22,0),8))*6+.55,0,1)
img=blend(img,cm,lerp(col(170,186,206)[None,None,:],col(255,255,255)[None,None,:],sh[...,None]),.95)
hills=[(H*.48,90,(110,146,128),.36),(H*.54,120,(90,138,84),.22),(H*.62,170,(84,136,64),.18),(H*.74,230,(96,150,58),.06),(H*.88,260,(110,160,60),0)]
for i,(cy,amp,c,haze) in enumerate(hills):
    xs=np.arange(W,dtype=np.float32)
    prof=cy-gaussian_filter(fbm1(W,5,1.2+i*.3,300+i),30)*amp*1.6+amp*.5
    m=ridge_mask(prof,.8)
    d=np.clip(Y-prof[None,:],0,None)
    und=fbm2((H,W),3,2+i*.5,320+i,.45,aspect=2.5)
    gy2,gx2=np.gradient(gaussian_filter(und,24))
    lit=.86+(gx2*.6-gy2)*40+np.exp(-d/50)*.12-np.clip(d/2000,0,.12)
    grass=fbm2((H,W),5,40+i*20,310+i,.5,aspect=.5)
    cc=col(*c)[None,None,:]*(lit*(0.9+grass*.2))[...,None]
    # field strips on the nearer hills
    if i>=2:
        strip=(np.sin((X*.004+(Y-prof[None,:])*.02*(1+i))*np.pi*2+i)>.6)*np.clip(d/80,0,1)
        cc=lerp(cc,cc*col(1.15,1.08,.72)[None,None,:],(strip*.5)[...,None])
    cc=lerp(cc,col(206,222,232)[None,None,:],haze)
    img=blend(img,m,cc,1)
    if i in (1,2):   # tree line along the crest
        r=np.random.default_rng(i); tops=np.full(W,1e9,np.float32)
        for x0 in r.choice(W,90 if i==2 else 140):
            rad=r.uniform(8,22)*(1+i*.3); xs2=np.arange(max(0,int(x0-rad)),min(W,int(x0+rad)))
            tops[xs2]=np.minimum(tops[xs2],prof[xs2]+4-np.sqrt(np.clip(rad**2-(xs2-x0)**2,0,None))*1.3)
        tm=ridge_mask(tops,.7)*(Y<prof[None,:]+20)
        img=blend(img,tm,lerp(col(40,70,40),col(206,222,232),haze*.8),1)
    # mist in the valley above the next hill
    mist=np.exp(-np.clip(Y-prof[None,:],0,None)/60)*(Y>prof[None,:])*.0
    img=blend(img,np.exp(-((Y-(cy+amp*.6))/50)**2)*(fbm2((H,W),4,3,330+i)>.45)*.0,col(240,244,248),0)
# wildflowers on the near slope, larger toward the bottom
r=np.random.default_rng(9); fl=np.zeros((H,W),np.float32); fc=np.zeros((H,W,3),np.float32)
for _ in range(2600):
    y=int(H*.80+r.random()**.6*H*.2); x=r.integers(0,W); rad=1+int((y-H*.8)/H*30)
    c=[(255,236,120),(255,255,255),(250,200,220)][r.integers(0,3)]
    fl[max(0,y-rad):y+rad,max(0,x-rad):x+rad]=1; fc[max(0,y-rad):y+rad,max(0,x-rad):x+rad]=c
fl=gaussian_filter(fl,1.0)
img=img*(1-fl[...,None]*.85)+fc*fl[...,None]*.85
finish(img,'fields',.2,.3,2.6)
