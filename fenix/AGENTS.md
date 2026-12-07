Repository: fenix (Spring Boot service)

Quick facts an automated agent would likely miss:

- Project root for commands: fenix/ (there is a Maven wrapper inside this subfolder). Run maven commands from that folder.

- Java: project uses Java 21 (pom.xml property java.version). Configure your JDK accordingly.

- Start locally (dev):
  - Unix/mac: cd fenix && ./mvnw spring-boot:run
  - Windows: cd fenix && mvnw.cmd spring-boot:run

- Build, run tests and generate coverage report (JaCoCo):
  - cd fenix && ./mvnw verify
  - Coverage HTML: fenix/target/site/jacoco/index.html
  - Note: the JaCoCo check in the pom includes package pattern "school/sptech/*" (mismatch with this project's packages). If you hit unexpected coverage failures, update/remove that include.

- Run only tests:
  - All tests: cd fenix && ./mvnw test
  - Single class: cd fenix && ./mvnw -Dtest=ClassName test
  - Single method: cd fenix && ./mvnw -Dtest=ClassName#methodName test

- Run built jar:
  - cd fenix && ./mvnw package
  - java -jar fenix/target/fenix-0.0.1-SNAPSHOT.jar

- Runtime DB and data:
  - MySQL local, database `fisio4life_test` (see `src/main/resources/application.properties`), `spring.jpa.hibernate.ddl-auto=validate`.
  - DDL completo: `../Database/script_banco_dados.sql` (na raiz do projeto Fisio4Life, fora deste repo) e `src/main/resources/schema.sql`.
  - Views analíticas: `../Database/views_002.sql`.
  - `src/main/resources/data_old.sql` é legado (H2) e NÃO é executado automaticamente.

- Main class / entrypoint: projeto.fisio4life.fenix.FenixApplication (Spring Boot).

- Useful paths:
  - pom.xml: fenix/pom.xml
  - main app: fenix/src/main/java/projeto/fisio4life/fenix/FenixApplication.java
  - application props: fenix/src/main/resources/application.properties
  - sql seed (legado H2): fenix/src/main/resources/data_old.sql
  - DDL MySQL: fenix/src/main/resources/schema.sql e ../Database/script_banco_dados.sql

- CI / linters: none discovered in repo root. Tests + verify (mvn verify) are the canonical verification step.

If something is failing that looks like a config mismatch, check fenix/pom.xml and fenix/src/main/resources for obvious stale values first (JaCoCo include, Java version, datasource URL).

# Regras de negócio críticas (Fisio4Life) — leia docs/contexto_consolidado_fisio4life.md

- Fidelidade ao DDL MySQL: não altere tipos, tamanhos, nulabilidade ou constraints sem atualizar o DDL (scripts SQL) e comunicar a mudança. O código deve refletir exatamente o esquema MySQL em produção.

- Agendamentos / slots:
  - Duração de cada atendimento: 60 minutos.
  - Início permitido a cada 30 minutos (ex.: 08:00, 08:30, 09:00 ...).
  - A sessão inteira deve caber na janela de disponibilidade do profissional.

- Deslocamento entre clínicas:
  - Exigir janela mínima de 60 minutos entre atendimentos do mesmo fisioterapeuta quando as clínicas forem diferentes (não aplica para sessões na mesma clínica).

- Capacidade simultânea / grupo vs individual:
  - `paciente.permite_atendimento_grupo = 0` = exige atendimento individual (ocupa capacidade exclusiva do fisioterapeuta).
  - `= 1` = permite atendimento em grupo (compartilha capacidade conforme limites configurados).
  - A alocação deve respeitar simultaneamente limite por fisioterapeuta e limite por clínica.

- Concorrência / reservas:
  - Todas as confirmações que disputam vagas devem ser protegidas por transação e bloqueio PESSIMISTIC_WRITE (ex.: ao checar e decrementar capacidade / criar agendamento) para evitar overbooking.

- Bloqueios de agenda (tipos aceitos):
  - Tipos válidos e estritos: `COMPROMISSO`, `FOLGA`, `FERIAS`.
  - NÃO criar/aceitar `ALMOCO` como tipo de bloqueio (remover propostas não implementadas do fluxo).

- Férias e substituição:
  - Ao registrar `FERIAS` do fisioterapeuta, notificar pacientes afetados e permitir que escolham outro profissional disponível na mesma clínica.
  - Registrar no agendamento o fisioterapeuta que realizará a sessão (substituto), mas NÃO alterar `paciente.fk_fisioterapeuta_responsavel` automaticamente como efeito do aviso de férias.

- Proibição de nomes de pacote completos inline em código Java:
  - Use sempre import explícito no topo do arquivo para todos os tipos.
  - Não escreva nomes completos de pacote (exemplo: `projeto.fisio4life.fenix.Dto.agendaFisioterapeutaDto.AgendaFisioterapeutaResponseDto`) inline, dentro dos métodos ou atributos.
  - Esta regra é obrigatória: evite qualquer referência a tipos usando o nome de pacote completo no corpo das classes — use imports. Compilações ou PRs que incluam tipos referenciados inline podem ser rejeitadas.

Notas rápidas para implementadores: `agendamento` usa `data_agendamento DATE` + `hora_inicio`/`hora_fim TIME`; `agenda_fisioterapeuta` usa `hora_inicio`/`hora_fim TIME` e `bloqueio_agenda` usa `data_inicio`/`data_fim DATETIME`. Ao adicionar/alterar campos, atualize o DDL MySQL (`../Database/script_banco_dados.sql` e `src/main/resources/schema.sql`), os scripts de seed e qualquer validação que dependa do esquema.
