import { useMemo,useState } from "react";

// Source is an educational app fragment from the explicitly selected Interview project.
// It is never executed in the Engineering Decoded page's origin. Block actual access
// primitives and navigation, and use an opaque-origin sandbox + restrictive CSP.
const unsafe=[
  /\b(?:fetch|eval|Function|import)\s*\(/i,
  /\b(?:XMLHttpRequest|WebSocket|EventSource|sendBeacon)\b/i,
  /\b(?:window|globalThis|document)\s*\.\s*(?:location|open|cookie|localStorage|sessionStorage|indexedDB|parent|top|opener|postMessage)\b/i,
  /\b(?:parent|top|opener)\s*\.\s*(?:location|postMessage|document|open)\b/i,
  /<\s*(?:iframe|object|embed|form|link|meta|base)\b/i,
  /<script[^>]+src\s*=/i,
  /\b(?:navigator\.clipboard|navigator\.credentials)\b/i,
  /\b(?:localStorage|sessionStorage)\s*\.\w+\(/i,
  /https?:\/\/(?!www\.w3\.org\/2000\/svg)/i,
];
const field=(key,label,type,value,extra={})=>({key,label,type,value,...extra});
const bindings=[
  [field("operation","Operation","select","merge",{options:[["branch","Branching"],["merge","Merging"],["rebase","Rebasing"]]}),field("frame","Step","range",0,{min:0,max:3,step:1})],
  [field("direction","Flex direction","select","row",{options:[["row","Row"],["row-reverse","Row reverse"],["column","Column"],["column-reverse","Column reverse"]]}),field("justify","Justify content","select","space-between",{options:["flex-start","center","flex-end","space-between","space-around","space-evenly"].map(x=>[x,x])}),field("align","Align items","select","center",{options:["stretch","flex-start","center","flex-end","baseline"].map(x=>[x,x])}),field("fgap","Gap (px)","range",8,{min:0,max:24,step:4})],
  [field("running","Run animation","checkbox",true),field("speed","Animation duration (seconds)","range",2,{min:0.5,max:5,step:0.5})],
  [field("stage","Request stage","range",0,{min:0,max:4,step:1}),field("stop","First failing stage","select",4,{options:[[1,"Authentication"],[2,"Authorization"],[3,"Admission"],[4,"No rejection"]]})],
  [field("deny","Enable default-deny","checkbox",true),field("gateway","Allow Gateway → Payment Service","checkbox",true),field("db","Allow Payment Service → PostgreSQL","checkbox",true),field("dns","Allow Payment Service → DNS","checkbox",false)],
  [field("scenario","Failure scenario","select","CrashLoopBackOff",{options:["Healthy Pod","FailedScheduling","ImagePullBackOff","CrashLoopBackOff","OOMKilled","Readiness failure","Service failure"].map(x=>[x,x])})],
];

function safeJson(value){return JSON.stringify(value).replace(/</g,"\\u003c");}
function schemaFor(source){
  const keys=[...new Set([...source.matchAll(/__bindings(?:\?\.)?\.?(\w+)/g)].map(m=>m[1]))].sort();
  if(!keys.length)return [];
  return bindings.find(schema=>schema.map(x=>x.key).sort().join(",")===keys.join(","))??null;
}
export function extractOriginalApps(lesson){
 const apps=[];
 for(const message of lesson.messages)for(const block of message.blocks){
   const text=block.text??"";
   for(const match of text.matchAll(/App source \(HTML and JavaScript\)\s*`{3,}html\s*([\s\S]*?)`{3,}/gi)){
     const source=match[1].trim();
     const previous=text.slice(Math.max(0,match.index-1600),match.index);
     const headings=[...previous.matchAll(/^\s*#{1,6}\s+(.+)$/gm)];
     const schema=schemaFor(source);
     apps.push({source, title:headings.at(-1)?.[1]?.replace(/^\s*#+\s*/,"")??"Original interactive visual",fields:schema,approved:source.length<60000&&schema!==null&&!unsafe.some(rx=>rx.test(source))});
   }
 }
 return apps;
}

export function buildReplayDocument(app){
 if(!app.approved)return "";
 const schema=app.fields;
 const wrapper= schema.length? `
<script>
(function(){
  const defs=${safeJson(schema)};
  const effects=[];
  const states=Object.fromEntries(defs.map(f=>[f.key,f.value]));
  Object.defineProperty(globalThis,"__bindings",{get:()=>states});
  Object.defineProperty(globalThis,"__effect",{value:fn=>{if(typeof fn==="function"){effects.push(fn);fn()}}});
  const panel=document.createElement("div");panel.className="restore-controls";
  const title=document.createElement("p");title.textContent="Restored controls for the original animation source";panel.append(title);
  for(const f of defs){
    const label=document.createElement("label");const caption=document.createElement("span");caption.textContent=f.label;label.append(caption);
    const input=document.createElement(f.type==="select"?"select":"input");
    if(f.type==="select"){for(const [val,desc] of f.options){const opt=document.createElement("option");opt.value=String(val);opt.textContent=desc;input.append(opt);}input.value=String(f.value);}
    else{input.type=f.type;if(f.type==="checkbox")input.checked=f.value;else{input.min=f.min;input.max=f.max;input.step=f.step;input.value=f.value;}}
    const value=document.createElement("output");value.textContent=f.type==="range"?String(f.value):"";
    input.addEventListener("input",()=>{states[f.key]=f.type==="checkbox"?input.checked:typeof f.value==="number"?Number(input.value):input.value;if(f.type==="range")value.textContent=String(states[f.key]);effects.forEach(fn=>fn())});
    label.append(input,value);panel.append(label);
  }
  document.body.prepend(panel);
})();
</script>` : "";
 const csp="default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; font-src data:; connect-src 'none'; media-src data:; frame-src 'none'; worker-src 'none'; object-src 'none'; base-uri 'none'; form-action 'none'";
 return `<!doctype html><html lang="en"><head><meta charset="utf-8"><meta http-equiv="Content-Security-Policy" content="${csp}"><meta name="viewport" content="width=device-width, initial-scale=1"><style>:root{color-scheme:light dark}body{margin:0;padding:12px;color:light-dark(#172033,#e2e8f0);background:light-dark(#fff,#181818);font:14px/1.55 system-ui,sans-serif;overflow-wrap:anywhere}.restore-controls{display:flex;flex-wrap:wrap;gap:10px;padding:12px;margin-bottom:12px;border:1px solid #8886;border-radius:10px}.restore-controls p{width:100%;margin:0;font-weight:600}.restore-controls label{display:flex;align-items:center;gap:6px}.restore-controls input,.restore-controls select{font:inherit;color:inherit;max-width:175px}canvas,svg{max-width:100%}@media(prefers-reduced-motion:reduce){*,*::before,*::after{animation-duration:0.001s!important;transition-duration:0.001s!important}}</style></head><body>${wrapper}${app.source}</body></html>`;
}
export default function OriginalAppReplay({app,index}){
 const [running,setRunning]=useState(false);
 const [expanded,setExpanded]=useState(false);
 const doc=useMemo(()=>buildReplayDocument(app),[app]);
 if(!app.approved)return <p className="im-warning">Original app source retained below. Interactive replay requires safety review.</p>;
 return <section className="im-original-app" aria-label={"Original animation "+(index+1)}>
   <div className="im-original-app-header"><div><small>ORIGINAL AUTHORED APP SOURCE</small><strong>{app.title}</strong><p>{app.fields.length?"Original animation code with restored controls.":"Original animation code and its embedded controls."} Runs in a separate restricted frame.</p></div>
     <button type="button" onClick={()=>setRunning(x=>!x)}>{running?"Stop original animation":"Run original animation"}</button>
     {running&&<button type="button" onClick={()=>setExpanded(x=>!x)}>{expanded?"Normal height":"Expand"}</button>}
   </div>
   {running&&<iframe title={"Original animation: "+app.title} sandbox="allow-scripts" referrerPolicy="no-referrer" srcDoc={doc} height={expanded?850:510} loading="lazy"/>}
 </section>;
}
