import sys; sys.path.insert(0,'/tmp/wp2')
from lib import *
# Northern lights over a snowy pine forest and a frozen lake, stars
img=grad([(0,(6,10,26)),(.45,(14,28,52)),(.62,(26,46,70)),(1,(26,46,70))])
r=np.random.default_rng(3)
st=np.zeros((H,W),np.float32)
n=6000; ys=(r.random(n)**1.4*H*.62).astype(int); xs=r.integers(0,W,n); st[ys,xs]=r.random(n)**3*3
img+=gaussian_filter(st,.8)[...,None]*255*col(.9,.95,1)[None,None,:]
# aurora curtains: a wavy band with vertical rays
yy=Y/H
base=.42+.06*np.sin(X/W*np.pi*1.6+.6)+.05*(fbm1(W,5,2,61)[None,:]-.5)
rays=fbm2((H,W),6,24,62,.6,aspect=.06)
dist=yy-base
curtain=np.exp(-np.clip(-dist,0,None)/.16)*np.exp(-np.clip(dist,0,None)/.008)
up=np.clip((-dist-.03)/.12,0,1)*np.exp(-np.clip(-dist-.15,0,None)/.12)
inten=(curtain*1.0+up*.35)*np.clip(rays*1.6-.35,0,1.5)
band2=np.exp(-((yy-(base-.20))/.03)**2)*np.clip(rays*2.2-1.1,0,1)*.3
g=col(80,255,160); p=col(170,90,255)
img+=g[None,None,:]*(inten*.9+band2)[...,None]
img+=p[None,None,:]*(up*np.clip(rays*1.4-.4,0,1)*.35)[...,None]
img=gaussian_filter(img,(1.2,1.2,0))*.5+img*.5
# snowy hills and forest
hz=int(H*.70)
far=hz-30-gaussian_filter(fbm1(W,5,2,63),20)*160
img=blend(img,ridge_mask(far,.8),col(40,56,80),1)
top=np.full(W,1e9,np.float32); x=0
while x<W:
    th=r.uniform(90,260); tw=th*r.uniform(.2,.27); xs2=np.arange(max(0,int(x-tw)),min(W,int(x+tw)))
    yy2=hz-th*(1-np.abs(xs2-x)/tw)+(np.sin(xs2*.7)*.5+.5)*7
    top[xs2]=np.minimum(top[xs2],yy2); x+=int(tw*r.uniform(.45,1.0))
fm=ridge_mask(np.minimum(top,hz),.8)*(Y<hz+3)
img=blend(img,fm,col(10,16,24),1)
# frozen lake: soft reflection of the aurora
L=H-hz; src=img[hz-L:hz][::-1] if hz>=L else np.pad(img[:hz][::-1],((0,L-hz),(0,0),(0,0)),mode='edge')
ice=gaussian_filter(src,(10,2,0))*.55
cr=fbm2((L,W),5,10,64,.5,aspect=.4)
ice+=col(60,80,110)[None,None,:]*(.25+np.clip((cr-.5)*2,0,1)*.4)[...,None]
snow_edge=np.exp(-np.arange(L)/40)[:,None,None]*col(150,180,200)[None,None,:]*.4
img[hz:]=ice+snow_edge
finish(img,'aurora',.35,.4,2.6)
