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
| 0.2.0 | 6.2.11 |
| 0.2.1 | 6.2.11 |
| 0.3.0 | 6.2.11 |

## Alterações no núcleo (arquivos do projeto-base)

| Arquivo | O que mudou | Motivo | Data | Contribuível ao upstream? |
|---|---|---|---|---|
| `app/build.gradle.kts` | `applicationId` → `br.net.evox.softphone` (namespace Kotlin `org.linphone` inalterado) | Identidade EVOX | 2026-12-09 | Não |
| `app/build.gradle.kts` | Versão EVOX `0.1.0` (`versionName`) e `versionCode` `100` (esquema `major*10000 + minor*100 + patch`) | Versionamento EVOX | 2026-12-09 | Não |
| `gradle/libs.versions.toml` | `linphone-sdk-android` fixado em `5.5.46` estável (antes `5.5.48-pre.5+687a2d1e8c` e, no upstream, `5.5.+`) | Builds reproduzíveis e alinhamento com o iOS | 2026-12-10 | Não |
| `app/src/main/res/navigation/main_nav_graph.xml` | `evoxHomeFragment` como início; destinos `evoxSettingsFragment` | Layout "Cartões de linha" | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/main/MainActivity.kt` | Não restaura a última tela do upstream; o app sempre abre no Início EVOX | Layout "Cartões de linha" | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/core/CorePreferences.kt` | `dark_mode` default `1` (escuro) | RF-14 | 2026-12-10 | Não |
| `app/src/main/assets/linphonerc_default` | `dark_mode=1` | RF-14 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/main/settings/viewmodel/SettingsViewModel.kt` | Oculta os seletores de tema/cor do upstream (Aparência fica na tela EVOX) | RF-14 | 2026-12-10 | Não |
| `app/src/main/res/values/strings.xml` | Nome do app → "EVOX Fone" (`appName`) | Identidade EVOX | 2026-12-09 | Não |
| `app/src/main/res/values-pt-rBR/strings.xml` | Nome do app → "EVOX Fone" (`appName`) | Identidade EVOX / pt-BR | 2026-12-09 | Não |
| `app/src/main/res/values/colors.xml` | Cor `evox_icon_background` (temporária) | Ícone temporário | 2026-12-09 | Não |
| `app/src/main/res/mipmap-anydpi/ic_launcher.xml`, `ic_launcher_round.xml` | Fundo do ícone adaptativo e comentário `FORK:` | Remover marca Linphone | 2026-12-09 | Não |
| `app/src/main/res/mipmap-*/ic_launcher*.png`, `linphone_launcher_icon_foreground.png` | Ícone temporário "EVOX" | Identidade visual ainda não definida | 2026-12-09 | Não |
| `app/google-services.json` | Removido do versionamento (configuração Firebase da Belledonne) | Firebase da EVOX não é commitado | 2026-12-09 | Não |
| `.gitignore` | Ignora `app/google-services.json` | Segurança | 2026-12-09 | Não |
| `README.md` | Seção de identificação do fork no topo | Transparência GPLv3 | 2026-12-09 | Não |
| `app/src/main/res/values/evox_config.xml` | Fonte única dos serviços/domínios/portas/transporte, URLs e cores EVOX | Fase 1 | 2026-12-10 | Não |
| `app/src/main/res/values/colors.xml` | Valores das cores de destaque do upstream apontando para as cores EVOX | Identidade EVOX | 2026-12-10 | Não |
| `app/src/main/res/mipmap-anydpi/ic_launcher*.xml` e `mipmap-*/ic_launcher*.png`, `linphone_launcher_icon_foreground.png`, `evox_launcher_icon_monochrome.png` | Ícone EVOX (símbolo "e" sobre fundo branco) e camada monocromática | Identidade EVOX | 2026-12-10 | Não |
| `app/src/main/assets/linphonerc_default` | Serviços, vídeo, chat, reuniões, STUN, logs e versão desligados; sem domínio Linphone | Fase 1 | 2026-12-10 | Não |
| `app/src/main/assets/assistant_*_default_values` | Defaults do assistente sem serviços da Belledonne | Fase 1 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/core/CoreContext.kt` | Não reabilita URLs de logs/versão da Belledonne | Fase 1 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/core/CorePreferences.kt` | Domínio padrão e domínios de push vazios | Fase 1 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/assistant/AssistantActivity.kt` | Back do assistente considera a tela de serviços EVOX | Fase 1 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/assistant/viewmodel/ThirdPartySipAccountLoginViewModel.kt` | Nome de exibição "serviço - usuário", senha obrigatória e conta padrão preservada | RF-03/RN-03 | 2026-12-10 | Sim (parte) |
| `app/src/main/res/navigation/assistant_nav_graph.xml` | Serviços EVOX como início do assistente; telas de login EVOX; remove caminho para o assistente Linphone | Fase 1 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/main/settings/fragment/SettingsAdvancedFragment.kt` | Oculta provisionamento remoto | Fora de escopo v1 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/main/help/fragment/HelpFragment.kt` | Oculta links EVOX ainda sem URL | Fase 1 | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/main/fragment/DrawerMenuFragment.kt` | Oculta Ajuda enquanto as URLs EVOX não existirem | Fase 1 | 2026-12-10 | Não |
| `app/src/main/res/values/strings.xml`, `values-pt-rBR/strings.xml` | Textos EVOX, remoção de links Belledonne e ajustes pt-BR | RF-13 | 2026-12-10 | Não |
| `app/src/main/res/values-*/strings.xml` | Mensagem de remoção de conta sem o link `sip.linphone.org` em todos os idiomas | RF-13 | 2026-12-10 | Não |
| `app/src/main/res/values/strings.xml` | Correção de reticências, © e emojis corrompidos na Fase 1 | Qualidade dos textos em inglês | 2026-12-10 | Sim (parte) |
| `app/src/main/res/color/primary_button_label_color.xml`, `drawable/shape_primary_button_disabled_background.xml`, `values/evox_config.xml` | Estado desabilitado do botão principal legível (texto `#5E5160` sobre `#F3E6EE`) | Contraste/acessibilidade | 2026-12-10 | Não |
| `app/src/main/res/values/evox_config.xml` | Comentário do transporte confirmado (UDP 5060) | Fase 1.1 | 2026-12-10 | Não |
| `app/src/main/res/values/evox_tokens.xml`, `values-night/evox_tokens.xml` | Tokens de cor do layout "Cartões de linha" (PRD 7.1) | Fase 1.2 | 2026-12-10 | Não |
| `app/src/main/res/font/inter_*.ttf`, `poppins_*.ttf`, `app/src/main/assets/licenses/OFL-*.txt` | Fontes Inter/Poppins (licença OFL) e créditos | Fase 1.2 | 2026-12-10 | Não |
| `app/src/main/res/values-*/strings.xml` | Textos das boas-vindas sem promessa de criptografia (todos os idiomas) | Fase 1.2 (A.3) | 2026-12-10 | Não |
| `app/src/main/AndroidManifest.xml`, `ui/main/MainActivity.kt` | Removido o esquema `linphone-config` e o tratamento de intent de provisionamento remoto (fora do escopo v1) | Segurança (A-01) | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/utils/LinphoneUtils.kt` | Provisionamento remoto aceita apenas HTTPS (rejeita `http://` e `file://`) | Segurança (A-01) | 2026-12-10 | Sim (parte) |
| `app/src/main/res/xml/backup_rules.xml`, `xml/data_extraction_rules.xml` | `.linphonerc` e logs (diretório `files`) excluídos de backup e transferência | Segurança (A-03) | 2026-12-10 | Não |
| `app/build.gradle.kts` | Versão EVOX `0.2.1` (`versionCode` `201`) | Versionamento EVOX | 2026-12-10 | Não |
| `app/build.gradle.kts` | Versão EVOX `0.3.0` (`versionCode` `300`) | Versionamento EVOX | 2026-12-10 | Não |
| `app/src/main/res/navigation/call_nav_graph.xml` | Destinos `evoxActiveCallFragment`/`evoxIncomingCallFragment` e ações existentes redirecionadas para eles | Layout "Cartões de linha" (Em chamada) | 2026-12-10 | Não |
| `app/src/main/java/org/linphone/ui/call/CallActivity.kt` | Navegação das telas de chamada para os destinos EVOX | Layout "Cartões de linha" | 2026-12-10 | Não |
| `app/src/main/res/values/evox_tokens.xml`, `values-night/evox_tokens.xml`, `values/evox_styles.xml` | Tokens da tela "Em chamada" e verde do botão Ligar `#15803D` | PRD 7.1 / contraste AA | 2026-12-10 | Não |
| `app/src/main/res/layout*/` (chamadas/contatos) | Endereços de exemplo `sip.linphone.org` trocados por `sip.evox.net.br` | Remover marca Linphone | 2026-12-10 | Não |
| `app/src/main/res/layout*/` (contatos/reuniões) | Valores padrão `Belledonne Comm` e `linphone.com/wjre.fr` esvaziados | Remover marca Linphone | 2026-12-10 | Não |
| `app/src/main/res/layout/welcome_page_1.xml`, `layout-land/welcome_page_1.xml` | Logotipo horizontal EVOX no onboarding | RF-12 | 2026-12-10 | Não |
| `.github/workflows/ci.yml` | Publica o APK debug como artefato | Teste pelo usuário | 2026-12-10 | Não |

## Extensões próprias (código novo, fora do núcleo)

| Pasta/módulo | Propósito |
|---|---|
| `app/src/main/java/org/linphone/ui/assistant/model/EvoxConfig.kt` | Modelo e leitura da configuração EVOX |
| `app/src/main/java/org/linphone/ui/assistant/fragment/EvoxServiceFragment.kt` | Escolha entre Linha EVOX e PABX Empresarial |
| `app/src/main/java/org/linphone/ui/assistant/fragment/EvoxLoginFragment.kt` | Login EVOX somente usuário/senha |
| `app/src/main/java/org/linphone/ui/main/evox/EvoxHomeFragment.kt` | Início "Cartões de linha" (contas, recentes, barra inferior) |
| `app/src/main/java/org/linphone/ui/main/evox/EvoxDialerFragment.kt` | Discador em painel com seleção de linha |
| `app/src/main/java/org/linphone/ui/main/evox/EvoxSettingsFragment.kt` | Configurações EVOX com Aparência (Escuro/Claro) |
| `app/src/main/java/org/linphone/ui/call/evox/EvoxActiveCallFragment.kt` | Tela "Em chamada" EVOX (reaproveita `CurrentCallViewModel` e o teclado DTMF do upstream) |
| `app/src/main/java/org/linphone/ui/call/evox/EvoxIncomingCallFragment.kt` | Chamada recebida com o app aberto (Atender/Recusar) |
| `app/src/main/res/layout/fragment_evox_home.xml`, `dialog_evox_dialer.xml`, `fragment_evox_settings.xml`, `fragment_evox_active_call.xml`, `fragment_evox_incoming_call.xml`, `evox_call_control.xml` | Layouts das telas EVOX |
| `app/src/main/res/layout/assistant_evox_service_fragment.xml`, `assistant_evox_login_fragment.xml` | Layouts do assistente EVOX |
| `app/src/main/res/layout/evox_line_card.xml`, `evox_recent_call_row.xml`, `evox_dialer_key.xml`, `evox_settings_row.xml` | Itens reutilizáveis das telas EVOX |
| `app/src/main/res/values/evox_tokens.xml`, `values-night/evox_tokens.xml`, `values/evox_styles.xml`, `values/evox_layout_strings.xml`, `values-pt-rBR/evox_layout_strings.xml` | Tokens, tipografia e textos das telas EVOX |
| `app/src/main/res/drawable/evox_*.xml`, `res/color/evox_pill_text_color.xml` | Formas, ícones e seletores das telas EVOX |
| `app/src/main/res/drawable-nodpi/evox_logo_horizontal.png`, `evox_symbol.png` | Assets da marca EVOX |

## Configurações de segurança alteradas em relação ao padrão

- `app/google-services.json` removido do versionamento; cada build usa a configuração Firebase da EVOX, que não é
  commitada. Sem o arquivo, o build do upstream desabilita FCM/Crashlytics automaticamente.
- `keystore.properties` do upstream permanece como está; o keystore de release da EVOX não é commitado
  (`app/bc-android.keystore` já está no `.gitignore`).

## Pendências

- [x] Ícone EVOX aplicado (símbolo "e" sobre fundo branco, com camada monocromática).
- [ ] URLs EVOX de termos, privacidade, ajuda e contato (itens ocultos enquanto vazias).
- [ ] STUN/TURN próprio da EVOX (vazio; STUN desligado até existir).
- [x] Transporte/porta confirmados pela EVOX em 2026-12-09: UDP 5060 em `sip.evox.net.br` e `suite.evox.net.br`.
- [ ] Configuração Firebase da EVOX (`google-services.json` do projeto `br.net.evox.softphone`), criada no console
      do Firebase e fornecida localmente/por secret do CI.
- [ ] Assinatura de release da EVOX (keystore próprio, fora do Git).
