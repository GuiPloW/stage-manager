# 🎓 StageManager

Sistema desktop para **gestão de estágios**, desenvolvido em Java com JavaFX, PostgreSQL e JDBC.

O projeto foi construído com foco em organização de código, arquitetura MVC, persistência em banco de dados relacional e desenvolvimento de uma aplicação desktop completa.

---

## 📌 Sobre o projeto

O **StageManager** permite gerenciar todo o fluxo básico relacionado a estágios, centralizando informações de:

- Alunos
- Empresas
- Vagas
- Estágios
- Avaliações

Além dos cadastros, o sistema possui dashboard com indicadores, buscas em tempo real e consultas relacionais entre diferentes entidades do banco de dados.

---

## ✨ Funcionalidades

### 🎓 Alunos

- Cadastro de alunos
- Edição de dados
- Exclusão
- Listagem
- Busca por nome, CPF ou curso
- Validação de dados
- Controle de CPF e e-mail duplicados

### 🏢 Empresas

- Cadastro de empresas
- Edição
- Exclusão
- Listagem
- Busca por razão social, CNPJ ou e-mail
- Controle de CNPJ duplicado
- Proteção contra exclusão de empresas com vagas vinculadas

### 💼 Vagas

- Cadastro de vagas
- Associação da vaga a uma empresa
- Edição e exclusão
- Busca por título, descrição ou empresa
- Controle de bolsa e carga horária

### 📋 Estágios

- Associação entre aluno e vaga
- Data de início e término
- Controle de status:
    - `ATIVO`
    - `FINALIZADO`
    - `CANCELADO`
- Busca por aluno, vaga, empresa ou status
- Validação das datas
- Destaque visual dos status

### ⭐ Avaliações

- Avaliação de estágios
- Nota de 0 a 10
- Observações
- Data da avaliação
- Edição e exclusão
- Busca por aluno, vaga, empresa ou nota

---

## 📊 Dashboard

O sistema possui um dashboard com indicadores calculados diretamente a partir do banco de dados:

- Total de alunos
- Total de empresas
- Vagas disponíveis
- Estágios ativos
- Média das avaliações
- Últimos estágios cadastrados

As informações são obtidas através de consultas SQL, incluindo relacionamentos entre múltiplas tabelas.

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Utilização |
|---|---|
| Java | Linguagem principal |
| JavaFX | Interface gráfica |
| FXML | Estrutura das telas |
| CSS | Estilização da aplicação |
| JDBC | Comunicação com o banco |
| PostgreSQL | Banco de dados relacional |
| Maven | Gerenciamento de dependências |
| Git | Controle de versão |
| GitHub | Hospedagem do código |

---

## 🏗️ Arquitetura

O projeto utiliza separação baseada no padrão **MVC (Model-View-Controller)**, complementada pelas camadas de serviço e acesso a dados.

```text
┌─────────────────────────────┐
│          JavaFX / FXML      │
│            View             │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│         Controller          │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│           Service           │
│     Regras de negócio       │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│             DAO             │
│      Persistência JDBC      │
└──────────────┬──────────────┘
               │
               ▼
┌─────────────────────────────┐
│         PostgreSQL          │
└─────────────────────────────┘
```

Essa separação evita concentrar regras de negócio, interface e persistência em uma única classe.

---

## 📂 Estrutura do projeto

```text
src/
├── main/
│   ├── java/
│   │   └── br/com/guilherme/stagemanager/
│   │       ├── controller/
│   │       ├── dao/
│   │       ├── exception/
│   │       ├── model/
│   │       ├── service/
│   │       └── util/
│   │
│   └── resources/
│       ├── css/
│       │   └── style.css
│       ├── database/
│       │   └── schema.sql
│       └── view/
│           ├── aluno-view.fxml
│           ├── empresa-view.fxml
│           ├── vaga-view.fxml
│           ├── estagio-view.fxml
│           ├── avaliacao-view.fxml
│           ├── dashboard-view.fxml
│           └── main-view.fxml
│
└── test/
```

---

## 🗄️ Modelo relacional

O banco de dados possui cinco entidades principais:

```text
EMPRESA
   │
   │ 1:N
   ▼
 VAGA
   │
   │ 1:N
   ▼
ESTAGIO ◄──── ALUNO
   │
   │ 1:N
   ▼
AVALIACAO
```

### Relacionamentos

```text
Empresa  1 ───── N Vaga

Aluno    1 ───── N Estágio

Vaga     1 ───── N Estágio

Estágio  1 ───── N Avaliação
```

O PostgreSQL também utiliza:

- Primary Keys
- Foreign Keys
- `UNIQUE`
- `CHECK`
- `ON DELETE RESTRICT`
- `ON DELETE CASCADE`

---

## 🔎 Consultas relacionais

O sistema utiliza `JOIN` para recuperar informações relacionadas.

Exemplo utilizado na listagem de estágios:

```sql
SELECT
    a.nome,
    e.razao_social,
    v.titulo,
    es.status
FROM estagio es
INNER JOIN aluno a
    ON es.aluno_id = a.id
INNER JOIN vaga v
    ON es.vaga_id = v.id
INNER JOIN empresa e
    ON v.empresa_id = e.id;
```

Isso permite exibir informações de aluno, empresa, vaga e estágio em uma única consulta.

---

## 🖥️ Interface

A interface foi desenvolvida com **JavaFX + FXML + CSS**, utilizando:

- Menu lateral
- Dashboard
- Cards de indicadores
- Formulários
- TableView
- ComboBox
- DatePicker
- Busca em tempo real
- Feedback visual
- Confirmação antes de exclusões
- Status destacados visualmente

---

## 📸 Screenshots

### 📊 Dashboard

Visão geral do sistema com indicadores de alunos, empresas, vagas disponíveis, estágios ativos, média das avaliações e estágios recentes.

![Dashboard do StageManager](docs/screenshots/dashboard.png)

### 🎓 Gestão de Alunos

Tela para cadastro, edição, exclusão, consulta e busca de alunos.

![Gestão de Alunos](docs/screenshots/alunos.png)

### 📋 Gestão de Estágios

Tela responsável por associar alunos às vagas, controlar datas e acompanhar o status dos estágios.

![Gestão de Estágios](docs/screenshots/estagios.png)
```

---

## ⚙️ Como executar

### Pré-requisitos

Tenha instalado:

- Java
- Maven
- PostgreSQL
- Git

Clone o repositório:

```bash
git clone https://github.com/GuiPloW/stage-manager.git
```

Entre na pasta:

```bash
cd stage-manager
```

---

### 🗄️ Configuração do banco

Crie um banco PostgreSQL para o projeto.

Exemplo:

```sql
CREATE DATABASE stagemanager;
```

Execute o arquivo:

```text
src/main/resources/database/schema.sql
```

para criar as tabelas.

---

### 🔐 Configuração da conexão

Por segurança, as credenciais reais do PostgreSQL não devem ser enviadas ao GitHub.

Configure seu arquivo local `config.properties` com os dados do banco:

```properties
db.url=jdbc:postgresql://localhost:5432/stagemanager
db.user=postgres
db.password=SUA_SENHA
```

> O arquivo contendo a senha real deve permanecer ignorado pelo Git.

---

### ▶️ Executando

Na raiz do projeto:

```bash
mvn clean javafx:run
```

---

## 🛡️ Regras e validações

Algumas regras implementadas:

- CPF não pode ser duplicado
- E-mail de aluno não pode ser duplicado
- CNPJ não pode ser duplicado
- Semestre deve ser maior que zero
- Bolsa não pode ser negativa
- Carga horária deve ser maior que zero
- Data final do estágio não pode ser anterior à inicial
- Nota deve estar entre 0 e 10
- Empresas com vagas vinculadas não podem ser removidas
- Alunos e vagas vinculados a estágios possuem proteção de integridade
- Estágios possuem status controlados

---

## 🎯 Objetivo

O StageManager foi desenvolvido como projeto de portfólio para aplicar na prática conceitos de:

- Programação Orientada a Objetos
- Java
- Interfaces desktop
- JavaFX
- Arquitetura MVC
- JDBC
- SQL
- Modelagem relacional
- PostgreSQL
- Tratamento de exceções
- Validação de regras de negócio
- Git e GitHub

---

## 👨‍💻 Autor

**Guilherme Magalhães**

Desenvolvedor em formação com foco em desenvolvimento Java e Web.

- LinkedIn: `linkedin.com/in/guiplow`
- GitHub: `github.com/GuiPloW`

---

⭐ Se este projeto foi útil ou interessante, considere deixar uma estrela no repositório.