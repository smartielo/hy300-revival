# Segurança

## Relatar uma vulnerabilidade

Não publique credenciais, identificadores do aparelho, detalhes de conta ou um exploit funcional em uma issue pública. Use o recurso de relato privado de vulnerabilidade do GitHub quando disponível no repositório.

Inclua versão afetada, impacto, passos mínimos e uma reprodução sanitizada. Não envie firmware, APK proprietário, dump bruto, chave ou token.

## Modelo de segurança

- O launcher não solicita internet, root ou privilégios de sistema.
- O diagnóstico é local e não lê serial, Android ID, MAC, contas ou localização.
- Scripts de diagnóstico e inventário são somente de leitura.
- O script de desempenho força parada/inicia somente o pacote informado e não limpa dados.
- Comandos de desativação ou remoção permanecem exemplos manuais, com restauração documentada.

Essas propriedades devem ser preservadas. Qualquer mudança que amplie permissões ou coleta precisa de justificativa, documentação e revisão explícita.
