# FORK.md — EVOX Fone (Android)

## Projeto-base

- **Nome / repositório:** Linphone for Android — `linphone-android`, Belledonne Communications
  (<https://gitlab.linphone.org/BC/public/linphone-android>)
- **Versão/commit de origem:** tag `6.2.11` — commit `bab0982989a1b70ac01f48ed0bed76f02b9b0f04`
- **Licença:** GNU GPLv3 (`LICENSE.txt`). Obrigações: manter os avisos de copyright e a licença; ao distribuir o
  software modificado, disponibilizar o código-fonte correspondente sob a mesma licença. O app é distribuído
  publicamente neste repositório e cada versão publicada recebe uma tag.
- **Remote upstream:** `git remote add upstream https://gitlab.linphone.org/BC/public/linphone-android.git`
- **Última sincronização:** 2026-12-09 (tag `6.2.11`)

## Versão EVOX → versão Linphone de origem

| Versão EVOX | Linphone de origem |
|---|---|
| 0.1.0 | 6.2.11 |

## Alterações no núcleo (arquivos do projeto-base)

| Arquivo | O que mudou | Motivo | Data | Contribuível ao upstream? |
|---|---|---|---|---|
| `app/build.gradle.kts` | `applicationId` → `br.net.evox.softphone` (namespace Kotlin `org.linphone` inalterado) | Identidade EVOX | 2026-12-09 | Não |
| `app/build.gradle.kts` | Versão EVOX `0.1.0` (`versionName`) e `versionCode` `100` (esquema `major*10000 + minor*100 + patch`) | Versionamento EVOX | 2026-12-09 | Não |
| `gradle/libs.versions.toml` | `linphone-sdk-android` fixado em `5.5.48-pre.5+687a2d1e8c` (antes `5.5.+`) | Builds reproduzíveis | 2026-12-09 | Não |
| `app/src/main/java/org/linphone/utils/Event.kt` | Ajuste de indentação exigido pelo `ktlintFormat` do upstream | Build idempotente (o CI falha se o build alterar arquivos) | 2026-12-09 | Sim |
| `app/src/main/res/values/strings.xml` | Nome do app → "EVOX Fone" (`appName`) | Identidade EVOX | 2026-12-09 | Não |
| `app/src/main/res/values-pt-rBR/strings.xml` | Nome do app → "EVOX Fone" (`appName`) | Identidade EVOX / pt-BR | 2026-12-09 | Não |
| `app/src/main/res/values/colors.xml` | Cor `evox_icon_background` (temporária) | Ícone temporário | 2026-12-09 | Não |
| `app/src/main/res/mipmap-anydpi/ic_launcher.xml`, `ic_launcher_round.xml` | Fundo do ícone adaptativo e comentário `FORK:` | Remover marca Linphone | 2026-12-09 | Não |
| `app/src/main/res/mipmap-*/ic_launcher*.png`, `linphone_launcher_icon_foreground.png` | Ícone temporário "EVOX" | Identidade visual ainda não definida | 2026-12-09 | Não |
| `app/google-services.json` | Removido do versionamento (configuração Firebase da Belledonne) | Firebase da EVOX não é commitado | 2026-12-09 | Não |
| `.gitignore` | Ignora `app/google-services.json` | Segurança | 2026-12-09 | Não |
| `README.md` | Seção de identificação do fork no topo | Transparência GPLv3 | 2026-12-09 | Não |

## Extensões próprias (código novo, fora do núcleo)

| Pasta/módulo | Propósito |
|---|---|
| — | Nenhuma extensão própria até o momento |

## Configurações de segurança alteradas em relação ao padrão

- `app/google-services.json` removido do versionamento; cada build usa a configuração Firebase da EVOX, que não é
  commitada. Sem o arquivo, o build do upstream desabilita FCM/Crashlytics automaticamente.
- `keystore.properties` do upstream permanece como está; o keystore de release da EVOX não é commitado
  (`app/bc-android.keystore` já está no `.gitignore`).

## Pendências

- [ ] Ícone definitivo do app (identidade visual da EVOX ainda não definida). Ícone temporário "EVOX" registrado
      no código; ver `docs/PROGRESS.md` do repositório privado.
- [ ] Configuração Firebase da EVOX (`google-services.json` do projeto `br.net.evox.softphone`), criada no console
      do Firebase e fornecida localmente/por secret do CI.
- [ ] Assinatura de release da EVOX (keystore próprio, fora do Git).
