# Voice Note to Smart Summary App

A productivity Android app that converts voice recordings into text, generates smart summaries, and extracts action items.

## Features

- **Voice Recording**: Record audio using device microphone
- **Speech-to-Text**: Convert audio recordings to text transcripts
- **AI Summary**: Generate concise summaries from transcripts
- **Action Items**: Extract actionable tasks from voice notes
- **Local Storage**: All notes saved locally using Room database
- **Clean UI**: Modern Material Design 3 interface

## App Structure

### Screens
1. **Splash Screen**: App branding and initialization (2 seconds)
2. **Home Screen**: List of all saved voice notes
3. **Record Screen**: Audio recording interface with timer
4. **Processing Screen**: Shows progress of speech-to-text and AI processing
5. **Result Screen**: Displays transcript, summary, and action items

### Data Flow
1. User records voice audio
2. Audio is converted to text (Speech-to-Text)
3. Text is processed by AI to generate summary and action items
4. Results are saved to local database
5. User can view and manage all notes

## Architecture

### Data Layer
- **Room Database**: Local storage for voice notes
- **Repository Pattern**: Data access abstraction
- **Entities**: VoiceNote data model

### UI Layer
- **Jetpack Compose**: Modern declarative UI
- **MVVM Pattern**: ViewModels for state management
- **Navigation**: Single-activity architecture with Compose Navigation

### Services
- **Audio Recorder**: Handles microphone recording
- **Speech-to-Text Service**: Converts audio to text
- **AI Service**: Generates summaries and action items

## Technical Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM + Repository Pattern
- **Database**: Room (SQLite)
- **Async**: Coroutines + Flow
- **Navigation**: Compose Navigation
- **Permissions**: Accompanist Permissions

## Setup Instructions

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Run on Android device or emulator

## Permissions Required

- `RECORD_AUDIO`: For voice recording
- `INTERNET`: For future AI API integration
- `READ/WRITE_EXTERNAL_STORAGE`: For audio file management

## Future Enhancements

- **Real Speech-to-Text API**: Integrate Google Speech-to-Text or similar
- **AI Integration**: Connect to GPT-4, Claude, or other AI services
- **Cloud Sync**: Optional cloud backup and sync
- **Urdu Language Support**: Multi-language transcription
- **Share Functionality**: Export and share notes
- **Search**: Search within transcripts and summaries

## MVP Status

This is a functional MVP with:
- Complete UI flow
- Audio recording functionality
- Local data storage
- Placeholder AI processing
- Clean, production-ready architecture

The app is ready for user testing and can be enhanced with real AI services in future iterations.
