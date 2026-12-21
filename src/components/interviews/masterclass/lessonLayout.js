"use strict";
// Interpret the static subset of ChatGPT layouts. Never evaluate exported code.
export const LessonLayout = (() => {
  const aliases = new Set(('grid grid-item card box caption title text row column stack divider spacer badge pill icon '+
    'list list-item checkbox progress progress-bar image asyncimage img link button br kbd strong em b i u sub sup '+
    'svg animation canvas iframe video').split(' '));
  const single = new Set('divider spacer icon br image asyncimage img'.split(' '));
  const escape = s => String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const number = (s,low,high,fallback) => s==null||!/^\d+(?:\.\d+)?$/.test(s)?fallback:Math.min(high,Math.max(low,Number(s)));
  const mediaFile = /^[a-f0-9]{64}\.(?:gif|png|webp|avif|jpe?g|svg|webm|mp4)$/;
  const base64Image = /^data:image\/(?:png|gif|jpe?g|webp|avif);base64,[A-Za-z0-9+/]+={0,2}$/i;
  function attrs(s){
    const out=Object.create(null);
    const r=/([a-z][\w-]*)\s*=\s*(?:"([^"]*)"|'([^']*)'|\{\s*([^{}]*)\s*\}|([^\s>]+))/gi;
    for(const m of s.matchAll(r)){
      let v=m[2]??m[3]??m[4]??m[5];
      out[m[1].toLowerCase()]=v.replace(/^(['"])(.*)\1$/,'$2');
    }
    return out;
  }
  function keys(ref){
    let name=String(ref||'').split('?')[0].split(/[\\/]/).pop();
    try{name=decodeURIComponent(name)}catch{}
    name=name.toLowerCase();
    return [...new Set([name,...(name.match(/file[-_][a-z0-9]{6,}/g)||[])])].filter(Boolean);
  }
  function mediaMap(blocks){
    const map=new Map();
    for(const b of blocks){
      if(!mediaFile.test(b.path))continue;
      for(const k of [...keys(b.name),...keys(b.ref),...keys(b.path)]){
        if(!map.has(k))map.set(k,b);
        else if(map.get(k)?.path!==b.path)map.set(k,null);
      }
    }
    return map;
  }
  function parse(text,user=false){
    const lower=text.toLowerCase();
    const root={type:'root',children:[]}, stack=[root];
    const add=(v)=>{
      let array=stack[stack.length-1].children;
      if(typeof v==='string'&&typeof array[array.length-1]==='string')array[array.length-1]+=v;
      else if(v)array.push(v);
    };
    const rx=/^[ \t]*(?:`{3,}|~{3,})[^\n]*|`+[^`\n]+`+|<\/?[a-zA-Z][\w-]*(?:\s+(?:"[^"]*"|'[^']*'|\{[^{}]*\}|[^\x22'{}<>])*)?\s*\/?>|!\[([^\]\n]*)\]\(([^\n)]*)\)|\ue200[^\ue201\n]*\ue201/gm;
    let i=0,m;
    while((m=rx.exec(text))){
      const token=m[0], start=m.index;
      const fence=token.match(/^[ \t]*(`{3,}|~{3,})/);
      if(fence){
        const close=new RegExp('^[ \\t]*'+fence[1][0]+'{'+fence[1].length+',}[ \\t]*$','gm');
        close.lastIndex=rx.lastIndex;
        const end=close.exec(text);
        rx.lastIndex=end?close.lastIndex:text.length;
        continue;
      }
      if(token.startsWith('`'))continue;
      if(token.startsWith('![')){
        add(text.slice(i,start));add({type:'img',a:{alt:m[1],src:m[2].trim().replace(/\s+"[^"]*"$/,'')},children:[]});
        i=rx.lastIndex;continue;
      }
      if(token.startsWith('\ue200')){
        if(!/^\ue200(?:image_group|image|genui|widget|visualize)\b/i.test(token))continue;
        add(text.slice(i,start));add({type:'widget',a:{},raw:token,children:[]});
        i=rx.lastIndex;continue;
      }
      const name=token.match(/^<\/?([\w-]+)/)[1].toLowerCase();
      if(!aliases.has(name)||user)continue;
      const closing=token.startsWith('</');
      if(closing){
        let j=stack.length-1;
        while(j>0&&stack[j].type!==name)j--;
        if(j===0&&!single.has(name))continue;
        add(text.slice(i,start));i=rx.lastIndex;
        if(j>0)stack.length=j;
        continue;
      }
      const alone=token.endsWith('/>')||single.has(name);
      if(!alone&&stack.length>1&&stack.length>=40)continue;
      if(!alone&&stack.length===1&&lower.indexOf('</'+name+'>',rx.lastIndex)<0)continue;
      add(text.slice(i,start));i=rx.lastIndex;
      const node={type:name,a:attrs(token),token,children:[]};
      if(['svg','animation','canvas','iframe','video'].includes(name)&&!alone){
        const end=new RegExp('</'+name+'\\s*>','gi');end.lastIndex=i;
        if(end.exec(text)){
          node.raw=text.slice(start,end.lastIndex);
          rx.lastIndex=i=end.lastIndex;
        }
      }
      add(node);
      if(!node.raw&&!alone)stack.push(node);
    }
    add(text.slice(i));return root;
  }
  function diagram(raw){
    if(!raw||raw.length>1500000||/<(?:script|iframe|object|embed|style|foreignObject)\b|<!|<\?|\son\w+\s*=|\{[#@]|\{[a-zA-Z]|(?:href|src)\s*=\s*["'](?!#)|url\(\s*["']?(?!#)/i.test(raw))return '';
    let svg=raw.replace(/\b([\w-]+)=\{(-?[\d.]+)\}/g,'$1="$2"');
    if(!/^<svg[^>]+xmlns\s*=/i.test(svg))svg=svg.replace(/^<svg/i,'<svg xmlns="http://www.w3.org/2000/svg"');
    svg=svg.replace(/\b(strokeWidth|strokeLinecap|strokeLinejoin|strokeDasharray|textAnchor|fontSize|fontWeight|fillOpacity|dominantBaseline)=/g,x=>x.replace(/[A-Z]/g,c=>'-'+c.toLowerCase()));
    if(typeof window!=='undefined'&&typeof window.DOMParser!=='undefined'&&new window.DOMParser().parseFromString(svg,'image/svg+xml').querySelector('parsererror'))return '';
    try{return 'data:image/svg+xml;charset=utf-8,'+encodeURIComponent(svg)}catch{return ''}
  }
  function message(blocks,md,inline,asset,extras=[],role='assistant',patches={},messageIndex=0){
    const map=mediaMap([...blocks,...extras]),claimed=new Set(),references=new Set();
    let count=0;
    function fallback(description,raw=''){
      let hash=2166136261;
      for(const c of description+raw)hash=Math.imul(hash^c.charCodeAt(0),16777619);
      const slot=messageIndex+'-'+count+++'-'+(hash>>>0).toString(16);
      const file=patches[slot];
      if(file)return '<div class="ir-filled">'+asset(file)+'<button data-unfill="'+slot+'">Remove local copy</button></div>';
      return '<div class="ir-unavailable"><strong>'+escape(description)+'</strong>'+
        '<small>This visual needs its original asset or a web-native recreation.</small>'+
        (raw?'<details><summary>Original markup</summary><pre>'+escape(raw)+'</pre></details>':'')+'</div>'
    }
    function display(node,compact=false){
      if(typeof node==='string'){
        if(!node.trim())return compact?' ':'';
        return compact?inline(node):md(node)
      }
      const {type:t,a={},children,raw}=node;
      const content=(small=false)=>children.map(n=>display(n,small)).join('');
      if(t==='root')return content();
      if(['image','asyncimage','img','video','svg','canvas','animation','iframe','widget'].includes(t)){
        const ref=a.src||a.url||a['asset-pointer']||a.fileid||'';
        const caption=a.alt||a.title||a.query||'';
        const label=caption||keys(ref)[0]||'';
        if(ref){references.add(ref);references.add(ref.split('/').pop().slice(0,200))}
        let src=t==='svg'?diagram(raw):base64Image.test(ref)?ref:'';
        if(!src){
          const file=keys(ref).map(k=>map.get(k)).find(Boolean);
          if(file){claimed.add(file.path);return asset({...file,name:caption||file.name})}
          const what=t==='svg'?'Diagram':/^(image|asyncimage|img)$/.test(t)?'Image':'Interactive content';
          return fallback(what+' not included in the export'+(label?' · '+label.slice(0,180):''),raw);
        }
        return '<figure class="ir-visual"><div class="wide"><img src="'+escape(src)+'" alt="'+escape(caption||'Diagram')+'" loading="lazy"></div>'+(caption?'<figcaption>'+escape(caption)+'</figcaption>':'')+'</figure>'
      }
      if(t==='br')return '<br>';
      if(t==='divider')return '<hr>';
      if(t==='spacer')return '<span class="ir-spacer"></span>';
      if(t==='icon'){
        const names={'check-circle':'✓','check-circle-filled':'✓',check:'✓',star:'★',clock:'◷',circle:'○','arrow-right':'→','arrow-down':'↓',info:'ⓘ',warning:'⚠',code:'&lt;/&gt;',book:'▤','book-open':'▤','file-text':'▤',database:'▥',target:'◎'};
        return '<span class="ir-icon" aria-hidden="true">'+(Object.prototype.hasOwnProperty.call(names,a.name)?names[a.name]:'•')+'</span>'
      }
      if(t==='link'){
        const url=a.href||a.url||'';
        return /^https?:\/\//i.test(url)?'<a target="_blank" rel="noopener noreferrer" href="'+escape(url)+'">'+content(true)+'</a>':content(true);
      }
      if(t==='button')return '<span class="ir-badge">'+content(true)+'</span>';
      if(['strong','b','em','i','kbd','sub','sup','u'].includes(t))return '<'+t+'>'+content(true)+'</'+t+'>';
      if(t==='checkbox')return '<div class="ir-check">'+(a.checked==='true'?'☑ ':'☐ ')+content(true)+'</div>';
      if(t==='progress'||t==='progress-bar'){
        const max=number(a.max,1,1000000,100);
        const value=number(a.value,0,max,0);
        return '<progress aria-label="Progress" max="'+max+'" value="'+value+'"></progress>'+content(true)
      }
      const gap=number(a.gap,0,8,t==='grid'?3:2)*4;
      const columns=Math.floor(number(a.columns,1,5,2));
      const classes=['ir-'+t];
      if(/^(sm|xs|md|lg|xl|2xl|3xl)$/.test(a.size))classes.push('ir-'+a.size);
      if(/^(bold|semibold|medium)$/.test(a.weight))classes.push('ir-bold');
      if(a.align==='center')classes.push('ir-center');
      if(a.color==='secondary')classes.push('ir-muted');
      if(a.color==='success')classes.push('ir-positive');
      if(a.color==='warning')classes.push('ir-warning');
      if(a.border==='true'||/\sborder(?:\s|>)/.test(node.token||''))classes.push('ir-frame');
      const short=['title','text','badge','caption','pill'].includes(t);
      const tag=short?'span':t==='list'?(a.marker==='number'?'ol':'ul'):t==='list-item'?'li':'div';
      return '<'+tag+' class="'+classes.join(' ')+'" style="--ir-gap:'+gap+'px;--ir-cols:'+columns+'">'+content(short)+'</'+tag+'>'
    }
    const parts=[];
    let group=[];
    function flush(){
      if(!group.length)return;
      const text=group.join('\n');
      try{parts.push(display(parse(text,role==='user')))}catch{parts.push(md(text))}
      group=[];
    }
    for(const b of blocks){
      if(typeof b.text==='string')group.push(b.text);
      else {flush();parts.push(b)}
    }
    flush();
    return parts.map(b=>typeof b==='string'?b:claimed.has(b.path)||references.has(b.missing)?'':b.missing?fallback('File unavailable · '+b.missing):asset(b)).join('');
  }
  return {message,parse,diagram}
})();
