import { useState } from "react";
import "../css/Form.css";
import useEscapeKey from "../hooks/useEscapeKey";
import { STATS } from "../utils/pokemon";

// Formulário (em modal) para cadastrar ou editar um Pokémon.
// `pokemon` ausente = cadastro; presente = edição.
// `availableTypes` é a lista completa de tipos ({ id, name }) vinda da API.
export default function PokemonForm({
  pokemon,
  availableTypes,
  onSubmit,
  onClose,
}) {
  const isEditing = Boolean(pokemon);

  const [name, setName] = useState(pokemon?.name ?? "");
  const [stats, setStats] = useState(() => {
    const base = pokemon?.stats ?? {};
    return STATS.reduce((acc, { key }) => {
      acc[key] = base[key] ?? 0;
      return acc;
    }, {});
  });
  const [selectedTypeIds, setSelectedTypeIds] = useState(
    () => new Set((pokemon?.types ?? []).map((type) => type.id)),
  );
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);

  useEscapeKey(onClose);

  const handleStatChange = (key, value) => {
    const number = value === "" ? 0 : Math.max(0, Number(value));
    setStats((current) => ({ ...current, [key]: number }));
  };

  const toggleType = (id) => {
    setSelectedTypeIds((current) => {
      const next = new Set(current);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError(null);

    if (name.trim() === "") {
      setError("Informe o nome do Pokémon.");
      return;
    }
    if (selectedTypeIds.size === 0) {
      setError("Selecione pelo menos um tipo.");
      return;
    }

    const types = availableTypes
      .filter((type) => selectedTypeIds.has(type.id))
      .map((type) => ({ id: type.id, name: type.name }));

    const payload = { name: name.trim(), stats, types };

    try {
      setSaving(true);
      await onSubmit(payload);
      onClose();
    } catch (err) {
      setError(err.message);
      setSaving(false);
    }
  };

  return (
    <div
      className="form-overlay"
      role="dialog"
      aria-modal="true"
      aria-label={isEditing ? "Editar Pokémon" : "Cadastrar Pokémon"}
      onClick={onClose}
    >
      <form
        className="pokemon-form"
        onClick={(event) => event.stopPropagation()}
        onSubmit={handleSubmit}
      >
        <header className="form-header">
          <h2>{isEditing ? "Editar Pokémon" : "Cadastrar Pokémon"}</h2>
          <button
            type="button"
            className="form-close"
            onClick={onClose}
            aria-label="Fechar"
          >
            ✕
          </button>
        </header>

        <label className="form-field">
          <span>Nome</span>
          <input
            type="text"
            value={name}
            onChange={(event) => setName(event.target.value)}
            placeholder="Ex.: Pikachu"
            autoFocus
          />
        </label>

        <fieldset className="form-stats">
          <legend>Atributos</legend>
          <div className="form-stats-grid">
            {STATS.map(({ key, label }) => (
              <label key={key} className="form-field">
                <span>{label}</span>
                <input
                  type="number"
                  min="0"
                  value={stats[key]}
                  onChange={(event) => handleStatChange(key, event.target.value)}
                />
              </label>
            ))}
          </div>
        </fieldset>

        <fieldset className="form-types">
          <legend>Tipos</legend>
          <div className="form-types-grid">
            {availableTypes.map((type) => (
              <label key={type.id} className="form-type-option">
                <input
                  type="checkbox"
                  checked={selectedTypeIds.has(type.id)}
                  onChange={() => toggleType(type.id)}
                />
                {type.name}
              </label>
            ))}
          </div>
        </fieldset>

        {error && <p className="form-error">{error}</p>}

        <footer className="form-actions">
          <button type="button" className="tool-btn" onClick={onClose}>
            Cancelar
          </button>
          <button type="submit" className="tool-btn active" disabled={saving}>
            {saving ? "Salvando..." : isEditing ? "Salvar" : "Cadastrar"}
          </button>
        </footer>
      </form>
    </div>
  );
}
