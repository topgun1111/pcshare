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
