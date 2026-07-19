# Jarvis Android App

Assistente pessoal inteligente para Android (Kotlin).

## Funcionalidades
- Voz: reconhecimento de fala (STT) e síntese de voz (TTS)
- IA conversacional: integração com API OpenAI (fallback local)
- Automação: alarmes e notificações
- Visão: detecção de rostos e objetos com ML Kit

## Como compilar

1. Abra o projeto no **Android Studio** (Jarvis no diretório raiz).
2. Sincronize o Gradle.
3. Adicione sua API Key da OpenAI em `ChatManager.kt` (campo `apiKey`).
4. Execute em um dispositivo com Android 7.0+ (API 24+).

## Permissões necessárias
- Microfone
- Câmera
- Internet
- Alarmes e notificações

## Estrutura
- `MainActivity.kt` - Interface e orquestração
- `VoiceAssistant.kt` - Reconhecimento de voz
- `chat/ChatManager.kt` - IA conversacional
- `automation/AutomationManager.kt` - Automação (alarmes/notificações)
- `vision/VisionManager.kt` - Visão computacional (ML Kit)
- `AlarmReceiver.kt` - Broadcast receiver para alarmes
