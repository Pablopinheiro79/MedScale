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

Próxima aula — Mapear `Plantao` com JPA e relacioná-lo a `Medico` e `Hospital` no PostgreSQL.

