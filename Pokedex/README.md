# Pokédex — Full Stack (React + Spring Boot + MongoDB)

Atividade 04 (em dupla). Evolução da Pokédex da Atividade 03 (React + Vite): os dados deixam de vir do arquivo `pokedex-data.json` e passam a ser servidos por uma **API REST em Spring Boot**, com **MongoDB** como banco.

## Integrantes

- David Aurélio
- Davi Sollar

```
Script_Pokedex.sql  ->  MongoDB  ->  Spring Boot REST API  ->  React + Vite
```

## Estrutura do repositório

```
Pokedex/
├── Script_Pokedex.sql           # script de dados original (fonte)
├── Script_Pokedex.mongodb.js    # dados prontos para carregar no MongoDB via mongosh
├── README.md                    # este arquivo
├── backend/                     # API Spring Boot + MongoDB
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd          # Maven Wrapper (não precisa instalar o Maven)
│   ├── requests.http            # exemplos de todas as rotas
│   ├── .env.example             # modelo das variáveis de ambiente
│   └── src/main/java/com/example/pokedex/
│       ├── PokedexApiApplication.java
│       ├── config/              # CorsConfig (libera o frontend)
│       ├── controller/          # PokemonController, TypeController, TrainerController
│       ├── exception/           # ApiError + GlobalExceptionHandler
│       ├── model/               # Pokemon, Stats, TypeRef, PokemonType, Trainer
│       ├── repository/          # repositórios Spring Data MongoDB
│       ├── service/             # regras de negócio (PokemonService, etc.)
│       └── seed/                # DatabaseSeeder + SqlScriptParser
└── frontend/                    # React + Vite
    ├── .env.example             # VITE_API_URL (+ Supabase opcional)
    └── src/
        ├── services/            # api.js (chamadas à API) e favorites.js
        ├── hooks/               # usePokedex, useTrainers, useFavorites
        ├── components/          # cards, modal, formulário, filtros...
        └── utils/               # sprites, cores de tipo, ordenação
```

## Pré-requisitos

- **Java 25** (JDK) e **Maven** — o Maven Wrapper (`mvnw`) dispensa instalar o Maven.
- **Node.js 20+** e **npm**.
- Uma instância de **MongoDB** (MongoDB Atlas na nuvem, ou MongoDB local).

## 1. Configurar o MongoDB

Recomendado: **MongoDB Atlas** (gratuito).

1. Crie uma conta em https://www.mongodb.com/cloud/atlas e um cluster **M0 (Free)**.
2. Em **Database Access**, crie um usuário e senha.
3. Em **Network Access**, libere seu IP (ou `0.0.0.0/0` para testes).
4. Em **Connect → Drivers**, copie a connection string. Exemplo:
   ```
   mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/
   ```

### Carregar os dados no banco

Os dados vêm do `Script_Pokedex.sql`. Há duas formas de popular o MongoDB:

**Opção A — Script `mongosh` (recomendado para o Atlas)**

Use o arquivo `Script_Pokedex.mongodb.js`, que já contém os dados convertidos para o formato de documentos:

```bash
mongosh "mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/" Script_Pokedex.mongodb.js
```

Isso cria o banco `pokedexDB` com as coleções `types`, `pokemons` e `trainers`.

**Opção B — Seed automático via Spring (MongoDB local vazio)**

O backend consegue ler o `Script_Pokedex.sql` e popular as coleções vazias. Esse comportamento é **opcional** e desligado por padrão. Para ativar, defina no `.env` do backend:

```
POKEDEX_SEED_ENABLED=true
```

## 2. Executar o backend (Spring Boot)

```bash
cd backend
```

Crie o arquivo `.env` a partir do exemplo e preencha com seus dados:

```bash
cp .env.example .env    # no Windows (PowerShell): Copy-Item .env.example .env
```

Conteúdo do `.env` (exemplo para o Atlas):

```
MONGODB_URI=mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/
MONGODB_DATABASE=pokedexDB
SERVER_PORT=8080
```

> As credenciais ficam **somente** no `.env`, que está no `.gitignore` e **não** é enviado ao GitHub.

Rode a aplicação:

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`.

## 3. Executar o frontend (React + Vite)

```bash
cd frontend
npm install
```

Crie o `.env` a partir do exemplo:

```bash
cp .env.example .env
```

Conteúdo do `.env`:

```
VITE_API_URL=http://localhost:8080/api
```

Rode o frontend:

```bash
npm run dev
```

A aplicação abre em `http://localhost:5173`.

### Rodar backend e frontend juntos (atalho)

A partir da pasta `frontend/`:

```bash
# Linux / macOS
npm run dev:all

# Windows
npm run dev:all:windows
```

## API REST

Base: `http://localhost:8080/api`

### Pokémons

| Método | Endpoint              | Descrição                         |
| ------ | --------------------- | --------------------------------- |
| GET    | `/api/pokemons`       | Lista todos os Pokémon            |
| GET    | `/api/pokemons/{id}`  | Busca um Pokémon pelo ID          |
| GET    | `/api/pokemons?name=` | Busca por nome (opcional)         |
| GET    | `/api/pokemons?type=` | Filtra por tipo (opcional)        |
| POST   | `/api/pokemons`       | Cadastra um Pokémon               |
| PUT    | `/api/pokemons/{id}`  | Atualiza um Pokémon               |
| DELETE | `/api/pokemons/{id}`  | Remove um Pokémon                 |

### Tipos e treinadores (desafio opcional)

| Método | Endpoint             | Descrição                  |
| ------ | -------------------- | -------------------------- |
| GET    | `/api/types`         | Lista os tipos             |
| GET    | `/api/trainers`      | Lista os treinadores       |
| GET    | `/api/trainers/{id}` | Busca um treinador pelo ID |
| POST   | `/api/trainers`      | Cadastra um treinador      |
| PUT    | `/api/trainers/{id}` | Atualiza um treinador      |
| DELETE | `/api/trainers/{id}` | Remove um treinador        |

Exemplos prontos de requisição estão em `backend/requests.http` (use a extensão REST Client do VS Code, Thunder Client, Postman ou Insomnia).

### Exemplo de documento (Pokémon)

```json
{
  "id": 25,
  "name": "Pikachu",
  "stats": {
    "hp": 35,
    "attack": 55,
    "defense": 40,
    "specialAttack": 50,
    "specialDefense": 50,
    "speed": 90
  },
  "types": [{ "id": 5, "name": "Electric" }]
}
```

## Funcionalidades

- 🔎 Pesquisa de Pokémon (nome e ID)
- 🧬 Filtro por tipo
- 📄 Detalhes e atributos de cada Pokémon
- ➕ Cadastrar, ✏️ editar e 🗑️ excluir Pokémon (persistido no MongoDB via API)
- ⭐ Favoritos (armazenados no navegador)
- 🧑‍🚀 Treinadores e seus times (desafio opcional)

## Tecnologias

- **Frontend:** React 19, Vite
- **Backend:** Spring Boot 4.2, Spring Web, Spring Data MongoDB, Java 25
- **Banco:** MongoDB (Atlas ou local)
