import { useState } from "react";
const SAFE=/^[a-f0-9]{64}\.(?:html\.txt|java|md|txt|zip|xlsx|yaml)$/;
const PREFIX="/interview-masterclass/resources/";
const CSP="default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; font-src data:; connect-src 'none'; media-src data:; frame-src 'none'; worker-src 'none'; object-src 'none'; base-uri 'none'; form-action 'none'";
const safeHtmlSource=source=>{
 if(/<\s*(?:iframe|object|embed|base|form)\b|<script[^>]+src\s*=|<link[^>]+href\s*=/i.test(source))return false;
 const scripts=[...source.matchAll(/<script\b[^>]*>([\s\S]*?)<\/script\s*>/gi)].map(m=>m[1]).join("\n");
 return !/\b(?:eval|Function|fetch|import)\s*\(|\bnew\s+(?:XMLHttpRequest|WebSocket|EventSource)\s*\(|\b(?:sendBeacon)\s*\(|\b(?:window|globalThis|document)\s*\.\s*(?:location|open|cookie|localStorage|sessionStorage|indexedDB|parent|top|opener|postMessage)\b/i.test(scripts);
};
export function resourceFrame(source){
 if(!safeHtmlSource(source))return null;
 const meta='<meta http-equiv="Content-Security-Policy" content="'+CSP+'">';
 // Insert the conservative policy before any original script. The local source is never
 // served as executable HTML under the application origin; only inside this sandbox.
 if(/<head\b[^>]*>/i.test(source))return source.replace(/<head\b[^>]*>/i,m=>m+meta);
 return '<!doctype html><html><head>'+meta+'</head><body>'+source+'</body></html>';
}
function Resource({file}){
 const [html,setHtml]=useState(null);
 const [error,setError]=useState("");
 const [busy,setBusy]=useState(false);
 const [large,setLarge]=useState(false);
 if(!SAFE.test(file.path))return null;
 const url=PREFIX+file.path;
 const open=async()=>{
   if(html){setHtml(null);return;}
   setBusy(true);setError("");
   try{const r=await window.fetch(url);if(!r.ok)throw new Error("Source file could not be loaded");const source=await r.text();const doc=resourceFrame(source);if(!doc)throw new Error("Source file requires manual security review before it can run in the preview.");setHtml(doc)}
   catch(e){setError(e.message)}finally{setBusy(false)}
 };
 return <section className="im-original-app"><div className="im-original-app-header">
   <div><small>ORIGINAL LINKED STUDY MATERIAL</small><strong>{file.name}</strong><p>{file.type==="html"?"Original interactive study guide · isolated preview":"Original downloadable learning resource"}</p></div>
   {file.type==="html"&&<button disabled={busy} onClick={open}>{busy?"Loading…":html?"Close original guide":"Open original guide"}</button>}
   {html&&<button onClick={()=>setLarge(x=>!x)}>{large?"Normal height":"Expand"}</button>}
   <a className="im-resource-download" href={url} download={file.name}>Download original</a>
 </div>{error&&<p role="alert" className="im-warning">{error}</p>}{html&&<iframe sandbox="allow-scripts" referrerPolicy="no-referrer" title={"Original guide: "+file.name} srcDoc={html} height={large?1120:740}/>}</section>;
}
export default function LinkedResources({resources}){
 if(!resources?.length)return null;
 return <details id="original-linked-materials" className="im-toc im-linked-resources" open><summary>Original linked study materials · {resources.length} files</summary>
   {resources.map(file=><Resource key={file.path} file={file}/>)}
 </details>;
}
