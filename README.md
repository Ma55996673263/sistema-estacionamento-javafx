# Sistema de Gerenciamento de Estacionamento - JavaFX

Aplicação desktop desenvolvida em JavaFX com persistência de dados via JPA/Hibernate e banco de dados SQLite para controle e gerenciamento de um estacionamento de veículos.

---

## 1. Descrição do Problema
Estacionamentos rotativos que realizam o controle manual (em papel ou planilhas desconectadas) enfrentam dificuldades recorrentes para identificar rapidamente quais vagas estão livres ou ocupadas, consultar o histórico de veículos de um cliente, calcular o tempo de permanência e o valor exato a ser cobrado na saída, além de estarem sujeitos a erros de cobrança e perda de registros.

---

## 2. Objetivo da Aplicação
Desenvolver uma aplicação desktop completa em **JavaFX** utilizando **FXML**, **coleções observáveis (`ObservableList`)**, **bindings**, **JPA/Hibernate com SQLite**, **tratamento de exceções** e **expressões Lambda / Stream API** para automatizar o cadastro de clientes, veículos, controle de vagas e o fluxo de entrada e saída (movimentação/estadia) do estacionamento.

---

## 3. Integrantes
- **Integrante 1:** Thomas Hermes Neu
- **Integrante 2:** Bernardo Batu Machado

---

## 4. Principais Funcionalidades
- **Gerenciamento de Clientes (CRUD Completo):** Cadastro, consulta, edição, exclusão e pesquisa de proprietários/clientes.
- **Gerenciamento de Veículos (CRUD Completo):** Cadastro, consulta, edição, exclusão e listagem de veículos vinculados aos seus respectivos clientes (`@ManyToOne` / `@OneToMany`).
- **Gerenciamento de Vagas:** Controle das vagas do estacionamento (código da vaga, tipo de vaga e status de ocupação: Livre / Ocupada).
- **Fluxo Principal — Controle de Entrada e Saída (Movimentação / Ticket de Estadia):**
  - Registro de entrada relacionando um **Veículo** e uma **Vaga** disponível, atualizando o status da vaga na mesma transação JPA.
  - Registro de saída com cálculo automático do tempo de permanência e valor total a pagar.
- **Pesquisa, Filtros e Estatísticas (Lambdas e Streams):** Filtro dinâmico de veículos/tickets, contagem de vagas disponíveis e cálculo de faturamento utilizando `Stream API`.
- **Bindings e Atualização Reativa:** Uso de `ObservableList` nas tabelas e `Bindings` para exibição de contadores em tempo real e habilitação/desabilitação dinâmica de botões.

---

## 5. Tecnologias Utilizadas
- **Linguagem:** Java 17
- **Interface Gráfica:** JavaFX 21 (`javafx-controls`, `javafx-fxml`) + Scene Builder
- **Persistência e ORM:** Jakarta Persistence (JPA 3.1) / Hibernate ORM 6.4
- **Banco de Dados:** SQLite (`sqlite-jdbc` + `hibernate-community-dialects`)
- **Gerenciador de Dependências e Build:** Apache Maven (`pom.xml`)
- **Controle de Versão:** Git e GitHub

---

## 6. Estrutura Geral do Projeto
O projeto segue a separação em camadas exigida na arquitetura da disciplina:

```text
sistema-estacionamento-javafx/
├── docs/
│   ├── diagrama-classes.png
│   └── imagens/
│       ├── tela-inicial.png
│       ├── cadastro.png
│       └── listagem.png
├── src/
│   └── main/
│       ├── java/br/edu/estacionamento/
│       │   ├── App.java                  # Classe principal JavaFX
│       │   ├── controller/               # Controladores das telas FXML
│       │   ├── model/                    # Entidades JPA (@Entity)
│       │   ├── persistencia/             # JPAUtil e gerenciamento do EntityManager
│       │   ├── repository/               # Classes DAO/Repository com transações JPA
│       │   └── service/                  # Regras de negócio, validações e cálculos
│       └── resources/
│           ├── META-INF/
│           │   └── persistence.xml       # Configuração do JPA/Hibernate e SQLite
│           └── view/                     # Arquivos de interface (.fxml e .css)
├── .gitignore
├── pom.xml
└── README.md
```

---

## 7. Informações sobre o Banco de Dados
- **SGBD:** SQLite (banco relacional embarcado em arquivo local `estacionamento.db`, criado automaticamente na raiz do projeto ao iniciar a aplicação).
- **Mapeamento Objeto-Relacional (ORM):** Configurado no arquivo `src/main/resources/META-INF/persistence.xml` através da unidade de persistência `EstacionamentoPU` com `hibernate.hbm2ddl.auto = update`.
- **Entidades Relacionadas:**
  - `Cliente` (`1:N` com `Veiculo`)
  - `Veiculo` (`N:1` com `Cliente` e `1:N` com `Movimentacao`)
  - `Vaga` (`1:N` com `Movimentacao`)
  - `Movimentacao` (Fluxo principal que relaciona `Veiculo` e `Vaga`, controlando horário de entrada, saída e valor cobrado).

---

## 8. Instruções para Configurar e Executar

### Pré-requisitos
- **JDK 17** (ou superior) instalado e configurado no `PATH`.
- **Apache Maven** instalado (ou suporte Maven integrado na sua IDE: IntelliJ IDEA, NetBeans, Eclipse ou VS Code).

### Passo a passo
1. Clone o repositório:
   ```bash
   git clone https://github.com/Ma55996673263/sistema-estacionamento-javafx.git
   ```
2. Acesse a pasta do projeto:
   ```bash
   cd sistema-estacionamento-javafx
   ```
3. Compile e execute a aplicação via Maven:
   ```bash
   mvn clean javafx:run
   ```

---

## 9. Diagrama de Classes

![Diagrama de classes](docs/diagrama-classes.png)

---

## 10. Prints das Principais Telas

### Tela Inicial / Painel de Estacionamento
![Tela Inicial](docs/imagens/tela-inicial.png)

### Tela de Cadastros (Clientes e Veículos)
![Tela de Cadastro](docs/imagens/cadastro.png)

### Tela de Listagem e Movimentações
![Tela de Listagem](docs/imagens/listagem.png)

---

## 11. Vídeo de Apresentação
- **Link do vídeo demonstrativo:** *(Inserir link do YouTube / Google Drive ao finalizar a gravação)*
