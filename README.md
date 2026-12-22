# p4pa-pdnd-services

This application belong to the **outbound** tier of the **Piattaforma Unitaria** product.

See [PU Microservice Architecture](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Architettura_microservizi.pdf) for more details.

See [p4pa-doc](https://github.com/pagopa/p4pa-doc) for further documentation.

## 🧱 Role

* To obtain access tokens to authenticate the requests towards the following services exposed through PDND:
  * [ANPR](https://www.anagrafenazionale.interno.it/area-tecnica/accesso-ai-dati/):
    * [SERVIZIO C003 - SERVIZIO DI VERIFICA DICHIARAZIONE GENERALITA’](https://www.anagrafenazionale.interno.it/wp-content/uploads/documentazione_eserviceC003.pdf);
    * [SERVIZIO C030 - SERVIZIO DI ACCERTAMENTO IDENTIFICATIVO UNICO NAZIONALE](https://www.anagrafenazionale.interno.it/wp-content/uploads/documentazione_eserviceC030.pdf);
  * SEND;
* To invoke ANPR integrated services.

## 🌐 APIs
See [OpenAPI](openapi/generated.openapi.json), exposed through the following path:
* `/swagger-ui/index.html`

See [Postman collection](postman/p4pa-pdnd-services-E2E.postman_collection.json) and [Postman Environment](https://pagopa.atlassian.net/wiki/spaces/SPAC/pages/1094615081/Environment+collection+postman).

### 📌 Relevant APIs
* `GET /anpr-service-e002/citizen`: To get citizen data from ANPR;
* `GET /token`: To obtain a token to use in order to authenticate invocations towards PDND exposed services.

### 📌 Common HTTP status returned:
* `200`: Successful operation;
* `401`: Invalid access token provided, thus a new login is required;
* `403`: Trying to access a not authorized resource.

## 🔎 Monitoring
See available actuator endpoints through the following path:
* `/actuator`

### 📌 Relevant endpoints
* Health (provide an accessToken to see details): `/actuator/health`
    * Liveness: `/actuator/health/liveness`
    * Readiness: `/actuator/health/readiness`
* Metrics: `/actuator/metrics`
    * Prometheus: `/actuator/prometheus`

Further endpoints are exposed through the JMX console.

## ✏️ Logging
See [log configured pattern](src/main/resources/logback-spring.xml).

## 🔗 Dependencies

### 🧩 Microservices
* [p4pa-organization](https://github.com/pagopa/p4pa-organization):
  * To access to domain data and operations;

### 🌍 External
* PDND - IDP to authenticate PA services exposed by PDND:
  * [OpenAPI](openapi/external/pdnd-v1.openapi.yaml): To obtain access token towards PDND exposed services;
* ANPR:
  * [C030 OpenAPI](openapi/external/anprApiC030.openapi.yaml): To retrieve the idAnpr related to a citizen fiscal code;
  * [C003 OpenAPI](openapi/external/anprApiC003.openapi.yaml): To retrieve citizen data;

## 🔧 Configuration

See [application.yml](src/main/resources/application.yml) for each configurable property.

### 📌 Relevant configurations

#### 🌐 Application Server
| ENV         | DESCRIPTION                       | DEFAULT |
|-------------|-----------------------------------|---------|
| SERVER_PORT | Application server listening port | 8080    |

#### ✏️ Logging
| ENV                                   | DESCRIPTION                                                                                                                                            | DEFAULT |
|---------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------|---------|
| LOG_LEVEL_ROOT                        | Base level                                                                                                                                             | INFO    |
| LOG_LEVEL_PAGOPA                      | Base level of custom classes                                                                                                                           | INFO    |
| LOG_LEVEL_SPRING                      | Level applied to Spring framework                                                                                                                      | INFO    |
| LOG_LEVEL_SPRING_BOOT_AVAILABILITY    | To print availability events                                                                                                                           | DEBUG   |
| LOGGING_LEVEL_API_REQUEST_EXCEPTION   | Level applied to APIs exception                                                                                                                        | INFO    |
| LOG_LEVEL_PERFORMANCE_LOG             | Level applied to [PerformanceLog](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Logging.pdf)              | INFO    |
| LOG_LEVEL_PERFORMANCE_LOG_API_REQUEST | Level applied to [API Performance Log](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Logging.pdf)         | INFO    |
| LOG_LEVEL_PERFORMANCE_LOG_REST_INVOKE | Level applied to [REST invoke Performance Log](https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/reference/technical-docs/Logging.pdf) | INFO    |

#### 🔁 Integrations

##### 📋 [Caching](https://pagopa.atlassian.net/wiki/spaces/SPAC/pages/1542128077/Caching)
| ENV                    | DESCRIPTION                      | DEFAULT |
|------------------------|----------------------------------|---------|
| CACHE_ANPR_IDS_SIZE    | IdAnpr cache size                | 1000    |
| CACHE_ANPR_IDS_MINUTES | IdAnpr cache retention (minutes) | 60      |

##### 🔗 REST
| ENV                                               | DESCRIPTION                               | DEFAULT |
|---------------------------------------------------|-------------------------------------------|---------|
| DEFAULT_REST_CONNECTION_POOL_SIZE                 | Default connection pool size              | 10      |
| DEFAULT_REST_CONNECTION_POOL_SIZE_PER_ROUTE       | Default connection pool size per route    | 5       |
| DEFAULT_REST_CONNECTION_POOL_TIME_TO_LIVE_MINUTES | Default connection pool TTL (minutes)     | 10      |
| DEFAULT_REST_TIMEOUT_CONNECT_MILLIS               | Default connection timeout (milliseconds) | 120000  |
| DEFAULT_REST_TIMEOUT_READ_MILLIS                  | Default read timeout (milliseconds)       | 120000  |

##### 🧩 Microservices
| ENV                                | DESCRIPTION                                    | DEFAULT |
|------------------------------------|------------------------------------------------|---------|
| ORGANIZATION_BASE_URL              | Organization microservice URL                  |         |
| ORGANIZATION_MAX_ATTEMPTS          | Organization API max attempts                  | 3       |
| ORGANIZATION_WAIT_TIME_MILLIS      | Organization retry waiting time (milliseconds) | 500     |
| ORGANIZATION_PRINT_BODY_WHEN_ERROR | To print body when an error occurs             | true    |

##### 🌍 External services
| ENV                                | DESCRIPTION                                                                                                                 | DEFAULT                                        |
|------------------------------------|-----------------------------------------------------------------------------------------------------------------------------|------------------------------------------------|
| PDND_BASE_URL                      | PDND service URL                                                                                                            |                                                |
| PDND_MAX_ATTEMPTS                  | PDND API max attempts                                                                                                       | 3                                              |
| PDND_WAIT_TIME_MILLIS              | PDND retry waiting time (milliseconds)                                                                                      | 500                                            |
| PDND_PRINT_BODY_WHEN_ERROR         | To print body when an error occurs                                                                                          | true                                           |
| PDND_ACCESS_TOKEN_AUDIENCE         | Value set for the claim `aud` of the PDND `clientAssertion` JWT sent during the invocation of the API `createToken` of PDND | auth.uat.interop.pagopa.it/client-assertion    |
| ANPR_BASE_URL                      | ANPR service base URL concatenated to particular service paths                                                              |                                                |
| ANPR_MAX_ATTEMPTS                  | ANPR API max attempts                                                                                                       | 3                                              |
| ANPR_WAIT_TIME_MILLIS              | ANPR retry waiting time (milliseconds)                                                                                      | 500                                            |
| ANPR_PRINT_BODY_WHEN_ERROR         | To print body when an error occurs                                                                                          | true                                           |
| PDND_SERVICE_ANPR_C003_BASE_PATH   | C003 ANPR service path                                                                                                      | /C003-servizioVerificaDichGeneralita/v1        |
| PDND_SERVICE_ANPR_C030_BASE_PATH   | C030 ANPR service path                                                                                                      | /C030-servizioAccertamentoIdUnicoNazionale/v1/ |

##### 🌀 KAFKA
| ENV                                 | DESCRIPTION                                                        | DEFAULT  |
|-------------------------------------|--------------------------------------------------------------------|----------|
| KAFKA_BINDER_BROKER                 | Comma separated list of brokers to which the Kafka binder connects |          |
| KAFKA_CONFIG_METADATA_CLUSTER_CHECK_ENABLED | To enable connectio metadata validation request toward broker      | false    |
| KAFKA_CONFIG_SASL_MECHANISM         | SASL mechanism                                                     | PLAIN    |
| KAFKA_CONFIG_SECURITY_PROTOCOL      | Security protocol                                                  | SASL_SSL |

###### 📤 KAFKA PRODUCERS
| ENV                                   | DESCRIPTION                                       | DEFAULT |
|---------------------------------------|---------------------------------------------------|---------|
| KAFKA_AUDIT_TOPIC                     | Topic where to publish audit event                |         |
| KAFKA_AUDIT_PRODUCER_SASL_JAAS_CONFIG | JAAS Config string used to perform authentication |         |
| KAFKA_AUDIT_RETRIES                   | Max retries                                       | 180000  |
| KAFKA_AUDIT_REQUEST_TIMEOUT_MS        | Request timeout (milliseconds)                    | 60000   |

#### 💼 Business logic
| ENV                               | DESCRIPTION                                                                             | DEFAULT                         |
|-----------------------------------|-----------------------------------------------------------------------------------------|---------------------------------|
| ENABLE_KAFKA_AUDIT_APPENDER | If true, it will send audit data towards kafka topic ($KAFKA_AUDIT_TOPIC). | true |
| ENV                               | Value set for the claim `userLocation` of the `Agid-JWT-TrackingEvidence` JWT           | dev                             |
| PDND_AUTH_USERID                  | Value set for the claim `userID` of the `Agid-JWT-TrackingEvidence` JWT                 | pdnd-user                       |
| PDND_AUTH_EXPIRATION_MINUTES      | Life time of the JWT created during the PDND exchange protocol (minutes)                | 10                              |
| PDND_SERVICE_ANPR_C003_AUDIENCE   | C003 ANPR service `audience`                                                            | C003audience                    |
| PDND_SERVICE_ANPR_C030_AUDIENCE   | C030 ANPR service `audience`                                                            | C030audience                    |

#### 🔑 keys
| ENV                          | DESCRIPTION                                         | DEFAULT |
|------------------------------|-----------------------------------------------------|---------|
| JWT_TOKEN_PUBLIC_KEY         | p4pa-auth JWT public key                            |         |

## 🛠️ Getting Started

### 📝 Prerequisites

Ensure the following tools are installed on your machine:

1. **Java 21+**
2. **Gradle** (or use the Gradle wrapper included in the repository)
3. **Docker** (to build and run on an isolated environment, optional)

### 🔐 Write Locks

```sh
./gradlew dependencies --write-locks
```

### ❇️ Check for updates

```sh
./gradlew dependencyUpdates
```

### ⚙️ Build

```sh
./gradlew clean build
```

### 🧪 Test

#### 📌 JUnit
```sh
./gradlew test
```

### 🚀 Run local

```sh
./gradlew bootRun
```

### 🐳 Build & run through Docker
```sh
docker build -t <APP_NAME> .
docker run --env-file <ENV_FILE> <APP_NAME>
```

### ⚖️ Generate dependencies licenses
```sh
./gradlew generateLicenseReport
```