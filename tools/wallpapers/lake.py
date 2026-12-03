import sys; sys.path.insert(0,'/tmp/wp2')
from lib import *
# Mountain lake at sunrise: pink-gold sky, layered peaks with snow, pine shore, mirror lake
hz=int(H*.56)
img=grad([(0,(38,52,96)),(.22,(92,104,158)),(.42,(226,160,150)),(.52,(252,206,160)),(.56,(255,226,186)),(1,(255,226,186))])
img=glow(img,W*.62,H*.5,520,col(255,190,120),.55,1.6)
img=glow(img,W*.62,H*.5,120,col(255,240,210),.8,2)
cm,cn=clouds(11,H*.10,H*.36,.5,.22,5.0,2)
shade=np.clip((cn-gaussian_filter(np.roll(cn,-18,0),6))*6+.5,0,1)
ccol=lerp(col(120,96,140)[None,None,:],col(255,214,190)[None,None,:],shade[...,None])
img=blend(img,cm,ccol,.85)
# mountains: far to near
layers=[(H*.40,260,1.3,(150,140,176),.42,21),(H*.46,200,2.0,(96,92,128),.30,22),(H*.51,130,2.6,(52,58,78),.12,23)]
for base,amp,rough,c,haze,sd in layers:
    prof=base-fbm1(W,7,rough,sd)*amp*1.6+amp*.4
    ridged=1-np.abs(fbm1(W,6,rough*2,sd+50)*2-1)
    prof=prof-ridged*amp*.35
    m=ridge_mask(prof,1.0)
    lit,tex=rock_light(sd+7,7+sd%3*2)
    depth=np.clip((Y-prof[None,:])/(amp*1.4),0,1)
    lit=lerp(lit,np.full_like(lit,.6),depth*.6)
    mc=col(*c)[None,None,:]*(lit*(1.15 if haze>.2 else .7))[...,None]
    # snow near the peaks of the far ranges
    if haze>.3:
        snow=np.clip(1-(Y-prof[None,:])/(amp*.45),0,1)*np.clip((tex-.55)*5,0,1)
        sc=col(255,232,222)[None,None,:]*np.clip(lit,.55,1.15)[...,None]
        mc=lerp(mc,sc,snow[...,None]*.9)
    mc=lerp(mc,col(236,200,190)[None,None,:],haze)
    img=blend(img,m*(Y<hz),mc,1)
# pine shore
shore=hz-10-fbm1(W,5,6,31)*30
r=np.random.default_rng(5); top=np.full(W,1e9,np.float32); x=0
while x<W:
    th=r.uniform(60,180); tw=th*r.uniform(.18,.26); xs=np.arange(max(0,int(x-tw)),min(W,int(x+tw)))
    jag=(np.sin(xs*.9)*.5+.5)*6
    yy=shore[xs]-th*(1-np.abs(xs-x)/tw)+jag
    top[xs]=np.minimum(top[xs],yy); x+=int(tw*r.uniform(.5,1.1))
top=np.minimum(top,shore)
img=blend(img,ridge_mask(top,.8)*(Y<hz+2),col(26,36,40),1)
# the lake: mirror with ripples
above=img[2*hz-H:hz][::-1].copy() if 2*hz-H>0 else None
L=H-hz
src=img[hz-L:hz][::-1] if hz-L>=0 else np.pad(img[:hz][::-1],((0,L-hz),(0,0),(0,0)),mode='edge')
yy,xx=np.mgrid[0:L,0:W].astype(np.float32)
rip=fbm2((L,W),5,8,41,.5,aspect=4)
dx=(rip-.5)*18*(1+yy/L*2); dy=np.sin(yy*.35+rip*8)*2*(1+yy/L)
ref=np.stack([map_coordinates(src[:,:,c],[np.clip(yy+dy,0,L-1),np.clip(xx+dx,0,W-1)],order=1) for c in range(3)],-1)
ref=gaussian_filter(ref,(1.5,.6,0))
dark=np.clip(.82-yy/L*.25,0,1)[...,None]
water=ref*dark+col(30,46,70)[None,None,:]*(1-dark)
sp=(np.random.default_rng(7).random((L,W))>.9985)*np.exp(-((xx-W*.62)/240)**2)*(yy<L*.6)
water+=gaussian_filter(sp.astype(np.float32),1.2)[...,None]*900
img[hz:]=water
img[hz-2:hz+2]=img[hz-2:hz+2]*.8+col(255,230,200)*.2
finish(img,'lake',.3,.38,3.2)
