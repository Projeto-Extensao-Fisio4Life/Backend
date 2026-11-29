-- Schema generated from JPA entities in projeto.fisio4life.fenix.Entity
-- NOTE: enum columns that are persisted as ORDINAL are represented as TINYINT here.

CREATE TABLE endereco (
  id_endereco INT AUTO_INCREMENT PRIMARY KEY,
  logradouro VARCHAR(45) NOT NULL,
  numero INT NOT NULL,
  bairro VARCHAR(45) NOT NULL,
  cidade VARCHAR(45) NOT NULL,
  estado VARCHAR(2) NOT NULL,
  cep VARCHAR(45) NOT NULL
);

CREATE TABLE usuario (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  fk_endereco INT NOT NULL,
  nome VARCHAR(255) NOT NULL,
  senha VARCHAR(60) NOT NULL,
  email VARCHAR(45) NOT NULL UNIQUE,
  celular VARCHAR(14) NOT NULL,
  telefone VARCHAR(14),
  tipo_usuario VARCHAR(45) NOT NULL, -- stored as STRING of TipoUsuarioEnum
  data_nascimento DATE NOT NULL,
  data_cadastro TIMESTAMP NOT NULL,
  status_usuario TINYINT NOT NULL, -- StatusUsuarioEnum (ORDINAL): INATIVO=0, ATIVO=1
  CONSTRAINT fk_usuario_endereco FOREIGN KEY (fk_endereco) REFERENCES endereco(id_endereco)
);

CREATE TABLE clinica (
  id_clinica INT AUTO_INCREMENT PRIMARY KEY,
  fk_endereco INT NOT NULL UNIQUE,
  nome VARCHAR(255) NOT NULL,
  cnpj VARCHAR(14) NOT NULL,
  telefone VARCHAR(14),
  celular VARCHAR(14) NOT NULL,
  email VARCHAR(45) NOT NULL,
  capacidade_simultanea INT NOT NULL DEFAULT 6,
  CONSTRAINT fk_clinica_endereco FOREIGN KEY (fk_endereco) REFERENCES endereco(id_endereco)
);

CREATE TABLE fisioterapeuta (
  id_fisioterapeuta INT AUTO_INCREMENT PRIMARY KEY,
  fk_usuario INT NOT NULL UNIQUE,
  crefito VARCHAR(10) NOT NULL,
  especialidade VARCHAR(45) NOT NULL,
  cnpj VARCHAR(14) NOT NULL,
  limite_pacientes_simultaneos INT NOT NULL DEFAULT 2,
  CONSTRAINT fk_fisioterapeuta_usuario FOREIGN KEY (fk_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE paciente (
  id_paciente INT AUTO_INCREMENT PRIMARY KEY,
  fk_usuario INT NOT NULL UNIQUE,
  cpf VARCHAR(11) NOT NULL,
  permite_atendimento_grupo TINYINT NOT NULL, -- stored via BooleanToTinyIntConverter (1 = true, 0 = false)
  CONSTRAINT fk_paciente_usuario FOREIGN KEY (fk_usuario) REFERENCES usuario(id_usuario)
);

CREATE TABLE servico (
  id_servico INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(45) NOT NULL,
  quantidade_sessoes INT NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  status_servico TINYINT NOT NULL, -- RegraStatusEnum (ORDINAL): INATIVO=0, ATIVO=1
  valor_sessao DECIMAL(10,2) NOT NULL
);

CREATE TABLE prontuario (
  id_prontuario INT AUTO_INCREMENT PRIMARY KEY,
  fk_paciente INT NOT NULL UNIQUE,
  data_abertura TIMESTAMP,
  status_prontuario TINYINT NOT NULL,
  observacao_inicial VARCHAR(255),
  CONSTRAINT fk_prontuario_paciente FOREIGN KEY (fk_paciente) REFERENCES paciente(id_paciente)
);

CREATE TABLE agenda_fisioterapeuta (
  id_agenda_fisioterapeuta INT AUTO_INCREMENT PRIMARY KEY,
  fk_fisioterapeuta INT NOT NULL,
  fk_clinica INT NOT NULL,
  dia_semana INT,
  tipo_regra VARCHAR(45) NOT NULL, -- TipoRegraAgendaFisioterapeutaEnum stored as STRING: SEMANAL, SUBSTITUIR, ADICIONAR, FECHAR
  data_agenda DATE,
  hora_inicio VARCHAR(255) NOT NULL,
  hora_fim VARCHAR(255) NOT NULL,
  CONSTRAINT fk_agenda_fisio_fisio FOREIGN KEY (fk_fisioterapeuta) REFERENCES fisioterapeuta(id_fisioterapeuta),
  CONSTRAINT fk_agenda_fisio_clinica FOREIGN KEY (fk_clinica) REFERENCES clinica(id_clinica)
);

CREATE TABLE agendamento (
  id_agendamento INT AUTO_INCREMENT PRIMARY KEY,
  fk_clinica INT NOT NULL,
  fk_fisioterapeuta INT NOT NULL,
  fk_paciente INT NOT NULL,
  data_agendamento DATE NOT NULL,
  hora_inicio TIME NOT NULL,
  hora_fim TIME NOT NULL,
  status_agendamento TINYINT NOT NULL, -- RegraStatusEnum stored as TINYINT (columnDefinition = "TINYINT")
  observacao VARCHAR(255),
  CONSTRAINT fk_agendamento_clinica FOREIGN KEY (fk_clinica) REFERENCES clinica(id_clinica),
  CONSTRAINT fk_agendamento_fisioterapeuta FOREIGN KEY (fk_fisioterapeuta) REFERENCES fisioterapeuta(id_fisioterapeuta),
  CONSTRAINT fk_agendamento_paciente FOREIGN KEY (fk_paciente) REFERENCES paciente(id_paciente)
);

CREATE TABLE sessao (
  id_sessao INT AUTO_INCREMENT PRIMARY KEY,
  fk_agendamento INT NOT NULL,
  fk_servico INT NOT NULL,
  data_sessao TIMESTAMP NOT NULL,
  descricao VARCHAR(255) NOT NULL,
  status_sessao TINYINT NOT NULL, -- StatusSessaoEnum (ORDINAL): CANCELADA=0, REALIZADA=1
  gera_cobranca TINYINT NOT NULL, -- Boolean stored as TINYINT via converter
  CONSTRAINT fk_sessao_agendamento FOREIGN KEY (fk_agendamento) REFERENCES agendamento(id_agendamento),
  CONSTRAINT fk_sessao_servico FOREIGN KEY (fk_servico) REFERENCES servico(id_servico)
);

CREATE TABLE evolucao (
  id_evolucao INT AUTO_INCREMENT PRIMARY KEY,
  fk_sessao INT NOT NULL,
  fk_prontuario INT NOT NULL,
  data_evolucao TIMESTAMP NOT NULL,
  conduta VARCHAR(255) NOT NULL,
  avaliacao VARCHAR(255) NOT NULL,
  observacao VARCHAR(255) NOT NULL,
  CONSTRAINT fk_evolucao_sessao FOREIGN KEY (fk_sessao) REFERENCES sessao(id_sessao),
  CONSTRAINT fk_evolucao_prontuario FOREIGN KEY (fk_prontuario) REFERENCES prontuario(id_prontuario)
);

CREATE TABLE documento_prontuario (
  id_documento INT AUTO_INCREMENT PRIMARY KEY,
  fk_prontuario INT NOT NULL,
  nome_arquivo VARCHAR(45) NOT NULL,
  tipo_documento VARCHAR(45) NOT NULL,
  s3_key VARCHAR(45) NOT NULL,
  url_documento VARCHAR(45) NOT NULL,
  data_upload TIMESTAMP NOT NULL,
  CONSTRAINT fk_documento_prontuario_prontuario FOREIGN KEY (fk_prontuario) REFERENCES prontuario(id_prontuario)
);

CREATE TABLE pagamento (
  id_pagamento INT AUTO_INCREMENT PRIMARY KEY,
  fk_paciente INT,
  fk_servico INT,
  valor DECIMAL(10,2),
  forma_pagamento VARCHAR(45),
  status_pagamento TINYINT,
  data_concluida VARCHAR(45),
  CONSTRAINT fk_pagamento_paciente FOREIGN KEY (fk_paciente) REFERENCES paciente(id_paciente),
  CONSTRAINT fk_pagamento_servico FOREIGN KEY (fk_servico) REFERENCES servico(id_servico)
);

CREATE TABLE pacote_paciente (
  id_pacote_paciente INT AUTO_INCREMENT PRIMARY KEY,
  fk_servico INT,
  fk_paciente INT,
  sessoes_restantes INT,
  data_compra TIMESTAMP,
  status INT,
  CONSTRAINT fk_pacote_servico FOREIGN KEY (fk_servico) REFERENCES servico(id_servico),
  CONSTRAINT fk_pacote_paciente FOREIGN KEY (fk_paciente) REFERENCES paciente(id_paciente)
);

CREATE TABLE escala (
  id_escala INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(45) NOT NULL,
  descricao VARCHAR(45) NOT NULL
);

CREATE TABLE escala_perguntas (
  id_escala_perguntas INT AUTO_INCREMENT PRIMARY KEY,
  fk_escala INT NOT NULL,
  titulo_pergunta VARCHAR(45) NOT NULL,
  tipo_dado VARCHAR(45) NOT NULL,
  CONSTRAINT fk_escala_perguntas_escala FOREIGN KEY (fk_escala) REFERENCES escala(id_escala)
);

CREATE TABLE escala_prontuario (
  id_escala_prontuario INT AUTO_INCREMENT PRIMARY KEY,
  fk_prontuario INT NOT NULL,
  fk_escala INT NOT NULL,
  data_resposta TIMESTAMP NOT NULL,
  CONSTRAINT fk_escala_prontuario_prontuario FOREIGN KEY (fk_prontuario) REFERENCES prontuario(id_prontuario),
  CONSTRAINT fk_escala_prontuario_escala FOREIGN KEY (fk_escala) REFERENCES escala(id_escala)
);

CREATE TABLE escala_respostas (
  id_escala_respostas INT AUTO_INCREMENT PRIMARY KEY,
  fk_escala_prontuario INT NOT NULL,
  fk_escala_perguntas INT NOT NULL,
  valor_resposta VARCHAR(45) NOT NULL,
  CONSTRAINT fk_escala_respostas_prontuario FOREIGN KEY (fk_escala_prontuario) REFERENCES escala_prontuario(id_escala_prontuario),
  CONSTRAINT fk_escala_respostas_perguntas FOREIGN KEY (fk_escala_perguntas) REFERENCES escala_perguntas(id_escala_perguntas)
);

CREATE TABLE exercicio (
  id_exercicio INT AUTO_INCREMENT PRIMARY KEY,
  categoria VARCHAR(45) NOT NULL,
  nome VARCHAR(45) NOT NULL
);

CREATE TABLE exercicio_passado (
  id_exercicio_passado INT AUTO_INCREMENT PRIMARY KEY,
  fk_exercicio INT NOT NULL,
  fk_evolucao INT NOT NULL,
  segmento VARCHAR(45) NOT NULL,
  quantidade_series INT NOT NULL,
  quantidade_repeticoes INT NOT NULL,
  carga INT NOT NULL,
  tempo TIME NOT NULL,
  local VARCHAR(45) NOT NULL,
  CONSTRAINT fk_exercicio_passado_exercicio FOREIGN KEY (fk_exercicio) REFERENCES exercicio(id_exercicio),
  CONSTRAINT fk_exercicio_passado_evolucao FOREIGN KEY (fk_evolucao) REFERENCES evolucao(id_evolucao)
);

CREATE TABLE bloqueio_agenda (
  id_bloqueio INT AUTO_INCREMENT PRIMARY KEY,
  fk_fisioterapeuta INT NOT NULL,
  fk_clinica INT,
  data_inicio TIMESTAMP NOT NULL,
  data_fim TIMESTAMP NOT NULL,
  dia_inteiro TINYINT NOT NULL,
  tipo_bloqueio TINYINT NOT NULL, -- TipoBloqueioEnum (ORDINAL): COMPROMISSO=0, FERIAS=1, FOLGA=2
  CONSTRAINT fk_bloqueio_fisioterapeuta FOREIGN KEY (fk_fisioterapeuta) REFERENCES fisioterapeuta(id_fisioterapeuta),
  CONSTRAINT fk_bloqueio_clinica FOREIGN KEY (fk_clinica) REFERENCES clinica(id_clinica)
);

-- End of schema
