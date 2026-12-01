# CuidAção — Versão 100% Nativa (Kotlin Android + SwiftUI Xcode)

Esta branch (`native-kotlin-ios`) contém a reescrita 100% nativa do aplicativo **CuidAção** (Saúde, Meio Ambiente e Proteção Animal — Guarujá/SP), mantendo a branch `main` (Capacitor 8) intacta.

## Estrutura dos Projetos

- **`android-kotlin/`**: Aplicativo Android nativo em **Kotlin + Jetpack Compose + Material 3**, mapa OpenStreetMap nativo (OSMDroid), integração ViaCEP, Text-to-Speech (`pt-BR`), tema Claro/Escuro/Alto Contraste e 5 níveis de fonte.
- **`ios-xcode/`**: Aplicativo iOS nativo em **Swift 5 + SwiftUI + Apple MapKit** com projeto Xcode completo (`CuidAcao.xcodeproj`), ícone oficial em `Assets.xcassets`, integração ViaCEP, `AVSpeechSynthesizer` (`pt-BR`) e todas as telas do CuidAção.

## Telas e Funcionalidades Migradas
1. **Login e Cadastro** (com modo demonstração, troca rápida de tema e fonte `A+`)
2. **Início** (busca global, serviços rápidos, notícias com leitor completo + voz alta, destaque da comunidade)
3. **Saúde** (Guia de Medicamentos SUS/RENAME com favoritos, alertas e voz alta + Farmácia Popular com consulta real ViaCEP)
4. **Denúncias** (Ambiental e Proteção Animal, histórico com protocolo copiável, GPS, anexo de foto e filtro de linguagem)
5. **Comunidade** (mural de ações, apoios, comentários/feedbacks, novas publicações e voz alta)
6. **Mapa de ONGs** (mapa interativo nativo com filtros por categoria e fichas completas)
7. **Configurações e Acessibilidade** (perfil editável, tema Claro/Escuro/Auto, escala de fonte, alto contraste, negrito, espaçamento e alertas)

## Release Automática (GitHub Actions)
Sempre que houver push na branch `native-kotlin-ios` (ou execução manual em **Actions → CuidAção — Release Nativa**), o workflow `.github/workflows/native-release.yml` gera e publica separadamente na Release **`native-v2.0.0`**:
- `cuidacao-android-kotlin.apk`
- `cuidacao-android-kotlin-projeto.zip`
- `cuidacao-ios-unsigned.ipa`
- `cuidacao-ios-xcode-projeto.zip`
