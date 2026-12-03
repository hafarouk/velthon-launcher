import sys; sys.path.insert(0,'/tmp/wp2')
from lib import *
# Calm sea at sunset with a headland, sun path on the water, soft clouds
hz=int(H*.55)
img=grad([(0,(40,70,120)),(.3,(120,140,180)),(.48,(250,180,130)),(.55,(255,210,150)),(1,(255,210,150))])
sx=W*.55
img=glow(img,sx,hz-40,480,col(255,150,80),.5,1.5)
img=glow(img,sx,hz-40,60,col(255,248,225),1.5,2.2)
cm,cn=clouds(31,H*.08,H*.45,.45,.2,5,2)
sh=np.clip((cn-gaussian_filter(np.roll(cn,-14,0),5))*7+.5,0,1)
img=blend(img,cm,lerp(col(150,110,130)[None,None,:],col(255,200,160)[None,None,:],sh[...,None]),.8)
# low rocky headland on the left
xs=np.arange(W,dtype=np.float32)
k=np.clip(1-xs/(W*.36),0,1)
prof=hz-(np.sqrt(k)*200+fbm1(W,6,5,9)*70*k)+ (k<=0)*400
lit,tex=rock_light(77,9)
hm=ridge_mask(prof,1)*(Y<hz)
img=blend(img,hm,col(46,40,52)[None,None,:]*(.55+lit*.4)[...,None],1)
img=sea(img,hz,sx)
img[hz-1:hz+1]=lerp(img[hz-1:hz+1],col(255,220,180),.35)
finish(img,'ocean',.35,.4,3)
