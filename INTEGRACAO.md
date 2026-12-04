# Integração Back-end (Spring) ↔ Front-end Web (React)

## Como rodar
1. **Banco:** rodar uma vez `src/back-ends/Java/ecoponto-api/sql/001_denuncias_categoria_prioridade_equipe.sql`
   (a API usa `ddl-auto=validate`; sem as colunas novas ela não inicia).
2. **Admin:** `UPDATE usuarios SET perfil = 'ADMIN' WHERE email = '...';` (o painel só aceita ADMIN).
3. **API:** definir `DB_PASSWORD` e `JWT_SECRET` e subir (`./mvnw spring-boot:run`) — porta 8080.
4. **Front:** em `src/front-ends/web-JS/EcoPonto - Web`: `npm install && npm run dev` (porta 5173).
   Para outra URL da API: copiar `.env.example` para `.env.local`.
   Em produção, definir `CORS_ALLOWED_ORIGINS` na API com a URL do front.

## App Android (Kotlin)
- Abra `src/front-ends/mobile-Kotlin/EcoPonto - Android` no Android Studio.
- A URL da API fica em `data/EcoApi.kt` (`ApiConfig.BASE_URL`). O padrão `http://10.0.2.2:8080` funciona
  no **emulador**. Em celular físico, use o IP do computador na rede (ex.: `http://192.168.0.10:8080`)
  ou a URL de produção.
- O manifest ganhou `INTERNET` e `usesCleartextTraffic="true"` (permite http em desenvolvimento;
  remova quando a API usar https).
- Ligado à API: cadastro (senha mínima de 8 caracteres), login, sessão mantida ao reabrir o app,
  logout, listar as denúncias do usuário (`GET /api/denuncias/minhas`) e criar denúncia.
- O título da denúncia viaja como primeira linha da descrição (a API ainda não tem campo de título).
- Continuam de demonstração: tela de Mapa (pontos de coleta fictícios) e recuperação de senha.

## O que está ligado à API (painel web)
Login (`/api/auth/login` + `/api/usuarios/me`), dashboard (KPIs, gráficos, recentes), lista, detalhe
(status, equipe), criação de denúncia e mapa (denúncias com latitude/longitude).

## Ainda sem back-end (continua local/demonstração)
Gestão de equipes, observações internas, anexos e o status "Arquivada" (removido da tela).
