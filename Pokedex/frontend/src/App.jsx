import { useEffect, useLayoutEffect, useMemo, useRef, useState } from "react";
import { createPortal } from "react-dom";
import "./css/Controls.css";
import "./css/DeviceFrame.css";
import "./css/RetroExtras.css";
import CompareBar from "./components/CompareBar";
import ComparisonModal from "./components/ComparisonModal";
import Header from "./components/Header";
import PokemonDetails from "./components/PokemonDetails";
import PokemonForm from "./components/PokemonForm";
import PokemonList from "./components/PokemonList";
import TrainersSection from "./components/TrainersSection";
import useLocalStorage from "./hooks/useLocalStorage";
import useDeviceScreen from "./hooks/useDeviceScreen";
import useFavorites from "./hooks/useFavorites";
import usePokedex from "./hooks/usePokedex";
import useTrainers from "./hooks/useTrainers";
import { getTypeNames, sortPokemon } from "./utils/pokemon";

function App() {
    const { deviceRef, screenRef } = useDeviceScreen();

    // Dados vindos da API (Spring Boot + MongoDB)
    const {
        pokemon: allPokemon,
        types,
        status,
        error,
        createPokemon,
        updatePokemon,
        deletePokemon,
    } = usePokedex();
    const { trainers } = useTrainers();
    const { favorites, toggleFavorite } = useFavorites();

    const [activeTab, setActiveTab] = useState("pokedex");
    const [searchTerm, setSearchTerm] = useState("");
    const [selectedType, setSelectedType] = useState("");
    const [sortKey, setSortKey] = useState("id");
    const [sortDirection, setSortDirection] = useState("asc");
    const [onlyFavorites, setOnlyFavorites] = useState(false);
    const [selectedPokemon, setSelectedPokemon] = useState(null);
    const [compareIds, setCompareIds] = useState([]);
    const [isComparing, setIsComparing] = useState(false);

    // Formulário de cadastro/edição: null = fechado; {} = cadastro; {...} = edição
    const [formPokemon, setFormPokemon] = useState(undefined);
    const isFormOpen = formPokemon !== undefined;

    const listScroll = useRef(0);
    const listFocus = useRef(null);

    const pokemonById = useMemo(
        () => new Map(allPokemon.map((p) => [p.id, p])),
        [allPokemon],
    );

    // Tipos que realmente aparecem nos Pokémon, para o filtro.
    const availableTypes = useMemo(() => {
        const used = new Set(allPokemon.flatMap(getTypeNames));
        return types.map((type) => type.name).filter((name) => used.has(name));
    }, [allPokemon, types]);

    function openPokemon(pokemon) {
        listScroll.current = screenRef.current.querySelector('.screen-content').scrollTop;
        listFocus.current = `Ver detalhes de ${pokemon.name}`;
        setSelectedPokemon(pokemon);
    }

    useLayoutEffect(() => {
        const content = screenRef.current?.querySelector('.screen-content');
        if (!content) return;
        content.scrollTop = selectedPokemon || isComparing ? 0 : listScroll.current;
        if (!selectedPokemon && !isComparing && listFocus.current) {
            const card = [...content.querySelectorAll('.pokemon-card')].find(
                (item) => item.getAttribute('aria-label') === listFocus.current,
            );
            card?.focus({ preventScroll: true });
        }
    }, [selectedPokemon, isComparing, screenRef]);

    const [savedTheme, setTheme] = useLocalStorage("pokedex-theme", "light");
    const theme = savedTheme === "dark" ? "dark" : "light";

    useEffect(() => {
        document.documentElement.dataset.theme = theme;
    }, [theme]);

    // Estado derivado: a lista exibida é calculada a partir dos filtros.
    const visiblePokemon = useMemo(() => {
        const term = searchTerm.trim().toLowerCase().replace(/^#/, "");

        const filtered = allPokemon.filter((pokemon) => {
            const matchesSearch =
                term === "" ||
                pokemon.name.toLowerCase().includes(term) ||
                (/^\d+$/.test(term) && pokemon.id === Number(term));

            const matchesType =
                selectedType === "" ||
                getTypeNames(pokemon).includes(selectedType);

            const matchesFavorite =
                !onlyFavorites || favorites.includes(pokemon.id);

            return matchesSearch && matchesType && matchesFavorite;
        });

        return sortPokemon(filtered, sortKey, sortDirection);
    }, [
        allPokemon,
        searchTerm,
        selectedType,
        onlyFavorites,
        favorites,
        sortKey,
        sortDirection,
    ]);

    // Máximo de 2 na comparação: ao escolher um terceiro, o mais antigo sai.
    const toggleCompare = (id) =>
        setCompareIds((current) =>
            current.includes(id)
                ? current.filter((compareId) => compareId !== id)
                : [...current.slice(-1), id],
        );

    const handleSortKeyChange = (key) => {
        setSortKey(key);
        setSortDirection(key === "id" || key === "name" ? "asc" : "desc");
    };

    const openRandomPokemon = () => {
        if (allPokemon.length === 0) return;
        const index = Math.floor(Math.random() * allPokemon.length);
        openPokemon(allPokemon[index]);
    };

    // ---- CRUD ----
    const handleFormSubmit = async (payload) => {
        if (formPokemon && formPokemon.id != null) {
            const updated = await updatePokemon(formPokemon.id, payload);
            // mantém o detalhe aberto sincronizado
            if (selectedPokemon?.id === updated.id) setSelectedPokemon(updated);
        } else {
            await createPokemon(payload);
        }
    };

    const handleDelete = async (pokemon) => {
        const ok = window.confirm(`Excluir ${pokemon.name}? Esta ação não pode ser desfeita.`);
        if (!ok) return;
        await deletePokemon(pokemon.id);
        setSelectedPokemon(null);
        setCompareIds((ids) => ids.filter((id) => id !== pokemon.id));
    };

    const comparedPokemon = compareIds
        .map((id) => pokemonById.get(id))
        .filter(Boolean);

    const cardProps = {
        favorites,
        compareIds,
        onPokemonClick: openPokemon,
        onToggleFavorite: toggleFavorite,
        onToggleCompare: toggleCompare,
    };

    const noFavorites = onlyFavorites && favorites.length === 0;

    return (
        <div className="app-container pokedex-device" ref={deviceRef}>
            <div className="device-frame">
                <div className="device-artwork">
                    <img
                        src="/images/pokedex-frame.svg"
                        alt=""
                        draggable="false"
                    />
                    <div className="device-lights" aria-hidden="true">
                        <span className="device-light device-light-green light-upper" />
                        <span className="device-light device-light-green light-lower" />
                        <span className="device-light device-light-blue" />
                    </div>
                    <div
                        className="tabs device-tabs"
                        role="tablist"
                        aria-label="Seções da Pokédex"
                    >
                        <button
                            type="button"
                            role="tab"
                            id="pokedex-tab"
                            aria-controls="device-screen"
                            aria-label="Pokédex"
                            title="Pokédex"
                            aria-selected={activeTab === "pokedex"}
                            className={`tab-btn ${activeTab === "pokedex" ? "active" : ""}`}
                            onClick={() => { setIsComparing(false); setSelectedPokemon(null); setActiveTab("pokedex"); }}
                        >
                            <span className="tab-short-label" aria-hidden="true">PKMN</span>
                            <span className="tab-full-label" aria-hidden="true">Pokémons</span>
                        </button>
                        <button
                            type="button"
                            role="tab"
                            id="trainers-tab"
                            aria-controls="device-screen"
                            aria-label="Treinadores"
                            title="Treinadores"
                            aria-selected={activeTab === "trainers"}
                            className={`tab-btn ${activeTab === "trainers" ? "active" : ""}`}
                            onClick={() => { setIsComparing(false); setSelectedPokemon(null); setActiveTab("trainers"); }}
                        >
                            <span className="tab-short-label" aria-hidden="true">TIME</span>
                            <span className="tab-full-label" aria-hidden="true">Treinadores</span>
                        </button>
                    </div>
                </div>

                {createPortal(
                    <div
                        ref={screenRef}
                        className="main-screen device-main-screen"
                        id="device-screen"
                        role="tabpanel"
                        aria-labelledby={activeTab === "pokedex" ? "pokedex-tab" : "trainers-tab"}
                        tabIndex={0}
                    >
                        <div
                            className="screen-content"
                            tabIndex={0}
                            role="region"
                            aria-label="Conteúdo da Pokédex"
                        >
                            <div className="screen-theme-control">
                                <button
                                    type="button"
                                    className="theme-toggle"
                                    onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
                                    aria-label={theme === "dark" ? "Ativar tema claro" : "Ativar tema escuro"}
                                >
                                    {theme === "dark" ? "☀️ Claro" : "🌙 Escuro"}
                                </button>
                            </div>

                            {status === "loading" ? (
                                <div className="api-message">
                                    <h3>Carregando Pokémon...</h3>
                                    <p>Buscando os dados na API.</p>
                                </div>
                            ) : status === "error" ? (
                                <div className="api-message">
                                    <h3>Não foi possível carregar os dados</h3>
                                    <p>{error}</p>
                                    <p>Verifique se o backend (Spring Boot) está rodando em {import.meta.env.VITE_API_URL ?? "http://localhost:8080/api"}.</p>
                                </div>
                            ) : isComparing && comparedPokemon.length === 2 ? (
                                <ComparisonModal
                                    a={comparedPokemon[0]}
                                    b={comparedPokemon[1]}
                                    onClose={() => setIsComparing(false)}
                                />
                            ) : selectedPokemon ? (
                                <PokemonDetails
                                    key={selectedPokemon.id}
                                    pokemon={selectedPokemon}
                                    isFavorite={favorites.includes(selectedPokemon.id)}
                                    onToggleFavorite={toggleFavorite}
                                    onEdit={(p) => setFormPokemon(p)}
                                    onDelete={handleDelete}
                                    onClose={() => setSelectedPokemon(null)}
                                />
                            ) : activeTab === "pokedex" ? (
                                <>
                                    <Header
                                        searchTerm={searchTerm}
                                        onSearchChange={setSearchTerm}
                                        availableTypes={availableTypes}
                                        selectedType={selectedType}
                                        onTypeSelect={setSelectedType}
                                        toolbarProps={{
                                            sortKey,
                                            onSortKeyChange: handleSortKeyChange,
                                            sortDirection,
                                            onToggleDirection: () =>
                                                setSortDirection((d) => (d === "asc" ? "desc" : "asc")),
                                            onlyFavorites,
                                            onToggleOnlyFavorites: () => setOnlyFavorites((v) => !v),
                                            favoritesCount: favorites.length,
                                            onRandom: openRandomPokemon,
                                            onCreate: () => setFormPokemon({}),
                                            resultCount: visiblePokemon.length,
                                        }}
                                    />

                                    <PokemonList
                                        pokemonData={visiblePokemon}
                                        emptyTitle={noFavorites ? "Nenhum favorito ainda" : "Nenhum Pokémon encontrado"}
                                        emptyText={
                                            noFavorites
                                                ? "Clique na estrela de um Pokémon para favoritá-lo."
                                                : "Tente alterar a pesquisa ou os filtros."
                                        }
                                        {...cardProps}
                                    />
                                </>
                            ) : (
                                <TrainersSection
                                    trainersData={trainers}
                                    pokedexData={allPokemon}
                                    {...cardProps}
                                />
                            )}
                        </div>

                        {status === "ok" && !isComparing && !selectedPokemon && (
                            <CompareBar
                                selected={comparedPokemon}
                                onRemove={toggleCompare}
                                onCompare={() => {
                                    listScroll.current = screenRef.current.querySelector('.screen-content').scrollTop;
                                    listFocus.current = null;
                                    setIsComparing(true);
                                }}
                                onClear={() => setCompareIds([])}
                            />
                        )}
                    </div>,
                    document.body,
                )}
            </div>

            {isFormOpen &&
                createPortal(
                    <PokemonForm
                        pokemon={formPokemon.id != null ? formPokemon : undefined}
                        availableTypes={types}
                        onSubmit={handleFormSubmit}
                        onClose={() => setFormPokemon(undefined)}
                    />,
                    document.body,
                )}
        </div>
    );
}

export default App;
