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
- **Tela inicial de boas-vindas:** apresenta o sistema e direciona o usuário para a área de gerenciamento, sem exibir dados ou indicadores antes do cadastro do estacionamento.
- **Gerenciamento de Clientes (CRUD Completo):** Cadastro, consulta, edição, exclusão e pesquisa de proprietários/clientes.
- **Gerenciamento de Veículos (CRUD Completo):** Cadastro, consulta, edição, exclusão e listagem de veículos vinculados aos seus respectivos clientes (`@ManyToOne` / `@OneToMany`).
- **Cadastro e Configuração do Estacionamento:** o sistema inicia sem dados de demonstração; o usuário cadastra o nome e define a quantidade de vagas para carros, motos e PCD. O sistema gera automaticamente os códigos das vagas.
- **Gerenciamento de Vagas:** Controle das vagas do estacionamento (código da vaga, tipo de vaga e status de ocupação: Livre / Ocupada). Ao aumentar a capacidade, novas vagas são criadas; a redução só remove vagas livres e sem histórico de movimentações.
- **Fluxo Principal — Controle de Entrada e Saída (Movimentação / Ticket de Estadia):**
  - Registro de entrada relacionando um **Veículo** e uma **Vaga** disponível, atualizando o status da vaga na mesma transação JPA.
  - Registro de saída com cálculo automático do tempo de permanência e valor total a pagar.
- **Pesquisa, Filtros e Estatísticas (Lambdas e Streams):** Pesquisa dinâmica de clientes, veículos, movimentações em aberto e histórico de saídas; contagem de registros e cálculo do faturamento acumulado utilizando `FilteredList`, expressões Lambda e `Stream API`.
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
│       ├── cadastro-clientes.png
│       ├── cadastro-veiculos.png
│       ├── cadastro-estacionamento.png
│       └── movimentacoes.png
├── src/
│   └── main/
│       ├── java/br/edu/estacionamento/
│       │   ├── App.java
│       │   ├── controller/
│       │   │   ├── WelcomeController.java
│       │   │   ├── MainController.java
│       │   │   └── demais controladores...
│       │   ├── model/
│       │   ├── persistencia/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           ├── META-INF/persistence.xml
│           ├── styles/app.css
│           └── view/
│               ├── WelcomeView.fxml
│               ├── MainView.fxml
│               ├── ClientesView.fxml
│               ├── VeiculosView.fxml
│               ├── EstacionamentoView.fxml
│               └── MovimentacaoView.fxml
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
  - `Estacionamento` (`1:N` com `Vaga`, mantendo a configuração da capacidade)
  - `Vaga` (`N:1` com `Estacionamento` e `1:N` com `Movimentacao`)
  - `Movimentacao` (Fluxo principal que relaciona `Veiculo` e `Vaga`, controlando horário de entrada, saída e valor cobrado).

---

## 8. Cadastro e configuração do estacionamento

Ao iniciar, o programa apresenta uma tela de boas-vindas independente dos dados cadastrados. O botão **Acessar sistema** abre a área de gerenciamento, que contém as abas de Estacionamento, Clientes, Veículos e Movimentações. O botão **Tela inicial**, disponível na área de gerenciamento, permite retornar à tela de boas-vindas.

O sistema inicia sem estacionamento cadastrado e sem vagas pré-configuradas. Na aba **Estacionamento**, informe o nome e a quantidade de vagas para carros, motos e PCD. Ao salvar, o sistema cria automaticamente os códigos (A01, A02... para carros; M01, M02... para motos; P01, P02... para PCD). O total é atualizado conforme os campos são preenchidos.

Se a capacidade for aumentada, novas vagas são adicionadas. Para reduzir a capacidade, as vagas que serão removidas precisam estar livres e não podem possuir histórico de movimentações. Essa proteção evita apagar registros associados a entradas e saídas já realizadas.

**Dados iniciais:** não são criados automaticamente estacionamentos, vagas, clientes, veículos ou movimentações de demonstração. O banco começa vazio e os dados devem ser cadastrados pela interface.

**Limpar os dados fictícios de testes:** se você já executou versões anteriores e deseja começar do zero, feche o sistema e exclua o arquivo `estacionamento.db` localizado na raiz do projeto. Na próxima execução, o Hibernate criará um banco novo e vazio. Essa exclusão remove todos os registros locais (clientes, veículos, vagas, estacionamentos e movimentações). Faça isso somente porque os dados atuais são de teste. O sistema não apaga dados automaticamente a cada inicialização.

---

## 9. Instruções para Configurar e Executar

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

## 10. Diagrama de Classes

![Diagrama de Classes](docs/diagrama-classes.png).

---

## 11. Prints das Telas do Sistema

As imagens abaixo apresentam separadamente a tela de boas-vindas e cada uma das principais áreas do sistema.

### 11.1. Tela Inicial — Boas-vindas
![Tela inicial do sistema](docs/imagens/tela-inicial.png)

### 11.2. Cadastro do Estacionamento e Configuração de Vagas
![Tela de cadastro do estacionamento](docs/imagens/cadastro-estacionamento.png)


### 11.3. Cadastro de Clientes
![Tela de cadastro e listagem de clientes](docs/imagens/cadastro-clientes.png)

### 11.4. Cadastro de Veículos
![Tela de cadastro e listagem de veículos](docs/imagens/cadastro-veiculos.png)

### 11.5. Controle de Movimentações — Entradas e Saídas
![Tela de movimentações](docs/imagens/movimentacoes.png)

---

## 12. Vídeo de Apresentação
- **Link do vídeo demonstrativo:** *(Inserir link do YouTube / Google Drive ao finalizar a gravação)*
