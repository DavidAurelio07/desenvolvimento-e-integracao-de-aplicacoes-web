# 🎓 MatrículaJá 👨‍💻

> [!NOTE]
> Sistema web de matrículas universitárias: alunos montam a grade do semestre, professores consultam suas turmas e a secretaria administra cursos, disciplinas e períodos. **O valor principal é informatizar e automatizar as regras de matrícula de uma universidade.**

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>MatrículaJá</b> é o projeto do <b>LAB03</b> da disciplina de <b>Desenvolvimento e Integração de Aplicações Web (DIAW)</b> da PUC Minas. A aplicação informatiza o sistema de matrículas de uma universidade: a secretaria gera o currículo de cada semestre e mantém cursos, disciplinas, professores e alunos; os alunos se matriculam em disciplinas obrigatórias e optativas durante o período de matrículas; e os professores consultam quem está matriculado em cada disciplina. O sistema aplica as <i>regras de negócio</i> descritas pelo Product Owner — limites de matrícula, mínimo e máximo de alunos por disciplina e notificação de cobrança — sobre uma arquitetura em camadas com back-end em <b>Spring Boot</b>, front-end em <b>React + Vite</b>, persistência no <b>MongoDB Atlas</b> e autenticação por <b>login e senha</b> com <b>JWT</b>.
      </div>
    </td>
    <td>
      <div>
        <img src="https://joaopauloaramuni.github.io/image/logo_ES_vertical.png" alt="Logo do Projeto" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue?style=for-the-badge) ![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-8-007ec6?style=for-the-badge&logo=vite&logoColor=white) ![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-3.9-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.10-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB_Atlas-47A248?style=for-the-badge&logo=mongodb&logoColor=white) ![Spring Security](https://img.shields.io/badge/JWT-Spring_Security-007ec6?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

> [!NOTE]
> 🟢 **Protótipo funcional.** As principais funcionalidades estão implementadas e usáveis: autenticação por perfil, cadastro de usuários pela secretaria, matrícula e cancelamento pelo aluno, consulta de turmas pelo professor e administração de cursos, disciplinas, semestres e períodos.

---

## 📚 Índice

- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
    - [1 Back-end (Spring Boot)](#1-back-end-spring-boot)
    - [2 Front-end (React, Vite)](#2-front-end-react-vite)
  - [Instalação de Dependências](#-instalação-de-dependências)
    - [Front-end (React)](#front-end-react)
    - [Back-end (Spring Boot)](#back-end-spring-boot)
  - [Inicialização do Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
    - [Terminal 1: Back-end (Spring Boot)](#terminal-1-back-end-spring-boot)
    - [Terminal 2: Front-end (React, Vite)](#terminal-2-front-end-react-vite)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis

* 🌐 **Demo Online:** _não publicado_

  > 💻 **Descrição:** a publicação em produção não é exigida para este laboratório; o protótipo é apresentado rodando na máquina do autor (back-end em `http://localhost:8080` e front-end em `http://localhost:5173`).

* 🗂 **Repositório:** [`SistemaMatricula`](https://github.com/DavidAurelio07/desenvolvimento-e-integracao-de-aplicacoes-web/tree/main/SistemaMatricula)

  > 📚 **Descrição:** código-fonte do back-end (Spring Boot), do front-end (React + Vite) e dos diagramas UML do projeto.

---

## 📝 Sobre o Projeto

Uma universidade pretende informatizar seu sistema de matrículas. A **secretaria** gera o currículo de cada semestre e mantém as informações sobre disciplinas, professores e alunos. Cada curso tem um nome, um número de créditos e é constituído por diversas disciplinas.

- **Por que ele existe:** atender ao LAB03 da disciplina DIAW, transformando a especificação do Product Owner em um sistema web funcional.
- **Qual problema ele resolve:** elimina o processo manual de matrícula, aplicando automaticamente as regras de negócio (limites, prazos e capacidade das disciplinas) e notificando a cobrança.
- **Qual o contexto:** acadêmico (Engenharia de Software, PUC Minas), com modelagem (casos de uso, histórias de usuário e diagrama de classes) alinhada ao código.
- **Onde ele pode ser utilizado:** como protótipo de um sistema de matrículas de uma instituição de ensino.

### Regras de negócio atendidas

| Regra | Descrição |
| :---- | :-------- |
| **RN03** | O aluno pode se matricular em até **4 disciplinas obrigatórias** (1ª opção) e **2 optativas** por semestre. |
| **RN04** | Matrículas e cancelamentos só são permitidos com o **período de matrículas aberto**. |
| **RN05** | Cada disciplina aceita no **máximo 60 alunos**; ao atingir o limite, as matrículas são encerradas. |
| **RN06** | Ao encerrar o período, disciplinas com **pelo menos 3 alunos** são ativadas; as demais são **canceladas**. |
| **RN07** | Após a matrícula, o **sistema de cobrança** é notificado para cobrar o aluno pelas disciplinas do semestre. |

### Perfis de usuário

| Perfil | Pode |
| :----- | :--- |
| **Aluno** | Consultar disciplinas disponíveis, matricular-se, cancelar matrículas e acompanhar os limites do semestre. |
| **Professor** | Consultar suas disciplinas e a lista de alunos matriculados em cada uma. |
| **Secretaria** | Cadastrar usuários (aluno, professor e secretaria), cursos, disciplinas, semestres e períodos; encerrar o período de matrículas. |

> [!NOTE]
> Todos os usuários acessam o sistema por **login e senha**. O papel é definido pela secretaria no cadastro, nunca escolhido pelo próprio usuário, e as rotas são protegidas por perfil.

---

## 📖 Histórias de Usuário

Histórias que orientaram a análise do sistema, agrupadas por perfil. Cada história corresponde a um caso de uso do diagrama (UC01–UC14) e às regras de negócio (RN03–RN08).

### 🔐 Todos os usuários

- **US01 — Autenticação (UC01):** Como **usuário do sistema** (aluno, professor ou secretaria), quero **entrar com meu login e senha**, para **acessar as funcionalidades do meu perfil com segurança**.
  - *Critérios:* a senha é validada (hash); login inválido ou senha errada retornam erro; cada perfil só acessa as telas e operações permitidas a ele.

### 🎓 Aluno

- **US02 — Consultar disciplinas disponíveis (UC09/UC06):** Como **aluno**, quero **ver as disciplinas do currículo do semestre com período de matrículas aberto**, para **escolher em quais me matricular**.
  - *Critérios:* só aparecem disciplinas do currículo do semestre cujo período está aberto; disciplinas canceladas não aparecem.
- **US03 — Matricular em disciplina (UC09):** Como **aluno**, quero **me matricular em disciplinas obrigatórias e optativas**, para **montar minha grade do semestre**.
  - *Critérios (RN03, RN04, RN05):* no máximo **4 obrigatórias + 2 optativas** por semestre; apenas com o período **aberto**; a disciplina não pode estar **lotada** (limite de 60) nem cancelada; não é permitida matrícula duplicada.
- **US04 — Cancelar matrícula (UC10):** Como **aluno**, quero **cancelar uma matrícula minha**, para **ajustar minha grade durante o período**.
  - *Critérios (RN04):* o cancelamento só é permitido com o período **aberto**; o aluno só cancela matrículas próprias.
- **US05 — Consultar minhas matrículas (UC11):** Como **aluno**, quero **ver minhas matrículas do semestre e sua situação**, para **acompanhar minha grade e os limites usados (4+2)**.

### 👨‍🏫 Professor

- **US06 — Consultar minhas turmas (RN08):** Como **professor**, quero **ver apenas as disciplinas que leciono**, para **acompanhar minhas turmas**.
  - *Critérios:* o professor vê somente as suas disciplinas; a secretaria pode ver todas.
- **US07 — Consultar alunos da disciplina (UC12):** Como **professor**, quero **ver os alunos matriculados em cada disciplina minha**, para **saber quem está na turma**.
  - *Critérios:* o professor não acessa alunos de disciplinas de outro professor.

### 🗂️ Secretaria

- **US08 — Gerenciar usuários (UC04/UC05):** Como **secretaria**, quero **cadastrar, editar e excluir alunos, professores e secretarias**, para **manter os usuários do sistema**.
  - *Critérios:* o papel é definido no cadastro (não pelo usuário); a matrícula do aluno é gerada automaticamente; não é possível excluir usuários com vínculos (professor com disciplinas, aluno com matrículas) nem a si mesma.
- **US09 — Gerenciar cursos e disciplinas (UC02/UC03):** Como **secretaria**, quero **cadastrar, editar e excluir cursos e disciplinas (definindo o professor)**, para **manter a oferta acadêmica**.
  - *Critérios:* não excluir curso com disciplinas, nem disciplina com matrículas ou presente em currículo.
- **US10 — Gerar o currículo do semestre (UC06):** Como **secretaria**, quero **definir quais disciplinas compõem o currículo de cada semestre**, para **controlar o que os alunos podem cursar**.
  - *Critérios:* um currículo por semestre; não pode ser alterado após o período ser encerrado.
- **US11 — Gerenciar o período de matrículas (UC07):** Como **secretaria**, quero **abrir e encerrar o período de matrículas de um semestre**, para **controlar quando os alunos podem se matricular**.
  - *Critérios (RN06):* ao **encerrar**, disciplinas com pelo menos **3 alunos** ficam **ativas** e as demais são **canceladas** (junto das matrículas); após encerrado, não se matricula/cancela nem se redefine o período.
- **US12 — Notificação de cobrança (UC13/UC14):** Como **sistema de matrículas**, quero **notificar o sistema de cobrança após a matrícula do aluno**, para **que ele seja cobrado pelas disciplinas do semestre**.
  - *Critérios (RN07):* a cada matrícula, o serviço de cobrança é notificado com as disciplinas ativas do aluno no semestre.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação por perfil:** login obrigatório com usuário e senha (BCrypt) e token **JWT**; rotas protegidas por papel (aluno, professor, secretaria).
- 👥 **Cadastro de usuários pela secretaria:** criação de alunos, professores e secretarias, com **número de matrícula do aluno gerado automaticamente**.
- 📘 **Administração acadêmica:** CRUD de cursos, disciplinas e semestres, e abertura/encerramento de períodos de matrícula.
- 📝 **Matrícula do aluno:** matrícula e cancelamento de disciplinas obrigatórias e optativas, respeitando os limites e o prazo do período.
- 👨‍🏫 **Consulta do professor:** listagem dos alunos matriculados em cada disciplina.
- 💳 **Notificação de cobrança:** ao se matricular, o aluno é registrado para cobrança (simulação do sistema de cobrança externo).
- ⚙️ **Regras de negócio aplicadas no servidor:** limites 4+2, máximo de 60, mínimo de 3 e ativação/cancelamento automático de disciplinas no fim do período.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Framework/Biblioteca:** React 19
* **Linguagem:** JavaScript (ES6+)
* **Build Tool:** Vite 8
* **Roteamento:** React Router DOM 7
* **Estilização:** CSS puro (tema próprio, sem framework de UI)

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.10 (Spring Web MVC)
* **Banco de Dados:** MongoDB Atlas
* **Acesso a dados:** Spring Data MongoDB
* **Autenticação:** Spring Security + JWT (biblioteca JJWT)
* **Validação:** Spring Validation (Bean Validation)
* **Build e dependências:** Apache Maven (Maven Wrapper)

### ⚙️ Infraestrutura

* **Banco gerenciado:** MongoDB Atlas (cluster na nuvem)
* **Execução:** local, em dois servidores (API na porta 8080 e front-end na porta 5173)

---

## 🏗 Arquitetura

O sistema segue uma **arquitetura em camadas (MVC)** no back-end, com o front-end React consumindo a API REST.

- **Visão geral:** front-end (React/Vite) ⇄ API REST (Spring Boot) ⇄ MongoDB Atlas.
- **Camadas do back-end:**
  - **Controller** — expõe os endpoints REST (`/api/auth`, `/api/matriculas`, `/api/professor`, `/api/secretaria`).
  - **Service** — concentra as regras de negócio (matrícula, autenticação, cadastro de usuários, cobrança).
  - **Repository** — acesso ao MongoDB via Spring Data (`MongoRepository`).
  - **Model** — documentos persistentes (`Usuario`, `Aluno`, `Professor`, `Secretaria`, `Curso`, `Disciplina`, `Matricula`, `Semestre`, `PeriodoMatricula`, `Curriculo`).
  - **DTO** — objetos de entrada e saída da API, isolando o modelo de domínio.
  - **Security** — filtro JWT, `UserDetailsService` e configuração de autorização por perfil.
- **Padrões adotados:** Repository, Service Layer, DTO e injeção de dependência (Spring).
- **Fluxo de autenticação:** o usuário faz login → o back-end valida a senha (BCrypt) e emite um JWT → o front-end guarda o token e o envia no cabeçalho `Authorization` → o filtro JWT valida e autoriza por papel.
- **Decisão importante:** o papel do usuário (`ALUNO`, `PROFESSOR`, `SECRETARIA`) fica no token e é checado no servidor, evitando que o cliente eleve o próprio acesso.

### Diagramas UML

| Diagrama de Casos de Uso | Diagrama de Classes |
| :---: | :---: |
| <img src="./docs/casos-de-uso.png" alt="Diagrama de Casos de Uso do Sistema de Matrículas" width="420px"> | <img src="./docs/diagrama-de-classes.png" alt="Diagrama de Classes do Sistema de Matrículas" width="300px"> |
| [Ver em PDF](./casos-de-uso.pdf) | [Ver em PDF](./diagrama-de-classes.pdf) |

> [!NOTE]
> O **diagrama de classes** representa a modelagem conceitual do domínio. Na implementação final, parte do comportamento foi distribuída para a camada de serviço (ex.: `AutenticacaoService`, `MatriculaService`), seguindo a orientação da disciplina de atualizar os modelos conforme a necessidade do projeto.

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK:** versão **25** (back-end Spring Boot)
* **Node.js:** versão LTS (v18 ou superior) — front-end React
* **Gerenciador de pacotes:** npm
* **Conta no MongoDB Atlas:** um cluster (tier gratuito M0 serve) com usuário de banco e IP liberado em *Network Access*

> [!NOTE]
> O projeto usa o **Maven Wrapper** (`mvnw`), então não é necessário instalar o Maven manualmente.

---

### 🔑 Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

A conexão com o banco e o segredo do JWT são lidos de variáveis de ambiente (com valores padrão para desenvolvimento). Em produção, defina:

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | String de conexão do cluster MongoDB Atlas. | `mongodb+srv://usuario:senha@cluster.xxxxx.mongodb.net/sistema_matriculas?retryWrites=true&w=majority` |
| `JWT_SECRET` | Chave secreta (≥ 32 caracteres) para assinar os tokens JWT. | `uma_chave_bem_grande_e_secreta` |

Para desenvolvimento local, há duas opções:

1. Definir a variável `MONGODB_URI` no sistema; ou
2. Criar o arquivo `backend/sistema-matriculas/src/main/resources/application-local.properties` (ignorado pelo Git) com:

```properties
spring.mongodb.uri=mongodb+srv://usuario:senha@cluster.xxxxx.mongodb.net/sistema_matriculas?retryWrites=true&w=majority
```

   e executar com o perfil `local` (veja a seção de execução).

> [!IMPORTANT]
> No **Spring Boot 4** a propriedade da string de conexão é `spring.mongodb.uri` (e não `spring.data.mongodb.uri`). A criação de índices continua em `spring.data.mongodb.auto-index-creation`.

#### 2 Front-end (React, Vite)

A URL da API pode ser configurada por variável de ambiente, com prefixo `VITE_`. Se não definida, o padrão é `http://localhost:8080`.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base do back-end Spring Boot. | `http://localhost:8080` |

Para desenvolvimento local, crie (opcionalmente) o arquivo `frontend/.env.local`:

```
VITE_API_URL=http://localhost:8080
```

---

### 📦 Instalação de Dependências

1. **Clone o repositório:**

```bash
git clone https://github.com/DavidAurelio07/desenvolvimento-e-integracao-de-aplicacoes-web.git
cd desenvolvimento-e-integracao-de-aplicacoes-web/SistemaMatricula
```

#### Front-end (React)

```bash
cd frontend
npm install
cd ..
```

#### Back-end (Spring Boot)

```bash
cd backend/sistema-matriculas
./mvnw clean install
cd ../..
```

> No Windows (PowerShell), use `.\mvnw.cmd` no lugar de `./mvnw`.

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

O projeto usa **MongoDB Atlas** (banco na nuvem), então não há banco local para subir.

1. Crie um cluster gratuito no [MongoDB Atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário de banco com senha.
3. Em **Network Access**, libere seu IP (ou `0.0.0.0/0` apenas para desenvolvimento).
4. Em **Connect → Drivers**, copie a string de conexão e use-a em `MONGODB_URI` / `application-local.properties`.

> [!NOTE]
> Na primeira execução, o **DataSeeder** cria automaticamente dados de exemplo: um curso, 6 disciplinas (4 obrigatórias e 2 optativas), um semestre, um período de matrículas aberto e os usuários de teste `secretaria`, `professor` e `aluno1`, `aluno2`, `aluno3` — todos com a senha `123456`. Para desabilitar, defina `app.seed.enabled=false`.

---

### ⚡ Como Executar a Aplicação

Execute em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

```bash
cd backend/sistema-matriculas
# usando o arquivo application-local.properties:
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

🚀 *O back-end estará disponível em **http://localhost:8080**.*

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm run dev
```

🎨 *O front-end estará disponível em **http://localhost:5173**.*

> [!NOTE]
> O CORS do back-end libera a origem `http://localhost:5173`. Mantenha o front-end nessa porta durante o desenvolvimento.

---

## 🚀 Deploy

A publicação em produção não é exigida neste laboratório. Caso deseje gerar os artefatos de build:

```bash
# Front-end (gera a pasta frontend/dist com arquivos estáticos)
cd frontend
npm run build

# Back-end (gera o .jar executável em target/)
cd ../backend/sistema-matriculas
./mvnw clean package
```

Em produção, defina `MONGODB_URI` e `JWT_SECRET` como variáveis de ambiente e execute o JAR:

```bash
java -jar backend/sistema-matriculas/target/sistema-matriculas-0.0.1-SNAPSHOT.jar
```

---

## 📂 Estrutura de Pastas

```
SistemaMatricula
├── README.md                     # 📘 Este documento.
│
├── frontend                      # 📁 Aplicação React + Vite
│   ├── index.html                # 🌐 HTML base da aplicação.
│   ├── package.json              # 📦 Dependências e scripts.
│   ├── public                    # 📂 Arquivos estáticos (favicon).
│   └── src                       # 📂 Código-fonte React
│       ├── api                   # 🔌 Cliente HTTP (fetch + JWT).
│       ├── auth                  # 🔐 Contexto de autenticação.
│       ├── components            # 🧱 Componentes (Layout, Logo, RotaProtegida).
│       ├── config                # ⚙️ Identidade e rótulos da aplicação.
│       ├── pages                 # 📄 Páginas: Login, Aluno, Professor, Secretaria.
│       ├── App.jsx               # 🗺️ Definição das rotas.
│       └── main.jsx              # 🚪 Ponto de entrada (Router + Provider).
│
└── backend/sistema-matriculas    # 📁 Aplicação Spring Boot
    ├── pom.xml                   # 🛠️ Build e dependências (Maven).
    ├── mvnw / mvnw.cmd           # 🔧 Maven Wrapper.
    └── src
        ├── main/java/com/example/sistema_matriculas
        │   ├── controller        # 🎮 Endpoints REST + handler global de erros.
        │   ├── service           # ⚙️ Regras de negócio (matrícula, auth, usuários, cobrança).
        │   ├── repository        # 🗄️ Repositórios Spring Data MongoDB.
        │   ├── model             # 🧬 Documentos persistentes e enums.
        │   ├── dto               # ✉️ Objetos de requisição e resposta.
        │   ├── security          # 🛡️ Filtro JWT, UserDetailsService.
        │   └── config            # 🔧 Segurança, CORS e DataSeeder.
        └── main/resources
            ├── application.properties         # ⚙️ Configuração principal.
            └── application-local.properties   # 🔒 Config local com credenciais (não versionado).
```

---

## 🎥 Demonstração

### 🌐 Aplicação Web

Para melhor visualização, as telas principais estão organizadas lado a lado.

| Login | Área do Aluno (matrícula) |
| :---: | :---: |
| <img width="1864" height="923" alt="Tela de Login" src="https://github.com/user-attachments/assets/15787a08-db2e-44b1-9277-c723ce3c3664" /> | <img width="1113" height="874" alt="Área do Aluno" src="https://github.com/user-attachments/assets/bd002fad-bf7f-4102-b5b9-fd871d4164ef" /> |
| **Área do Professor (turmas)** | **Área da Secretaria (administração)** |
| <img width="1188" height="794" alt="Área do Professor" src="https://github.com/user-attachments/assets/1cda2c9a-9c8f-4457-b4b3-3205d4e5e0f8" /> | <img width="1115" height="921" alt="Área da Secretaria" src="https://github.com/user-attachments/assets/a6cc8725-8140-4dc0-81d9-b62b517a54b6" /> |

---

## 🧪 Testes

O back-end possui testes unitários das regras de negócio de matrícula, escritos com **JUnit 5** e **Mockito** (não exigem banco de dados).

```bash
cd backend/sistema-matriculas
./mvnw test
```

Os testes cobrem:

* **RN03** — limite de disciplinas obrigatórias por semestre;
* **RN04** — bloqueio de matrícula com o período fechado;
* **RN05** — bloqueio de matrícula em disciplina lotada.

> [!NOTE]
> O teste de carga de contexto (`SistemaMatriculasApplicationTests`) fica desabilitado por padrão, pois exige conexão com o MongoDB Atlas. Habilite-o após configurar `MONGODB_URI`.

---

## 🔗 Documentações utilizadas

* 📖 **Front-end:** [Documentação Oficial do React](https://react.dev/reference/react)
* 📖 **Build Tool:** [Guia de Configuração do Vite](https://vitejs.dev/config/)
* 📖 **Back-end:** [Documentação Oficial do Spring Boot](https://docs.spring.io/spring-boot/docs/current/reference/html/)
* 📖 **Persistência:** [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* 📖 **Banco de dados:** [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
* 📖 **Autenticação:** [JJWT (Java JWT)](https://github.com/jwtk/jjwt)
* 📖 **Guia de estilo:** [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | GitHub | 💼 LinkedIn | 📤 Gmail |
| ----------------------- | ------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `David Aurélio Pedrosa` | <div align="center"><img src="https://joaopauloaramuni.github.io/image/aramunilogo.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/DavidAurelio07"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/david-aurélio-pedrosa-348aa92b5/"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:davidaureliop07@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

---

## 🤝 Contribuição

Este é um projeto acadêmico, mas sugestões são bem-vindas.

1.  Faça um `fork` do projeto.
2.  Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3.  Faça o commit das mudanças (`git commit -m 'feat: adiciona nova funcionalidade X'`). **(Utilize [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/))**
4.  Faça o `push` para a branch (`git push origin feature/minha-feature`).
5.  Abra um **Pull Request (PR)**.

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) — pelo apoio institucional e pela estrutura acadêmica.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) — pelos ensinamentos sobre Arquitetura de Software e Padrões de Projeto, e pelo template de README utilizado neste projeto.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](https://opensource.org/licenses/MIT)**.

---
