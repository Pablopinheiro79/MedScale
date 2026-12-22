# MedScale · Guia dos diagramas UML

**Aula 23 · 22 de dezembro de 2026**

Comece pelos casos de uso para entender a plataforma. Para acompanhar a aula de hoje, leia os diagramas 02 e 03. Os modelos marcados como **proposta** orientam o desenvolvimento futuro e ainda podem mudar.

| Modelo | Situação | Pergunta |
| --- | --- | --- |
| [01 · Casos de uso](./01-casos.svg) | Proposta | Quem pode fazer o quê? |
| [02 · Classes do domínio](./02-classes-atuais.svg) | Atual | Como o Java representa um plantão? |
| [03 · Sequência • Busca de hospital](./03-sequencia-hospital.svg) | Atual | Como a API escolhe entre HTTP 200 e 404? |
| [04 · Classes • Escala e remuneração](./04-classes-propostas.svg) | Proposta | Como personalizar preços sem perder o histórico? |
| [05 · Atividade • Valor de um plantão](./05-atividade-valor.svg) | Proposta | O que acontece quando duas regras se aplicam? |
| [06 · Estados • Ciclo do plantão](./06-estados.svg) | Proposta | Quando um plantão precisa de validação? |
| [07 · Componentes • Organização da aplicação](./07-componentes.svg) | Proposta | Onde ficam as regras de negócio? |

**Como ler as classes** — O número junto a cada ponta indica quantas instâncias podem participar. `1` significa exatamente uma, `0..1` significa opcional e `0..*` significa zero ou mais. O losango preenchido marca o todo que contém as partes. A linha tracejada indica dependência.

## 01 · Casos de uso (proposta)

Cada elipse representa um objetivo. As linhas indicam quem participa. O médico pode manter sua agenda mesmo que o hospital não use o MedScale. Um gestor só participa da escala da própria instituição. O vínculo não dá acesso ao financeiro pessoal.

![Quem pode fazer o quê?](./01-casos.svg)

[Editar fonte PlantUML](./01-casos.puml)

## 02 · Classes do domínio (atual)

Leia a partir de **Plantao**. Cada plantão precisa de um médico e de um hospital. Cada um deles pode ter vários plantões. Em Java, os dois campos usam `@ManyToOne`. O método `calcularDuracaoEmMinutos()` usa início e término, inclusive quando o período atravessa a meia-noite. `PlantaoResposta` é o objeto enviado pela API e inclui a duração calculada. O desenho omite construtores e getters.

![Como o Java representa um plantão?](./02-classes-atuais.svg)

[Editar fonte PlantUML](./02-classes-atuais.puml)

## 03 · Sequência • Busca de hospital (atual)

Leia de cima para baixo. O bloco `alt` representa caminhos alternativos. Para `GET /hospitais/1`, se o repositório devolver um hospital, a resposta contém `id`, `nome` e `endereco`. Se a busca devolver `Optional.empty()`, `ResponseEntity.of` responde com 404. É o cenário do próximo teste da aula 23.

![Como a API escolhe entre HTTP 200 e 404?](./03-sequencia-hospital.svg)

[Editar fonte PlantUML](./03-sequencia-hospital.puml)

## 04 · Classes • Escala e remuneração (proposta)

Cada regra pertence a um par médico–hospital. Dois médicos no mesmo hospital podem ter tarifas distintas. Um plantão pessoal dispensa vínculo institucional. Quando o médico aceita uma oferta, o sistema reaproveita o plantão da escala. O registro financeiro é opcional e privado. Alterar o valor pessoal não muda uma oferta institucional. Cada recebimento reduz o saldo do plantão.

![Como personalizar preços sem perder o histórico?](./04-classes-propostas.svg)

[Editar fonte PlantUML](./04-classes-propostas.puml)

## 05 · Atividade • Valor de um plantão (proposta)

Os losangos representam decisões. O sistema propõe uma tarifa quando encontra uma regra clara. O médico pode alterar a sugestão ou digitar o valor sem tabela cadastrada. A proposta guarda o valor final em `BigDecimal` no próprio registro financeiro. Uma mudança futura na tabela não recalcula acordos antigos.

![O que acontece quando duas regras se aplicam?](./05-atividade-valor.svg)

[Editar fonte PlantUML](./05-atividade-valor.puml)

## 06 · Estados • Ciclo do plantão (proposta)

Um plantão passado pode entrar diretamente em **Realizado**. O hospital só valida os vinculados. O ponto final encerra o fluxo da escala. O pagamento tem acompanhamento independente, pois um plantão validado ainda pode estar em aberto ou parcialmente pago.

![Quando um plantão precisa de validação?](./06-estados.svg)

[Editar fonte PlantUML](./06-estados.puml)

## 07 · Componentes • Organização da aplicação (proposta)

Hoje o `MedscaleController` acessa os repositórios diretamente. A proposta introduz autorização e serviços de negócio dentro da mesma aplicação. O serviço financeiro deve verificar se o usuário autenticado é o titular do plantão em cada operação. A separação visual dos portais, sozinha, não protege os dados.

![Onde ficam as regras de negócio?](./07-componentes.svg)

[Editar fonte PlantUML](./07-componentes.puml)

## Exemplos para validar a remuneração

Valores fictícios para o mesmo médico. Cada linha representa um cenário independente.

| Situação | Regra | Resultado esperado |
| --- | --- | --- |
| Hospital A, 12 h em dia útil | Fixo de R$ 1.500 | Sugere R$ 1.500 |
| Hospital B, 12 h em dia útil | R$ 150 por hora | 720 minutos × 150 ÷ 60 = R$ 1.800 |
| Hospital A, 12 h no sábado | Fixo de R$ 1.900 | Médico pode fechar por R$ 2.100 sem mudar a tabela |
| Hospital A, 24 h | Regra única de R$ 3.200 para o período | Sugere R$ 3.200, mesmo que duas jornadas de 12 h custem outro valor |
| Domingo que também é feriado | Duas regras aplicáveis | Solicita confirmação manual do valor |
| Turno das 19h às 7h, com feriado a partir da meia-noite | Sem regra para todo o período | Calcula 720 minutos e pede o valor ao médico |
| Acordo de R$ 2.100 com recebimento de R$ 800 | Saldo = acordado − soma dos recebimentos | Restam R$ 1.300 mesmo após reajuste da tabela |

**Decisões em aberto** — Definir se feriado tem prioridade sobre fim de semana, se períodos mistos serão divididos em faixas e como arredondar frações de centavo. Até essa definição, a proposta pede o valor ao médico nos casos ambíguos. A origem dos calendários de feriados e a política para corrigir valores já pagos também precisam ser definidas.

## Manutenção

Abra este arquivo no VS Code e use `Ctrl + Shift + V` para visualizar os desenhos. Cada SVG tem uma fonte de mesmo nome com extensão `.puml`. Após editar, gere novamente as imagens na pasta deste guia com Java e PlantUML 1.2025.4, substituindo o caminho pelo local do JAR.

```powershell
java -jar "C:\caminho\plantuml.jar" -charset UTF-8 -nometadata -tsvg "*.puml"
```

