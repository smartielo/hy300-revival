# Possibilidades futuras de plataforma

Nenhuma opção abaixo faz parte da v0.1.

## AOSP otimizado

Maior controle de processos, privacidade e componentes, mas depende de BSP, kernel, device tree, HALs de vídeo/áudio/projeção, codecs e chaves de assinatura. Sem fontes/drivers, HDMI e keystone podem deixar de funcionar.

## Atualizar o Android existente

Pode recuperar TLS, WebView e compatibilidade de APIs, porém vendor blobs e kernel precisam suportar a nova versão. Uma GSI só é candidata se o aparelho realmente implementar Treble e houver método de recuperação validado.

## ROM personalizada

Pode preservar blobs do fabricante e substituir camadas superiores. Exige mapa de partições, bootloader, AVB, formato de imagens, dump íntegro e ferramenta de unbrick específica da placa.

## Linux embarcado

Útil para mídia/automação especializada, mas apps Android deixam de ser nativos e drivers de projeção, HDMI-in, GPU/VPU, controle remoto e áudio podem não existir no upstream.

## Portões obrigatórios antes de firmware

- identificar placa, SoC, RAM/eMMC e revisão;
- obter dumps verificados por hash de todas as partições críticas;
- documentar modo FEL/MaskROM/fastboot ou equivalente e testar recuperação;
- localizar kernel/device tree/BSP e licenças;
- validar HDMI, projeção, controle remoto, Wi-Fi/Bluetooth, áudio, GPU/VPU e térmica;
- testar primeiro em unidade dedicada, nunca no único aparelho do usuário.
