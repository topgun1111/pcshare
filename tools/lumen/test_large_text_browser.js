/* Uses the same Chromium document and stylesheet as the rendered contrast check. */
function checkLargeText(errors) {
  const styles = [...document.querySelectorAll('style')].map(node => node.outerHTML).join('');
  const toolbar = `
    <header id="top"><div class="bar mainb"><div class="ttl"><h1>Shared folders and files</h1></div>
      ${['Menu', 'Search', 'View options', 'Refresh', 'Split screen', 'Settings'].map(title =>
        '<button class="ibtn" aria-label="'+title+'"></button>').join('')}</div>
      <div id="toolrow"><div id="sum"><b>1,234 documents and folders</b><small>58 local folders</small></div>
      <button id="newb">Newest files</button><button id="sortb">Last modified date</button></div>
    </header>`;
  const dock = `<div id="dock"><div id="bar">
    ${['Select all items', 'Open folder', 'Copy selected', 'Share files', 'More actions'].map(title =>
      '<button class="ib"><span class="ii"></span><span>'+title+'</span></button>').join('')}
    </div></div>`;
  const settings = `<div id="sheet" style="display:flex"><div class="card">
    <div class="set"><div class="t"><b>Interface text and accessibility</b>
      <small>Choose a larger size for labels, descriptions and file names.</small>
      <select aria-label="Font"><option>Default typeface</option></select></div></div>
    <div class="dact"><button class="tbtn fill">Apply text size changes</button><button class="tbtn">Restore default settings</button></div>
    </div></div>`;
  for (const width of [320, 600, 960]) {
    const viewport = document.createElement('iframe');
    viewport.style.cssText = 'display:block;width:'+width+'px;height:560px;border:0';
    document.body.appendChild(viewport);
    const doc = viewport.contentDocument;
    doc.open();
    doc.write('<!doctype html>'+styles+'<body>'+toolbar+dock+settings+'</body>');
    doc.close();
    const root = doc.documentElement;
    const win = viewport.contentWindow;
    for (const scale of [100, 130, 160, 200]) {
      root.classList.toggle('lm-large-text', scale >= 130);
      for (let size=8;size<=40;size++) root.style.setProperty('--fs-'+size, size*scale/100+'px');
      for (const [style,size] of [['labelL',14],['labelM',12],['titleM',16],['titleL',20]]) {
        root.style.setProperty('--t-'+style+'-size', size*scale/100+'px');
      }
      const fail = reason => errors.push('Large text '+width+'px at '+scale+'%: '+reason);
      const header = doc.querySelector('#top');
      const sheet = doc.querySelector('#sheet');
      sheet.style.display = 'none';
      if (scale >= 130) {
        for (const button of header.querySelectorAll('button')) {
          const rect = button.getBoundingClientRect();
          if (rect.width <= 0 || rect.right > win.innerWidth + 1) fail(button.outerHTML+' is outside the toolbar');
        }
        const actions = doc.querySelector('#dock #bar');
        const last = actions.lastElementChild;
        last.focus();
        actions.scrollLeft = actions.scrollWidth;
        const box = actions.getBoundingClientRect();
        if (last.getBoundingClientRect().right > box.right + 1) fail('last dock action cannot be reached');
        if (last.scrollHeight > last.clientHeight + 1) fail('dock label is clipped');
      }
      sheet.style.display = 'flex';
      const card = sheet.firstElementChild;
      const save = card.querySelector('button');
      save.focus();
      if (doc.activeElement !== save || save.scrollHeight > save.clientHeight + 1) fail('settings Apply action cannot be read or focused');
      if (card.scrollWidth > card.clientWidth + 1) fail('settings card scrolls horizontally');
    }
    viewport.remove();
  }
  checkHomeReflow(errors, styles);
  checkCompactToast(errors, styles);
  checkCombinedScale(errors, styles);
}

/* Home layout regression: actual homeShow class structure, including async storage/count updates. */
function checkHomeReflow(errors, styles) {
  const hero = '<div class="hero"><div class="top"><span class="ic"></span><div><b>Main storage</b><small>All files on this phone</small></div></div><div class="meter"><i style="width:79%"></i></div><div class="storage-stats"><span>79% used</span><span></span></div></div>';
  const devices = '<div class="hero"><div class="top"><span class="ic"></span><div><b>Devices</b><small>No devices found yet</small></div></div></div>';
  const tile = (title, sub) => '<div class="ht"><span class="tb"></span><span class="tt">'+title+'</span><span class="ts">'+sub+'</span></div>';
  const home = '<div id="home" style="display:flex"><div class="hb"><button></button><h1>LANShare</h1><button></button></div><div class="hbd"><div class="hrow">'+hero+devices+'</div><div class="sec">Browse</div><div class="hg">'+tile('Gallery','Photos')+tile('Videos','Movies and clips')+tile('Downloads','Received files')+'</div><div class="sec">Network and tools</div><div class="hl">'+['Messages','SMB Shares','FTP servers','Cloud servers','Remote shell','Vault'].map(t=>tile(t,'Network folders and files')).join('')+'</div></div></div>';
  for (const width of [240, 320, 400, 600]) {
    const viewport = document.createElement('iframe');
    viewport.style.cssText = 'display:block;width:'+width+'px;height:460px;border:0';
    document.body.appendChild(viewport);
    const doc = viewport.contentDocument;
    doc.open(); doc.write('<!doctype html>'+styles+'<body>'+home+'</body>'); doc.close();
    const root = doc.documentElement;
    for (const scale of [100, 125, 160, 200]) {
      root.classList.toggle('lm-large-text', scale >= 130);
      for (let size=8;size<=40;size++) root.style.setProperty('--fs-'+size, size*scale/100+'px');
      const fail = reason => errors.push('Home '+width+'px at '+scale+'%: '+reason);
      const body = doc.querySelector('.hbd');
      const stats = doc.querySelectorAll('.storage-stats span');
      stats[0].textContent='79% used'; stats[1].textContent='';
      const verify = () => {
        const within = (child, parent) => {
          const a=child.getBoundingClientRect(), b=parent.getBoundingClientRect();
          return a.left>=b.left-1 && a.right<=b.right+1 && a.top>=b.top-1 && a.bottom<=b.bottom+1;
        };
        for (const card of doc.querySelectorAll('#home .hero, #home .ht')) {
          for (const child of card.querySelectorAll('.top,.meter,.storage-stats,.tb,.tt,.ts,b,small,.storage-stats span')) {
            if (!within(child,card) || child.scrollWidth>child.clientWidth+1 || child.scrollHeight>child.clientHeight+1) fail('content overflows '+card.textContent);
          }
        }
        const meter=doc.querySelector('.meter');
        if (meter.getBoundingClientRect().height < 7) fail('storage meter collapsed');
        const children=[...body.children];
        for (let i=1;i<children.length;i++) if(children[i-1].getBoundingClientRect().bottom>children[i].getBoundingClientRect().top+1) fail('home sections overlap');
        if(body.scrollWidth>body.clientWidth+1) fail('horizontal home overflow');
        body.scrollTop=body.scrollHeight;
        const last=doc.querySelector('.hl .ht:last-child');
        if(last.getBoundingClientRect().bottom>body.getBoundingClientRect().bottom+1) fail('last tool is unreachable');
        body.scrollTop=0;
      };
      verify();
      stats[0].textContent='172.9 GB used'; stats[1].textContent='45.4 GB free';
      doc.querySelector('.hg .ts').textContent='7.2 GB (8644)';
      verify();
    }
    viewport.remove();
  }
}

/* Prevent outline .li icons inheriting row geometry and toasts covering the toolbar. */
function checkCompactToast(errors, styles) {
  for (const width of [240, 320, 600]) {
    const frame=document.createElement('iframe');
    frame.style.cssText='display:block;width:'+width+'px;height:460px;border:0';
    document.body.appendChild(frame);
    const doc=frame.contentDocument;
    doc.open();doc.write('<!doctype html>'+styles+'<body><div id="toast" class="ok" style="display:block"><svg class="tk li" viewBox="0 0 24 24"></svg><button id="tc" style="display:none">Cancel</button><span id="tx">Copied 1 item</span><div id="tp" style="display:none"><i></i></div></div></body>');doc.close();
    const root=doc.documentElement,win=frame.contentWindow,t=doc.querySelector('#toast'),icon=t.querySelector('.tk');
    root.setAttribute('data-rm','');t.style.animation='none';root.style.setProperty('--dockh','80px');
    for(const scale of [100,160,200]){
      root.classList.toggle('lm-large-text',scale>=130);
      root.style.setProperty('--t-bodyM-size',14*scale/100+'px');
      root.style.setProperty('--t-bodyM-lh',20*scale/100+'px');
      const r=t.getBoundingClientRect(),g=icon.getBoundingClientRect();
      const fail=reason=>errors.push('Toast '+width+'px at '+scale+'%: '+reason);
      if(win.getComputedStyle(t).position!=='fixed'||Math.abs(r.bottom-(win.innerHeight-92))>2)fail('not anchored above the dock');
      if(g.height>21||g.width>21)fail('icon inherited list-row size');
      if(scale===100&&r.height>48)fail('one-line confirmation too tall');
      if(r.left<0||r.right>win.innerWidth+1||t.scrollWidth>t.clientWidth+1)fail('horizontal overflow');
    }
    frame.remove();
  }
}

/* Exercise the real scaling policy at every selectable slider combination. */
function checkCombinedScale(errors, styles) {
  const {profile,fit}=new Function(document.getElementById('scale-source').textContent+';return {profile:lmScaleProfile,fit:lmFitColumns}')();
  const frame=document.createElement('iframe');
  frame.style.cssText='display:block;width:320px;height:560px;border:0';
  document.body.appendChild(frame);
  const doc=frame.contentDocument;
  doc.open();doc.write('<!doctype html>'+styles+'<body><header id="top"><div class="bar mainb"><button class="ibtn" id="menub"></button><div class="ttl"><h1>LANShare</h1></div>'+['srch','tune','scan','dualb','cog','topmore'].map(id=>'<button class="ibtn" id="'+id+'"></button>').join('')+'</div></header></body>');doc.close();
  const root=doc.documentElement, win=frame.contentWindow;
  let failed=false;
  for(const physical of [320,400,600,960])for(let iface=80;iface<=160;iface+=5){
    const width=Math.round(physical*100/iface);
    frame.style.width=width+'px';
    for(let text=80;text<=200;text+=5){
      const p=profile(width,text),cap=fit(8,width,text);
      root.classList.toggle('lm-large-text',p.large);root.classList.toggle('lm-compact-toolbar',p.compact);
      root.style.setProperty('--fs-16',16*text/100+'px');
      root.style.setProperty('--fs-20',20*text/100+'px');
      const visible=[...doc.querySelectorAll('#top button')].filter(b=>win.getComputedStyle(b).display!=='none');
      const fail=reason=>{if(!failed){errors.push('Combined scale '+physical+'dp '+iface+'/'+text+': '+reason);failed=true}};
      if(cap<1||cap>8||cap!==p.columns)fail('invalid grid cap');
      if(p.compact&&(!visible.some(b=>b.id==='topmore')||visible.some(b=>['tune','scan','cog'].includes(b.id))))fail('toolbar overflow not delegated');
      for(const b of visible){const r=b.getBoundingClientRect();if(r.left<0||r.right>win.innerWidth+1)fail('toolbar action outside viewport')}
    }
  }
  frame.remove();
}
