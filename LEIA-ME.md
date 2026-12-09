# Gatinho Teclado (estilo Bongo Cat) — Android, APK nativo

Gatinho que aperta as teclas e mexe o mouse conforme você usa teclado e mouse físicos
no celular/tablet, por cima de qualquer jogo (Roblox, Minecraft, Projeto Grau 2...).

## Como gerar o APK
**Opção A, sem instalar nada (GitHub):**
1. Crie um repositório no GitHub e envie todo o conteúdo desta pasta (inclusive a pasta .github).
2. Aba "Actions" → "Gerar APK" → Run workflow (ou ele roda sozinho a cada envio).
3. Quando terminar, baixe o artefato "gatinho-teclado-apk" (dentro dele está o app-debug.apk).

**Opção B, Android Studio:** abra esta pasta, espere sincronizar e use Build → Build APK(s).

## Como usar
1. Instale o APK (permita "fontes desconhecidas").
2. Abra o app e siga a tela: ativar o serviço em Acessibilidade → Gatinho Teclado.
   No Android 13+, se estiver bloqueado: Informações do app → ⋮ → "Permitir configurações restritas".
3. Conecte teclado/mouse (USB-OTG ou Bluetooth). O gatinho aparece no canto inferior direito.
Para desligar: desative o serviço em Acessibilidade.

## Onde configurar
- Tamanho e posição do gatinho: CatService.kt (larguraDp, alturaDp, margemDp)
- Teclas de cada mão: CatService.kt (maoEsquerda)
- Desenho do gato: CatView.kt

## Como funciona
Usa um Serviço de Acessibilidade, o único jeito do Android entregar teclas físicas a um app
que está em segundo plano. O app não tem permissão de internet: nada é enviado.

## LIMITAÇÕES (importante)
1. Teclado físico: funciona em Android 8+. O teclado da tela não conta.
2. Mouse (movimento e cliques): só no Android 14 ou superior. Em versões mais antigas só as teclas funcionam.
3. Jogos que "prendem" o ponteiro (Minecraft, Roblox) podem não entregar o movimento do mouse; os cliques podem falhar também.
4. Alguns apps e jogos detectam serviço de acessibilidade ligado e podem recusar abrir ou desconfiar.
5. A janela do gatinho não recebe toque e não é arrastável (para não atrapalhar o jogo).
6. A Google Play restringe apps de acessibilidade; este APK é para instalar direto.
7. Esse código NÃO foi compilado nem testado aqui (sem Android SDK). Se o build der erro, mande o texto do erro.
