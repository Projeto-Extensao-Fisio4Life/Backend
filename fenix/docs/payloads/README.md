# Payloads de seed — Fisio4Life

Arquivos JSON para criar o cenário de teste via API. Cada arquivo é um **array**: envie cada item como corpo de um `POST` separado.

## Ordem de execução

| # | Arquivo | Endpoint | Observação |
|---|---------|----------|------------|
| 1 | `01_dono.json` | `POST /api/usuarios` | Cria o usuário DONO_CLINICA. |
| 2 | `02_usuarios_fisioterapeutas.json` | `POST /api/usuarios` | Cria os 2 usuários dos fisioterapeutas. |
| 3 | `03_clinicas.json` | `POST /api/clinicas` | Cria as 2 clínicas com endereço aninhado. |
| 4 | `04_fisioterapeutas.json` | `POST /api/fisioterapeutas` | Usa `idUsuario` 2 e 3. |
| 5 | `05_pacientes.json` | `POST /api/pacientes` | Cria usuário + paciente em uma chamada. |
| 6 | `06_servicos.json` | `POST /api/servicos` | Avulso (1 x 280,00) e pacote (10 x 250,00). |
| 7 | `07_servicos_contratados.json` | `POST /api/servicos-contratados` | Obrigatório: os agendamentos e sessões consomem contratos explícitos. |
| 8 | `08_agenda_fisioterapeuta.json` | `POST /api/agenda-fisioterapeuta` | 6 dias por fisioterapeuta (segunda a sábado). |
| 9 | `09_bloqueios_almoco.json` | `POST /api/bloqueio-agenda` | Almoço de uma semana específica (07/12 a 12/12/2026). |
| 10 | `10_agendamentos.json` | `POST /api/agendamentos` | Segunda-feira 07/12/2026, 08:00 e 09:00. |
| 11 | `11_sessoes.json` | `POST /api/sessoes` | Sessões dos dois agendamentos. |

## IDs assumidos (banco limpo)

Se o banco já tiver registros, os IDs abaixo mudam; ajuste os arquivos conforme as respostas da API.

| Recurso | IDs |
|---------|-----|
| Usuários | 1 = dono, 2 = Rafael, 3 = Camila, 4 = João, 5 = Ana, 6 = Lucas |
| Clínicas | 1 = Vida Ativa, 2 = Movimento |
| Fisioterapeutas | 1 = Rafael, 2 = Camila |
| Pacientes | 1 = João, 2 = Ana, 3 = Lucas |
| Serviços | 1 = Avulso, 2 = Pacote 10 |
| Serviços contratados | 1 = João/pacote, 2 = Ana/avulso, 3 = Lucas/pacote |

## Regras e observações

- **Execute uma vez em banco limpo**. Reexecutar pode falhar por e-mail/CNPJ/CPF duplicado ou sobreposição de agenda.
- **Dias da semana** seguem o projeto: `1 = domingo`, `2 = segunda`, ..., `7 = sábado`. A agenda foi criada de segunda a sábado (sem domingo).
- **Almoço**: `BloqueioAgenda` não é recorrente; ele tem data/hora exatas. Os 12 bloqueios cobrem a semana de **07/12/2026 a 12/12/2026** (segunda a sábado), com:
  - Fisioterapeuta 1: 12:00 às 13:30;
  - Fisioterapeuta 2: 12:30 às 14:00.
  Para outras semanas, replique os bloqueios com as novas datas ou divida a agenda semanal em dois turnos (manhã/tarde).
- **Tipo do bloqueio**: `ALMOCO` não é aceito. Foi usado `FOLGA` (tipos válidos: `COMPROMISSO`, `FOLGA`, `FERIAS`).
- **Pacote de 10**: o serviço guarda `quantidadeSessoes = 10` e `valorSessao = 250.00`. O total de **R$ 2.500,00** é derivado (10 x 250); não existe campo `valorTotal` no serviço.
- **Agendamento**: `idServicoContratado` é obrigatório e deve referenciar um contrato existente, do mesmo paciente, com `status_servico = EM_ANDAMENTO` e saldo de sessões. O agendamento **não cria** contrato automaticamente.
- **Sessão**: o JSON usa os nomes snake_case do DTO: `status_sessao`, `tipo_sessao`, `gera_cobranca`. `idServicoContratado` é obrigatório e deve ser o mesmo contrato do agendamento. `tipo_sessao` aceita `AVALIACAO`, `TRATAMENTO` ou `RECOVERY`.
- **Clínica**: o `ClinicaService` salva automaticamente o endereço aninhado quando ele não tem `id_endereco` (mesmo padrão do `UsuarioService`). Para reaproveitar um endereço já existente, o ideal é expor `idEndereco` no DTO; os payloads atuais sempre criam um novo endereço.
