# TEIA COSMOS — Documento Técnico

**Sistema de Honeypot e Contenção de Ameaças IoT/DNS/MQTT**
**Versão:** 1.0
**Data:** 02/12/2026
**Autor:** Conrado Jornalista

---

## 1. Sumário Executivo

A Teia Cosmos é uma arquitetura defensiva em camadas projetada para atrair, isolar, observar e neutralizar tráfego malicioso, com foco em ameaças IoT, DNS malicioso (DGA, tunneling) e exploits MQTT. O sistema opera em modo de contenção máxima, sem permitir que nenhum pacote malicioso atinja sistemas reais.

## 2. Objetivos

1. **Atração:** Desviar ataques para honeypots realistas
2. **Isolamento:** Conter todo tráfego malicioso em VLAN sem rota de saída
3. **Observação:** Capturar payloads, TTPs e comportamento completo
4. **Destruição:** Bloquear permanentemente origens e ranges agressivos

## 3. Arquitetura em Quatro Camadas

### Camada 1 — Atração
- Honeypots simulando: Realtek SDK (UDP 54321), Hikvision, TBK DVR, MQTT anônimo (1883/8883)
- Respostas realistas para manter o atacante engajado
- Redirecionamento de scans e exploits para o ambiente isolado

### Camada 2 — Isolamento
- VLAN dedicada sem rota de saída
- Firewall com política default DROP
- NAT invertido apenas para captura de tráfego

### Camada 3 — Observação
- Full packet capture (tcpdump/wireshark)
- Extração automática de payload e comandos
- Classificação de TTP mapeada para MITRE ATT&CK
- Correlação com logs DNS (DGA, tunneling, beaconing)

### Camada 4 — Destruição
- Bloqueio imediato do IP de origem
- Expansão automática para range /24
- Rate-limit extremo
- Sessões forçadas a RST/DROP
- Alimentação de blocklist interna

## 4. Requisitos de Hardware e Software

### Hardware Mínimo
- CPU: 4 núcleos
- RAM: 8 GB
- Disco: 100 GB SSD (para captura de pacotes)
- Rede: 2 interfaces (1 WAN, 1 LAN isolada)

### Software
- SO: Debian 12 / Ubuntu 22.04 LTS
- Honeypots: Cowrie, Dionaea, Conpot
- Broker MQTT decoy: Eclipse Mosquitto (configurado como alvo falso)
- Captura: tcpdump, tshark
- Firewall: nftables / iptables
- SIEM leve: Wazuh ou ELK stack simplificado
- DNS: análise com scripts Python (dpkt, scapy)

## 5. Fluxo Operacional

1. Atacante escaneia a internet e encontra serviço vulnerável falso
2. Envia exploit (Realtek UDP, MQTT anônimo, CVE de câmera)
3. Exploit "funciona" — atacante acredita ter comprometido o alvo
4. Tráfego é redirecionado para VLAN isolada
5. Sistema registra payload, origem, timing e técnica
6. Conexão é cortada (DROP + RST)
7. Origem entra em blacklist permanente + range em rate-limit

## 6. Métricas de Monitoramento

| Métrica | Descrição |
|---------|-----------|
| Sessões capturadas | Total de conexões maliciosas por dia |
| IPs bloqueados | Quantidade de origens em blacklist |
| Ranges rate-limited | /24 sob contenção |
| Novos padrões DGA | Domínios first-seen de alta entropia |
| Tunneling detectado | Subdomínios longos + TXT/NULL |
| TTPs novos | Técnicas MITRE ATT&CK inéditas |

## 7. Segurança do Próprio Sistema

- Broker honeypot NUNCA conectado à rede de produção
- Credenciais do honeypot distintas das reais
- Atualização semanal do SO e honeypots
- Segmentação física entre honeypot e sistemas críticos
- Monitoramento de integridade dos próprios honeypots

## 8. Considerações Legais (LGPD)

- Honeypots devem ser declarados em política de segurança
- Coleta de dados de atacantes deve seguir LGPD (dados pessoais de IPs)
- Logs retidos por período definido (sugestão: 90 dias)
- Não é permitido retaliação ativa (hackback) — apenas contenção

## 9. Roadmap de Implementação (8 Semanas)

### Fase 1 (Semanas 1-2): Infraestrutura
- Provisionar VM/servidor, configurar VLAN isolada
- Instalar SO e ferramentas base

### Fase 2 (Semanas 3-4): Honeypots
- Deploy Cowrie (SSH), Conpot (ICS/IoT), Mosquitto decoy
- Configurar redirecionamento de portas

### Fase 3 (Semanas 5-6): Observação
- Full packet capture ativo
- Scripts de detecção DGA e tunneling
- Dashboard básico de métricas

### Fase 4 (Semanas 7-8): Destruição e Automação
- Regras automáticas de bloqueio
- Integração com blocklist
- Testes de penetração controlados
- Relatório diário automatizado

---

**Fim do documento.**
