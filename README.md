# CuidAção Android

Projeto de integração do CuidAção, criado a partir de dois repositórios autorizados:

- Base funcional: `kauedzzzz/tcc`.
- Referência visual mobile: `yayayyayyay/cuidacao`.

Os dois repositórios originais permanecem intactos.

## Organização

- `frontend/visual/`: HTML, CSS, ícones, PWA e página de download.
- `frontend/funcional/`: JavaScript da aplicação e módulos de mapa/GPS.
- `frontend/referencia-mobile/`: protótipo visual importado e preservado em separado.
- `backend/`: API HTTP e persistência.
- `scripts/`: montagem do frontend e preparação Android.
- `.github/workflows/`: validação web e geração de APK debug.

## Decisão da primeira integração

O frontend funcional One Health é o ponto de partida executável. A interface do segundo repositório foi importada integralmente para `frontend/referencia-mobile/`, mas não foi ativada automaticamente: seus formulários e eventos dependem de autenticação simulada e dados locais, diferentes dos contratos reais da API. A integração visual será feita tela a tela para não substituir funcionalidades reais por demonstrações.

## Requisitos

- Node.js 22 ou superior (Node 24 recomendado).
- npm.
- Para build Android local: Android Studio, Android SDK e JDK compatível.
- Capacitor 8.

## Desenvolvimento web

```bash
npm install
cp .env.example .env
npm run build:web
npm start
```

O servidor usa a porta `PORT` (padrão 3000). Os dados persistentes ficam em `DATA_DIR/data.json`; configure um volume persistente antes de usar dados reais.

## Compilar APK

O WebView Android executa o frontend em uma origem local HTTPS e precisa apontar para uma API remota. Informe a URL HTTPS pública ao compilar:

```bash
export CUIDACAO_API_BASE="https://api.seudominio.com"
npm run android:build:debug
```

O comando recusa gerar APK quando a URL da API não está configurada em HTTPS. Revise `ALLOWED_ORIGINS` na hospedagem; não utilize CORS curinga.

## GitHub Actions

1. Hospede o backend em Node.js, com HTTPS e armazenamento persistente.
2. Abra **Actions** neste repositório.
3. Execute **CuidAção — validação web e APK Android** em **Run workflow**.
4. Informe a URL HTTPS da API em `api_base_url`.
5. Baixe o artefato `cuidacao-android-debug-...` da execução concluída.

Push e pull request validam a sintaxe e montam o frontend. O APK é compilado mediante execução manual porque depende da URL externa da API.

## Limites conhecidos

- A aplicação web funcional, API, mapa, GPS e ícones vieram da base One Health.
- O protótipo mobile foi importado e isolado como referência visual.
- O projeto Android é gerado pelo Capacitor durante o build; a pasta `android/` não é versionada.
- Google Sign-In em WebView precisa de validação e pode exigir fluxo nativo próprio; e-mail/senha é o fallback.
- GPS precisa ser testado em aparelho físico. O manifesto solicita permissões de localização em primeiro plano.
- O primeiro APK será debug, destinado a testes, não um release assinado.
- `download.html` está preparada, mas o download direto será ativado depois da primeira compilação validada e da decisão de distribuição.

## Segurança

Nunca versione `.env`, `JWT_SECRET`, arquivos de dados, uploads ou credenciais administrativas. Em produção, mantenha `ALLOW_DEMO_LOGIN=0`, `SEED_DEMO_DATA=0`, HTTPS e armazenamento persistente. Não coloque segredos no frontend nem no APK.

Consulte `docs/BASE-FUNCIONAL-README.md` para documentação da base funcional original.