import ModulePage from "../../learning/ModulePage";
import { getModule } from "../../../data/catalog";
import "../css/InterviewPreparation.css";
export default function InterviewPreparation({ navigate }) {
  return (
    <div className="module-interviews">
      <ModulePage module={getModule("interviews")} navigate={navigate} introContent={
        <section className="courseGroup">
          <h2>Interview Masterclass</h2>
          <p>Original Java, cloud, system design, and generative AI interview lessons across 69 modules.</p>
          <button className="courseCard" onClick={() => navigate("/learn/interviews/masterclass")}>Explore the Interview Masterclass →</button>
        </section>
      } />
    </div>
  );
}
