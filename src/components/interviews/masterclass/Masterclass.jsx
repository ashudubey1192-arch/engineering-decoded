import { useEffect, useMemo, useRef, useState } from "react";
import { marked } from "marked";
import DOMPurify from "dompurify";
import hljs from "highlight.js/lib/common";
import renderMathInElement from "katex/contrib/auto-render";
import "katex/dist/katex.min.css";
import "highlight.js/styles/github-dark.css";
import ReferenceAssignmentDemo from "./ReferenceAssignmentDemo";
import OriginalAppReplay, { extractOriginalApps } from "./OriginalAppReplay";
import LinkedResources from "./LinkedResources";
import { LessonLayout } from "./lessonLayout";
import "./Masterclass.css";

const BASE = "/learn/interviews/masterclass";
const DATA = "/interview-masterclass";
const validId = /^[a-f0-9]{24}$/;
const mediaName = /^[a-f0-9]{64}\.(?:png|jpe?g|gif|webp|avif|mp4|webm)$/;
const esc = value => String(value ?? "").replace(/[&<>"']/g, char => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"})[char]);
marked.use({extensions:[
  {name:"imMathBlock",level:"block",start:src=>src.search(/^\s*(?:\$\$|\\\[)/m),tokenizer(src){
    const match=/^(?:\$\$([\s\S]*?)\$\$|\\\[([\s\S]*?)\\\])(?:\n|$)/.exec(src);
    if(match)return {type:"imMathBlock",raw:match[0],text:match[0]};
  },renderer(token){return '<div class="im-math">'+esc(token.text.trim())+'</div>';}},
  {name:"imMathInline",level:"inline",start:src=>src.indexOf("\\("),tokenizer(src){
    const match=/^\\\([\s\S]*?\\\)/.exec(src);
    if(match)return {type:"imMathInline",raw:match[0],text:match[0]};
  },renderer(token){return esc(token.text);}}
]});
const md = text => marked.parse(text, {gfm:true});
const inline = text => marked.parseInline(text, {gfm:true});
function asset(block) {
  if (!mediaName.test(block.path || "")) return "<p class='im-warning'>Visual asset unavailable</p>";
  const src = DATA + "/media/" + block.path;
  const title = esc(block.name || "Lesson visual");
  return "<figure>" + (/\.(mp4|webm)$/.test(block.path)
    ? '<video controls playsinline preload="metadata" src="'+src+'"></video>'
    : '<img loading="lazy" src="'+src+'" alt="'+title+'">') + "<figcaption>"+title+"</figcaption></figure>";
}
function safeMarkup(message, patches, index) {
  const html = LessonLayout.message(message.blocks, md, inline, asset, [], "assistant", patches, index);
  const fragment = DOMPurify.sanitize(html, {RETURN_DOM_FRAGMENT:true, FORBID_TAGS:["script","iframe","object","embed","form","input","style","button","audio","source"], FORBID_ATTR:["srcset","poster","autoplay","ping"]});
  fragment.querySelectorAll("[style]").forEach(el => {
    const css = el.getAttribute("style");
    if (!/^--ir-gap:\d{1,2}px;--ir-cols:[1-5]$/.test(css)) el.removeAttribute("style");
  });
  fragment.querySelectorAll("img,video").forEach(el => {
    const src=el.getAttribute("src") || "";
    const local = src.startsWith(DATA+"/media/") && mediaName.test(src.slice((DATA+"/media/").length));
    const embedded = el.tagName==="IMG" && /^data:image\/(?:svg\+xml;charset=utf-8,|(?:png|gif|jpe?g|webp|avif);base64,)/i.test(src);
    if (!local && !embedded) el.replaceWith(document.createTextNode("Image not included in the export"));
  });
  fragment.querySelectorAll("a").forEach(el => {
    const href = el.getAttribute("href") || "";
    if (!/^https?:\/\//i.test(href) && !href.startsWith("#")) el.removeAttribute("href");
    else { el.setAttribute("rel","noopener noreferrer"); if(!href.startsWith("#")) el.setAttribute("target","_blank"); }
  });
  const wrapper = document.createElement("div");
  wrapper.append(fragment);
  return wrapper.innerHTML;
}
function LessonBody({lesson}) {
  const ref = useRef(null);
  const originalApps=useMemo(()=>extractOriginalApps(lesson),[lesson]);
  const html = useMemo(() => {
    const wrapper=document.createElement("div");
    wrapper.innerHTML=lesson.messages.map((m,i) => safeMarkup(m,lesson.patches ?? {},i)).join("<hr>");
    let n=0;
    wrapper.querySelectorAll("h1,h2,h3").forEach(h=>{h.id="im-topic-"+(++n);});
    return wrapper.innerHTML;
  }, [lesson]);
  useEffect(() => {
    const root=ref.current;
    if (!root) return;
    renderMathInElement(root,{throwOnError:false,trust:false,maxExpand:500,delimiters:[
      {left:"$$",right:"$$",display:true},{left:"\\[",right:"\\]",display:true},{left:"\\(",right:"\\)",display:false}
    ]});
    root.querySelectorAll("pre code.language-svg").forEach(el => {
      const src=LessonLayout.diagram(el.textContent);
      if(src) {
        const img=document.createElement("img");
        img.src=src;img.alt="Original SVG diagram";
        el.closest("pre").replaceWith(img);
      }
    });
    root.querySelectorAll("pre code").forEach(el => {
      if(!el.classList.contains("language-mermaid")) { try{hljs.highlightElement(el);}catch{/* original code stays readable */} }
    });
    let stopped=false, observer;
    const diagrams=[...root.querySelectorAll("pre code.language-mermaid")];
    if(diagrams.length) import("mermaid").then(({default:mermaid}) => {
      if(stopped)return;
      mermaid.initialize({startOnLoad:false,securityLevel:"strict",theme:"neutral",flowchart:{htmlLabels:false},maxTextSize:40000});
      let n=0,queue=Promise.resolve();
      const render=el=>{
        observer?.unobserve(el);
        queue=queue.then(async()=>{
          if(stopped||!el.isConnected)return;
          const code=el.textContent;
          if(code.length>40000||/%%\s*\{|^\s*---|^\s*click\s+|<\s*(script|iframe|foreignObject)/im.test(code))return;
          try {
            const {svg}=await mermaid.render("im-"+lesson.id+"-"+(++n)+"-"+Date.now(),code);
            if(stopped)return;
            const img=document.createElement("img");
            img.alt="Diagram rendered from the original Mermaid lesson";
            img.src="data:image/svg+xml;charset=utf-8,"+encodeURIComponent(svg);
            el.closest("pre").before(img);
          } catch {/* Preserve the authored source on rendering error. */}
        });
      };
      if(window.IntersectionObserver){
        observer=new window.IntersectionObserver(entries=>entries.forEach(e=>{if(e.isIntersecting)render(e.target);}),{rootMargin:"600px"});
        diagrams.forEach(el=>observer.observe(el));
      }else diagrams.slice(0,5).forEach(render);
    }).catch(()=>{});
    return ()=>{ stopped=true;observer?.disconnect(); };
  },[html,lesson.id]);
  const toc=useMemo(()=>{
    const root=document.createElement("div");root.innerHTML=html;
    return [...root.querySelectorAll("h1,h2,h3")].filter(h=>h.textContent.length>8&&!/^[-+\d.,/% ]+$/.test(h.textContent)).map(h=>({id:h.id,text:h.textContent.trim(),level:h.tagName}));
  },[html]);
  return <>
    {originalApps.length>0&&<details className="im-toc im-original-gallery"><summary>Original animation sources · {originalApps.length} available</summary>
      {originalApps.map((app,index)=><OriginalAppReplay key={index} app={app} index={index}/>)}
    </details>}
    <details className="im-toc"><summary>Concepts and sub-concepts · {toc.length} sections</summary><nav aria-label="Lesson contents">{toc.map(h=><a key={h.id} data-level={h.level} href={"#"+h.id}>{h.text}</a>)}</nav></details>
    <article className="im-lessonBody" ref={ref} dangerouslySetInnerHTML={{__html:html}}/>
    </>;
}
async function getJSON(path,signal) {
  const response=await window.fetch(path,{signal});
  if(!response.ok) throw new Error("Lesson data is unavailable.");
  return response.json();
}
export default function Masterclass({navigate,lessonId}) {
  const [index,setIndex]=useState(null);
  const [lesson,setLesson]=useState(null);
  const [error,setError]=useState("");
  const [query,setQuery]=useState("");
  const [filter,setFilter]=useState("");
  const [searchText,setSearchText]=useState(null);
  useEffect(()=>{
    const abort=new window.AbortController();
    getJSON(DATA+"/index.json",abort.signal).then(setIndex).catch(e=>{if(!abort.signal.aborted)setError(e.message);});
    return ()=>abort.abort();
  },[]);
  useEffect(()=>{
    const abort=new window.AbortController();
    if(query.trim().length>1 && !searchText) getJSON(DATA+"/search.json",abort.signal).then(setSearchText).catch(()=>{});
    return ()=>abort.abort();
  },[query,searchText]);
  useEffect(()=>{
    const abort=new window.AbortController();
    if(lessonId && validId.test(lessonId)){
      getJSON(DATA+"/lessons/"+lessonId+".json",abort.signal).then(setLesson).catch(e=>{if(!abort.signal.aborted)setError(e.message);});
    }
    return ()=>abort.abort();
  },[lessonId]);
  const rows=index?.lessons ?? [];
  const words=query.trim().toLowerCase().split(/\s+/).filter(Boolean);
  const filtered=rows.filter(row=>(!filter||String(row.module)===filter) && words.every(word=>(row.title+" "+(row.displayTitle??"")+" "+(searchText?.[row.id]??"")).toLowerCase().includes(word)));
  const groups=Object.entries(Object.groupBy(filtered,r=>String(r.module))).sort((a,b)=>(Number(a[0])||999)-(Number(b[0])||999));
  const moduleLabel=n=>Number(n)?"Module "+String(n).padStart(2,"0"):"Supplementary interview material";
  if(lessonId) {
    const current=lesson?.id===lessonId?lesson:null;
    return <main className="im-shell"><button className="im-back" onClick={()=>navigate(BASE)}>← All masterclass lessons</button>
      {!validId.test(lessonId)?<p>Lesson not found.</p>:error?<p role="alert">{error}</p>:!current?<p aria-live="polite">Loading original lesson…</p>:<>
        <div className="im-eyebrow">{moduleLabel(current.module).toUpperCase()} · INTERVIEW MASTERCLASS</div>
        <h1>{current.title}</h1>
        {current.preview && <p className="im-warning">Preview excerpt only. Full lesson and original media require the project export.</p>}
        {current.sourceWarnings?.length>0 && <details className="im-warning"><summary>Visual fidelity notes</summary><ul>{current.sourceWarnings.map(w=><li key={w}>{w}</li>)}</ul></details>}
        {current.messages.some(m=>m.blocks.some(b=>b.text?.includes("Interactive reference assignment simulation"))) && <ReferenceAssignmentDemo/>}
        <LinkedResources resources={current.resources}/>
        <LessonBody lesson={current}/>
        <button className="im-back" onClick={()=>navigate(BASE)}>← Browse modules</button></>}
    </main>;
  }
  return <main className="im-shell">
    <button className="im-back" onClick={()=>navigate("/learn/interviews")}>← Interview Prep</button>
    <div className="im-hero"><div className="im-eyebrow">JAVA · CLOUD · GENERATIVE AI</div><h1>Interview Masterclass</h1><p>Explore original explanations, questions, code examples and visual lessons across the 69-module curriculum.</p>
      <div className="im-stats"><span><b>69</b> planned modules</span><span><b>{rows.length}{index?.sourceConversationCount?"/"+index.sourceConversationCount:""}</b> source conversations present</span><span><b>{new Set(rows.map(r=>r.module).filter(Boolean)).size}/69</b> modules available</span></div></div>
    <div className="im-filters"><input type="search" aria-label="Search interview lessons" placeholder="Search topics, questions or code…" value={query} onChange={e=>setQuery(e.target.value)}/>
    <select aria-label="Module" value={filter} onChange={e=>setFilter(e.target.value)}><option value="">All modules</option>{[...new Set(rows.map(r=>r.module))].sort((a,b)=>a-b).map(n=><option key={n} value={n}>{moduleLabel(n)}</option>)}</select></div>
    {error?<p role="alert">{error}</p>:!index?<p aria-live="polite">Loading masterclass…</p>:!rows.length?<p>Import pending. The preview will show the original project lessons once their archive is available.</p>:!filtered.length?<p>No matching lessons.</p>:<div className="im-groups">{groups.map(([n,items])=><details key={n} open={Boolean(query||filter)||Number(n)===1||groups.length<3}><summary><strong>{moduleLabel(n)}</strong><span>{items.length} lessons</span></summary><div className="im-list">{items.map(row=><button key={row.id} onClick={()=>navigate(BASE+"/"+row.id)}><small>{row.title}</small><strong>{row.displayTitle||row.title}</strong><span>{row.topics?row.topics+" sections · ":""}{row.visuals?row.visuals+" source diagrams · ":""}Read lesson →</span></button>)}</div></details>)}</div>}
  </main>
}
