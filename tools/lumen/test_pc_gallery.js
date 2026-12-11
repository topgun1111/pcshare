// Tests the actual gallery connection and request lifecycle functions from ui.html.
const fs=require('node:fs'),assert=require('node:assert/strict');
const ui=fs.readFileSync('app/src/main/assets/ui.html','utf8');
const code=ui.slice(ui.indexOf('function galKey(){'),ui.indexOf('/* pull to refresh',ui.indexOf('function galKey(){')));
const force=ui.match(/function galForce\(\)\{[^\n]+/)[0];
function fixture(){
  const requests=[],opened=[],messages=[];
  const S={dev:'local',path:'/@gallery'};
  const api=(method,url,body,ms)=>new Promise((resolve,reject)=>requests.push({url,ms,resolve,reject}));
  let draws=0;
  const f=new Function('S','api','openLoc','toast','render','enc','galVid','galRoot','inArc','isPc',
    "let GALA=null,GALT=0,GALP=null,GALPK=null,GALE='',GALFR=0,GALX=[];"+code+force+
    ";return {open:galOpenPc,fetch:galFetch,force:galForce,should:galShouldFetch,key:galKey,state:()=>({GALA,GALT,GALP,GALPK,GALE})}");
  const g=f(S,api,(id,path)=>{opened.push(id);S.dev=id;S.path=path},m=>messages.push(m),()=>{draws++},encodeURIComponent,()=>S.path==='/@videos',()=>S.path.startsWith('/@'),()=>false,d=>d.startsWith('smb:'));
  return {g,S,requests,opened,messages,draws:()=>draws};
}
async function run(){
  const {g,S,requests,opened,messages,draws}=fixture();
  let closed=0;
  g.open({id:'smb:pc',ok:false},()=>closed++);
  assert.equal(closed,1);assert.deepEqual(opened,['smb:pc']);
  const first=g.fetch();assert.match(requests[0].url,/ralbums.*fresh=1/);assert.equal(requests[0].ms,120000);
  assert.equal(g.fetch(),first);requests[0].reject(new Error('connection timed out'));await first;
  assert.equal(g.state().GALE,'connection timed out');assert.equal(g.should(g.key(),false,Date.now()),false);
  assert.equal(draws(),1);assert.equal(messages.length,1);
  g.force();const second=g.state().GALP;
  assert.match(requests[1].url,/fresh=1/);
  g.force();const third=g.state().GALP;
  requests[1].resolve({albums:[{name:'stale',n:1}]});await second;assert.equal(g.state().GALP,third);
  requests[2].resolve({albums:[{path:'/Pictures',name:'Screenshots',n:2251,cover:'/Pictures/a.jpg'}]});await third;
  assert.equal(g.state().GALA.a[0].n,2251);assert.equal(g.state().GALE,'');
  assert.equal(g.should(g.key(),true,Date.now()),false);
  g.force();const pending=g.state().GALP;
  S.dev='local';g.fetch();const local=g.state().GALP;
  requests[3].reject(new Error('old PC failure'));await pending;assert.equal(g.state().GALP,local);assert.equal(messages.length,1);
  requests[4].resolve({albums:[]});await local;assert.equal(g.state().GALA.dev,'local');
  assert.match(ui,/b\.onclick=\(\)=>galOpenPc\(p,fin\)/);
  console.log('PC gallery connection regression: PASS');
}
run().catch(e=>{console.error(e);process.exitCode=1});

function albumFixture(){
  function node(tag,cls='',label=''){
    const children=[],classes=new Set(cls.split(' ')),listeners={};
    const element={tag,cls,label,children,style:{setProperty(){}},dataset:{},isConnected:true,
      clientWidth:360,clientHeight:720,scrollTop:0,
      classList:{add(k){classes.add(k)},toggle(k,on){if(on)classes.add(k);else classes.delete(k)},remove(k){classes.delete(k)}},
      setAttribute(){},removeAttribute(){},
      addEventListener(event,fn){listeners[event]=fn},
      removeEventListener(event){delete listeners[event]},
      dispatch(event){listeners[event]?.()},
      append(...items){children.push(...items);for(const item of items)item.parent=element},
      insertBefore(item,ref){
        const index=children.indexOf(ref);
        const added=item.tag==='fragment'?item.children:[item];
        children.splice(index<0?children.length:index,0,...added);
        for(const child of added)child.parent=element;
      },
      remove(){this.parent.children.splice(this.parent.children.indexOf(this),1)},
      getBoundingClientRect(){
        const top=classes.has('gc')?Math.floor(this.parent.children.indexOf(this)/3)*120-this.parent.parent.scrollTop:0;
        return {top,bottom:top+120};
      }};
    Object.defineProperty(element,'textContent',{get(){return label},set(value){label=value;children.length=0}});
    Object.defineProperty(element,'firstChild',{get(){return children[0]}});
    return element;
  }
  const overlay=node('div'),requests=[],observers=[],thumbJobs=[];
  const api=(method,url)=>new Promise((resolve,reject)=>requests.push({url,resolve,reject}));
  class Observer{
    constructor(callback){this.callback=callback;observers.push(this)}
    observe(){}
    unobserve(){}
    disconnect(){this.disconnected=true}
  }
  const env={
    $:()=>overlay,api,E:node,ic:()=>node('svg'),lmLive:x=>x,LD:(key,fallback)=>key==='ls_galsort'?'big':fallback,
    requestAnimationFrame:fn=>setTimeout(fn,0),cancelAnimationFrame:clearTimeout,
    S:{rg:1},enc:encodeURIComponent,thIO:null,thGet:()=>null,thWatch(){},thEnqueue(j){thumbJobs.push(j)},gFmt(){},holdMenu(cell,_,select){cell.select=select},
    pvOK:()=>false,psOK:()=>false,fmt:n=>String(n),lmGalleryDock(){},
    galFetch(){},pullBind(){},isPc:d=>d.startsWith('smb:'),kind:m=>m.name.endsWith('.jpg')?'img':'other',
    NOTH:/\.svg$/i,jn:(path,name)=>path+'/'+name,gNum(selected,elements){for(const name of selected){const tile=elements.get(name);if(tile)tile.dataset.n=1}},
    window:{innerWidth:360,devicePixelRatio:1,IntersectionObserver:Observer},IntersectionObserver:Observer,
    getComputedStyle:()=>({getPropertyValue:()=>''}),lmFitColumns:x=>x,lmTextPercent:()=>100,
    document:{createDocumentFragment:()=>node('fragment')}
  };
  const segment=(from,to)=>ui.slice(ui.indexOf(from),ui.indexOf(to,ui.indexOf(from)));
  const create=new Function(...Object.keys(env),
    segment('let GCX=null;', '/* move-to-album picker:')+
    segment('const galSort=', 'function galOpts(')+
    segment('function galColumns(', '/* ---- image search')+
    "let GALP=null,GALPK=null;return {open:galView,close:galClose,context:()=>GCX};");
  const gallery=create(...Object.values(env));
  const scroll=()=>overlay.children.find(x=>x.cls==='gs');
  const cells=()=>scroll().children.find(x=>x.cls==='gg').children.filter(x=>x.cls.split(' ').includes('gc'));
  const position=(selected=false)=>overlay.children[selected?1:0].children.find(x=>x.cls==='gt').children[1].textContent;
  return {gallery,overlay,requests,observers,cells,scroll,position,thumbJobs,regenerate:()=>{env.S.rg++;overlay._redraw(true)}};
}
async function runAlbum(){
  const {gallery,overlay,requests,observers,cells,thumbJobs,regenerate}=albumFixture();
  const album={path:'/Pictures/Large',name:'Large'},
    files=Array.from({length:5000},(_,n)=>({name:n+'.jpg',size:100,mtime:n,dir:false}));
  gallery.open(album);
  assert.equal(cells().length,0);
  requests[0].resolve({items:files});await Promise.resolve();
  assert.equal(cells().length,21);
  assert.equal(gallery.context().list.length,5000);
  observers.at(-1).callback([{isIntersecting:true}]);
  assert.equal(cells().length,42);
  const oldCell=cells()[0],newCell=cells()[41],thumbObserver=observers.at(-2);
  thumbObserver.callback([{target:oldCell,isIntersecting:true}]);
  assert.equal(thumbJobs.length,1);assert.equal(thumbJobs[0].valid(),true);
  thumbJobs[0].done({u:'thumb-old',d:0});assert.equal(oldCell.children.filter(x=>x.tag==='img').length,1);
  thumbObserver.callback([{target:oldCell,isIntersecting:false},{target:newCell,isIntersecting:true}]);
  assert.equal(oldCell.children.filter(x=>x.tag==='img').length,0);assert.equal(thumbJobs[0].valid(),false);
  thumbJobs[0].done({u:'stale',d:0});assert.equal(oldCell.children.filter(x=>x.tag==='img').length,0);
  thumbJobs[1].done({u:'thumb-new',d:0});assert.equal(newCell.children.filter(x=>x.tag==='img').length,1);
  gallery.close();assert.equal(thumbJobs[1].valid(),false);assert.equal(observers.at(-1).disconnected,true);

  gallery.open(album);
  assert.equal(cells().length,21,'cached tiles are available before the request resolves');
  const firstCell=cells()[0];
  requests[1].resolve({items:files});await Promise.resolve();
  assert.equal(cells()[0],firstCell,'unchanged results leave the grid intact');
  const older=overlay._reload(),newer=overlay._reload();
  assert.match(requests[2].url,/fresh=1/);
  requests[3].resolve({items:files.slice(1)});await newer;
  assert.equal(gallery.context().list.length,4999);
  requests[2].resolve({items:[]});await older;
  assert.equal(gallery.context().list.length,4999,'older refresh cannot replace a newer one');

  cells()[0].select();
  regenerate();
  assert.equal(cells()[0].dataset.n,1,'selected tile is still numbered after reflow');
  const selected=overlay._reload();
  requests[4].resolve({items:files.slice(1,-1)});await selected;
  assert.equal(gallery.context().list.length,4999,'background refresh keeps the active selection stable');
  overlay._sel();
  assert.equal(gallery.context().list.length,4998,'clearing selection applies the waiting refresh');

  const outstanding=overlay._reload();
  gallery.close();gallery.open({...album,dev:'smb:pc'});
  assert.equal(cells().length,0,'device caches are isolated');
  requests[5].resolve({items:[]});await outstanding;
  assert.equal(gallery.context(),null,'closed album response cannot mutate the new gallery');
  requests[6].reject(new Error('offline'));await Promise.resolve();
  assert.equal(overlay.children.find(x=>x.cls==='gs').children[0].hidden,false);
  console.log('Album reopen and viewport loading regression: PASS');
}
runAlbum().catch(e=>{console.error(e);process.exitCode=1});


async function runPosition(){
  const album={path:'/Pictures/Deep',name:'Deep'};
  const files=Array.from({length:5000},(_,n)=>({name:n+'.jpg',size:100,mtime:n,dir:false}));
  const app=albumFixture();
  app.gallery.open(album);
  app.requests[0].resolve({items:files});await Promise.resolve();
  assert.equal(app.position(),'1 / 5,000');
  for(let i=0;i<150;i++)app.observers.at(-1).callback([{isIntersecting:true}]);
  app.cells()[0].select();
  app.cells()[1].select();
  assert.equal(app.position(true),'1 / 5,000');
  app.scroll().scrollTop=1000*120+17;
  app.scroll().dispatch('scroll');
  await new Promise(resolve=>setTimeout(resolve,0));
  assert.equal(app.position(true),'3,001 / 5,000','position follows scrolling with multiple photos selected');
  app.overlay._sel();
  assert.equal(app.position(),'3,001 / 5,000');
  app.gallery.close();

  // Evict the listing cache. The position belongs to the session, not the cache.
  for(let i=0;i<3;i++){
    app.gallery.open({...album,path:'/Pictures/'+i});
    app.requests.at(-1).resolve({items:files.slice(0,1)});await Promise.resolve();
    app.gallery.close();
  }
  app.gallery.open(album);
  assert.equal(app.cells().length,0);
  const added=[0,1,2].map(n=>({name:'new'+n+'.jpg',size:200,mtime:5001+n,dir:false}));
  app.requests.at(-1).resolve({items:[...added,...files]});await Promise.resolve();
  assert.equal(app.scroll().scrollTop,1001*120+17,'same photo and offset after listing cache eviction');
  const refresh=app.overlay._reload();
  app.requests.at(-1).resolve({items:files.slice(1).filter(x=>x.name!=='3000.jpg')});await refresh;
  assert.equal(app.position(),'3,004 / 4,998','deleted photo falls back to its old index');
  app.gallery.close();

  const freshApp=albumFixture();
  freshApp.gallery.open(album);
  freshApp.requests[0].resolve({items:files});await Promise.resolve();
  assert.equal(freshApp.scroll().scrollTop,0);
  assert.equal(freshApp.position(),'1 / 5,000');
  console.log('Photo album position regression: PASS');
}
runPosition().catch(e=>{console.error(e);process.exitCode=1});
