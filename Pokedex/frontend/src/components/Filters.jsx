import { typeColor } from "../utils/pokemon";

export default function Filters({ types, selectedType, onTypeSelect }) {
  return (
    <div className="filter-list" role="group" aria-label="Filtrar por tipo">
      <button
        type="button"
        className={`filter-btn filter-all ${selectedType === "" ? "active" : ""}`}
        aria-pressed={selectedType === ""}
        onClick={() => onTypeSelect("")}
      >
        Todos
      </button>

      {types.map((type) => (
        <button
          type="button"
          key={type}
          className={`filter-btn ${selectedType === type ? "active" : ""}`}
          style={{ "--chip-color": typeColor(type) }}
          aria-pressed={selectedType === type}
          onClick={() => onTypeSelect(type)}
        >
          {type}
        </button>
      ))}
    </div>
  );
}
