import { useState } from "react";

export default function ReferenceAssignmentDemo() {
  const [state,setState]=useState({first:100,second:0,shared:true});
  const second=state.shared?state.first:state.second;
  const act=action=>setState(prev=>{
    if(action==="add") return prev.shared?{...prev,first:prev.first+100}:{...prev,second:prev.second+100};
    if(action==="new") return {...prev,shared:false,second:0};
    if(action==="alias") return {...prev,shared:true};
    return {first:100,second:0,shared:true};
  });
  return <section className="im-simulation" aria-label="Reference assignment simulation">
    <small>WEB-NATIVE RECREATION · ORIGINAL INTERACTIVE WIDGET NOT EXPORTED</small>
    <h2>Interactive reference assignment</h2>
    <p>Mutate the shared object, then reassign the reference. Follow how the salary values change.</p>
    <svg role="img" aria-label={state.shared?"e1 and e2 reference the same Employee":"e1 and e2 reference different Employees"} viewBox="0 0 640 210" className="im-sim-graphic">
      <rect x="18" y="26" width="120" height="55" rx="10" fill="#2563eb22" stroke="#60a5fa"/>
      <rect x="18" y="130" width="120" height="55" rx="10" fill="#16a34a22" stroke="#4ade80"/>
      <text x="78" y="58" textAnchor="middle" fill="currentColor" fontSize="18">e1</text>
      <text x="78" y="163" textAnchor="middle" fill="currentColor" fontSize="18">e2</text>
      <path d="M138 54 C210 54 235 55 300 55" stroke="#60a5fa" strokeWidth="3" fill="none"/>
      <path className="im-sim-path" d={state.shared?"M138 158 C225 158 220 75 300 75":"M138 158 C225 158 220 157 300 157"} stroke="#4ade80" strokeWidth="3" fill="none" strokeDasharray="9 5"/>
      <rect x="300" y="20" width="305" height="76" rx="12" fill="#2563eb14" stroke="#60a5fa"/>
      <text x="320" y="47" fill="currentColor" fontSize="16">Employee A</text><text x="320" y="75" fill="currentColor" fontSize="19">salary = {state.first}</text>
      {!state.shared&&<g><rect x="300" y="118" width="305" height="76" rx="12" fill="#16a34a14" stroke="#4ade80"/>
        <text x="320" y="145" fill="currentColor" fontSize="16">Employee B</text><text x="320" y="173" fill="currentColor" fontSize="19">salary = {state.second}</text></g>}
    </svg>
    <div className="im-sim-values" aria-live="polite"><b>e1.salary = {state.first}</b><b>e2.salary = {second}</b></div>
    <div className="im-sim-controls"><button onClick={()=>act("add")}>Execute e2.salary += 100</button><button onClick={()=>act("new")}>Execute e2 = new Employee()</button><button onClick={()=>act("alias")}>Execute e2 = e1</button><button onClick={()=>act("reset")}>Reset</button></div>
  </section>;
}
