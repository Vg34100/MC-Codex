import gzip,struct,io
def r(f,t):
    if t==1: return struct.unpack('>b',f.read(1))[0]
    if t==2: return struct.unpack('>h',f.read(2))[0]
    if t==3: return struct.unpack('>i',f.read(4))[0]
    if t==4: return struct.unpack('>q',f.read(8))[0]
    if t==5: return struct.unpack('>f',f.read(4))[0]
    if t==6: return struct.unpack('>d',f.read(8))[0]
    if t==7: n=r(f,3); return ('B',list(f.read(n)))
    if t==8: n=struct.unpack('>H',f.read(2))[0]; return f.read(n).decode()
    if t==9:
        et=f.read(1)[0]; n=r(f,3); return ('L',et,[r(f,et) for _ in range(n)])
    if t==10:
        d={}
        while True:
            tt=f.read(1)[0]
            if tt==0: return ('C',d)
            n=struct.unpack('>H',f.read(2))[0]; k=f.read(n).decode(); d[k]=(tt,r(f,tt))
    if t==11: n=r(f,3); return ('I',[r(f,3) for _ in range(n)])
    raise ValueError(t)
def load(path):
    f=io.BytesIO(gzip.open(path).read()); t=f.read(1)[0]; n=struct.unpack('>H',f.read(2))[0]; f.read(n); return r(f,t)
def plain(v):
    if isinstance(v,tuple):
        if v[0]=='C': return {k:plain(x[1]) for k,x in v[1].items()}
        if v[0]=='L': return [plain(x) for x in v[2]]
        return v[1]
    return v
def w(f,t,v):
    if t==1: f.write(struct.pack('>b',v))
    elif t==2: f.write(struct.pack('>h',v))
    elif t==3: f.write(struct.pack('>i',v))
    elif t==4: f.write(struct.pack('>q',v))
    elif t==5: f.write(struct.pack('>f',v))
    elif t==6: f.write(struct.pack('>d',v))
    elif t==8: b=v.encode(); f.write(struct.pack('>H',len(b))); f.write(b)
    elif t==9:
        _,et,items=v; f.write(bytes([et])); w(f,3,len(items)); [w(f,et,x) for x in items]
    elif t==10:
        for k,(tt,x) in v[1].items():
            f.write(bytes([tt])); b=k.encode(); f.write(struct.pack('>H',len(b))); f.write(b); w(f,tt,x)
        f.write(b'\0')
    elif t==11: w(f,3,len(v[1])); [w(f,3,x) for x in v[1]]
    elif t==7: w(f,3,len(v[1])); f.write(bytes(v[1]))
def save(path,root):
    f=io.BytesIO(); f.write(bytes([10])); w(f,8,''); w(f,10,root); open(path,'wb').write(gzip.compress(f.getvalue()))
