import numpy as np
from scipy.ndimage import zoom, gaussian_filter, map_coordinates
from PIL import Image
W,H=1440,3120
Y,X=np.mgrid[0:H,0:W].astype(np.float32)
def fbm2(shape, octaves=6, base=4, seed=0, persist=.5, aspect=1.0):
    r=np.random.default_rng(seed); h,w=shape; out=np.zeros(shape,np.float32); amp=1; tot=0
    for o in range(octaves):
        gh=max(2,int(base*(2**o)*h/w*aspect)+2); gw=max(2,int(base*(2**o))+2)
        g=r.random((gh,gw)).astype(np.float32)
        z=zoom(g,(h/gh*1.0001,w/gw*1.0001),order=3)[:h,:w]
        out+=z*amp; tot+=amp; amp*=persist
    return out/tot
def fbm1(n, octaves=7, base=3, seed=0, persist=.55):
    r=np.random.default_rng(seed); out=np.zeros(n,np.float32); amp=1; tot=0
    for o in range(octaves):
        g=r.random(int(base*2**o)+3); z=zoom(g,n/len(g)*1.0001,order=3)[:n]
        out+=z*amp; tot+=amp; amp*=persist
    return out/tot
def lerp(a,b,t): return a+(b-a)*t
def col(*c): return np.array(c,np.float32)
def grad(stops):
    ys=Y[:,0]/H; img=np.zeros((H,W,3),np.float32)
    for c in range(3): img[:,:,c]=np.interp(ys,[s[0] for s in stops],[s[1][c] for s in stops])[:,None]
    return img
def blend(img,mask,color,alpha=1.0):
    m=(mask*alpha)[...,None]
    if np.ndim(color)==1: color=color[None,None,:]
    return img*(1-m)+color*m
def glow(img,cx,cy,r,color,k=1.0,p=2.0):
    d=np.sqrt((X-cx)**2+(Y-cy)**2)/r
    return img+color[None,None,:]*(np.exp(-d**p)*k)[...,None]
def clouds(seed,y0,y1,cover=.5,soft=.12,stretch=3.0,scale=3):
    n=fbm2((H,W),7,scale,seed,.55,aspect=stretch)
    band=np.clip((Y-y0)/(y1-y0+1e-6),0,1); band=np.clip(np.sin(band*np.pi),0,1)**.8*((Y>y0)&(Y<y1))
    m=np.clip((n-(1-cover))/soft,0,1)*band
    return m,n
def ridge_mask(profile,soft=1.2):
    m=(Y>=profile[None,:]).astype(np.float32)
    return gaussian_filter(m,soft) if soft else m
def finish(img,name,bloom=.25,vig=.35,grain=3.0,seed=1):
    img=np.clip(np.nan_to_num(img),0,255)
    lum=img.mean(2); bright=np.clip((lum-170)/85,0,1)[...,None]*img
    img=img+gaussian_filter(bright,(28,28,0))*bloom
    d=np.sqrt(((X-W/2)/(W*.75))**2+((Y-H*.45)/(H*.75))**2)
    img=img*(1-vig*np.clip(d**2,0,1))[...,None]
    img+=np.random.default_rng(seed).normal(0,grain,img.shape).astype(np.float32)
    Image.fromarray(np.clip(img,0,255).astype(np.uint8)).save('/tmp/wp2/%s.webp'%name,quality=86,method=6)
    Image.fromarray(np.clip(img,0,255).astype(np.uint8)).resize((360,780),Image.LANCZOS).save('/tmp/wp2/%s_s.png'%name)
def rock_light(seed,scale=10,lx=-1.0,ly=-0.6,strength=9.0):
    n=fbm2((H,W),7,scale,seed,.55)
    r=1-np.abs(n*2-1)                       # ridged, rocky
    gy,gx=np.gradient(gaussian_filter(r,1.2))
    l=np.clip(.55+(gx*lx+gy*ly)*strength*W/100,0,1.3)
    return l,r
def sea(img,hz,sx,seed=55,glit=(255,214,160),deep=(24,44,74),strength=1.0):
    L=H-hz; yy,xx=np.mgrid[0:L,0:W].astype(np.float32); t=(yy+1)/L
    N=fbm2((1024,1024),6,8,seed,.55)
    z=60/(t+.025); u=(xx-W/2)*(t+.025)/W*6
    def samp(a,b): return map_coordinates(N,[np.mod(a,1023),np.mod(b,1023)],order=1,mode='wrap')
    h=samp(z*40.0,u*120+300)*.6+samp(z*90.0+90,u*270)*.4
    gy=np.gradient(h,axis=0)*L*.02
    src=img[:hz][::-1]
    if hz<L: src=np.pad(src,((0,L-hz),(0,0),(0,0)),mode='edge')
    ry=np.clip(yy*1.0+(h-.5)*60*(.3+t)+gy*40,0,L-1)
    ref=np.stack([map_coordinates(gaussian_filter(src[:,:,c],(3,1)),[ry,xx],order=1) for c in range(3)],-1)
    fres=(.75-t*.35)[...,None]
    water=ref*fres+col(*deep)[None,None,:]*(1-fres)
    water*= (1+(h[...,None]-.5)*.25*(.4+t[...,None]))
    path=np.exp(-((xx-sx)/(40+t*360))**2)
    crest=np.clip((h-.56)*10,0,1)
    water+=col(*glit)[None,None,:]*(path*crest*1.3*strength+path*.10*(1-t)*strength)[...,None]
    img[hz:]=water
    return img
