# Draws a HONOR Watch X5i face file from its bytes alone, with code separate from the app, to check what the app makes.
# Needs Pillow.  Usage: python x5i_view.py face.bin picture.png
import struct,sys,io
from PIL import Image
f=open(sys.argv[1],'rb').read(); u=lambda p: struct.unpack_from('<I',f,p)[0]
def pic(b):
    if b[:4]==b'AJPG':
        iw,ih,n,k,px,py=struct.unpack_from('<HHIHBB',b,4); raw=bytearray()
        for i in range(0,n,2): raw+=bytes([b[16+i]])*b[17+i]
        assert len(raw)*(1 if k==257 else 2)==iw*ih and k in(1,257),(len(raw),iw,ih,k)
        im=Image.open(io.BytesIO(b[16+n:])).convert('RGB'); assert im.size==(iw,ih)
        a=Image.new('L',(iw,ih)); a.putdata(raw if k==257 else [v for c in raw for v in ((c&15)*17,(c>>4)*17)]); im.putalpha(a); return im.crop((0,0,iw-px,ih-py))
    if b[:3]==b'\xff\xd8\xff': return Image.open(io.BytesIO(b)).convert('RGBA')
    m,w,h,st=struct.unpack_from('<IHHI',b); assert m==0xA19 and len(b)==12+1024+st*h,(hex(m),w,h,st,len(b))
    pal=[(b[12+4*i+2],b[12+4*i+1],b[12+4*i],b[12+4*i+3]) for i in range(256)]
    im=Image.new('RGBA',(w,h)); im.putdata([pal[b[1036+y*st+x]] for y in range(h) for x in range(w)]); return im
def sec(o,s):
    h=u(o); w,hh=struct.unpack_from('<HH',f,o+4); n=h>>8&255 if h>>17 else 0; assert u(o+8)==s-12,(hex(o),u(o+8),s)
    if n==0: r=[f[o+12:o+s]]
    else:
        r=[]; q=o+12+4*n
        for i in range(n): z=u(o+12+4*i); r.append(f[q:q+z]); q+=z
        assert q==o+s
    r=[pic(b) for b in r]; assert all(i.size==(w,hh) for i in r); return r
T={}
for k in range(10):
    c,t=u(0xB0+8*k),u(0xB4+8*k)
    for i in range(c): e=t+16*i; T[u(e) if k else ('el',i)]=(u(e+8),u(e+12))
val={0x110a:1,0x1109:0,0x1112:0,0x1111:8,0x1220:4,0x1310:0,0x1210:10,0x1218:18,0x4108:80,0x2108:7645,0x3130:3,0x2118:366,0x1118:36}
def draw(can,i,x,y):
    o,s=T[i]; k=i>>24
    if k==2: im=sec(o,s)[0]; can.alpha_composite(im,(x,y)); return im.width
    if k==9:
        n=u(o+0x28)&0xffff; flow=u(o+0x28)>>24
        for j in range(n):
            p=o+0x3c+28*j; cx,cy=struct.unpack_from('<HH',f,p); w=draw(can,u(p+16),x+cx,y+cy)
            if flow: x+=w
        return 0
    r=u(o); src=r&0xffff
    if r>>24==0x30:
        im=sec(*T[u(o+8)])[0]; cnt=u(o+16)>>8; px,py=struct.unpack_from('<HH',f,o+20); turn=u(o+24)>>16
        v={0x1108:10+8/60,0x1110:8+36/60,0x1118:36}[src]; full=Image.new('RGBA',can.size); full.paste(im,(x,y))
        can.alpha_composite(full.rotate(-v/cnt*turn/10,Image.BICUBIC,center=(x+px,y+py))); return 0
    ims=sec(*T[u(o+8)])
    if r>>24==0x20:
        v=val.get(src,0); m=u(o+12)>>8
        if m: st=[u(o+16+4*j) for j in range(len(ims))]; v=max(j for j,q in enumerate(st) if q<=v or j==0)
        can.alpha_composite(ims[v%len(ims)],(x,y)); return 0
    al=r>>24&3; row=[ims[int(c)] for c in str(val.get(src,0))]
    if u(o+16): row.append(sec(*T[u(o+16)])[0])
    w=sum(q.width for q in row); x-= {0:w,1:0,2:w//2}[al]
    for q in row: can.alpha_composite(q,(max(0,x),y)); x+=q.width
    return w
can=Image.new('RGBA',(390,450),(0,0,0,255))
for i in range(u(0xB0)): o,_=T[('el',i)]; x,y=struct.unpack_from('<HH',f,o+4); draw(can,u(o),x,y)
pv=pic(f[u(0x20)+12:u(0x20)+12+u(u(0x20)+8)])
out=Image.new('RGB',(660,460),(110,110,110)); out.paste(can,(5,5)); out.paste(pv,(405,5),pv); out.save(sys.argv[2]); print('ok',len(f))
