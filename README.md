# android-security

Three Android applications exploring mobile security engineering: encrypted local
storage, hardware-backed cryptography, biometric authentication, and input
hardening. All are written in Kotlin against `compileSdk 35`, use ViewBinding, and
follow an MVVM separation of UI, data, and core logic.

## Applications

### MyHealthVault
Personal health-record keeper with encrypted storage at rest.

- `EncryptedSharedPreferences` (androidx.security-crypto) for stored data
- WorkManager-scheduled hydration reminders
- MVVM with Lifecycle and ViewModel

### SecureMessenger
Messaging client built around client-side cryptography.

- AES-256-GCM message encryption, keys generated and held in the Android Keystore
- Biometric unlock (androidx.biometric)
- Root detection before sensitive operations
- Firebase Authentication and Cloud Firestore for identity and sync

### SecureNotesLite
Minimal notes application focused on a clean persistence layer.

- Room database (entity, DAO, repository)
- Input validation on note content
- RecyclerView list with a dedicated editor screen

## Building

Each application is a standalone Gradle project. From its directory:

    ./gradlew assembleDebug

A JDK 11 or newer toolchain is required; the JetBrains Runtime bundled with
Android Studio works.

### SecureMessenger configuration

SecureMessenger connects to Firebase and requires its own
`app/google-services.json`. A template is provided at
`SecureMessenger/app/google-services.json.example`: copy it to
`app/google-services.json` and fill in the values from a Firebase project. The
real file is excluded from version control by design.

## License

Released under the MIT License. See [LICENSE](LICENSE).

— G.M.I
