# Servidor de Tempo

Este projeto implementa um sistema distribuído de sincronização de tempo, onde um servidor confiável fornece a hora exata para múltiplos clientes simultâneos.

## 🚀 Sobre o Projeto

O principal desafio deste trabalho é garantir que o cliente atualize o seu relógio local considerando o **tempo de deslocamento** da mensagem na rede, garantindo uma sincronização precisa.

### Diferenciais da Implementação
- **Dual Protocol:** Versões completas utilizando sockets **TCP** (orientado à conexão) e **UDP** (datagramas).
- **Concorrência:** Uso de **Threads** no servidor para gerenciar diversas requisições e clientes ao mesmo tempo.
- **Compensação de Atraso:** Lógica similar ao NTP (Network Time Protocol) para calcular e ajustar o tempo recebido com base no Round-Trip Time (RTT).

## 🛠️ Funcionalidades

- **Interface Gráfica (GUI):** Visualização dos relógios (local e servidor) e logs de comunicação.
- **Tema do Relógio Customizável:** Interface com diferentes estilos para o relógio com base no horário.
- **Protocolo de Aplicação (APDU):** Definição de unidades de dados específicas para a troca de informações de tempo.

## 📂 Estrutura de Pastas

Seguindo os requisitos da disciplina:
- `/socketTCP`: Implementação do cliente e servidor via TCP.
- `/socketUDP`: Implementação do cliente e servidor via UDP.
- `/fonts` e `/img`: Recursos visuais da interface JavaFX.

## 💻 Tecnologias Utilizadas

- **Linguagem:** Java
- **Interface:** JavaFX (FXML e CSS)
- **Comunicação:** Sockets TCP/UDP e Multi-threading
