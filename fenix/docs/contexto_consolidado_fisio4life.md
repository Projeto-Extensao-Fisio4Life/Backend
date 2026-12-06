# Fisio4Life — Contexto Consolidado do Projeto (Fonte Única de Verdade)

**Stack:** Frontend React + Backend Java 21 / Spring Boot + Banco de Dados MySQL (`fisio4life` / `fisio4life_test`).

**Propósito:** Documento de referência completo e autocontido para implementação assistida por IA, alinhamento de contratos REST entre Frontend e Backend, regras de negócio, modelagem relacional e testes.

## 1. Visão Geral, Arquitetura e Diretrizes Técnicas

O **Fisio4Life** é uma plataforma web para gestão de clínicas de fisioterapia (unidades **Moema** e **Paraíso**, além da visão **Consolidada**), cobrindo autenticação/RBAC, cadastros, disponibilidade de fisioterapeutas, bloqueios de agenda, agendamento online e interno, atendimento clínico por sessão, **avaliação clínica inicial (3 etapas salva em PDF no prontuário)**, prontuário eletrônico, evolução por sessão, exercícios, escalas clínicas, serviços/pacotes, controle financeiro e dashboard gerencial.

### 1.1. Arquitetura Ponta a Ponta

* **Frontend (React):** Responsável pela interface responsiva (desktop e mobile), controle de rotas e menus por perfil, filtros globais (unidade e janela de tempo), formulário multi-etapas de Avaliação (gerando o PDF consolidado no envio) e consumo da API REST via HTTP/JSON (`Authorization: Bearer <token>`) e `multipart/form-data` para uploads. **Nunca acessa o MySQL diretamente.**

* **Backend (Java 21 + Spring Boot):** Organizado em `Entity`, `Enum`, `DTO`, `Mapper`, `Repository`, `Service` e `Controller`. Aplica **Strategy Pattern** na autenticação/autorização (RBAC) e na camada de armazenamento (`StorageService` local agora, trocável por S3 futuramente), valida regras de negócio de forma transacional (`@Transactional`), controla concorrência na reserva de horários e consumo de saldo de pacotes, registra auditoria e persiste no MySQL.

* **Banco de Dados (MySQL):** Armazena dados transacionais e clínicos com integridade referencial, `CHECK` constraints e views analíticas.

* **Armazenamento de Arquivos (Local agora** $\rightarrow$ **Amazon S3 no deploy):** No ambiente local atual, os PDFs e exames são gravados em disco local (ex.: `./uploads/documentos/prontuarios/{idProntuario}/`) via `LocalStorageService`, mantendo a estrutura da tabela `documento_prontuario` (`s3_key` e `url_documento`) compatível para futura troca por `S3StorageService` na AWS sem alterar o frontend nem a `Entity`.

### 1.2. Padrões de Contrato, Enums, Cobertura de Testes (JaCoCo) e Banco Compartilhado

* **Prefixo Único de Rotas:** Todas as rotas da API REST seguem o padrão `/api/...` (ex.: `/api/auth/login`, `/api/agendamentos`, `/api/servicos-contratados`, `/api/documentos-prontuario`). Não usar `/api/v1`.

* **Atualizações (`PUT` e `PATCH`) Sempre por `ID`:**

  * Todo endpoint de atualização completa (`PUT /{id}`) ou parcial / alteração de status / vínculo (`PATCH /{id}...`) deve operar exclusivamente por **identificador único (`ID`)** na URL, nunca por `nome` (evitando ambiguidade de nomes repetidos, acentos/espaços em URL e atualização incorreta).

  * **Fluxo padrão no Frontend (React):** O usuário pesquisa ou filtra pelo `nome` (ou outro campo amigável) via `GET`, seleciona o registro desejado na lista/tabela/select, o React armazena o `id` correspondente no estado da tela e então dispara o `PUT` ou `PATCH` usando esse `id` (limpando a seleção anterior ao iniciar uma nova busca sem clique de confirmação).

* **Cobertura Mínima de Testes Unitários com JaCoCo (Services** $\ge 50\%$**):**

  * A camada **`Service`** (`**/service/**` ou `*Service`) deve manter **no mínimo 50% de cobertura** de código/linhas/instruções verificada pelo **JaCoCo** durante os testes unitários (`mvn test` / `mvn verify` / `./gradlew test jacocoTestReport` / `jacocoTestCoverageVerification`).

  * Para facilitar testes unitários isolados e atingir facilmente $\ge 50\%$ de cobertura nas classes `Service`, as regras devem ficar concentradas nos métodos de serviço com dependências injetadas via construtor (mockáveis com Mockito) e poucas ramificações defensivas duplicadas.

  * Recomenda-se excluir da regra de verificação de cobertura do JaCoCo apenas classes geradas, DTOs/Entities/Configs puras ou camadas não `Service` quando a meta específica for a camada `Service`, mantendo o relatório e a validação focados nas classes `Service`.

* **Compatibilidade com Banco Compartilhado:** Evitar `DROP` destrutivo ou criação de tabelas desnecessárias que quebrem colegas em desenvolvimento paralelo. A Avaliação Inicial aproveita a tabela já existente `documento_prontuario`.

* **Exclusão Lógica vs. Cancelamento:**

  * Cadastros e catálogos (`usuario`, `clinica`, `servico`, `exercicio`, `escala`, `escala_perguntas`) usam **soft delete / ativação** via `PATCH /api/{recurso}/{id}/status`.

  * `agendamento` usa `DELETE /api/agendamentos/{id}` para cancelamento lógico (`status_agendamento = 0`).

* **Padronização de Enums (`VARCHAR` + `@Enumerated(EnumType.STRING)`):**

  * `TipoUsuarioEnum`: `'DONO_CLINICA'`, `'FISIOTERAPEUTA'`, `'PACIENTE'` (persistido como `VARCHAR`; a constraint `CHECK` do banco aceita exatamente esses três valores).

  * `StatusSessaoEnum`: `'REALIZADA'`, `'FALTA'`, `'CANCELADA'`.

  * `TipoSessaoEnum`: `'AVALIACAO'`, `'TRATAMENTO'`, `'RECOVERY'`.

  * `TipoServicoEnum`: `'AVULSO'`, `'PACOTE'`.

  * `StatusServicoContratadoEnum`: `'EM_ANDAMENTO'`, `'CONCLUIDO'`, `'CANCELADO'` (persistido como STRING).

  * `prontuario.status_prontuario` (String): `'EM_ANDAMENTO'`, `'CONCLUIDO'`, `'SUSPENSO'`, `'CANCELADO'`.

  * `TipoBloqueioEnum`: `'FOLGA'`, `'FERIAS'`, `'COMPROMISSO'`.

  * `TipoRegraAgendaEnum`: `'SEMANAL'`, `'SUBSTITUIR'`.

## 2. Perfis de Acesso e Permissões (RBAC via Strategy)

No login (`POST /api/auth/login`), o backend resolve a **Strategy** do perfil do usuário e retorna o JWT junto com o perfil e identificadores vinculados (`idUsuario`, `idPaciente` ou `idFisioterapeuta`). Todo usuário autenticado pode visualizar e editar seus próprios dados cadastrais (`/api/usuarios/{id}`).

### 2.1. Dono da Clínica (`DONO` / `ADMIN`)

Possui visão gerencial completa e acesso às funcionalidades clínicas (quando atuar como avaliador/fisioterapeuta):

* **Clínicas:** Cadastrar, editar, listar e ativar/inativar unidades (Moema, Paraíso, etc.) e configurar limites de macas e capacidade simultânea.

* **Profissionais e Pacientes:** Gerenciar fisioterapeutas (incluindo `limite_simultaneo`) e pacientes.

* **Catálogo de Serviços e Pacotes:** Cadastrar, editar e ativar/inativar serviços avulsos e pacotes (ex.: Avaliação, Sessão Avulsa, Recovery, Pacote 10 Sessões).

* **Biblioteca de Exercícios e Escalas Clínicas:** Cadastrar, editar e inativar exercícios, perguntas e modelos de escalas.

* **Dashboard Executivo (BI):** Consultar KPIs financeiros e operacionais filtráveis por unidade (**Consolidado**, **Moema**, **Paraíso**) e período (**Semana**, **Mês**, **Ano** ou intervalo personalizado).

### 2.2. Fisioterapeuta (`FISIOTERAPEUTA`)

* **Disponibilidade e Bloqueios:** Configurar grade semanal por clínica, exceções por data e bloqueios (`FOLGA`, `FERIAS`, `COMPROMISSO`).

* **Agenda:** Visualizar agendamentos por clínica, data e profissional; criar, reagendar e cancelar agendamentos (encaixes, remarcações e avaliações).

* **Avaliação Clínica (3 Etapas em PDF) e Prontuário:** Preencher a ficha de **Avaliação Inicial** (1. História, 2. Exame e 3. Resumo), gerar e salvar o PDF diretamente nos documentos do prontuário (`DocumentoProntuario` com `tipo_documento = 'AVALIACAO'`), registrar evoluções por sessão, prescrever exercícios, enviar/aplicar escalas clínicas e anexar exames/laudos.

* **Sessões e Pagamentos:** Iniciar/finalizar sessões, registrar desfecho (`REALIZADA`, `FALTA`, `CANCELADA`), definir cobrança (`gera_cobranca`) e baixar pagamento (`pago = 1`).

### 2.3. Paciente (`PACIENTE`)

* **Autocadastro e Conta:** Realizar cadastro público (que cria automaticamente `endereco`, `usuario`, `paciente` e `prontuario`), login e edição de perfil.

* **Agendamento:**

  * **Primeira sessão (sem fisioterapeuta responsável definido):** Pode consultar horários disponíveis de **todos os fisioterapeutas** filtrando por clínica e data, escolhendo livremente o profissional desejado.

  * **Sessões seguintes:** Visualiza prioritariamente a agenda do seu fisioterapeuta responsável. Se o profissional titular estiver com bloqueio de `FERIAS` ativo no período, recebe um aviso e pode opcionalmente agendar com outro fisioterapeuta disponível na mesma unidade sem alterar o titular.

  * **Escolha de serviço/pacote:** O contrato é criado antes do agendamento (`POST /api/servicos-contratados`). No agendamento o paciente apenas seleciona um `servico_contratado` ativo com saldo; o backend não cria contrato automaticamente.

* **Área do Paciente:** Responder escalas enviadas, visualizar exercícios prescritos, consultar documentos e avaliações em PDF disponibilizados, acompanhar saldo de sessões dos pacotes e histórico de atendimentos/pagamentos.

## 3. Regras de Negócio Detalhadas

### 3.1. Cadeia Relacional Obrigatória (`ServicoContratado -> Agendamento -> Sessao`)

* Todo `agendamento` **exige** um `fk_servico_contratado` válido.

* **Regra no `ServicoContratadoService`:**

  1. O contrato é criado de forma explícita via `POST /api/servicos-contratados` (paciente + serviço do catálogo + `sessoes_contratadas`).

  2. Ao agendar, o `AgendamentoService` **não cria** contrato: exige `fk_servico_contratado`, valida que o contrato pertence ao paciente, está com `status_servico = 'EM_ANDAMENTO'` e possui saldo (`sessoes_utilizadas < sessoes_contratadas`). O carregamento usa `PESSIMISTIC_WRITE` (ordem de lock: contrato → clínica → fisioterapeuta).

  3. Serviços pontuais (*Recovery* avulso) também exigem um contrato explícito com `sessoes_contratadas = 1`.

* **Consumo de Saldo:** Ao registrar/concluir a `sessao` (`REALIZADA` ou falta/cancelamento tardio com `gera_cobranca = 1`), incrementa `sessoes_utilizadas`. Quando `sessoes_utilizadas >= sessoes_contratadas`, atualiza `status_servico` para `'CONCLUIDO'`.

### 3.2. Transparência na Contratação (Avulso vs. Pacote)

* Na tela de escolha de serviço/pacote, o frontend deve exibir:

  * Valor unitário por sessão (tanto no avulso quanto o valor diluído por sessão no pacote);

  * Valor total da contratação;

  * Quantidade de sessões e condições de pagamento/cancelamento;

  * Aviso informativo de que a recomendação ideal de pacote é feita pelo fisioterapeuta após a avaliação clínica.

### 3.3. Cancelamento, Antecedência de 3 Horas e Cobrança

* **Cancelamento antes de iniciar a sessão:** Atualiza apenas `agendamento` (`status_agendamento = 0`), **sem criar registro em `sessao`**.

  * Antecedência $\ge 3$ horas: cancelamento sem pendência de cobrança.

  * Antecedência $< 3$ horas: sinalizado para o fisioterapeuta decidir se gera cobrança ou isenta.

* **Ocorrência na sessão (após abertura):** Registra em `sessao` com `status_sessao` (`'REALIZADA'`, `'FALTA'` ou `'CANCELADA'`), `gera_cobranca` (`1` ou `0`) e `pago` (`1` ou `0`).

### 3.4. Motor de Agenda, Deslocamento e Bloqueios

* **Duração e Slots:** Sessões têm duração fixa de **60 minutos**, ofertadas em intervalos de **30 minutos** (`08:00`, `08:30`, `09:00`, ...). Só são exibidos horários com **60 minutos contínuos livres**.

* **Deslocamento entre Unidades:** Se o fisioterapeuta tiver atendimento em uma clínica (ex.: Moema) e outro agendamento no mesmo dia em **outra clínica** (ex.: Paraíso), o sistema exige um intervalo mínimo de **60 minutos (1 hora)** entre o fim de um e o início do outro. Na mesma clínica, não há janela de deslocamento.

* **Prioridade de Regras:** A regra `SUBSTITUIR` para uma data específica **substitui integralmente** a grade semanal (`SEMANAL`) daquele dia; nos demais dias vale a grade semanal.

* **Bloqueios:**

  * `FOLGA` e `FERIAS`: sempre `dia_inteiro = 1` (`00:00:00` às `23:59:59`).

  * `COMPROMISSO`: `dia_inteiro = 0` por padrão (exige `hora_inicio` e `hora_fim`), podendo ser marcado como dia inteiro opcionalmente.

* **Capacidade Simultânea:** Valida simultaneamente o limite do fisioterapeuta (`limite_simultaneo`, padrão `2`), o limite da clínica (`capacidade_simultanea`) e a flag do paciente (`permite_atendimento_grupo`).

### 3.5. Persistência da Avaliação Clínica (PDF + `Entity` `DocumentoProntuario` + Armazenamento Local)

* **Decisão Arquitetural:** Para não criar tabelas extras no banco compartilhado e manter integração imediata com a aba **Documentos** do paciente, a ficha de **Avaliação (Etapas 1, 2 e 3)** é salva como arquivo **PDF** vinculado à `Entity` Java **`DocumentoProntuario`** (tabela `documento_prontuario`).

* **Fluxo Frontend** $\rightarrow$ **Backend:**

  1. O fisioterapeuta preenche **Etapa 1 (História)**, **Etapa 2 (Exame)** e **Etapa 3 (Resumo)** no estado local do React.

  2. Ao clicar em **"Salvar avaliação"**, o React gera o PDF formatado com todos os dados preenchidos (Identificação/Origem, História Clínica, Cirurgias, Medicamentos, Alergias, Marca-passo/EENM, Amplitude de Movimento, Testes Especiais, Palpação, Força Muscular, Achados Radiológicos e Resumo do Caso).

  3. O React envia o PDF via `multipart/form-data` para `POST /api/prontuarios/{idProntuario}/documentos` (ou `POST /api/documentos-prontuario`) informando `tipoDocumento = "AVALIACAO"` (e opcionalmente `resumoCaso` para atualizar `prontuario.observacao_inicial`).

  4. **Armazenamento Local (sem S3 por enquanto):** O backend (`LocalStorageService`) grava o arquivo no diretório local configurado em `application.properties` (ex.: `uploads/documentos/prontuarios/{idProntuario}/avaliacao_{timestamp}.pdf`) e persiste a `Entity` `DocumentoProntuario`:

     * `fk_prontuario`: ID do prontuário do paciente;

     * `nome_arquivo`: nome amigável do PDF (ex.: `Avaliacao_Carlos_Lima_2026-07-04.pdf`);

     * `tipo_documento`: `'AVALIACAO'`;

     * `s3_key`: caminho relativo no disco local (ex.: `prontuarios/27/avaliacao_20260704_104500.pdf`), pronto para virar a chave do bucket S3 no deploy;

     * `url_documento`: endpoint de download/visualização local (ex.: `/api/documentos-prontuario/{idDocumento}/download`).

  5. Após salvar, o React redireciona de volta para a lista de **Documentos** do paciente, onde o PDF da avaliação já aparece disponível para visualização ou download.

## 4. Modelagem do Banco de Dados (DDL MySQL Completo)

```
-- -----------------------------------------------------
-- Tabela: endereco
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS endereco (
  id_endereco INT PRIMARY KEY AUTO_INCREMENT,
  logradouro VARCHAR(45) NOT NULL,
  numero INT NOT NULL,
  bairro VARCHAR(45) NOT NULL,
  cidade VARCHAR(45) NOT NULL,
  estado VARCHAR(2) NOT NULL,
  cep VARCHAR(45) NOT NULL
);

-- -----------------------------------------------------
-- Tabela: usuario
-- tipo_usuario: DONO_CLINICA, FISIOTERAPEUTA, PACIENTE (STRING)
-- status_usuario: StatusUsuarioEnum (ORDINAL): INATIVO=0, ATIVO=1
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
  id_usuario INT PRIMARY KEY AUTO_INCREMENT,
  fk_endereco INT NOT NULL,
  nome VARCHAR(255) NOT NULL,
  data_nascimento DATE NOT NULL,
  telefone VARCHAR(14),
  celular VARCHAR(14) NOT NULL,
  email VARCHAR(120) NOT NULL,
  senha VARCHAR(60) NOT NULL,
  tipo_usuario VARCHAR(45) NOT NULL,
  data_cadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status_usuario TINYINT NOT NULL DEFAULT 1,
  CONSTRAINT fk_usuario_endereco FOREIGN KEY (fk_endereco) REFERENCES endereco (id_endereco),
  CONSTRAINT uq_usuario_email UNIQUE (email),
  CONSTRAINT chk_tipo_usuario CHECK (tipo_usuario IN ('DONO_CLINICA', 'FISIOTERAPEUTA', 'PACIENTE'))
);

-- -----------------------------------------------------
-- Tabela: clinica
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS clinica (
  id_clinica INT PRIMARY KEY AUTO_INCREMENT,
  fk_endereco INT NOT NULL,
  nome VARCHAR(255) NOT NULL,
  cnpj VARCHAR(14) NOT NULL,
  telefone VARCHAR(14),
  celular VARCHAR(14) NOT NULL,
  email VARCHAR(120) NOT NULL,
  capacidade_simultanea INT NOT NULL DEFAULT 6,
  CONSTRAINT fk_clinica_endereco FOREIGN KEY (fk_endereco) REFERENCES endereco (id_endereco),
  CONSTRAINT uq_clinica_endereco UNIQUE (fk_endereco),
  CONSTRAINT uq_clinica_cnpj UNIQUE (cnpj)
);

-- -----------------------------------------------------
-- Tabela: fisioterapeuta
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS fisioterapeuta (
  id_fisioterapeuta INT PRIMARY KEY AUTO_INCREMENT,
  fk_usuario INT NOT NULL,
  crefito VARCHAR(10) NOT NULL,
  especialidade VARCHAR(45) NOT NULL,
  cnpj VARCHAR(14) NOT NULL,
  limite_pacientes_simultaneos INT NOT NULL DEFAULT 2,
  CONSTRAINT fk_fisioterapeuta_usuario FOREIGN KEY (fk_usuario) REFERENCES usuario (id_usuario),
  CONSTRAINT uq_fisioterapeuta_usuario UNIQUE (fk_usuario),
  CONSTRAINT uq_fisioterapeuta_crefito UNIQUE (crefito),
  CONSTRAINT uq_fisioterapeuta_cnpj UNIQUE (cnpj)
);

-- -----------------------------------------------------
-- Tabela: paciente
-- permite_atendimento_grupo: 1 = true, 0 = false
-- fk_fisioterapeuta_responsavel: vínculo clínico (não alterar em fluxo de férias)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS paciente (
  id_paciente INT PRIMARY KEY AUTO_INCREMENT,
  fk_usuario INT NOT NULL,
  fk_fisioterapeuta_responsavel INT,
  cpf VARCHAR(11) NOT NULL,
  permite_atendimento_grupo TINYINT NOT NULL DEFAULT 0,
  CONSTRAINT fk_paciente_usuario FOREIGN KEY (fk_usuario) REFERENCES usuario (id_usuario),
  CONSTRAINT fk_paciente_fisio_resp FOREIGN KEY (fk_fisioterapeuta_responsavel) REFERENCES fisioterapeuta (id_fisioterapeuta),
  CONSTRAINT uq_paciente_usuario UNIQUE (fk_usuario),
  CONSTRAINT uq_paciente_cpf UNIQUE (cpf)
);

-- -----------------------------------------------------
-- Tabela: servico
-- tipo: AVULSO, PACOTE
-- status_servico: RegraStatusEnum (ORDINAL): INATIVO=0, ATIVO=1
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS servico (
  id_servico INT PRIMARY KEY AUTO_INCREMENT,
  valor_sessao DECIMAL(10,2) NOT NULL,
  nome VARCHAR(45) NOT NULL,
  quantidade_sessoes INT NOT NULL DEFAULT 1,
  tipo VARCHAR(20) NOT NULL,
  status_servico TINYINT NOT NULL DEFAULT 1,
  CONSTRAINT chk_servico_tipo CHECK (tipo IN ('AVULSO', 'PACOTE'))
);

-- -----------------------------------------------------
-- Tabela: servico_contratado
-- status_servico: EM_ANDAMENTO, CONCLUIDO, CANCELADO (STRING)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS servico_contratado (
  id_servico_contratado INT PRIMARY KEY AUTO_INCREMENT,
  fk_paciente INT NOT NULL,
  fk_servico INT NOT NULL,
  sessoes_contratadas INT NOT NULL DEFAULT 1,
  sessoes_utilizadas INT NOT NULL DEFAULT 0,
  data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status_servico VARCHAR(20) NOT NULL DEFAULT 'EM_ANDAMENTO',
  observacao VARCHAR(255),
  CONSTRAINT fk_paciente_serv_contratado FOREIGN KEY (fk_paciente) REFERENCES paciente (id_paciente),
  CONSTRAINT fk_servico_serv_contratado FOREIGN KEY (fk_servico) REFERENCES servico (id_servico),
  CONSTRAINT chk_servico_contratado_status CHECK (status_servico IN ('EM_ANDAMENTO', 'CONCLUIDO', 'CANCELADO'))
);

-- -----------------------------------------------------
-- Tabela: prontuario
-- status_prontuario: CONCLUIDO, EM_ANDAMENTO, SUSPENSO, CANCELADO
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS prontuario (
  id_prontuario INT PRIMARY KEY AUTO_INCREMENT,
  fk_paciente INT NOT NULL,
  data_abertura DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status_prontuario VARCHAR(30) NOT NULL DEFAULT 'EM_ANDAMENTO',
  observacao_inicial VARCHAR(255),
  CONSTRAINT fk_prontuario_paciente FOREIGN KEY (fk_paciente) REFERENCES paciente (id_paciente),
  CONSTRAINT uq_prontuario_paciente UNIQUE (fk_paciente),
  CONSTRAINT chk_status_prontuario CHECK (status_prontuario IN ('CONCLUIDO', 'EM_ANDAMENTO', 'SUSPENSO', 'CANCELADO'))
);

-- -----------------------------------------------------
-- Tabela: agenda_fisioterapeuta
-- SEMANAL: dia_semana 1..7 (1=Domingo) e data_agenda NULL
-- SUBSTITUIR: data_agenda obrigatória e dia_semana NULL
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS agenda_fisioterapeuta (
  id_agenda_fisioterapeuta INT PRIMARY KEY AUTO_INCREMENT,
  fk_fisioterapeuta INT NOT NULL,
  fk_clinica INT NOT NULL,
  data_agenda DATE,
  dia_semana INT,
  hora_inicio TIME NOT NULL,
  hora_fim TIME NOT NULL,
  tipo_regra VARCHAR(20) NOT NULL,
  CONSTRAINT fk_fisioterapeuta_agenda FOREIGN KEY (fk_fisioterapeuta) REFERENCES fisioterapeuta (id_fisioterapeuta),
  CONSTRAINT fk_clinica_agenda FOREIGN KEY (fk_clinica) REFERENCES clinica (id_clinica),
  CONSTRAINT chk_tipo_regra_agenda CHECK (tipo_regra IN ('SEMANAL', 'SUBSTITUIR'))
);

-- -----------------------------------------------------
-- Tabela: agendamento
-- status_agendamento: RegraStatusEnum (ORDINAL): INATIVO=0, ATIVO=1
-- fk_servico_contratado: obrigatório (contrato explícito)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS agendamento (
  id_agendamento INT PRIMARY KEY AUTO_INCREMENT,
  fk_clinica INT NOT NULL,
  fk_fisioterapeuta INT NOT NULL,
  fk_paciente INT NOT NULL,
  fk_servico_contratado INT NOT NULL,
  data_agendamento DATE NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fim TIME NOT NULL,
  status_agendamento TINYINT NOT NULL DEFAULT 1,
  observacao VARCHAR(255),
  CONSTRAINT fk_agendamento_clinica FOREIGN KEY (fk_clinica) REFERENCES clinica (id_clinica),
  CONSTRAINT fk_agendamento_fisioterapeuta FOREIGN KEY (fk_fisioterapeuta) REFERENCES fisioterapeuta (id_fisioterapeuta),
  CONSTRAINT fk_agendamento_paciente FOREIGN KEY (fk_paciente) REFERENCES paciente (id_paciente),
  CONSTRAINT fk_agendamento_serv_contratado FOREIGN KEY (fk_servico_contratado) REFERENCES servico_contratado (id_servico_contratado)
);

-- -----------------------------------------------------
-- Tabela: sessao
-- tipo_sessao: AVALIACAO, TRATAMENTO, RECOVERY
-- status_sessao: CANCELADA, FALTA, REALIZADA
-- pago/gera_cobranca: booleans persistidos como TINYINT
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sessao (
  id_sessao INT PRIMARY KEY AUTO_INCREMENT,
  fk_agendamento INT NOT NULL,
  fk_servico_contratado INT NOT NULL,
  data_sessao DATETIME NOT NULL,
  tipo_sessao VARCHAR(20) NOT NULL,
  descricao VARCHAR(255) NOT NULL,
  status_sessao VARCHAR(20) NOT NULL,
  gera_cobranca TINYINT NOT NULL DEFAULT 1,
  pago TINYINT NOT NULL DEFAULT 0,
  CONSTRAINT fk_sessao_agendamento FOREIGN KEY (fk_agendamento) REFERENCES agendamento (id_agendamento),
  CONSTRAINT fk_sessao_serv_contratado FOREIGN KEY (fk_servico_contratado) REFERENCES servico_contratado (id_servico_contratado),
  CONSTRAINT chk_sessao_status CHECK (status_sessao IN ('CANCELADA', 'REALIZADA', 'FALTA')),
  CONSTRAINT chk_sessao_tipo CHECK (tipo_sessao IN ('AVALIACAO', 'TRATAMENTO', 'RECOVERY'))
);

-- -----------------------------------------------------
-- Tabela: evolucao
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS evolucao (
  id_evolucao INT PRIMARY KEY AUTO_INCREMENT,
  fk_sessao INT NOT NULL,
  fk_prontuario INT NOT NULL,
  data_evolucao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  conduta VARCHAR(255) NOT NULL,
  avaliacao VARCHAR(255) NOT NULL,
  observacao VARCHAR(255),
  CONSTRAINT fk_evolucao_sessao FOREIGN KEY (fk_sessao) REFERENCES sessao (id_sessao),
  CONSTRAINT fk_evolucao_prontuario FOREIGN KEY (fk_prontuario) REFERENCES prontuario (id_prontuario)
);

-- -----------------------------------------------------
-- Tabela: documento_prontuario
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS documento_prontuario (
  id_documento INT PRIMARY KEY AUTO_INCREMENT,
  fk_prontuario INT NOT NULL,
  nome_arquivo VARCHAR(120) NOT NULL,
  tipo_documento VARCHAR(45) NOT NULL,
  s3_key VARCHAR(255) NOT NULL,
  url_documento VARCHAR(500) NOT NULL,
  data_upload DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_documento_prontuario_prontuario FOREIGN KEY (fk_prontuario) REFERENCES prontuario (id_prontuario)
);

-- -----------------------------------------------------
-- Tabela: pagamento
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS pagamento (
  id_pagamento INT PRIMARY KEY AUTO_INCREMENT,
  fk_paciente INT,
  fk_servico INT,
  valor DECIMAL(10,2),
  forma_pagamento VARCHAR(45),
  status_pagamento TINYINT,
  data_concluida DATETIME,
  CONSTRAINT fk_pagamento_paciente FOREIGN KEY (fk_paciente) REFERENCES paciente (id_paciente),
  CONSTRAINT fk_pagamento_servico FOREIGN KEY (fk_servico) REFERENCES servico (id_servico)
);

-- -----------------------------------------------------
-- Tabela: escala
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS escala (
  id_escala INT PRIMARY KEY AUTO_INCREMENT,
  nome VARCHAR(45) NOT NULL,
  descricao VARCHAR(45) NOT NULL
);

-- -----------------------------------------------------
-- Tabela: escala_perguntas
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS escala_perguntas (
  id_escala_perguntas INT PRIMARY KEY AUTO_INCREMENT,
  fk_escala INT NOT NULL,
  titulo_pergunta VARCHAR(45) NOT NULL,
  tipo_dado VARCHAR(45) NOT NULL,
  CONSTRAINT fk_escala_perguntas_escala FOREIGN KEY (fk_escala) REFERENCES escala (id_escala)
);

-- -----------------------------------------------------
-- Tabela: escala_prontuario
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS escala_prontuario (
  id_escala_prontuario INT PRIMARY KEY AUTO_INCREMENT,
  fk_prontuario INT NOT NULL,
  fk_escala INT NOT NULL,
  data_resposta DATETIME NOT NULL,
  CONSTRAINT fk_escala_prontuario_prontuario FOREIGN KEY (fk_prontuario) REFERENCES prontuario (id_prontuario),
  CONSTRAINT fk_escala_prontuario_escala FOREIGN KEY (fk_escala) REFERENCES escala (id_escala)
);

-- -----------------------------------------------------
-- Tabela: escala_respostas
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS escala_respostas (
  id_escala_respostas INT PRIMARY KEY AUTO_INCREMENT,
  fk_escala_prontuario INT NOT NULL,
  fk_escala_perguntas INT NOT NULL,
  valor_resposta VARCHAR(45) NOT NULL,
  CONSTRAINT fk_escala_respostas_escala_prontuario FOREIGN KEY (fk_escala_prontuario) REFERENCES escala_prontuario (id_escala_prontuario),
  CONSTRAINT fk_escala_respostas_pergunta FOREIGN KEY (fk_escala_perguntas) REFERENCES escala_perguntas (id_escala_perguntas)
);

-- -----------------------------------------------------
-- Tabela: exercicio
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS exercicio (
  id_exercicio INT PRIMARY KEY AUTO_INCREMENT,
  categoria VARCHAR(45) NOT NULL,
  nome VARCHAR(45) NOT NULL
);

-- -----------------------------------------------------
-- Tabela: exercicio_passado
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS exercicio_passado (
  id_exercicio_passado INT PRIMARY KEY AUTO_INCREMENT,
  fk_exercicio INT NOT NULL,
  fk_evolucao INT NOT NULL,
  segmento VARCHAR(45) NOT NULL,
  quantidade_series INT NOT NULL,
  quantidade_repeticoes INT NOT NULL,
  carga INT NOT NULL,
  tempo TIME NOT NULL,
  local VARCHAR(45) NOT NULL,
  CONSTRAINT fk_exercicio_passado_exercicio FOREIGN KEY (fk_exercicio) REFERENCES exercicio (id_exercicio),
  CONSTRAINT fk_exercicio_passado_evolucao FOREIGN KEY (fk_evolucao) REFERENCES evolucao (id_evolucao)
);

-- -----------------------------------------------------
-- Tabela: bloqueio_agenda
-- tipo_bloqueio: COMPROMISSO, FOLGA, FERIAS
-- dia_inteiro: boolean persistido como TINYINT
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS bloqueio_agenda (
  id_bloqueio INT PRIMARY KEY AUTO_INCREMENT,
  fk_fisioterapeuta INT NOT NULL,
  fk_clinica INT,
  data_inicio DATETIME NOT NULL,
  data_fim DATETIME NOT NULL,
  dia_inteiro TINYINT NOT NULL DEFAULT 1,
  tipo_bloqueio VARCHAR(45) NOT NULL,
  CONSTRAINT fk_bloqueio_fisio FOREIGN KEY (fk_fisioterapeuta) REFERENCES fisioterapeuta (id_fisioterapeuta),
  CONSTRAINT fk_clinica_bloqueio FOREIGN KEY (fk_clinica) REFERENCES clinica (id_clinica),
  CONSTRAINT chk_bloqueio_tipo CHECK (tipo_bloqueio IN ('COMPROMISSO', 'FERIAS', 'FOLGA'))
);

-- -----------------------------------------------------
-- pacote_paciente removido: substituído por servico_contratado
-- -----------------------------------------------------

```

## 5. Endpoints REST do Backend (`/api/...`)

> **Header Padrão:** `Content-Type: application/json` (ou `multipart/form-data` no upload de documentos/PDFs) e `Authorization: Bearer <jwt_token>` (exceto login e cadastro público). Todas as rotas de edição (`PUT`) e atualização parcial/status (`PATCH`) recebem o `ID` numérico do recurso na URL.

### 5.1. Autenticação, Usuários, Clínicas, Fisioterapeutas e Pacientes

* `POST /api/auth/login` — Autentica usuário e retorna token JWT + perfil.

* `POST /api/usuarios` — Cadastra usuário/paciente (autocadastro público quando `tipoUsuario = 'PACIENTE'`, criando `endereco`, `usuario`, `paciente` e `prontuario`).

* `GET /api/usuarios?nome={opcional}` | `GET /api/usuarios/{id}` | `PUT /api/usuarios/{id}` | `PATCH /api/usuarios/{id}/status`

* `GET /api/clinicas?nome={opcional}&ativa={opcional}` | `POST /api/clinicas` | `PUT /api/clinicas/{id}` | `PATCH /api/clinicas/{id}/status`

* `GET /api/fisioterapeutas?nome={opcional}&idClinica={opcional}` | `POST /api/fisioterapeutas` | `PUT /api/fisioterapeutas/{id}` | `PATCH /api/fisioterapeutas/{id}/status`

* `GET /api/pacientes?nome={opcional}&cpf={opcional}` | `GET /api/pacientes/{id}` | `PUT /api/pacientes/{id}` | `PATCH /api/pacientes/{id}/responsavel`

### 5.2. Disponibilidade, Bloqueios e Agendamentos

* `GET /api/agenda-fisioterapeuta` | `GET /api/agenda-fisioterapeuta/{id}` | `POST /api/agenda-fisioterapeuta` | `PUT /api/agenda-fisioterapeuta/{id}` | `DELETE /api/agenda-fisioterapeuta/{id}` — Grade `SEMANAL` ou substituição por data (`SUBSTITUIR`).

* `GET /api/bloqueio-agenda` | `GET /api/bloqueio-agenda/{id}` | `GET /api/bloqueio-agenda/fisioterapeuta/{idFisioterapeuta}` | `POST /api/bloqueio-agenda` | `PUT /api/bloqueio-agenda/{id}` | `DELETE /api/bloqueio-agenda/{id}`

* `GET /api/agendamentos/disponibilidade?idClinica={id}&idFisioterapeuta={id}&dataInicio={yyyy-MM-dd}&dataFim={yyyy-MM-dd}&idPaciente={opcional}` — Retorna slots livres de 60 min (de 30 em 30 min), aplicando deslocamento de 1h, bloqueios e capacidade.

* `GET /api/agendamentos` | `GET /api/agendamentos/{id}`

* `POST /api/agendamentos` — Cria agendamento consumindo um `ServicoContratado` existente (obrigatório).

* `PUT /api/agendamentos/{id}` — Reagenda/edita horário, clínica ou observação.

* `DELETE /api/agendamentos/{id}` — Cancela antes da sessão (`status_agendamento = 0`).

### 5.3. Serviços, Pacotes Contratados, Sessões e Pagamentos

* `GET /api/servicos?nome={opcional}&status={opcional}` | `POST /api/servicos` | `PUT /api/servicos/{id}` | `PATCH /api/servicos/{id}/status`

* `GET /api/servicos-contratados?pacienteId={id}` | `GET /api/servicos-contratados/{id}` | `POST /api/servicos-contratados` | `PATCH /api/servicos-contratados/{id}`

* `GET /api/sessoes` | `GET /api/sessoes/{id}`

* `POST /api/sessoes` — Abre sessão vinculada a um agendamento e seu `servico_contratado`.

* `PUT /api/sessoes/{id}` | `DELETE /api/sessoes/{id}` — Atualiza desfecho (`REALIZADA`, `FALTA`, `CANCELADA`), `geraCobranca` e `pago`.

* `GET /api/pagamentos?idPaciente={id}&idClinica={id}&dataInicio={iso}&dataFim={iso}` | `POST /api/pagamentos`

### 5.4. Documentos e Avaliação em PDF (`DocumentoProntuario`), Evolução, Exercícios, Escalas e Dashboard

* **Documentos e Avaliação Clínica em PDF (`Entity` `DocumentoProntuario`):**

  * `GET /api/documentos-prontuario?idProntuario={id}&tipoDocumento={opcional}` (ou `GET /api/prontuarios/{idProntuario}/documentos`) — Lista documentos e avaliações em PDF do paciente.

  * `POST /api/documentos-prontuario` (ou `POST /api/prontuarios/{idProntuario}/documentos`) — Recebe `multipart/form-data` (`file`, `idProntuario`, `tipoDocumento` = `'AVALIACAO' | 'EXAME' | 'LAUDO'`, `resumoCaso` opcional), salva o PDF em disco local e persiste a `Entity` `DocumentoProntuario`.

  * `GET /api/documentos-prontuario/{idDocumento}/download` — Faz o stream do arquivo PDF armazenado localmente (`Content-Type: application/pdf`) para visualização no navegador ou download.

  * `DELETE /api/documentos-prontuario/{idDocumento}` — Remove documento/arquivo quando necessário (apenas `DONO` ou `FISIOTERAPEUTA`).

* **Prontuário:**

  * `GET /api/pacientes/{idPaciente}/prontuario` | `PUT /api/prontuarios/{idProntuario}`

* **Evolução e Exercícios:**

  * `POST /api/sessoes/{idSessao}/evolucao` | `GET /api/evolucoes/{idEvolucao}`

  * `GET /api/exercicios?nome={opcional}&categoria={opcional}` | `POST /api/exercicios` | `PUT /api/exercicios/{id}` | `PATCH /api/exercicios/{id}/status`

  * `POST /api/evolucoes/{idEvolucao}/exercicios` | `GET /api/pacientes/{idPaciente}/exercicios`

* **Escalas Clínicas:**

  * `GET /api/escalas` | `POST /api/escalas` | `PUT /api/escalas/{id}` | `PATCH /api/escalas/{id}/status`

  * `GET /api/escalas-perguntas?idEscala={id}` | `POST /api/escalas-perguntas` | `PATCH /api/escalas-perguntas/{id}/status`

  * `POST /api/prontuarios/{idProntuario}/escalas` | `GET /api/prontuarios/{idProntuario}/escalas`

  * `POST /api/escalas-prontuario/{idEscalaProntuario}/respostas`

* **Dashboard:**

  * `GET /api/dashboard/resumo?idClinica={opcional}&periodo={SEMANA|MES|ANO}&dataInicio={opcional}&dataFim={opcional}`

## 6. Contratos de Dados (Como o Frontend Envia e Recebe Dados)

### 6.1. Login (`POST /api/auth/login`)

**Request (React** $\rightarrow$ **Spring):**

```
{
  "email": "alice.fisio@fisio4life.com.br",
  "senha": "********"
}

```

**Response (`200 OK` — Spring** $\rightarrow$ **React):**

```
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tipoUsuario": "FISIOTERAPEUTA",
  "idUsuario": 12,
  "nome": "Alice",
  "idFisioterapeuta": 4,
  "idPaciente": null
}

```

### 6.2. Busca por Nome, Seleção do `ID` e Atualização (`GET` $\rightarrow$ `PUT` / `PATCH`)

1. **Busca no React (`GET /api/pacientes?nome=Carlos`):**

```
[
  {
    "idPaciente": 27,
    "idUsuario": 41,
    "nome": "Carlos Lima",
    "cpf": "12345678901",
    "permiteAtendimentoGrupo": false,
    "statusUsuario": 1
  }
]

```

2. **Atualização via `PUT /api/pacientes/{idPaciente}` (usando o `idPaciente` selecionado na UI):**

```
{
  "permiteAtendimentoGrupo": true,
  "idFisioterapeutaResponsavel": 4
}

```

3. **Alteração de status via `PATCH /api/usuarios/{idUsuario}/status` (usando o `idUsuario` selecionado na UI):**

```
{
  "statusUsuario": 0
}

```

### 6.3. Consulta de Horários Disponíveis (`GET /api/agendamentos/disponibilidade`)

* **Exemplo:** `GET /api/agendamentos/disponibilidade?idClinica=1&idFisioterapeuta=4&dataInicio=2026-07-10&dataFim=2026-07-10&idPaciente=27`

* `idClinica`, `idFisioterapeuta`, `dataInicio` e `dataFim` são obrigatórios; `idPaciente` é opcional.

**Response (`200 OK` — Spring** $\rightarrow$ **React):**

```
[
  {
    "data": "2026-07-10",
    "horaInicio": "08:00:00",
    "disponivel": true,
    "emFerias": false,
    "substitutos": []
  },
  {
    "data": "2026-07-10",
    "horaInicio": "08:30:00",
    "disponivel": true,
    "emFerias": false,
    "substitutos": []
  }
]

```

### 6.4. Criação de Agendamento (`POST /api/agendamentos`)

* O agendamento **exige** um contrato já existente (`idServicoContratado`), do mesmo paciente, com `status_servico = EM_ANDAMENTO` e saldo de sessões. O backend não cria contrato automaticamente.

**Request (React** $\rightarrow$ **Spring):**

```
{
  "idClinica": 1,
  "idFisioterapeuta": 4,
  "idPaciente": 27,
  "idServicoContratado": 48,
  "dataAgendamento": "2026-07-10",
  "horaInicio": "10:00:00",
  "horaFim": "11:00:00",
  "statusAgendamento": "ATIVO",
  "observacao": "Primeira avaliação - dor lombar"
}

```

**Response (`201 Created` — Spring** $\rightarrow$ **React):**

```
{
  "idAgendamento": 105,
  "idClinica": 1,
  "idFisioterapeuta": 4,
  "idPaciente": 27,
  "idServicoContratado": 48,
  "dataAgendamento": "2026-07-10",
  "horaInicio": "10:00:00",
  "horaFim": "11:00:00",
  "statusAgendamento": "ATIVO",
  "observacao": "Primeira avaliação - dor lombar"
}

```

### 6.5. Salvar Avaliação Clínica em 3 Etapas como PDF (`POST /api/documentos-prontuario`)

Na Etapa 3 (**Resumo**), ao clicar em **"Salvar avaliação"**, o React compila os dados das Etapas 1, 2 e 3 em um arquivo PDF e envia via `multipart/form-data` para ser salvo localmente e registrado na `Entity` `DocumentoProntuario`:

**Request (`multipart/form-data` — React** $\rightarrow$ **Spring):**

* `file`: `Avaliacao_Carlos_Lima_2026-07-04.pdf` (`application/pdf`)

* `idProntuario`: `27`

* `tipoDocumento`: `"AVALIACAO"`

* `resumoCaso`: `"Carlos Lima, 26 anos, professor. Dor lombar após mal jeito nas costas durante mudança. Data da lesão: 04/07/2026. Pratica futebol 2x por semana."` *(opcional — atualiza `prontuario.observacao_inicial`)*

**Response (`201 Created` — Spring** $\rightarrow$ **React):**

```
{
  "idDocumento": 19,
  "idProntuario": 27,
  "nomeArquivo": "Avaliacao_Carlos_Lima_2026-07-04.pdf",
  "tipoDocumento": "AVALIACAO",
  "s3Key": "prontuarios/27/avaliacao_20260704_104500.pdf",
  "urlDocumento": "/api/documentos-prontuario/19/download",
  "dataUpload": "2026-07-04T10:45:00"
}

```

> **Nota de Evolução Futura (AWS S3):** No Spring Boot, a interface `StorageService` possui a implementação `LocalStorageService` (ativa localmente usando `app.storage.local-dir=uploads/documentos`). No deploy em produção na AWS, basta ativar `S3StorageService` via `@Profile("prod")` para gravar o mesmo PDF no bucket S3 sem alterar o frontend nem a `Entity` `DocumentoProntuario`.

### 6.6. Bloqueio de Agenda (`POST /api/bloqueio-agenda`)

**Request (React** $\rightarrow$ **Spring):**

```
{
  "idFisioterapeuta": 4,
  "idClinica": 1,
  "tipoBloqueio": "FERIAS",
  "diaInteiro": true,
  "dataInicio": "2026-08-01T00:00:00",
  "dataFim": "2026-08-15T23:59:59"
}

```

### 6.7. Dashboard Gerencial (`GET /api/dashboard/resumo`)

**Response (`200 OK` — Spring** $\rightarrow$ **React):**

```
{
  "filtroUnidade": "CONSOLIDADO",
  "periodo": "MES",
  "totalRecebido": 48500.00,
  "totalAtendimentosRealizados": 312,
  "novasAvaliacoesRealizadas": 42,
  "taxaRenovacaoPacotesPercentual": 64.5,
  "atendimentosPorFisioterapeuta": [
    {
      "idFisioterapeuta": 4,
      "nomeFisioterapeuta": "Alice",
      "totalAtendimentos": 118
    }
  ]
}

```

## 7. Roteiro de Implementação Incremental com IA

1. **Alinhamento de Entidades, Storage Local e JaCoCo:** Conferir as entidades JPA no backend contra o DDL da Seção 4 (incluindo `DocumentoProntuario`), garantir `@Enumerated(EnumType.STRING)` nos enums, configurar `StorageService` + `LocalStorageService` para PDFs em disco local e configurar o **JaCoCo** para exigir **no mínimo 50% de cobertura** nas classes `Service`.

2. **Padronização de Rotas e Segurança:** Unificar prefixos em `/api/...`, garantir que `PUT` e `PATCH` operem sempre por `ID` na URL, configurar JWT + Strategy por perfil e habilitar CORS para o React.

3. **Motor de Agenda e Contratos:** Implementar `/api/agendamentos/disponibilidade` (com suporte à 1ª sessão aberta para todos os fisioterapeutas, deslocamento de 1h entre unidades e bloqueios `FOLGA`/`FERIAS`/`COMPROMISSO`) e `ServicoContratadoService` para vínculo obrigatório no agendamento, acompanhando com testes unitários (`>= 50%` nos `Service`).

4. **Fluxo Clínico (Avaliação PDF, Sessão, Evolução, Exercícios e Escalas):** Conectar a tela de Avaliação em 3 etapas à geração de PDF + `POST /api/documentos-prontuario` (`tipoDocumento = "AVALIACAO"`), abertura/fechamento de sessão com controle de saldo e prontuário consolidado.

5. **Financeiro e Dashboard:** Conectar baixas de pagamento, KPIs filtrados por unidade (`Moema`, `Paraíso`, `Consolidado`) e janela temporal (`Semana`, `Mês`, `Ano`) com o frontend React e validar o relatório do JaCoCo.

## 8. Prompt Pronto para Análise do Repositório no OpenCode

Cole o bloco abaixo no **OpenCode** apontando para a pasta do projeto (e anexando este `contexto_fisio4life.md`):

```
Analise o repositório do Fisio4Life (backend Java/Spring Boot e frontend React) usando o `contexto_fisio4life.md` como referência e responda de forma objetiva e prática:

1. **Enums e Perfis (`TipoUsuarioEnum` e demais enums):** Quais valores existem hoje em `TipoUsuarioEnum` (ex.: `DONO` vs `DONO_CLINICA`, `PACIENTE`, `FISIOTERAPEUTA`, `ADMIN`, `COMUM`), em quais DTOs/Controllers/Security/SQL eles aparecem e há divergência que possa causar erro `400` ou `403`?
2. **Endpoints `PUT` e `PATCH` vs. Fluxo de Seleção por Nome no Frontend:**
   - Liste todos os `PUT` e `PATCH` existentes no backend e confirme se todos recebem `ID` na URL (e quais `GET` de busca/listagem por `nome` existem para o frontend selecionar o registro antes de pegar o `id`).
   - No frontend React, onde há buscas por nome/lista com seleção de item (como pacientes, serviços, clínicas ou usuários) e onde falta capturar/limpar o `id` selecionado antes de disparar `PUT`/`PATCH`?
3. **Avaliação Clínica em PDF + `DocumentoProntuario` + Storage Local:** O que já existe para `DocumentoProntuario` (Entity, Repository, Service, Controller e upload/download) e qual o plano mínimo de arquivos/alterações para salvar o PDF da Avaliação em 3 etapas em disco local sem quebrar o banco compartilhado?
4. **Cobertura de Testes Unitários com JaCoCo ($\ge 50\%$ nos `Service`):** O plugin JaCoCo já está configurado no `pom.xml` ou `build.gradle`? Qual é a cobertura atual das classes `*Service` e o que falta configurar/testar para garantir no mínimo 50% de cobertura na camada `Service`?

```
