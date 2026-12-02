# TEIA COSMOS — Documento Técnico

## Sumário Executivo

A Teia Cosmos é uma arquitetura defensiva de contenção e neutralização de ameaças cibernéticas, projetada para atrair, isolar, observar e destruir tráfego malicioso em tempo real. O sistema opera em quatro camadas sequenciais e foi especificado a partir da análise de telemetria pública (FortiGuard Labs, Zscaler ThreatLabz) e dos padrões de ataque IoT, DNS e MQTT dominantes em 2026.

## 1. Objetivos

1. **Atração**: Desviar scans e exploits de IoT, DNS e MQTT para honeypots controlados.
2. **Isolamento**: Conter todo tráfego malicioso em VLAN sem rota de saída.
3. **Observação**: Capturar payloads, TTPs (MITRE ATT&CK) e comportamento completo.
4. **Destruição**: Bloquear permanentemente origens, forçar RST/DROP e alimentar blocklists.

## 2. Arquitetura em Quatro Camadas

### Camada 1 — Atração (Honeypots)
- Serviços falsos: Realtek SDK UDP (porta 54321), Hikvision, TBK DVR, MQTT anônimo (1883/8883).
- Respostas realistas para manter o atacante engajado.
- Redirecionamento de tráfego de scan para o ambiente isolado.

### Camada 2 — Isolamento
- VLAN dedicada sem gateway de saída.
- Firewall com política default DROP.
- NAT invertido apenas para captura de pacotes.

### Camada 3 — Observação
- Full packet capture (tcpdump/Wireshark).
- Extração automática de payload e comandos.
- Classificação de TTP com mapeamento MITRE ATT&CK.
- Correlação com logs DNS (DGA, tunneling, beaconing).

### Camada 4 — Destruição
- Bloqueio imediato do IP de origem.
- Expansão automática para range /24.
- Rate-limit extremo e sessões forçadas a RST.
- Alimentação de blocklist interna e feeds de threat intelligence.

## 3. Requisitos

### Hardware
- Mínimo: 4 vCPU, 8 GB RAM, 100 GB SSD (ambiente de laboratório).
- Recomendado: 8 vCPU, 16 GB RAM, 500 GB NVMe (produção).
- Rede: interface dedicada para honeypot + interface de gerenciamento isolada.

### Software
- SO: Ubuntu Server 24.04 LTS ou Debian 12.
- Honeypots: Conpot, Cowrie, Dionaea (IoT/SCADA), OpenCanary.
- Broker MQTT falso: Mosquitto em modo honeypot.
- Captura: tcpdump, tshark, Suricata (IDS).
- Firewall: nftables ou iptables com regras de DROP e rate-limit.
- Orquestração: Docker Compose para isolamento de containers.

## 4. Fluxo Operacional

1. Atacante escaneia a internet e encontra serviço vulnerável falso.
2. Envia exploit (Realtek UDP, MQTT anônimo, CVE de câmera).
3. O exploit "funciona" — o atacante acredita ter comprometido o alvo.
4. Tráfego é redirecionado para a VLAN isolada (Camada 2).
5. Sistema registra payload, origem, timing e técnica (Camada 3).
6. Conexão é cortada definitivamente (DROP + RST).
7. Origem entra em blacklist permanente + range /24 em rate-limit (Camada 4).

## 5. Métricas de Monitoramento

| Métrica | Descrição |
|---------|----------|
| Sessões capturadas | Total de conexões maliciosas por dia |
| Taxa de destruição | % de sessões neutralizadas sem escape |
| Novos TTPs | Padrões MITRE ATT&CK inéditos detectados |
| Domínios first-seen | Domínios maliciosos recém-registrados |
| Volume DGA | Taxa de NXDOMAIN com alta entropia |
| Tunneling | Subdomínios longos + TXT/NULL excessivos |

## 6. Segurança do Próprio Sistema

- Honeypots em containers isolados (sem acesso à rede host).
- Credenciais do ambiente de gerenciamento rotacionadas.
- Logs assinados e enviados para SIEM externo.
- Atualização automática de assinaturas Suricata/Conpot.
- Segmentação: honeypot, captura e gerenciamento em VLANs distintas.

## 7. Considerações Legais (LGPD)

- Honeypots devem ser declarados em política de segurança da organização.
- Coleta de dados de atacantes (IPs, payloads) deve respeitar LGPD — IPs são dados pessoais.
- Retenção de logs limitada ao necessário para defesa e threat intelligence.
- Não é permitido retaliação ativa (hack-back) — apenas contenção e reporte.
- Em ambiente corporativo, obter aprovação jurídica antes do deploy.

## 8. Roadmap de Implementação (8 Semanas)

### Fase 1 (Semanas 1-2): Fundação
- Provisionar infraestrutura, VLANs e firewall base.
- Deploy do primeiro honeypot (Conpot) em container.

### Fase 2 (Semanas 3-4): Atração e Isolamento
- Adicionar Cowrie, Dionaea e Mosquitto falso.
- Configurar redirecionamento de tráfego e VLAN prisão.

### Fase 3 (Semanas 5-6): Observação
- Integrar Suricata + tcpdump + parser de TTP.
- Correlacionar com logs DNS (DGA/tunneling).

### Fase 4 (Semanas 7-8): Destruição e Automação
- Automatizar bloqueio permanente e rate-limit.
- Alimentar blocklist e gerar relatórios diários.
- Testes de penetração controlados na teia.

---

**Versão:** 1.0 | **Data:** 02/12/2026 | **Autor:** Conrado (jornalista com dois ais) com assistência de Grok/Zagan
