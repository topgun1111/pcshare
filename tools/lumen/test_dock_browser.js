function checkDock(errors) {
  const source = document.getElementById('dock-source').textContent;
  const make = (tag, cls, label) => Object.assign(document.createElement(tag), {
    className: cls || '', textContent: label || ''
  });
  const {plan, render} = new Function('E', 'ic', '$', source+
    ';return {plan:lmDockPlan,render:lmRenderDock};')(make, () => make('span'), q => document.querySelector(q));
  const fail = reason => errors.push('Selection dock: '+reason);
  let selected = '';
  const action = (k, c='') => ({l:{k,l:k,c},f:()=>{selected=k}});
  const copy=action('copy'), cut=action('cut'), print=action('print'), info=action('info');
  const share=action('share'), remove=action('del','dng'), transfer=action('send'), extract=action('extract','pri');
  const set=[remove, share, info, cut, print, copy];
  const keys = seq => seq.map(o=>o.l.k).join(',');
  const regular=plan(set,[transfer],360,false);
  if(keys(regular.visible)!=='copy,cut,print'||regular.last!==remove||
    keys(regular.overflow)!=='share,info,send') fail('standard order or overflow changed');
  const narrow=plan(set,[transfer],260,true);
  if(narrow.visible.length||narrow.last!==remove||narrow.overflow.length!==6) fail('large text overflow lost actions');
  const forced=plan([remove],[transfer],640,false);
  if(forced.visible.length||forced.last!==remove||keys(forced.overflow)!=='send') fail('forced overflow duplicated Delete');
  const special=plan([copy,extract,remove],[],360,false);
  if(keys(special.visible)!=='extract,copy,del') fail('Extract lost its priority');
  if(keys(plan([print,copy,info],[],360,false,true).visible)!=='print,copy,info') fail('Print space order changed');
  const empty=plan([],[],320,false);
  if(empty.visible.length||empty.overflow.length) fail('empty selection generated actions');

  const gallery=document.getElementById('gal');
  const bar=gallery.querySelector('.gb');
  gallery.classList.add('selm');
  bar.classList.add('media-actions');
  gallery.style.display='flex';
  bar.style.width='168px';
  render(bar,set,[transfer]);
  const buttons=Array.from(bar.querySelectorAll('button'));
  const more=buttons.find(button=>button.title==='More');
  if(buttons.length!==3||buttons.at(-1)?.title!=='del'||!more) fail('rendered slots are out of order');
  if(buttons.some(button=>button.offsetHeight<72||button.offsetWidth<48)) fail('rendered touch target is too small');
  const fileDock=document.getElementById('dock');
  const fileBar=make('div');fileBar.id='bar';
  fileBar.style.width=bar.style.width;
  fileDock.append(fileBar);
  document.body.classList.add('selm');
  fileBar.style.setProperty('--cols', buttons.length);
  fileBar.append(...buttons.map(button=>button.cloneNode(true)));
  const dimensions=el=>[el.offsetHeight,el.querySelector('.ii').offsetWidth,el.querySelector('.ii').offsetHeight].join(',');
  if(dimensions(buttons[0])!==dimensions(fileBar.firstElementChild)||
    buttons[0].offsetHeight!==Math.min(144,Math.round(innerHeight*.4))) fail('gallery actions do not match the enlarged file dock');
  fileBar.remove();
  document.body.classList.remove('selm');
  if(more){
    more.click();
    const popup=document.querySelector('.lm-dock-menu');
    if(!popup||document.activeElement!==popup.querySelector('button')) fail('opening More did not focus the menu');
    const items=Array.from(popup?.querySelectorAll('button')||[]);
    if(items.some(button=>button.offsetHeight<48)) fail('popup action target is too small');
    const transferButton=items.find(button=>button.textContent==='send');
    transferButton?.click();
    if(selected!=='send'||popup?.isConnected||document.activeElement!==more) fail('overflow lost its callback or focus return');
  }
  gallery.classList.remove('selm');
  bar.classList.remove('media-actions');
  gallery.style.removeProperty('display');
  bar.style.removeProperty('width');
  bar.textContent='';
}

function checkNotices(errors) {
  const scope = {};
  const banner = document.createElement('div');
  const source = document.getElementById('banner-source').textContent;
  const make = (tag, cls, label) => Object.assign(document.createElement(tag), {
    className: cls || '', textContent: label || ''
  });
  new Function('window', 'E', 'ic', '$', source)(scope, make, () => make('span'), () => banner);
  const fail = reason => errors.push('Notices: '+reason);
  let retried = 0;
  scope.banner('Unavailable', {kind:'err',act:'Retry',fn:()=>retried++});
  scope.banner('Finishing task');
  const toggle = banner.querySelector('button');
  if(!toggle || banner.getAttribute('role')!=='alert' || toggle.getAttribute('aria-expanded')!=='false')
    fail('collapsed notices lost error or disclosure semantics');
  toggle?.click();
  if(toggle?.getAttribute('aria-expanded')!=='true') fail('expansion state did not update');
  banner.querySelector('li button')?.click();
  if(retried!==1) fail('collapsed notices dropped their original actions');
  scope.banner('');
  if(banner.children.length || banner.style.display!=='none') fail('clearing notices left stale content');
}
