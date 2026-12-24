# TaTudoConectado (back-end)

API de um "Waze do metrô" de São Paulo. Quem está viajando avisa o que está acontecendo (lentidão, lotação, porta com defeito, trem parado...), e o app usa esses avisos para mostrar o estado de cada linha, calcular rotas com o atraso e acompanhar a viagem pelo GPS.

Cobre as linhas do Metrô, da CPTM e as linhas 4, 5, 6 e 17: 15 linhas e 216 estações.

## Stack

- Java 21 + Spring Boot 4 (WebFlux / Reactor)
- MongoDB (Reactive Mongo)
- Spring Security com JWT do Firebase Auth (login anônimo ou e-mail)
- Lombok
- OSRM (perfil a pé) para o tempo de caminhada pela rua

## Funcionalidades

- **Avisos colaborativos:** um aviso por linha, tipo e estação. Confirmações e votos de "ainda está lá?" entram na mesma conta, e o aviso expira sozinho se ninguém confirmar. Avisos novos chegam em tempo real por SSE.
- **Estado das linhas:** calculado a partir do aviso ativo mais grave.
- **Rotas:** Dijkstra no grafo das estações, com penalidade de tempo nas estações com aviso, para mostrar o tempo normal e o atraso.
- **Rota porta a porta:** do ponto de origem ao de destino, com as pontas a pé calculadas pela rua. Devolve as 3 melhores opções.
- **Viagem acompanhada:** âncora na última estação confirmada (GPS ou "Estou em..."), estimativa por tempo no túnel, recálculo se a pessoa sai da rota ou se aparece um aviso novo, e chegada automática.
- **Carro mais vazio:** a pessoa diz a lotação do carro, e o app indica o melhor carro de cada estação.
- **Avaliações das linhas:** acessibilidade, conservação e bancos.
- **Pode levar bike ou pet agora?** De acordo com o horário e o dia da semana de cada linha.
- **Estações por tag:** aeroporto, rodoviária, terminal de ônibus, shopping e banheiro.
- **Locais salvos:** casa, trabalho e favorito.
- **Joguinhos:** ranking com o melhor placar de cada pessoa.
- **Passeios:** lugares para visitar e a estação mais perto de cada um.

## Endpoints

### Públicos

| Método | Caminho | O que faz |
|---|---|---|
| GET | `/lines` | Linhas com horários, formas de pagamento e regras de bike/pet |
| GET | `/lines/{line}/stations` | Estações da linha, em ordem |
| GET | `/lines/{line}/alerts` | Avisos ativos da linha |
| GET | `/lines/{line}/alerts/stream` | Avisos da linha em tempo real (SSE) |
| GET | `/lines/{line}/ratings` | Médias das avaliações |
| GET | `/lines/{line}/allowed` | Se pode levar bike e pet agora |
| GET | `/lines/{line}/stations/{stationId}/cars` | Lotação por carro e o melhor carro |
| GET | `/stations?tag=AIRPORT` | Estações com a tag |
| GET | `/routes?from={stationId}&to={stationId}` | Rota entre estações, com o atraso |
| GET | `/routes/trip?fromLat&fromLng&toLat&toLng` | Top 3 rotas porta a porta |
| GET | `/games/{game}/ranking` | Top 10 do jogo |
| GET | `/tours` | Passeios |

### Com login (`Authorization: Bearer <token do Firebase>`)

| Método | Caminho | O que faz |
|---|---|---|
| POST | `/alerts` | Cria ou confirma um aviso |
| POST | `/alerts/{id}/votes` | "Ainda está lá?" (`stillThere`) |
| POST | `/car-reports` | Informa a lotação de um carro |
| POST | `/ratings` | Avalia uma linha (uma avaliação por pessoa e linha) |
| GET / PUT / DELETE | `/me/places` / `/me/places/{HOME\|WORK\|FAVORITE}` | Locais salvos |
| POST | `/me/scores` | Envia um placar (guarda o melhor) |
| POST | `/trips` | Começa uma viagem |
| GET | `/trips/{id}` | Estado da viagem |
| POST | `/trips/{id}/position` | GPS (`latitude`, `longitude`, `accuracy`) ou `stationId` |
| GET | `/trips/{id}/stream` | Atualizações da viagem (SSE) |
| DELETE | `/trips/{id}` | Encerra a viagem |

O usuário sempre vem do token, nunca do corpo ou da URL.

## Rodando localmente

Pré-requisitos: Java 21+, Maven e Docker.

```bash
docker run -d --name mongo-metro -p 27017:27017 mongo:7
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. No início, a aplicação carrega as linhas, as estações e os passeios de `src/main/resources/data/` e cria os índices.

Para conseguir um token anônimo de teste:

```bash
TOKEN=$(curl -s -X POST "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=SUA_API_KEY" \
  -H "Content-Type: application/json" -d '{"returnSecureToken":true}' | jq -r .idToken)
```

O token vale por 1 hora.

## Configuração

| Variável | Para quê |
|---|---|
| `SPRING_MONGODB_URI` | Conexão do Mongo (padrão: `localhost:27017`) |
| `PORT` | Porta HTTP (padrão: 8080) |

O emissor do JWT (projeto do Firebase) fica no `application.yml`, em `spring.security.oauth2.resourceserver.jwt`.

## Deploy (Render)

A Render não tem runtime nativo de Java, então o deploy é por Docker: crie um Web Service apontando para o repositório, com o `Dockerfile` da raiz. Configure `SPRING_MONGODB_URI` com um Mongo na nuvem (por exemplo, MongoDB Atlas). A porta já vem da variável `PORT`.

## Dados e créditos

- Coordenadas e traçado das estações: © colaboradores do [OpenStreetMap](https://www.openstreetmap.org/copyright), sob a licença ODbL.
- Tempo a pé: [OSRM](https://project-osrm.org/) pelo servidor público da FOSSGIS (`routing.openstreetmap.de`), sob a política de uso justo.
- Horários e regras de bike/pet: páginas das operadoras e Lei municipal 16.930/2019.

Os avisos de exemplo e os tempos entre estações são estimativas. Este projeto não tem ligação com o Metrô, a CPTM ou as concessionárias.
