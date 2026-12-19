# Quest Board notice stand for villages: 2x2 board under a small gable roof.
# Piece axes: x = depth (0 is the street side, jigsaw faces west), y up, z = width.
import sys; import os; sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import nbt
ROOT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../common/src/main/resources/data/codex/')
T={
 'plains': dict(log='oak_log', planks='oak_planks', stairs='oak_stairs', floor=['cobblestone','cobblestone','mossy_cobblestone'], deco='hay_block', pot='potted_dandelion'),
 'desert': dict(log='cut_sandstone', planks='smooth_sandstone', stairs='smooth_sandstone_stairs', floor=['smooth_sandstone','cut_sandstone'], deco='hay_block', pot='potted_dead_bush'),
 'savanna':dict(log='acacia_log', planks='acacia_planks', stairs='acacia_stairs', floor=['acacia_planks','acacia_planks','coarse_dirt'], deco='hay_block', pot='potted_red_tulip'),
 'snowy':  dict(log='spruce_log', planks='spruce_planks', stairs='spruce_stairs', floor=['spruce_planks'], deco='barrel', pot='potted_spruce_sapling'),
 'taiga':  dict(log='spruce_log', planks='spruce_planks', stairs='spruce_stairs', floor=['cobblestone','mossy_cobblestone','cobblestone'], deco='pumpkin', pot='potted_fern'),
}
def S(v): return (8,v)
def comp(d): return ('C',{k:(v[0],v[1]) for k,v in d.items()})
def state(name,props=None):
    d={'Name':S('minecraft:'+name if ':' not in name else name)}
    if props: d['Properties']=(10,comp({k:S(v) for k,v in props.items()}))
    return d
def build(kind):
    t=T[kind]; blocks={}
    put=lambda x,y,z,name,props=None,nb=None: blocks.__setitem__((x,y,z),(name,props or {},nb))
    has_axis=lambda n: n.endswith('_log')
    for x in range(4):
        for z in range(6): put(x,0,z,t['floor'][(x*7+z*3)%len(t['floor'])])
    for y in (1,2,3):
        for z in (1,4): put(2,y,z,t['log'],{'axis':'y'} if has_axis(t['log']) else None)
    for y in (1,2):
        for z,(l,r) in ((2,('false','true')),(3,('true','false'))):
            put(2,y,z,'codex:quest_board',{'facing':'west','left':l,'right':r,'up':'true' if y==1 else 'false','down':'true' if y==2 else 'false','notes':str((z+2*y)%4)})
    put(2,1,0,'barrel',{'facing':'up','open':'false'}); put(2,2,0,t['pot'])
    put(2,1,5,t['deco'],{'axis':'y'} if t['deco']=='hay_block' else ({'facing':'up','open':'false'} if t['deco']=='barrel' else None))
    put(2,2,5,'lantern',{'hanging':'false','waterlogged':'false'})
    for z in (1,4): put(1,3,z,'lantern',{'hanging':'true','waterlogged':'false'})
    for z in range(6):
        put(1,4,z,t['stairs'],{'facing':'east','half':'bottom','shape':'straight','waterlogged':'false'})
        put(2,4,z,t['planks'])
        put(3,4,z,t['stairs'],{'facing':'west','half':'bottom','shape':'straight','waterlogged':'false'})
    put(0,1,2,'jigsaw',{'orientation':'west_up'},{'id':S('minecraft:jigsaw'),'name':S('minecraft:building_entrance'),'target':S('minecraft:building_entrance'),
        'pool':S(f'minecraft:village/{kind}/streets'),'joint':S('aligned'),'final_state':S('minecraft:structure_void')})
    # air inside the stand so terrain doesn't poke through
    for x in range(4):
        for y in (1,2,3):
            for z in range(6):
                if (x,y,z) not in blocks and x<3: put(x,y,z,'air')
    pal=[]; idx={}; out=[]
    for (x,y,z),(n,p,nb) in sorted(blocks.items(),key=lambda kv:(kv[0][1],kv[0][0],kv[0][2])):
        key=(n,tuple(sorted(p.items())))
        if key not in idx: idx[key]=len(pal); pal.append(comp(state(n,p)))
        b={'pos':(9,('L',3,[x,y,z])),'state':(3,idx[key])}
        if nb: b['nbt']=(10,comp(nb))
        out.append(comp(b))
    root=('C',{'size':(9,('L',3,[4,5,6])),'entities':(9,('L',10,[])),'blocks':(9,('L',10,out)),'palette':(9,('L',10,pal)),'DataVersion':(3,3465)})
    for d in ('structure','structures'):
        nbt.save(f'{ROOT}{d}/village/{kind}_quest_board.nbt',root)
    return len(out)
for k in T: print(k, build(k))
