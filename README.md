# CuidAção Android

Repositório de integração do CuidAção, reunindo a base funcional do projeto One Health e o protótipo visual mobile.

## Objetivos

- Preservar a aplicação funcional existente (mapa, GPS, API e backend).
- Manter a apresentação separada dos módulos de comportamento e regras.
- Preservar o protótipo visual mobile como referência de integração, sem substituir às cegas os fluxos da aplicação funcional.
- Preparar o empacotamento Android com Capacitor e a geração automatizada de APKs.

## Estrutura

- `frontend/visual/`: HTML, CSS, ícones, manifesto e protótipo visual de referência.
- `frontend/funcional/`: JavaScript de aplicação, configuração de API e módulos do mapa.
- `backend/`: servidor HTTP, persistência e schema de referência.
- `scripts/`: montagem da pasta web que será consumida pelo servidor e pelo Capacitor.
- `.github/workflows/`: automação de build Android.

## Estado inicial

A integração visual-funcional e a validação real do APK são etapas de desenvolvimento. O protótipo visual e a aplicação funcional possuem fluxos e contratos de tela diferentes; por isso, a referência visual será preservada separadamente até que cada tela seja mapeada para uma funcionalidade real.

## Requisitos de desenvolvimento

- Node.js 22 ou superior (recomendado Node 24).
- npm.
- Android Studio e Android SDK para compilar localmente.
- Capacitor 8 para o projeto Android.

## Comandos previstos

```bash
npm install
npm run build:web
npm start
npm run android:init
npm run android:build:debug
```

O comando `android:init` gera a pasta Android localmente. O build em GitHub Actions também gera a plataforma antes de compilar o APK.

## Configuração do servidor

Copie `.env.example` para `.env`. Em produção, configure um segredo JWT forte, um diretório persistente para os dados, HTTPS e origens CORS específicas. Nunca publique o arquivo `.env`, segredos JWT ou os dados locais.

## Distribuição

O primeiro APK será de desenvolvimento (debug), destinado a testes. Uma versão para distribuição pública exige configuração de assinatura de release e uma API hospedada em HTTPS com armazenamento persistente.

## Créditos e proveniência

A base funcional deriva do repositório `kauedzzzz/tcc`. O protótipo de interface mobile deriva do repositório `yayayyayyay/cuidacao`. Os repositórios de origem serão preservados e não serão alterados por este projeto.
