# Brain Help

<img width="2986" height="1280" alt="logotipo2" src="https://github.com/user-attachments/assets/de582422-8811-4bd3-90a0-a5762bf7c9d4" />

Plataforma multiplataforma voltada para o apoio diário de pessoas diagnosticadas com a doença de Alzheimer e acompanhamento clínico por profissionais de saúde.

O **Brain Help** tem como objetivo auxiliar na redução e retardamento do comprometimento cognitivo por meio de atividades interativas e um chatbot de apoio à memória, enquanto permite aos médicos acompanhar a evolução clínica, gerenciar vínculos e consultar relatórios de desempenho dos pacientes.

## Arquitetura

```
Frontend Web (React)   ←→   Backend (Spring Boot API)   ←→   PostgreSQL
                                        ↑
App Mobile (Android Nativo) ────────────┘
```

## Tecnologias utilizadas

### Frontend (Portal Médico)
- JavaScript
- React (Vite)
- React Router
- React Hook Form
- Axios

### Mobile (Aplicativo do Paciente)
- Java / Android Nativo
- Retrofit
- Chatbot integrado

### Backend
- Java 17+
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- JWT (jjwt)

### Database
- PostgreSQL

### Infraestrutura & Deploy
- Docker & Docker Compose
- Docker Hub
- Vercel (Frontend)
- Railway (Backend e PostgreSQL)

## Funcionalidades

- Autenticação de médicos e pacientes com controle de acesso via JWT
- Gerenciamento de perfil médico (edição de dados cadastrais, foto de perfil e alteração de senha)
- Vínculo e desvínculo entre médicos e pacientes (dependentes)
- Visualização detalhada de informações cadastrais e clínicas do paciente (estágio da doença, data do diagnóstico, endereço principal)
- Consulta de relatórios de atividades cognitivas realizadas por período
- Consulta do histórico de conversas do paciente com o chatbot por período
- Aplicativo mobile com atividades interativas e chatbot para auxílio de memória e suporte diário

## Como executar o projeto

### 1. Clonar o repositório
```bash
git clone https://github.com/lucassoller/brain-help.git
```

### 2. Backend

```bash
cd backend
./mvnw spring-boot:run
```

Configurar `application.properties`:

```properties
server.port=8080
spring.datasource.url=jdbc:postgresql://localhost:5432/seu_banco
spring.datasource.username=seu_user
spring.datasource.password=sua_senha
spring.mail.username=seu_email_google_apps
spring.mail.password=sua_senha_email_google_apps
frontend.url=http://localhost:5173
jwt.secret=(texto-chave responsável pela assinatura dos tokens JWT)
```

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

Configurar `.env`:

```env
VITE_API_URL=http://localhost:8080
```


### 4. Docker Compose

O projeto possui configuração com Docker Compose para facilitar a execução do ambiente completo (backend, frontend e banco de dados PostgreSQL).

#### Opção A: Usando as imagens do Docker Hub (mais rápido)
Ideal para apenas rodar o projeto sem precisar compilar o código localmente:

```bash
docker compose -f docker-compose.hub.yml pull
docker compose -f docker-compose.hub.yml up -d
```

#### Opção B: Build local (desenvolvimento)
Constrói as imagens a partir do código-fonte do repositório:

```bash
docker compose up --build
```

Para desenvolvimento com atualização automática (watch):

```bash
docker compose watch
```

### 5. Database

É necessário ter o banco de dados PostgreSQL instalado e configurado localmente (caso não utilize o Docker Compose).

---

### 6. Mobile (Android)

1. Abra a pasta do aplicativo no **Android Studio**.
2. Edite o arquivo **`RetrofitUtils.java`** (ajuste a `BASE_URL` conforme o ambiente onde vai rodar o app):
   - **Produção (Railway):** `https://brain-help-production.up.railway.app/`
   - **Emulador do Android Studio:** `http://10.0.2.2:8080` (aponta para o `localhost` da máquina).
   - **Celular físico (mesma rede Wi-Fi):** substitua pelo IP local do seu computador na rede (ex.: `http://192.168.x.x:8080`). Para descobrir o IP:
     - Windows: `ipconfig` (campo *Endereço IPv4*)
     - Linux/macOS: `hostname -I` ou `ifconfig`
3. Execute o app pelo Android Studio ou gere o `.apk` em **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
   - O arquivo gerado fica em: `app/build/outputs/apk/debug/app-debug.apk`

## Deploy

- Frontend → Vercel
- Backend → Railway
- Banco → PostgreSQL (Railway)

Atenção: em produção, ajustar a URL da API no frontend através da variável `VITE_API_URL` e configurar as variáveis de ambiente no Railway para o backend.

## Telas do aplicativo

<img width="368" height="653" alt="image" src="https://github.com/user-attachments/assets/9e88b35c-b436-4dfd-95a7-2d7e2fb8342b" />
<img width="366" height="656" alt="image" src="https://github.com/user-attachments/assets/0344f61e-76a5-4a9f-91ec-4ee51ead868e" />
<img width="366" height="654" alt="image" src="https://github.com/user-attachments/assets/ff323081-ef30-4b6f-9708-2a8174a82a56" />
<img width="368" height="656" alt="image" src="https://github.com/user-attachments/assets/6e0636f7-084e-4a4f-8835-15cc8f74a441" />

## Autor

**Lucas Soller**

Projeto originalmente idealizado e premiado durante o Curso Técnico em Informática no IFSul (Câmpus Sapucaia do Sul).


