# Syscam - Sistema de Gerenciamento e Monitoramento de Câmeras

Este repositório contém o ecossistema de backend e a arquitetura de infraestrutura do **Syscam**, uma solução robusta, escalável e de alto desempenho para indexação, segurança e streaming de gravações de segurança (CFTV). O sistema gerencia arquivos de vídeo (`.mp4`) organizados por diretórios correspondentes aos IPs dos dispositivos, executa uma varredura inteligente assíncrona para extração de metadados temporais/canais e serve as mídias de forma blindada para uma aplicação frontend em React.

---

## 🛠️ Tecnologias e Dependências do Sistema

### Backend (API)
* **Linguagem:** Java 26 (Gerenciado via SDKMAN)
* **Framework:** Spring Boot v4.0.6
* **Segurança:** Spring Security (Autenticação Stateless baseada em JWT)
* **Arquitetura de Dados:** Camada de DTO estruturada em Java Records com Mappers Manuais.
* **Persistência & ORM:** Hibernate ORM 7.2.12.Final / Spring Data JPA
* **Driver de Banco:** PostgreSQL Driver v42.7.10
* **Pool de Conexão:** HikariCP 7.0.2

### Infraestrutura de Servidor (On-Premises / Edge)
* **Sistema Operacional:** Ubuntu Server 24.04.4 LTS (Kernel 6.8.0)
* **Orquestrador de Serviços:** Systemd (Serviço nativo autônomo daemon)
* **Automação de Tarefas:** Cron (Política de retenção de dados)
* **Roteamento de Borda:** Gateway Intelbras corporativo (Regras estritas de NAT)

---

## 📐 Arquitetura de Fluxo de Dados

1. **Sincronização:** O DVR envia os vídeos via FTP para `/var/syscam/videos/cameras/`.
2. **Varredura (Robô Java):** O `FileScannerService` roda a cada 30 segundos. Ele usa **Regex** no nome dos arquivos (ex: `ch4_principal_...`) para extrair o canal exato (ex: `Câmera 4`) e a data/hora real (`recordingTime`), populando o banco.
3. **Autenticação Stateless:** Backend valida a hash **BCrypt** no banco e emite um Token JWT.
4. **Streaming Seguro:** O frontend consome os dados agrupados por Canal. O filtro do Spring Security valida o token via Query Parameter (`?token=`), garantindo o streaming fluido da tag `<video>`.

---

## 🔌 Referência da API para Frontend

**URL Base:** `http://138.117.192.68:19680/api`

| Método | Endpoint | Autenticação | Descrição |
| :--- | :--- | :--- | :--- |
| **POST** | `/auth/login` | Pública | Emite o crachá de acesso (Token JWT). |
| **GET** | `/cameras` | Protegida (Header) | Lista todos os DVRs indexados no banco. |
| **GET** | `/videos/camera/{id}` | Protegida (Header) | Retorna as mídias da câmera com `channel` e `recordingTime`. |
| **GET** | `/videos/stream/{id}` | Protegida (URL) | Transmite os chunks binários direto do disco. |

> 💡 **Nota de Integração:** O frontend não precisa fazer splits de strings. O agrupamento de abas horizontais e a ordenação cronológica devem ser orientados exclusivamente pelas chaves `channel` e `recordingTime` fornecidas no JSON.

---

## 🖥️ Configuração Linux (syscam.service)

Criado em `/etc/systemd/system/syscam.service`:

[Unit]
Description=Syscam API Backend (Spring Boot)
After=postgresql.service network.target

[Service]
User=suporte
WorkingDirectory=/opt/syscam/backend
ExecStart=/home/suporte/.sdkman/candidates/java/current/bin/java -jar /opt/syscam/backend/syscam-api.jar
SuccessExitStatus=143
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target

## Política de Retenção (Cron Job)
Mantém apenas os últimos 3 dias de vídeos armazenados. No root (`crontab -e`):
0 * * * * find /var/syscam/videos/cameras -type f \( -name "*.mp4" -o -name "*.dav" \) -mtime +3 -delete

---

## 🚀 Guia de Deploy Manual

1. Compilar pacote local:
./mvnw clean package -DskipTests

2. Transferir via SCP (Porta 19698):
scp -P 19698 .\target\demo-0.0.1-SNAPSHOT.jar suporte@192.168.1.131:~/syscam-api.jar

3. Aplicar no Servidor:
sudo mv ~/syscam-api.jar /opt/syscam/backend/
sudo systemctl restart syscam
FIM_DO_ARQUIVO