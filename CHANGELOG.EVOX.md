# Changelog — EVOX Fone (Android)

> Este arquivo registra as mudanças do fork EVOX Fone. O `CHANGELOG.md` do upstream permanece intacto.

## [0.1.0] — 2026-12-09

### Adicionado

- Identidade EVOX: `applicationId` `br.net.evox.softphone`, nome exibido "EVOX Fone", ícone temporário e avisos
  de fork no README/FORK.
- Workflow de CI Android (`assembleDebug`, `lint`, `test` e `ktlintCheck`).
- Firebase opcional no build: `google-services.json` não é versionado.

### Alterado

- `linphone-sdk-android` fixado em `5.5.48-pre.5+687a2d1e8c`.
- Versão própria do EVOX: `versionName` `0.1.0` e `versionCode` `100`.
