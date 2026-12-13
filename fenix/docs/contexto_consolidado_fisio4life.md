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

* **Sessões e Pagamentos:** Registrar o desfecho da sessão em um único `POST` (one-shot) com `status_sessao` (`REALIZADA`, `FALTA` ou `CANCELADA`), cobrança (`gera_cobranca`) e baixa de pagamento (`pago = 1`).

### 2.3. Paciente (`PACIENTE`)

* **Autocadastro e Conta:** Realizar cadastro público (que cria automaticamente `endereco`, `usuario`, `paciente` e `prontuario`), login e edição de perfil.

* **Agendamento:**

  * **Primeira sessão (sem fisioterapeuta responsável definido):** Pode consultar horários disponíveis de **todos os fisioterapeutas** filtrando por clínica e data, escolhendo livremente o profissional desejado. A disponibilidade é consultada **sem** `idFisioterapeuta`, e cada horário retorna a lista de `profissionais` disponíveis naquele momento.

  * **Sessões seguintes:** Visualiza prioritariamente a agenda do seu fisioterapeuta responsável (consulta com `idFisioterapeuta`). Se o profissional titular estiver com bloqueio de `FERIAS`/`FOLGA` ativo no período, o front consulta `GET /api/bloqueio-agenda/fisioterapeuta/{id}?dataInicio=&dataFim=` para avisar o paciente e, opcionalmente, consulta a disponibilidade **sem** `idFisioterapeuta` para oferecer outro profissional da mesma unidade. O `fisioterapeuta_responsavel` do paciente **não é alterado automaticamente**: o substituto fica registrado apenas no `agendamento` da sessão.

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

* **Cancelamento antes da sessão (sem registro de sessão):** Atualiza apenas `agendamento` (`status_agendamento = 0`) via `DELETE /api/agendamentos/{id}`, **sem criar registro em `sessao`**.

  * Antecedência $\ge 3$ horas: cancelamento sem pendência de cobrança.

  * Antecedência $< 3$ horas: o encaminhamento pode ser registrado como `sessao` do tipo `CANCELADA`, que gera cobrança por padrão.

* **Registro da sessão (one-shot, no fechamento do atendimento):** Toda sessão nasce de um `POST /api/sessoes` sobre um `agendamento` existente. `data_sessao` e `fk_servico_contratado` são **derivados do agendamento** (o payload não os define) e o `status_sessao` (`REALIZADA`, `FALTA` ou `CANCELADA`) pode ser registrado em qualquer momento — não há janela temporal.

  * `REALIZADA`: exige `tipoSessao` e `descricao` e **sempre** gera cobrança (`gera_cobranca = 1`).

  * `FALTA`: `tipoSessao` padrão `TRATAMENTO`, `descricao` padrão `"Paciente não compareceu"` e `gera_cobranca = 1` por padrão (o fisioterapeuta pode isentar enviando `geraCobranca: false`).

  * `CANCELADA`: `tipoSessao` padrão `TRATAMENTO`, `descricao` padrão `"Cancelada com Xh de antecedência"` e `gera_cobranca` calculado pela antecedência — `0` quando $\ge 3$ horas e `1` quando $< 3$ horas (sobrescrevível no payload).

  * `pago = 1` só é aceito quando `gera_cobranca = 1`. O saldo do contrato é consumido sempre que `gera_cobranca = 1`; `DELETE /api/sessoes/{id}` devolve a sessão ao saldo.

  * `FALTA`/`CANCELADA` podem ser registradas mesmo com `agendamento.status_agendamento = 0` (é assim que o cancelamento tardio vira cobrança). `REALIZADA` não é aceita para agendamento cancelado.

### 3.4. Motor de Agenda, Deslocamento e Bloqueios

* **Duração e Slots:** Sessões têm duração fixa de **60 minutos**, ofertadas em intervalos de **30 minutos** (`08:00`, `08:30`, `09:00`, ...). Só são exibidos horários com **60 minutos contínuos livres** e **integralmente contidos** em uma janela de `agenda_fisioterapeuta`. Não existe corte global de horário: a API devolve apenas horários **futuros** (`data + hora_inicio > agora`), e um slot que cruzaria a meia-noite nunca é gerado.

* **Disponibilidade agrupada:** `GET /api/agendamentos/disponibilidade` recebe um intervalo de datas e devolve uma lista agrupada por dia (`data` + `horarios`), cada horário com a lista de `profissionais` nele disponíveis. Dias sem nenhum horário válido não aparecem; horários bloqueados, lotados, fora da grade ou passados simplesmente não são retornados. `idFisioterapeuta` é opcional (omitido = todos os profissionais com grade na clínica). O intervalo máximo consultado é de **42 dias**.

* **Deslocamento entre Unidades:** Se o fisioterapeuta tiver atendimento em uma clínica (ex.: Moema) e outro agendamento no mesmo dia em **outra clínica** (ex.: Paraíso), o sistema exige um intervalo mínimo de **60 minutos (1 hora)** entre o fim de um e o início do outro. Na mesma clínica, não há janela de deslocamento.

* **Prioridade de Regras:** A regra `SUBSTITUIR` para uma data específica **substitui integralmente** a grade semanal (`SEMANAL`) daquele dia; nos demais dias vale a grade semanal.

* **Bloqueios:**

  * Tipos válidos: `COMPROMISSO`, `FOLGA` e `FERIAS` (não existe `ALMOCO`).

  * `FOLGA` e `FERIAS`: o backend força `dia_inteiro = 1` (`00:00:00` às `23:59:59`), independentemente do payload.

  * `COMPROMISSO`: `dia_inteiro = 0` por padrão e, nesse caso, exige `data_inicio < data_fim`; pode ser marcado como dia inteiro opcionalmente.

  * `FERIAS` sempre tem `fk_clinica = NULL` (férias valem para todas as unidades).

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

* `POST /api/usuarios` — Cadastra um usuário base (sem o perfil de paciente/fisioterapeuta).

* `GET /api/usuarios` | `GET /api/usuarios/{id}` | `PUT /api/usuarios/{id}` | `DELETE /api/usuarios/{id}`

* `GET /api/clinicas` | `GET /api/clinicas/{id}` | `POST /api/clinicas` | `PUT /api/clinicas/{id}`

* `GET /api/fisioterapeutas?nome={opcional}&idClinica={opcional}` | `GET /api/fisioterapeutas/{id}` | `POST /api/fisioterapeutas` | `PUT /api/fisioterapeutas/{id}` | `DELETE /api/fisioterapeutas/{id}`

  * `GET /api/fisioterapeutas?idClinica=1` retorna apenas profissionais com grade (`agenda_fisioterapeuta`) naquela unidade; sem `idClinica`, retorna todos. `nome` filtra por nome do usuário.

* `GET /api/pacientes` | `GET /api/pacientes/{id}` | `POST /api/pacientes` | `PUT /api/pacientes/{id}` | `DELETE /api/pacientes/{id}` | `PATCH /api/pacientes/{id}/responsavel`

  * O autocadastro do paciente no frontend deve usar `POST /api/pacientes` (payload com `usuario`, `cpf` e `permiteAtendimentoGrupo`), que cria `endereco`, `usuario`, `paciente` e `prontuario`.

  * `PATCH /api/pacientes/{id}/responsavel` recebe `{ "idFisioterapeutaResponsavel": 4 }` (ou `null` para desvincular) e **não** reprocessa o usuário/senha do paciente. O fisioterapeuta informado precisa existir e estar com `status_usuario = ATIVO`.

### 5.2. Disponibilidade, Bloqueios e Agendamentos

* `GET /api/agenda-fisioterapeuta` | `GET /api/agenda-fisioterapeuta/{id}` | `POST /api/agenda-fisioterapeuta` | `PUT /api/agenda-fisioterapeuta/{id}` | `DELETE /api/agenda-fisioterapeuta/{id}` — Grade `SEMANAL` ou substituição por data (`SUBSTITUIR`).

* `GET /api/bloqueio-agenda` | `GET /api/bloqueio-agenda/{id}` | `GET /api/bloqueio-agenda/fisioterapeuta/{idFisioterapeuta}?dataInicio={opcional}&dataFim={opcional}` | `POST /api/bloqueio-agenda` | `PUT /api/bloqueio-agenda/{id}` | `DELETE /api/bloqueio-agenda/{id}`

* `GET /api/agendamentos/disponibilidade?idClinica={id}&dataInicio={yyyy-MM-dd}&dataFim={yyyy-MM-dd}&idFisioterapeuta={opcional}&idPaciente={opcional}` — Retorna a disponibilidade **agrupada por dia** (dias sem horário válido não aparecem; cada horário traz os `profissionais` disponíveis), aplicando grade, deslocamento de 1h, bloqueios, capacidade e descartando horários passados. Período máximo de 42 dias.

* `GET /api/agendamentos?idClinica={opcional}&idFisioterapeuta={opcional}&idPaciente={opcional}&dataInicio={opcional}&dataFim={opcional}` — Lista agendamentos ordenados por data/hora. Todos os filtros são opcionais e combináveis:
  * Paciente: `?idPaciente=27` (da sessão) ou `?idPaciente=27&dataInicio=2026-07-01&dataFim=2026-07-31`.
  * Fisioterapeuta: `?idFisioterapeuta=4&dataInicio=2026-07-10&dataFim=2026-07-10` (agenda do dia).
  * Dono: `?idClinica=1&dataInicio=2026-07-10&dataFim=2026-07-10` e, se quiser, `&idFisioterapeuta=4`.
  * A resposta inclui `nomeClinica`, `nomeFisioterapeuta` e `nomePaciente` para renderização direta.

* `GET /api/agendamentos/{id}`

* `POST /api/agendamentos` — Cria agendamento consumindo um `ServicoContratado` existente (obrigatório). Valida que o horário é futuro.

* `PUT /api/agendamentos/{id}` — Reagenda/edita horário, clínica, fisioterapeuta ou observação. A validação de horário futuro só é aplicada quando `dataAgendamento` ou `horaInicio` mudam, permitindo editar observação de atendimentos passados.

* `DELETE /api/agendamentos/{id}` — Cancela antes da sessão (`status_agendamento = 0`).

### 5.3. Serviços, Pacotes Contratados, Sessões e Pagamentos

* `GET /api/servicos` | `GET /api/servicos/{id}` | `POST /api/servicos` | `PUT /api/servicos/{id}` | `DELETE /api/servicos/{id}`

* `GET /api/servicos-contratados?pacienteId={id}` | `GET /api/servicos-contratados/{id}` | `POST /api/servicos-contratados` | `PATCH /api/servicos-contratados/{id}`

* `GET /api/sessoes` | `GET /api/sessoes/{id}`

* `POST /api/sessoes` — Registra o desfecho do agendamento (one-shot). Só `idAgendamento` e `statusSessao` são obrigatórios: `dataSessao` e `idServicoContratado` são derivados do agendamento e os campos de falta/cancelamento recebem default no backend.

* `PUT /api/sessoes/{id}` | `DELETE /api/sessoes/{id}` — Atualiza o desfecho (`REALIZADA`, `FALTA`, `CANCELADA`), `geraCobranca` e `pago`; a exclusão devolve a sessão ao saldo do contrato quando `gera_cobranca = 1`.

* `GET /api/pagamentos` | `GET /api/pagamentos/{id}` | `GET /api/pagamentos/paciente/{idPaciente}` | `GET /api/pagamentos/servico/{idServico}` | `POST /api/pagamentos` | `PUT /api/pagamentos/{id}` | `DELETE /api/pagamentos/{id}`

### 5.4. Documentos e Avaliação em PDF (`DocumentoProntuario`), Evolução, Exercícios, Escalas e Dashboard

> **Rotas de status:** as rotas `PATCH .../status` citadas nesta subseção ainda não existem no backend atual (o CRUD disponível é `POST`/`GET`/`PUT`/`DELETE`). Trate-as como planejadas até que sejam implementadas.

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

### 6.1. Login (`POST /auth/login/{tipo}`)

* `tipo` na URL é o perfil que está logando: `PACIENTE`, `FISIOTERAPEUTA` ou `DONO_CLINICA` (o backend resolve por `LoginStrategy`).
* Observação: a rota de login **não** usa o prefixo `/api`.

**Request (React** $\rightarrow$ **Spring):**

```
{
  "email": "alice.fisio@fisio4life.com.br",
  "senha": "********"
}

```

**Response (`200 OK` — Spring** $\rightarrow$ **React), exemplo de paciente:**

```
{
  "idUsuario": 41,
  "idEndereco": 12,
  "nome": "Carlos Lima",
  "dataNascimento": "1999-03-14",
  "email": "carlos@email.com",
  "celular": "11999998888",
  "telefone": null,
  "tipoUsuario": "PACIENTE",
  "dataCadastro": "2026-02-01T10:00:00",
  "statusUsuario": "ATIVO",
  "tokenJwt": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "idPaciente": 27,
  "cpf": "12345678901",
  "permiteAtendimentoGrupo": false
}

```

* **Fisioterapeuta:** a resposta acrescenta `idFisioterapeuta`, `crefito`, `especialidade` e `cnpj`.
* **Dono:** a resposta é o payload base (sem `idPaciente`/`idFisioterapeuta`).
* O React deve guardar `tokenJwt`, `tipoUsuario`, `idUsuario` e, quando existir, `idPaciente`/`idFisioterapeuta` na sessão. Esses IDs evitam consultas extras nas telas de agenda.

### 6.2. Seleção por Nome e Atualização de Paciente (`GET` $\rightarrow$ `PUT` / `PATCH`)

1. **Listar pacientes no React (`GET /api/pacientes`):** o endpoint retorna todos os pacientes e o front filtra localmente por `usuario.nome`/`cpf` (ainda não há filtro por nome no backend).

```
[
  {
    "idPaciente": 27,
    "usuario": {
      "idUsuario": 41,
      "nome": "Carlos Lima",
      "email": "carlos@email.com",
      "celular": "11999998888",
      "tipoUsuario": "PACIENTE",
      "statusUsuario": "ATIVO"
    },
    "cpf": "12345678901",
    "idFisioterapeutaResponsavel": 4,
    "nomeFisioterapeutaResponsavel": "Alice",
    "permiteAtendimentoGrupo": false
  }
]

```

2. **Atualização via `PUT /api/pacientes/{idPaciente}` (usando o `idPaciente` selecionado na UI):** envia o paciente completo, incluindo `usuario` e `cpf`.

```
{
  "cpf": "12345678901",
  "permiteAtendimentoGrupo": true,
  "usuario": {
    "nome": "Carlos Lima",
    "dataNascimento": "1999-03-14",
    "email": "carlos@email.com",
    "celular": "11999998888",
    "senha": "********",
    "tipoUsuario": "PACIENTE",
    "statusUsuario": "ATIVO",
    "endereco": {
      "logradouro": "Rua das Flores",
      "numero": "100",
      "bairro": "Moema",
      "cidade": "São Paulo",
      "estado": "SP",
      "cep": "04000000"
    }
  }
}

```

3. **Troca/remoção do fisioterapeuta responsável via `PATCH /api/pacientes/{idPaciente}/responsavel`:**

```
{
  "idFisioterapeutaResponsavel": 4
}

```

* Enviar `{ "idFisioterapeutaResponsavel": null }` desvincula o responsável. A rota é `PATCH` (e não `PUT`) porque o `PUT` de paciente reaproveita o fluxo de usuário e re-hasharia a senha.

4. **Alteração de status (`ATIVO`/`INATIVO`):** não existe rota dedicada `PATCH /api/usuarios/{id}/status` no backend atual. O status é alterado pelo `PUT /api/usuarios/{idUsuario}` com o payload completo do usuário (incluindo `endereco`, `senha` e `statusUsuario`). Se a tela exigir apenas o toggle de status, planejar uma rota `PATCH` específica antes de integrar.

### 6.3. Consulta de Horários Disponíveis (`GET /api/agendamentos/disponibilidade`)

* **Exemplo (fisioterapeuta definido):** `GET /api/agendamentos/disponibilidade?idClinica=1&idFisioterapeuta=4&dataInicio=2026-07-10&dataFim=2026-07-12&idPaciente=27`

* **Exemplo (qualquer profissional):** `GET /api/agendamentos/disponibilidade?idClinica=1&dataInicio=2026-07-10&dataFim=2026-07-12`

* `idClinica`, `dataInicio` e `dataFim` são obrigatórios; `idFisioterapeuta` e `idPaciente` são opcionais. O período máximo é de 42 dias e a resposta vem ordenada por data e horário.

**Response (`200 OK` — Spring** $\rightarrow$ **React):**

```
[
  {
    "data": "2026-07-10",
    "horarios": [
      {
        "horaInicio": "08:00:00",
        "profissionais": [
          { "idFisioterapeuta": 4, "nome": "Alice" },
          { "idFisioterapeuta": 7, "nome": "Bruno" }
        ]
      },
      {
        "horaInicio": "08:30:00",
        "profissionais": [
          { "idFisioterapeuta": 4, "nome": "Alice" }
        ]
      }
    ]
  },
  {
    "data": "2026-07-12",
    "horarios": [
      {
        "horaInicio": "14:00:00",
        "profissionais": [
          { "idFisioterapeuta": 7, "nome": "Bruno" }
        ]
      }
    ]
  }
]

```

> **Como ler a resposta:** dias sem horário válido não aparecem e horários passados, bloqueados, lotados ou fora da grade são omitidos. O front deve renderizar apenas o que veio na resposta — não existe mais `disponivel`, `emFerias` nem `substitutos`. Para avisar férias do titular, usar `GET /api/bloqueio-agenda/fisioterapeuta/{id}?dataInicio=&dataFim=` e a disponibilidade sem `idFisioterapeuta` para listar substitutos.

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
  "nomeClinica": "Moema",
  "idFisioterapeuta": 4,
  "nomeFisioterapeuta": "Alice",
  "idPaciente": 27,
  "nomePaciente": "Carlos Lima",
  "idServicoContratado": 48,
  "dataAgendamento": "2026-07-10",
  "horaInicio": "10:00:00",
  "horaFim": "11:00:00",
  "statusAgendamento": "ATIVO",
  "observacao": "Primeira avaliação - dor lombar"
}

```

* **Regras de validação do `POST`:** `horaFim` deve ser exatamente `horaInicio + 60 min`; `horaInicio` deve terminar em `:00` ou `:30`; o horário deve ser futuro; o contrato deve estar `EM_ANDAMENTO` e com saldo; a clínica/fisioterapeuta precisam ter grade e capacidade livres. Erros: `400` (payload/regra de horário), `404` (referência inexistente), `409` (horário indisponível, contrato sem saldo ou não em andamento).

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

* **Tipos válidos:** `COMPROMISSO`, `FOLGA` e `FERIAS`. `FOLGA`/`FERIAS` são sempre normalizados para `diaInteiro = true` (`00:00:00`–`23:59:59`) e `FERIAS` ignora `idClinica`.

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

## 7. Guia de Integração do Frontend (Agenda, Bloqueios e Agendamentos)

> Esta seção é o roteiro de chamadas para ligar as telas React ao backend. A ordem indicada em cada fluxo é a ordem das requisições; chamadas marcadas como "paralelas" podem ser disparadas juntas.

### 7.1. Bootstrap da sessão e dados de referência

**Ordem recomendada:**

1. **Login** — `POST /auth/login/{tipo}` com `{ "email", "senha" }` (`tipo` = `PACIENTE`, `FISIOTERAPEUTA` ou `DONO_CLINICA`).
2. **Guardar a sessão** — `tokenJwt`, `tipoUsuario`, `idUsuario` e, quando vierem, `idPaciente` ou `idFisioterapeuta`.
3. **Carregar clínicas** — `GET /api/clinicas` (paralelo com o item 4).
4. **Carregar fisioterapeutas** — `GET /api/fisioterapeutas` (paralelo com o item 3). Para reduzir a lista por unidade, usar `GET /api/fisioterapeutas?idClinica=1`; a busca por nome usa `GET /api/fisioterapeutas?nome=Alice`.
5. **Dono/Fisioterapeuta:** carregar pacientes `GET /api/pacientes` e montar um mapa `idPaciente → nome` para as listagens e formulários.
6. **Paciente:** não precisa listar pacientes; usa `idPaciente` retornado no login.

**Regras de sessão:**

* Todas as chamadas abaixo (exceto o login) devem enviar `Authorization: Bearer <tokenJwt>` e `Content-Type: application/json`.
* O backend atual está com `SecurityConfig` em `permitAll()`; a restrição por perfil ainda **não** é imposta no servidor. O front deve esconder ações por perfil e nunca confiar apenas na URL.
* Enums são enviados/recebidos pelo **nome**: `ATIVO`/`INATIVO` (agendamento), `SEMANAL`/`SUBSTITUIR` (grade), `COMPROMISSO`/`FOLGA`/`FERIAS` (bloqueio), `REALIZADA`/`FALTA`/`CANCELADA` (sessão), `AVALIACAO`/`TRATAMENTO`/`RECOVERY` (tipo de sessão).
* Horários (`LocalTime`) trafegam como `"08:00:00"` e datas (`LocalDate`) como `"2026-07-10"`. Datas/horas de bloqueio (`LocalDateTime`) usam `"2026-07-10T08:00:00"`.

### 7.2. `AgendaFisioterapeuta` — cadastro e edição da disponibilidade

**Quem usa:** fisioterapeuta (a própria grade) e dono (grade de qualquer profissional da clínica).

**Ordem recomendada:**

1. Selecionar clínica e fisioterapeuta (dados do bootstrap). Na tela de **cadastro** da primeira grade, liste os fisioterapeutas **sem** `idClinica` (o filtro por clínica só retorna quem já tem grade naquela unidade); a clínica é escolhida no formulário.
2. **Listar as regras existentes:** `GET /api/agenda-fisioterapeuta`.
3. **Filtrar no front** por `idFisioterapeuta` e `idClinica` (o endpoint ainda não aceita filtros de servidor).
4. **Criar** uma regra com `POST /api/agenda-fisioterapeuta`.
5. **Editar** com `PUT /api/agenda-fisioterapeuta/{id}` (payload completo).
6. **Excluir** com `DELETE /api/agenda-fisioterapeuta/{id}`.
7. Após criar/editar/excluir, recarregar a lista (item 2) e, se quiser pré-visualizar, chamar a disponibilidade (Seção 7.4).

**Grade semanal (`SEMANAL`):**

```
POST /api/agenda-fisioterapeuta
{
  "idFisioterapeuta": 4,
  "idClinica": 1,
  "tipoRegra": "SEMANAL",
  "diaSemana": 2,
  "dataAgenda": null,
  "horaInicio": "08:00:00",
  "horaFim": "12:00:00"
}

```

* `diaSemana` segue **1 = Domingo, 2 = Segunda, ..., 7 = Sábado**.
* `dataAgenda` deve ser `null` em `SEMANAL`.
* `horaInicio` e `horaFim` devem terminar em `:00` ou `:30` e `horaInicio < horaFim`.

**Substituição de um dia específico (`SUBSTITUIR`):**

```
POST /api/agenda-fisioterapeuta
{
  "idFisioterapeuta": 4,
  "idClinica": 1,
  "tipoRegra": "SUBSTITUIR",
  "diaSemana": null,
  "dataAgenda": "2026-07-15",
  "horaInicio": "14:00:00",
  "horaFim": "18:00:00"
}

```

* `dataAgenda` deve ser **hoje ou futura** e `diaSemana` deve ser `null`.
* Quando existe pelo menos uma regra `SUBSTITUIR` para a data, ela **substitui integralmente** a grade `SEMANAL` daquele dia.

**Resposta (POST/PUT):**

```
{
  "idAgendaFisioterapeuta": 31,
  "idFisioterapeuta": 4,
  "idClinica": 1,
  "diaSemana": 2,
  "tipoRegra": "SEMANAL",
  "dataAgenda": null,
  "horaInicio": "08:00:00",
  "horaFim": "12:00:00",
  "alertasAgendamento": [
    {
      "idAgendamento": 105,
      "data": "2026-07-13",
      "horaInicio": "11:30:00",
      "horaFim": "12:30:00",
      "nomePaciente": "Carlos Lima"
    }
  ]
}

```

* `alertasAgendamento` lista agendamentos futuros que ficaram **fora** da nova janela. O backend **não cancela** nada: o front deve exibir um aviso e oferecer reagendamento (Seção 7.5).
* Erros: `400` (regra inconsistente/horário inválido), `404` (fisioterapeuta/clínica/regra inexistente), `409` (sobreposição na mesma clínica ou menos de 60 min entre clínicas diferentes).

### 7.3. `BloqueioAgenda` — férias, folga e compromisso

**Quem usa:** fisioterapeuta (próprios bloqueios) e dono (qualquer profissional).

**Ordem recomendada:**

1. **Listar por profissional e período:** `GET /api/bloqueio-agenda/fisioterapeuta/{idFisioterapeuta}?dataInicio=2026-07-01&dataFim=2026-07-31` (os dois parâmetros de data são opcionais).
2. **Criar:** `POST /api/bloqueio-agenda`.
3. **Editar:** `PUT /api/bloqueio-agenda/{id}` (payload completo).
4. **Excluir:** `DELETE /api/bloqueio-agenda/{id}`.
5. Recarregar a lista (item 1) e a disponibilidade (Seção 7.4).

**Férias (`FERIAS`) — dia inteiro, todas as unidades:**

```
POST /api/bloqueio-agenda
{
  "idFisioterapeuta": 4,
  "idClinica": null,
  "tipoBloqueio": "FERIAS",
  "diaInteiro": true,
  "dataInicio": "2026-08-01T00:00:00",
  "dataFim": "2026-08-15T23:59:59"
}

```

**Folga (`FOLGA`) — dia inteiro:**

```
POST /api/bloqueio-agenda
{
  "idFisioterapeuta": 4,
  "idClinica": 1,
  "tipoBloqueio": "FOLGA",
  "diaInteiro": true,
  "dataInicio": "2026-07-20T00:00:00",
  "dataFim": "2026-07-20T23:59:59"
}

```

**Compromisso parcial (`COMPROMISSO`) — exige início < fim:**

```
POST /api/bloqueio-agenda
{
  "idFisioterapeuta": 4,
  "idClinica": 1,
  "tipoBloqueio": "COMPROMISSO",
  "diaInteiro": false,
  "dataInicio": "2026-07-18T14:00:00",
  "dataFim": "2026-07-18T16:00:00"
}

```

**Regras aplicadas pelo backend:**

* `FOLGA` e `FERIAS` são **sempre** normalizados para `diaInteiro = true` (`00:00:00`–`23:59:59`), mesmo que o front envie `false`.
* `FERIAS` ignora `idClinica` e grava `fk_clinica = NULL` (vale para todas as unidades).
* `FOLGA`/`COMPROMISSO` com `idClinica` definido valem só para aquela unidade; com `idClinica: null`, valem para todas.
* `COMPROMISSO` com `diaInteiro = false` exige `dataInicio < dataFim`.
* A resposta (`POST`/`PUT`) traz `alertasAgendamento` com os agendamentos futuros impactados; mostre o aviso e permita reagendar (não há cancelamento automático).
* Erros: `400` (datas/tipo inválidos), `404` (fisioterapeuta/clínica/bloqueio inexistente), `409` (bloqueio sobreposto no mesmo escopo).

**Fluxo de férias do titular (sem trocar o responsável):**

1. Ao abrir a agenda de um paciente com fisioterapeuta responsável, consultar `GET /api/bloqueio-agenda/fisioterapeuta/{idTitular}?dataInicio={inicio}&dataFim={fim}`.
2. Se houver `FERIAS` no período, exibir o aviso ao paciente.
3. Consultar a disponibilidade **sem** `idFisioterapeuta` (`GET /api/agendamentos/disponibilidade?idClinica=...`) para listar os profissionais substitutos em cada horário.
4. Ao confirmar com um substituto, o `POST /api/agendamentos` usa o `idFisioterapeuta` do substituto; `paciente.fk_fisioterapeuta_responsavel` **não** é alterado.
5. Só trocar o titular se o paciente/dono pedir explicitamente, via `PATCH /api/pacientes/{id}/responsavel`.

### 7.4. Disponibilidade — visão do paciente e seleção de horário

**Ordem recomendada:**

1. Definir a clínica (`idClinica` do bootstrap).
2. **Paciente:** obter os contratos com saldo: `GET /api/servicos-contratados?pacienteId={idPaciente}` e manter os que estão `EM_ANDAMENTO` com `sessoesUtilizadas < sessoesContratadas`.
3. **Escolher o profissional:**
   * Paciente com fisioterapeuta responsável: chamar com `idFisioterapeuta={idTitular}`.
   * Primeira sessão ou troca de profissional: chamar **sem** `idFisioterapeuta` para receber todos os profissionais disponíveis por horário.
4. **Consultar a disponibilidade agrupada:**

```
GET /api/agendamentos/disponibilidade?idClinica=1&dataInicio=2026-07-10&dataFim=2026-07-24&idPaciente=27

```

```
GET /api/agendamentos/disponibilidade?idClinica=1&idFisioterapeuta=4&dataInicio=2026-07-10&dataFim=2026-07-24&idPaciente=27

```

* `idClinica`, `dataInicio` e `dataFim` são obrigatórios; `idFisioterapeuta` e `idPaciente` são opcionais.
* O período máximo é de **42 dias**; a resposta vem ordenada por data/hora.
* A resposta é uma lista de dias; **dias sem horário válido não aparecem**. O front não deve gerar horários localmente.

5. Renderizar `data` → `horarios[]` → `horaInicio` + `profissionais[]` (id + nome).
6. Ao selecionar um horário, calcular `horaFim = horaInicio + 60 min` e criar o agendamento (Seção 7.5).
7. Se o `POST` retornar `409`, recarregar a disponibilidade e pedir nova escolha.

**Resposta (`200 OK`) — igual à Seção 6.3. Quando não há nenhum horário, o backend responde `204 No Content`; trate como "sem disponibilidade".**

### 7.5. `Agendamento` — criação, remarcação e cancelamento

**Quem usa:** paciente (próprios agendamentos), fisioterapeuta e dono (agendam para pacientes).

**Criação — ordem recomendada:**

1. Selecionar paciente (`idPaciente` da sessão ou da lista).
2. Selecionar contrato: `GET /api/servicos-contratados?pacienteId={idPaciente}` (obrigatório ter `statusServico = EM_ANDAMENTO` e saldo).
3. Consultar disponibilidade (Seção 7.4) e escolher `data`, `horaInicio` e `idFisioterapeuta`.
4. Enviar `POST /api/agendamentos`.
5. Em sucesso (`201`), atualizar a lista de agendamentos do perfil (Seção 7.6).
6. Em `409`, voltar ao passo 3.

```
POST /api/agendamentos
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

**Remarcação/edição:**

* `PUT /api/agendamentos/{id}` recebe o **payload completo** (mesmos campos do POST).
* O backend só exige horário futuro quando `dataAgendamento` ou `horaInicio` mudam; assim é possível editar `observacao` de atendimentos passados.
* Para remarcar, consulte a disponibilidade novamente e envie a nova data/hora; em `409`, escolha outro slot.

**Cancelamento:**

* `DELETE /api/agendamentos/{id}` marca `statusAgendamento = INATIVO` (não apaga o registro).
* O front deve atualizar a lista local ou recarregar a listagem.
* O cancelamento **não** cria sessão. Para cobrar cancelamento tardio, registre depois uma sessão `CANCELADA` (Seção 7.7).

### 7.6. Listagem de agendamentos por perfil (com filtros)

**Endpoint único:** `GET /api/agendamentos` com filtros opcionais e combináveis. A resposta é ordenada por data/hora e traz `nomeClinica`, `nomeFisioterapeuta` e `nomePaciente`.

**Paciente — "Meus agendamentos":**

```
GET /api/agendamentos?idPaciente=27
GET /api/agendamentos?idPaciente=27&dataInicio=2026-07-01&dataFim=2026-07-31
```

**Fisioterapeuta — agenda do dia/todos:**

```
GET /api/agendamentos?idFisioterapeuta=4&dataInicio=2026-07-10&dataFim=2026-07-10
GET /api/agendamentos?idFisioterapeuta=4&idClinica=1&dataInicio=2026-07-01&dataFim=2026-07-31
```

**Dono — todos os agendamentos com filtros de clínica/dia/profissional:**

```
GET /api/agendamentos?idClinica=1&dataInicio=2026-07-10&dataFim=2026-07-10
GET /api/agendamentos?idClinica=1&idFisioterapeuta=4&dataInicio=2026-07-10&dataFim=2026-07-10
GET /api/agendamentos?dataInicio=2026-07-10&dataFim=2026-07-10
```

* Para "um dia específico", envie `dataInicio = dataFim = yyyy-MM-dd`.
* Sem nenhum filtro, retorna todos (útil apenas para o dono).
* Se não houver resultados, o backend responde `204 No Content` (e não `[]`).
* Se `dataFim < dataInicio`, o backend responde `400`.

**Resposta (`200 OK`):**

```
[
  {
    "idAgendamento": 105,
    "idClinica": 1,
    "nomeClinica": "Moema",
    "idFisioterapeuta": 4,
    "nomeFisioterapeuta": "Alice",
    "idPaciente": 27,
    "nomePaciente": "Carlos Lima",
    "idServicoContratado": 48,
    "dataAgendamento": "2026-07-10",
    "horaInicio": "10:00:00",
    "horaFim": "11:00:00",
    "statusAgendamento": "ATIVO",
    "observacao": "Primeira avaliação - dor lombar"
  }
]

```

**Sugestão de UI:**

* Exibir apenas `ATIVO` por padrão; oferecer um filtro "mostrar cancelados" para ver `INATIVO`.
* Agrupar por dia e ordenar por `horaInicio` (o backend já envia ordenado).
* Para detalhes, `GET /api/agendamentos/{id}`.

### 7.7. Fechamento da sessão pelo fisioterapeuta

**Ordem recomendada:**

1. Abrir a agenda do dia (Seção 7.6) e localizar o `idAgendamento`.
2. No fim do atendimento, enviar **um único** `POST /api/sessoes` com o desfecho.
3. Atualizar a lista/indicadores; se necessário, consultar `GET /api/sessoes` ou `GET /api/sessoes/{id}`.

**Sessão realizada:**

```
POST /api/sessoes
{
  "idAgendamento": 105,
  "statusSessao": "REALIZADA",
  "tipoSessao": "TRATAMENTO",
  "descricao": "Sessão de fisioterapia motora, boa evolução.",
  "geraCobranca": true,
  "pago": false
}

```

**Falta (defaults do backend):**

```
POST /api/sessoes
{
  "idAgendamento": 105,
  "statusSessao": "FALTA"
}

```

**Cancelamento tardio (gera cobrança se faltar menos de 3h):**

```
POST /api/sessoes
{
  "idAgendamento": 105,
  "statusSessao": "CANCELADA",
  "geraCobranca": true
}

```

**Regras que o front precisa refletir:**

* `dataSessao` e `idServicoContratado` são **derivados do agendamento**; não envie esses campos.
* `REALIZADA` exige `tipoSessao` e `descricao`, e **sempre** gera cobrança (`geraCobranca = true`).
* `FALTA` usa `tipoSessao = TRATAMENTO`, `descricao = "Paciente não compareceu"` e `geraCobranca = true` por padrão; o fisioterapeuta pode isentar com `"geraCobranca": false`.
* `CANCELADA` usa `tipoSessao = TRATAMENTO`, `descricao = "Cancelada com Xh de antecedência"` e calcula `geraCobranca` pela antecedência (0 se ≥ 3h, 1 se < 3h), permitindo sobrescrever.
* `pago = true` só é aceito com `geraCobranca = true`.
* `FALTA`/`CANCELADA` são aceitas mesmo com `agendamento.statusAgendamento = INATIVO`; `REALIZADA` não.
* `DELETE /api/sessoes/{id}` remove a sessão e devolve a sessão ao saldo do contrato quando havia cobrança.

### 7.8. Checklist resumido por tela

| Tela / ação | Ordem de chamadas |
| --- | --- |
| Login | `POST /auth/login/{tipo}` → guardar sessão |
| Home do paciente | `GET /api/agendamentos?idPaciente=` → `GET /api/servicos-contratados?pacienteId=` |
| Agendar (paciente) | `GET /api/servicos-contratados?pacienteId=` → `GET /api/agendamentos/disponibilidade` → `POST /api/agendamentos` |
| Meus agendamentos (paciente) | `GET /api/agendamentos?idPaciente=&dataInicio=&dataFim=` |
| Agenda do fisioterapeuta | `GET /api/agenda-fisioterapeuta` → filtrar por `idFisioterapeuta` → `GET /api/agendamentos?idFisioterapeuta=&dataInicio=&dataFim=` |
| Cadastrar disponibilidade | `GET /api/agenda-fisioterapeuta` → `POST /api/agenda-fisioterapeuta` (ou `PUT`) → ler `alertasAgendamento` → recarregar |
| Bloquear agenda | `GET /api/bloqueio-agenda/fisioterapeuta/{id}?dataInicio=&dataFim=` → `POST /api/bloqueio-agenda` → ler `alertasAgendamento` → recarregar |
| Férias do titular | `GET /api/bloqueio-agenda/fisioterapeuta/{id}?dataInicio=&dataFim=` → aviso → `GET /api/agendamentos/disponibilidade` sem `idFisioterapeuta` |
| Dono — agenda geral | `GET /api/clinicas` → `GET /api/fisioterapeutas?idClinica=` → `GET /api/agendamentos?idClinica=&idFisioterapeuta=&dataInicio=&dataFim=` |
| Fechar sessão | `GET /api/agendamentos?idFisioterapeuta=&dataInicio=&dataFim=` → `POST /api/sessoes` |
| Cancelar agendamento | `DELETE /api/agendamentos/{id}` → recarregar lista; opcional `POST /api/sessoes` (`CANCELADA`) |

### 7.9. Tratamento de erros e estados de UI

| Status | Quando acontece | Ação sugerida no front |
| --- | --- | --- |
| `204` | Lista vazia (agendamentos, grade `agenda-fisioterapeuta`, bloqueios e disponibilidade) | Renderizar estado vazio, não erro |
| `400` | Payload inválido, data final antes da inicial, horário fora de `:00`/`:30`, período > 42 dias | Mostrar mensagem do backend e destacar o campo |
| `404` | Clínica, fisioterapeuta, paciente, contrato, regra ou bloqueio inexistente | Recarregar dados de referência |
| `409` | Horário indisponível, sobreposição, bloqueio conflitante, contrato sem saldo/não em andamento | Recarregar disponibilidade e pedir nova escolha |
| `401` | Token inválido/expirado | Redirecionar para login |
| `403` | Restrição de perfil (quando o RBAC for ativado) | Esconder a ação e avisar o usuário |

> **Observação de implementação:** o endpoint de disponibilidade já retorna somente o que é agendável. Não recalcular grade/bloqueios no React; use a resposta como fonte da verdade e trate `204` como ausência de horários.

## 8. Roteiro de Implementação Incremental com IA

1. **Alinhamento de Entidades, Storage Local e JaCoCo:** Conferir as entidades JPA no backend contra o DDL da Seção 4 (incluindo `DocumentoProntuario`), garantir `@Enumerated(EnumType.STRING)` nos enums, configurar `StorageService` + `LocalStorageService` para PDFs em disco local e configurar o **JaCoCo** para exigir **no mínimo 50% de cobertura** nas classes `Service`.

2. **Padronização de Rotas e Segurança:** Unificar prefixos em `/api/...`, garantir que `PUT` e `PATCH` operem sempre por `ID` na URL, configurar JWT + Strategy por perfil e habilitar CORS para o React. **Status:** as rotas estão sob `/api/...` (exceto o login, em `/auth/login/{tipo}`) e o `LoginStrategy` já resolve o perfil; o filtro JWT e o RBAC por endpoint ainda estão pendentes (`SecurityConfig` em `permitAll()`).

3. **Motor de Agenda e Contratos (concluído):** `/api/agendamentos/disponibilidade` agrupada por dia (horários futuros, sessões de 60 min de 30 em 30 min sem cruzar a meia-noite, deslocamento de 1h entre unidades, bloqueios `FOLGA`/`FERIAS`/`COMPROMISSO` e capacidade por fisioterapeuta/clínica) e vínculo obrigatório com `ServicoContratado` implementados, com testes unitários (`>= 50%` nos `Service`). O passo pendente é ligar as telas do React conforme a Seção 7.

4. **Fluxo Clínico (Avaliação PDF, Sessão, Evolução, Exercícios e Escalas):** Conectar a tela de Avaliação em 3 etapas à geração de PDF + `POST /api/documentos-prontuario` (`tipoDocumento = "AVALIACAO"`), abertura/fechamento de sessão com controle de saldo e prontuário consolidado.

5. **Financeiro e Dashboard:** Conectar baixas de pagamento, KPIs filtrados por unidade (`Moema`, `Paraíso`, `Consolidado`) e janela temporal (`Semana`, `Mês`, `Ano`) com o frontend React e validar o relatório do JaCoCo.

## 9. Prompt Pronto para Análise do Repositório no OpenCode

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
