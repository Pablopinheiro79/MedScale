# Progresso do MedScale

- Aula 01 — Ambiente verificado com Java 27 e Git. O projeto usa o Maven Wrapper.
- Aula 02 — Projeto criado com Spring Boot 4.2.0 e Spring Web. O teste inicial passou e o servidor iniciou.
- Aula 03 — Rotas `GET /` e `GET /sobre` testadas no navegador na porta 8081.
- Aula 04 — Repositório local inicializado na branch `main`. Primeiro commit confirmado em `0a8c3f2`.
- Aula 05 — Criado o DTO `StatusAplicacao` com um `record`. A rota `GET /status` foi testada no navegador e retornou JSON.
- Aula 06 — Teste automatizado de `GET /status` com JUnit e MockMvc. Os dois testes do projeto passaram.
- Aula 07 — Criada a classe `Medico` e a rota `GET /medicos` com um registro fictício. A resposta foi conferida no navegador e validada com MockMvc.
- Aula 08 — Criada a classe `Hospital` e a rota `GET /hospitais` com um registro fictício. A resposta foi conferida no navegador e validada com MockMvc.
- Aula 09 — Criada a classe `Plantao`, que liga um médico a um hospital. A rota `GET /plantoes` foi testada no navegador e com MockMvc, incluindo um plantão que termina no dia seguinte. Os cinco testes passaram.
- Aula 10 — Implementado o cálculo da duração do plantão em minutos com `Duration`. O teste com JUnit confirmou 750 minutos em um plantão que termina no dia seguinte. Os seis testes passaram.
- Aula 11 — O construtor de `Plantao` passou a exigir início e término e a rejeitar término igual ou anterior ao início. A validação foi testada com JUnit. Os sete testes passaram.
- Aula 12 — Criado o DTO `PlantaoResposta` para incluir a duração em minutos em `GET /plantoes`. O campo foi conferido no navegador e com MockMvc. Os sete testes passaram.
- Aula 13 — Instalado o PostgreSQL no Windows. Criados o banco `medscale` e o usuário `medscale_app`. A conexão com esse usuário foi confirmada pelo `psql`.
- Aula 14 — Adicionados Spring Data JPA, Hibernate e o driver JDBC do PostgreSQL. O Spring Boot abriu a conexão usando a senha fornecida por variável de ambiente. Os sete testes passaram.
- Aula 15 — `Medico` foi mapeado como entidade JPA. A tabela `medicos` foi criada no PostgreSQL, e `GET /medicos` passou a consultá-la com `MedicoRepository.findAll()`. O teste da rota usa um repositório simulado. Os sete testes passaram.
- Aula 16 — `Hospital` foi mapeado com JPA. A rota `GET /hospitais` passou a consultar o PostgreSQL com `HospitalRepository.findAll()`. A consulta foi confirmada no log, e os sete testes passaram.

## Publicação e verificação em 06/12/2026

- O repositório foi publicado no GitHub. A branch `main` acompanha `origin/main`. O último commit de código conferido foi `013ce10`, da listagem de hospitais.
- O link do repositório foi adicionado ao projeto no LinkedIn, conforme confirmado durante a publicação.
- A API tem cinco rotas `GET`. `/` e `/sobre` devolvem texto. `/status`, `/medicos` e `/hospitais` devolvem JSON. As listagens usam registros fictícios criados no controlador.
- Os relatórios locais do Maven registram quatro testes executados, sem falhas. Um carrega a aplicação Spring Boot e três usam MockMvc para verificar as respostas de `/status`, `/medicos` e `/hospitais`.

## Ponto de continuidade

**Aula 17** — Mapeamos `Plantao` com JPA e dois relacionamentos `@ManyToOne`. A rota `GET /plantoes` usa `PlantaoRepository.findAll()` e mantém a duração em minutos. Os oito testes passaram com o esquema validado pelo Hibernate em PostgreSQL temporário. O teste da rota usa um repositório simulado.

**Banco local** — A tabela `public.plantoes` foi criada com `plantoes.sql`. O comando `\d plantoes` confirmou a chave primária, as referências a `medicos(id)` e `hospitais(id)`, as cinco colunas obrigatórias e a restrição `CHECK (termino > inicio)`.

**Aula 17 concluída** — Com a API conectada ao PostgreSQL local, `GET /plantoes` retornou `[]` no navegador, como esperado para a tabela vazia.

**Aula 18** — Implementamos `POST /medicos` com `MedicoCadastro`, validação dos três campos obrigatórios e ID gerado pelo PostgreSQL. Os 11 testes passaram em banco temporário. Aplicamos `medicos-id.sql` duas vezes nesse banco e confirmamos que o ID seguinte ao 41 foi 42.

**Aula 18 concluída no banco local** — O script `medicos-id.sql` retornou `DO`. Após o cadastro, `GET /medicos` mostrou Ana Souza com CRM `123456-CE` e ID 2. O registro anterior, com CRM `012345-CE` e ID 1, foi preservado.

**Aula 19** — O cadastro consulta `existsByCrm` e responde com HTTP 409 para CRM repetido na mesma UF. O índice único de `medicos-crm.sql` protege contra gravações simultâneas. Os 13 testes passaram com PostgreSQL temporário.

**Teste local da API concluído** — Após reiniciar a aplicação, o POST com CRM `123456-CE` retornou HTTP 409. Os dois registros permaneceram idênticos. Confirmamos no PostgreSQL local a presença do índice `ux_medicos_crm`.

**Aula 20** — Implementamos `GET /medicos/{id}` com `@PathVariable`, `findById` e `ResponseEntity.of`. O MockMvc confirmou 200 com o médico encontrado e 404 para ID inexistente. Os 15 testes passaram com PostgreSQL temporário.

**Aula 21** — Implementamos `PUT /medicos/{id}` com validação dos dados e consulta de CRM que exclui o próprio médico. Após o PUT, a consulta do ID 2 confirmou a mudança de Cardiologia para Neurologia, preservando o ID e o CRM.

**Aula 22 concluída** — Os testes de `PUT /medicos/{id}` confirmaram a atualização com resposta 200 e uma chamada a `save`. Para médico inexistente (404), dados incompletos (400) e CRM de outro médico (409), o Mockito confirmou que `save` nunca foi chamado. Passaram os 14 testes de `MedscaleControllerTest` e os dois de `PlantaoTest`.

**Aula 23 concluída** — Implementamos `GET /hospitais/{id}` com `@PathVariable`, `findById` e `ResponseEntity.of`. O MockMvc confirmou as respostas 200 para hospital encontrado e 404 para hospital inexistente. Passaram os 18 testes de controlador e plantões.

**Validação com PostgreSQL local** — Na porta 8080, `GET /hospitais/1` retornou 200 com os mesmos dados da listagem. A consulta a `GET /hospitais/999` retornou 404 sem corpo.

**Modelagem UML** — Criamos [sete diagramas e um guia de leitura](docs/uml/README.md) sobre casos de uso, classes atuais e propostas, sequência, atividades, estados e componentes.

**Visão do produto** — Planejamos integrar médicos e hospitais e permitir que o médico registre plantões por conta própria. As tarifas poderão variar por médico, hospital, duração, turno e tipo de dia, incluindo fins de semana e feriados. O médico poderá ajustar o valor de cada plantão e acompanhar os recebimentos. Reajustes na tabela preservarão os valores já acordados.

**Aula 25 concluída** — Implementamos `POST /hospitais` com o DTO `HospitalCadastro`, validação de nome e endereço e remoção de espaços extras com `strip()`. Configuramos `GenerationType.IDENTITY` em `Hospital` e aplicamos o script `hospitais-id.sql` para que o PostgreSQL gere os IDs automaticamente, preservando os registros existentes.

**Testes automatizados** — O MockMvc confirmou HTTP 201 para cadastro válido e HTTP 400 para endereço em branco. O Mockito confirmou que o controlador não chamou o repositório no caso inválido. Passaram os 18 testes de `MedscaleControllerTest` e os dois de `PlantaoTest`, totalizando 20 testes.

**Validação com PostgreSQL local** — Cadastramos o Hospital São Lucas com ID 2 e o consultamos em `GET /hospitais/2`. Após a tentativa de cadastrar o Hospital Esperança com endereço em branco, `GET /hospitais` continuou listando apenas os registros com IDs 1 e 2.

**Próxima funcionalidade** — Implementar `PUT /hospitais/{id}` para atualizar os dados dos hospitais.
