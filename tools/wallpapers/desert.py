import sys; sys.path.insert(0,'/tmp/wp2')
from lib import *
# Sand dunes at golden hour: warm sky, sun low, layered dunes with sharp crests, side light and ripples
img=grad([(0,(64,92,150)),(.25,(150,160,190)),(.42,(246,196,150)),(.48,(255,214,160)),(1,(255,214,160))])
sx,sy=W*.28,H*.43
img=glow(img,sx,sy,520,col(255,170,90),.42,1.4)
img=glow(img,sx,sy,70,col(255,250,230),1.2,2.2)
cm,cn=clouds(5,H*.12,H*.34,.4,.25,6,2)
img=blend(img,cm,col(255,226,200),.45)
crest_y=[H*.47,H*.53,H*.60,H*.70,H*.84]
bases=[(232,170,120),(222,150,96),(212,132,78),(200,118,66),(188,104,56)]
for i,(cy,bc) in enumerate(zip(crest_y,bases)):
    xs=np.arange(W,dtype=np.float32)
    f=gaussian_filter(fbm1(W,5,1.0+i*.25,100+i),25)
    prof=cy-(f-.5)*(110+i*60)-np.sin(xs/W*np.pi*(1.0+i*.35)+i*1.7)*(45+i*25)
    peak=np.argmin(prof)
    m=ridge_mask(prof,.8)
    # lit (sun-facing, left) vs shadow side split by a curved line from each local crest
    d=np.clip(Y-prof[None,:],0,None)
    slope=np.gradient(gaussian_filter(prof,40))
    side=.5+.5*np.tanh(-slope*3.0)
    fall=np.exp(-d/(380+i*160))
    sunny=side[None,:]*fall+.42*(1-fall)
    rip=np.sin((X*.06+Y*.18+fbm2((H,W),4,6,200+i)*40))*.5+.5
    shade=np.clip(sunny,0,1)
    c=lerp(col(*bc)[None,None,:]*.5,col(*bc)[None,None,:]*1.12,shade[...,None])
    c=c*(1+(rip[...,None]-.5)*.06*(1+i*.4))
    haze=.45-i*.1
    c=lerp(c,col(250,200,160)[None,None,:],max(haze,0))
    # crest highlight
    c=c+col(255,230,190)[None,None,:]*(np.exp(-d/6)*.35)[...,None]
    img=blend(img,m,c,1)
finish(img,'desert',.3,.4,3.0)
