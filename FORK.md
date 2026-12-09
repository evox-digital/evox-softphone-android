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

## Alterações no núcleo (arquivos do projeto-base)

| Arquivo | O que mudou | Motivo | Data | Contribuível ao upstream? |
|---|---|---|---|---|
| `README.md` | Seção de identificação do fork no topo | Transparência GPLv3 | 2026-12-09 | Não (específico do fork) |

## Extensões próprias (código novo, fora do núcleo)

| Pasta/módulo | Propósito |
|---|---|
| — | Nenhuma extensão própria até o momento |

## Configurações de segurança alteradas em relação ao padrão

- `app/google-services.json` (configuração Firebase da Belledonne) será removido do versionamento e incluído no
  `.gitignore`; cada build usa a configuração Firebase da EVOX, que não é commitada.
- `keystore.properties` do upstream permanece como está; o keystore de release da EVOX não é commitado.

## Pendências

- [ ] Ícone definitivo do app (identidade visual da EVOX ainda não definida). Ícone temporário "EVOX" registrado
      no código; ver `docs/PROGRESS.md` do repositório privado.
- [ ] Configuração Firebase da EVOX (`google-services.json` do projeto `br.net.evox.softphone`), criada no console
      do Firebase e fornecida localmente/por secret do CI.
- [ ] Assinatura de release da EVOX (keystore próprio, fora do Git).
