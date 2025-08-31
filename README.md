# API de Listas e Materiais

Este é o backend de uma API REST desenvolvida como parte de um desafio técnico. O objetivo da API é fornecer um sistema para criar e gerenciar listas de materiais, seguindo um conjunto de regras de negócio específicas.

## Tecnologias Utilizadas

* **Java 21**
* **Spring Boot 3**
* **Spring Data JPA (Hibernate)**
* **MySQL**
* **Maven**
* **Flyway** (Para versionamento do banco de dados)
* **JUnit 5 & Mockito** (Para testes unitários)

## Pré-requisitos

Antes de começar, você precisará ter as seguintes ferramentas instaladas em seu ambiente:
* **JDK 21 ou superior**
* Maven 3.6 ou superior
* MySQL Server 5.7 ou superior
* Um cliente de API como [Postman](https://www.postman.com/) ou [Insomnia](https://insomnia.rest/)

## Como Rodar o Projeto

1.  **Clone o repositório:**
    ```bash
    git clone [https://github.com/seu-usuario/seu-repositorio.git](https://github.com/seu-usuario/seu-repositorio.git)
    cd seu-repositorio
    ```

2.  **Configure o Banco de Dados:**
    * Acesse seu servidor MySQL e crie um novo banco de dados.
        ```sql
        CREATE DATABASE material_list_db;
        ```
    * Abra o arquivo `src/main/resources/application.properties` e atualize as propriedades `spring.datasource.username` e `spring.datasource.password` com suas credenciais do MySQL.
        ```properties
        spring.datasource.url=jdbc:mysql://localhost:3306/material_list_db?createDatabaseIfNotExist=true
        spring.datasource.username=seu_usuario_mysql
        spring.datasource.password=sua_senha_mysql
        ```

3.  **Execute a Aplicação:**
    * O Flyway criará automaticamente as tabelas na primeira vez que a aplicação for iniciada.
    * Você pode rodar o projeto de duas formas:

    * **Via terminal (Maven):**
        ```bash
        mvn spring-boot:run
        ```
    * **Via IDE:** Importe o projeto como um projeto Maven e execute a classe principal `ApiListasMateriaisApplication.java`.

A API estará disponível em `http://localhost:8080`.

## Testes End-to-End com Postman

A seguir, um roteiro para testar todos os endpoints da API. Recomenda-se criar uma Collection no Postman e usar uma variável de ambiente `{{baseUrl}}` com o valor `http://localhost:8080/api`.

---

### Fluxo 1: Preparação - Criar Materiais

**A. Criar o primeiro material**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/materiais`
* **Headers:** `Content-Type: application/json`
* **Body (raw, JSON):**
    ```json
    {
        "codigo": "MAT-111-222",
        "descricao": "Parafuso Sextavado 1/4"
    }
    ```
* **Resposta esperada:** `201 Created`.

**B. Criar o segundo material**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/materiais`
* **Body (raw, JSON):**
    ```json
    {
        "codigo": "MAT-333-444",
        "descricao": "Arruela Lisa 3/8"
    }
    ```
* **Resposta esperada:** `201 Created`.

---

### Fluxo 2: Ciclo de Vida da Lista LML (`LML789`)

**A. Criar a lista do tipo LML**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/listas`
* **Body (raw, JSON):**
    ```json
    {
        "codigo": "LML789",
        "titulo": "Lista de Montagem da Linha 1",
        "tipo": "LML"
    }
    ```
* **Resposta esperada:** `201 Created`.

**B. Adicionar materiais à lista LML789**
* Faça duas requisições `POST` para `{{baseUrl}}/listas/LML789/materiais` com os seguintes corpos:
    1.  `{ "codigoMaterial": "MAT-111-222", "quantidade": 15 }`
    2.  `{ "codigoMaterial": "MAT-333-444", "quantidade": 30 }`
* **Resposta esperada:** `200 OK` para ambas.

**C. Consultar a lista LML789**
* **Método:** `GET`
* **URL:** `{{baseUrl}}/listas/LML789`
* **Resposta esperada:** `200 OK` com a lista e seus 2 materiais.

**D. Atualizar o título da lista LML789**
* **Método:** `PATCH`
* **URL:** `{{baseUrl}}/listas/LML789`
* **Body (raw, JSON):**
    ```json
    {
        "titulo": "Lista de Montagem da Linha 1 - ATUALIZADO"
    }
    ```
* **Resposta esperada:** `200 OK`.

**E. Imprimir a lista LML789 em seu formato nativo**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/listas/LML789/imprimir`
* **Ação:** Verifique o console. A lista deve ser exibida no formato "Lista de Material por Linha" e **não deve** conter o total.


---

### Fluxo 3: Ciclo de Vida da Lista LMC (`LMC456`)

**A. Criar a lista do tipo LMC**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/listas`
* **Body (raw, JSON):**
    ```json
    {
        "codigo": "LMC456",
        "titulo": "Lista de Compra de Peças",
        "tipo": "LMC"
    }
    ```
* **Resposta esperada:** `201 Created`.

**B. Adicionar materiais à lista LMC456**
* Faça duas requisições `POST` para `{{baseUrl}}/listas/LMC456/materiais` com os seguintes corpos:
    1.  `{ "codigoMaterial": "MAT-111-222", "quantidade": 50 }`
    2.  `{ "codigoMaterial": "MAT-333-444", "quantidade": 100 }`
* **Resposta esperada:** `200 OK` para ambas.

**C. Consultar a lista LMC456**
* **Método:** `GET`
* **URL:** `{{baseUrl}}/listas/LMC456`
* **Resposta esperada:** `200 OK` com a lista e seus 2 materiais.

**D. Atualizar o título da lista LMC456**
* **Método:** `PATCH`
* **URL:** `{{baseUrl}}/listas/LMC456`
* **Body (raw, JSON):**
    ```json
    {
        "titulo": "Lista de Compra de Peças - URGENTE"
    }
    ```
* **Resposta esperada:** `200 OK`.

**E. Imprimir a lista LMC456 em seu formato nativo**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/listas/LMC456/imprimir`
* **Ação:** Verifique o console. A lista deve ser exibida no formato "Lista de Material para Compra" e **deve** conter o "Total de materiais: 150".

---

### Fluxo 4: Testes de Validação de Regras

**A. Tentar criar material com código inválido**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/materiais`
* **Body (raw, JSON):** `{ "codigo": "ABC-123-000", "descricao": "Inválido" }`
* **Resposta esperada:** `400 Bad Request`.

**B. Tentar criar lista com prefixo e tipo incompatíveis**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/listas`
* **Body (raw, JSON):** `{ "codigo": "LML101", "titulo": "Incorreta", "tipo": "LMC" }`
* **Resposta esperada:** `400 Bad Request`.

**C. Tentar adicionar material duplicado em uma lista**
* **Método:** `POST`
* **URL:** `{{baseUrl}}/listas/LML789/materiais`
* **Body (raw, JSON):** `{ "codigoMaterial": "MAT-111-222", "quantidade": 5 }`
* **Resposta esperada:** `400 Bad Request`.

---

### Fluxo 5: Deletar Entidades

**A. Tentar deletar um material que está em uso (em ambas as listas)**
* **Método:** `DELETE`
* **URL:** `{{baseUrl}}/materiais/MAT-111-222`
* **Resposta esperada:** `409 Conflict`.

**B. Deletar a lista LML789**
* **Método:** `DELETE`
* **URL:** `{{baseUrl}}/listas/LML789`
* **Resposta esperada:** `204 No Content`.

**C. Tentar deletar o material novamente (ainda em uso na LMC456)**
* **Método:** `DELETE`
* **URL:** `{{baseUrl}}/materiais/MAT-111-222`
* **Resposta esperada:** `409 Conflict`.

**D. Deletar a lista LMC456**
* **Método:** `DELETE`
* **URL:** `{{baseUrl}}/listas/LMC456`
* **Resposta esperada:** `204 No Content`.

**E. Deletar o material (agora que não está mais em uso)**
* **Método:** `DELETE`
* **URL:** `{{baseUrl}}/materiais/MAT-111-222`
* **Resposta esperada:** `204 No Content`.

### Fluxo 6: Modificar Itens de uma Lista

**A. Alterar a quantidade de um item na lista `LMC456`**
* **Método:** `PATCH`
* **URL:** `{{baseUrl}}/listas/LMC456/materiais/MAT-111-222`
* **Body (raw, JSON):**
    ```json
    {
        "novaQuantidade": 75
    }
    ```
* **Resposta esperada:** `200 OK`. Verifique no corpo da resposta se a quantidade do `MAT-111-222` foi atualizada para 75.

**B. Remover um item da lista `LMC456`**
* **Método:** `DELETE`
* **URL:** `{{baseUrl}}/listas/LMC456/materiais/MAT-333-444`
* **Resposta esperada:** `204 No Content`.

**C. Consultar a lista `LMC456` para confirmar a remoção**
* **Método:** `GET`
* **URL:** `{{baseUrl}}/listas/LMC456`
* **Resposta esperada:** `200 OK`. Verifique que a lista agora contém apenas o material `MAT-111-222`.


## Rodando os Testes Unitários

Para rodar a suíte de testes unitários que garantem a lógica de negócio, execute o seguinte comando na raiz do projeto:

```bash
mvn test
```

## Sobre a Documentação

Os comentários de documentação no formato Javadoc presentes no código-fonte foram gerados com o auxílio de um agente de IA para acelerar o processo e garantir a clareza na descrição dos métodos e classes.

### Cobertura de Testes

A suíte de testes unitários foi desenvolvida para validar todos os fluxos e regras de negócio da camada de serviço. Utilizando a ferramenta de coverage (JaCoCo), o projeto alcançou uma cobertura de **94% dos métodos e 75% das linhas de código** na camada de serviço, garantindo alta confiabilidade e manutenibilidade.