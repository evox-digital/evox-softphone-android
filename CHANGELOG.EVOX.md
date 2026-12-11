# Changelog — EVOX Fone (Android)

> Este arquivo registra as mudanças do fork EVOX Fone. O `CHANGELOG.md` do upstream permanece intacto.

## [0.3.0] — 2026-12-10

### Adicionado

- Layout "Cartões de linha" (RF-12/RF-14, PRD 7.1): tela Início com cartões das linhas, recentes e barra inferior
  (Início, teclado, Contatos); discador em painel com "Ligar por"; tela "Em chamada" com painel de controles e
  "Desligar" largo; configurações EVOX com Aparência.
- Tela EVOX de chamada recebida com o app aberto (Atender/Recusar).
- Fontes Inter (texto) e Poppins (títulos), com licença OFL nos créditos.
- Tokens de cor dos dois temas, com Escuro como padrão e troca imediata/persistida em Configurações › Aparência.

### Alterado

- Botão "Ligar" com o verde `#15803D` (5,0:1 com texto branco) nos dois temas.
- Tema do upstream reutilizado para claro/escuro; seletores de cor originais ocultados.

## [0.2.1] — 2026-12-10

### Alterado

- `linphone-sdk-android` atualizado da pré-versão `5.5.48-pre.5+687a2d1e8c` para a versão estável `5.5.46`, a mesma
  do app iOS.
- Botão principal desabilitado com contraste legível: texto `#5E5160` sobre `#F3E6EE` (6,15:1).
- Remoção de conta sem link da Belledonne em todos os idiomas traduzidos.

### Corrigido

- Textos em inglês com caracteres corrompidos (reticências, © e emojis) desde a Fase 1.

### Segurança

- Provisionamento remoto: deep link `linphone-config` removido e apenas HTTPS aceito se for reativado.
- `.linphonerc` (credencial SIP/HA1) e logs excluídos de backup em nuvem e transferência entre aparelhos.

## [0.2.0] — 2026-12-10

### Adicionado

- Identidade visual EVOX: ícone, cores primária/secundária/intermediária e logotipo horizontal.
- Assistente EVOX com escolha entre "Linha EVOX" (`sip.evox.net.br`) e "PABX Empresarial"
  (`suite.evox.net.br`), apenas usuário e senha, transporte UDP 5060 configurável em `evox_config.xml`.
- Conta exibida como "serviço - usuário".

### Alterado

- Vídeo, chat, reuniões, conferência, LIME e RLS desligados.
- Domínios, STUN, logs, verificação de versão e links da Belledonne removidos ou desligados.
- Textos visíveis revisados para EVOX Fone.

## [0.1.0] — 2026-12-09

### Adicionado

- Identidade EVOX: `applicationId` `br.net.evox.softphone`, nome exibido "EVOX Fone", ícone temporário e avisos
  de fork no README/FORK.
- Workflow de CI Android (`assembleDebug`, `lint`, `test` e `ktlintCheck`).
- Firebase opcional no build: `google-services.json` não é versionado.

### Alterado

- `linphone-sdk-android` fixado em `5.5.48-pre.5+687a2d1e8c`.
- Versão própria do EVOX: `versionName` `0.1.0` e `versionCode` `100`.
