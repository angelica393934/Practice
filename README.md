# NBSBanking - Android Architecture & Engineering Guide

Welcome to the **NBSBanking** codebase repository. This project is a modern, modular Android application built following Clean Architecture principles, MVVM/MVI design patterns, Jetpack Compose, and advanced enterprise security practices.

---

## 🛠 Tech Stack & Libraries
- **Language**: Kotlin 2.x
- **UI Framework**: Jetpack Compose & Material 3
- **Dependency Injection**: Dagger Hilt
- **Navigation**: Jetpack Navigation 3
- **Asynchronous Processing**: Kotlin Coroutines & Flow (Turbine for testing)
- **Serialization**: Kotlin Serialization (`kotlinx.serialization`)
- **Local Storage**: Jetpack DataStore (Preferences & Secured Preferences)
- **Database**: Room with SQLCipher (Encrypted SQLite)
- **Security**: Google Tink (`AndroidKeysetManager`) & Android Keystore
- **Firebase Services**: Firebase Messaging, Remote Config, Crashlytics, and Analytics

---

## 📦 Multi-Module Project Structure

The project is structured into modular Gradle sub-projects to enforce separation of concerns and build modularity:

| Module Path | Type | Description |
| :--- | :--- | :--- |
| `:app` | Android App | Application entry point (`BankingApp`), UI screens, feature navigation graphs, and Dashboard hub. |
| `:core` | Android Library | Core utilities, DataStore abstractions (`PreferenceDataStore`, `SecuredPreferenceDataStore`), encryption (`TinkEncryptor`), and EventBus. |
| `:coreDatabase` | Android Library | Room database, type converters, and SQLCipher encrypted database support. |
| `:coreNetwork` | Android Library | Retrofit client setup, OkHttp interceptors, SSL pinning, and network configurations. |
| `:membership` | Android Library | Authentication and membership feature flows (Login, Verification Success). |
| `:navigation` | Android Library | Jetpack Navigation 3 extensions, navigation data manager, and global navigation keys (`AppNavKey`). |
| `:components` | Android Library | Shared Jetpack Compose design system components and UI atoms. |
| `:buildLogic` | Non-Android | Custom Gradle convention plugins for feature modules, unit testing, and dependency management. |

---

## 🔄 MVI Architecture & Data Flow (DataSource to Screen)

The application follows the **MVI (Model-View-Intent)** architectural pattern combined with Clean Architecture principles. Data flows unidirectionally from persistence/network down to the UI, and user interactions flow up as intents.

```mermaid
graph TD
    A[DataSource / Remote API & Local DataStore] -->|Flow / Suspend Result| B[Repository / UseCase]
    B -->|State Update| C[MVI ViewModel]
    C -->|StateFlow State| D[Jetpack Compose View Screen]
    D -->|User Action / Intent| C
    C -->|One-time Effect| D
```

### 1. DataSource Layer (Local & Remote)
- **Local Storage**:
  - `PreferenceDataStore` (standard typed preferences using Kotlin Serialization).
  - `SecuredPreferenceDataStore` (encrypted preferences backed by Google Tink & Android Keystore).
  - Room + SQLCipher (encrypted local database).
- **Remote Storage**: Retrofit API services communicating over secure OkHttp channels.
- Data sources emit reactive Kotlin `Flow` streams or suspend results.

### 2. Repository & UseCase
- Repositories abstract data sources, handling caching, decryption, and mapping raw DTOs / models to domain models.
- UseCases encapsulate specific business logic rules and orchestrate single-responsibility operations.

### 3. MVI ViewModel (`BaseMviViewModel`)
- **Intent**: User actions or lifecycle events are sent to the ViewModel via `onIntent(intent)`.
- **Model (State)**: The ViewModel processes intents on background dispatchers (`withIo`, `withDefault`), mutates domain/UI state, and exposes an immutable `StateFlow<UiState>` to the UI.
- **Effect**: One-time UI events (such as showing a Snackbar, navigation triggers, or Toasts) are emitted via a Kotlin `Channel` / `Flow` (`UiEffect`).

### 4. Jetpack Compose View (Screen)
- The Composable screen collects the `StateFlow<UiState>` using `collectAsStateWithLifecycle()` and renders UI declaratively.
- User interactions trigger callbacks that dispatch new `Intent` events back to the ViewModel.
- Side effects (`UiEffect`) are observed via `LaunchedEffect` to display snackbars or handle navigation.

---

## 🔒 Security & Encryption Architecture

### 1. Secured Preferences (`SecuredPreferenceDataStore`)
- Powered by **Google Tink** (`AES256_GCM` AEAD parameters).
- Backed by hardware-enforced **Android Keystore** via `AndroidKeysetManager`.
- Provides encrypted SharedPreferences/DataStore persistence with constant associated data.
- **Anti-Tamper Integrity**: Decryption failures (`GeneralSecurityException: decryption failed` wrapped in `DecryptDataException`) immediately throw security exceptions to prevent tampering and unauthorized access.

### 2. Encrypted Database (SQLCipher)
- SQLite database tables are encrypted at rest using **SQLCipher**.

---

## 💾 Data Management & Storage

### 1. `PreferenceDataStore`
- Typed DataStore preferences wrapper utilizing **Kotlin Serialization**.
- Supports type-safe object keys via `objectPreferencesKey(...)` returning `ObjectPreferenceKey<T>`.

### 2. `InMemoryStorage`
- Concurrent in-memory key-value store backed by `ConcurrentHashMap` and reactive `MutableSharedFlow` emitters for real-time observation.

---

## 🧭 Navigation (Jetpack Navigation 3)
- Built on **Jetpack Navigation 3** with serializable `AppNavKey` destination objects (`LaunchableDestination`, `NavigationDestination`).
- Centralized routing in feature modules (`appNavigation`, `membershipNavigation`, `dashboardNavigation`, `noteNavigation`, etc.).
- Post-login **Dashboard hub** acts as a container providing quick access to all core features (`HomeMvi`, `UserSettings`, `NavDemo`, `Note`, `RandomActivityIdea`).

---

## 🔑 Reusable MPIN Strategy Pattern

The application uses a **Strategy + Dagger Multibinding (`@IntoSet`)** pattern for MPIN operations across modules (`:authorization`, `:transfer`, `:qris`, etc.). The shared MPIN screen (`MpinScreen` and `MpinViewModel`) is completely decoupled from feature-specific domain logic.

```mermaid
classDiagram
    class MpinStrategy {
        <<interface>>
        +purposes: Set~MpinPurpose~
        +isTwoStep: Boolean
        +showTopBackgroundHeader: Boolean
        +getTopBarTitle(step): Int
        +onNextAction(mpin, param): Flow~Any~
        +onSuccess(result, param, emitEffect)
        +onFailed(throwable, param, emitEffect)
        +onBackPressed(step, emitEffect)
    }

    class CreateMpinStrategy {
        +purposes: Set~CREATE_MPIN~
        +isTwoStep: true
        +onNextAction()
    }

    class TransferMpinStrategy {
        +purposes: Set~TRANSFER~
        +showTopBackgroundHeader: true
        +onNextAction()
    }

    class MpinStrategyProvider {
        -strategyMap: Map~MpinPurpose, MpinStrategy~
        +getStrategy(purpose): MpinStrategy
    }

    class MpinViewModel {
        -strategy: MpinStrategy
        +initPurpose(purpose, quoteId, alias)
        +executeMpin(pin)
    }

    MpinStrategy <|.. CreateMpinStrategy
    MpinStrategy <|.. TransferMpinStrategy
    MpinStrategyProvider o--> MpinStrategy : contains Set
    MpinViewModel --> MpinStrategyProvider : resolves strategy
    MpinViewModel --> MpinStrategy : delegates to
```

### Adding a New MPIN Strategy or Purpose (Step-by-Step)

1. **Add `MpinPurpose` value** in `:navigation` (`com.bsb.newmobile.navigation.utils.enums.MpinPurpose.kt`):
   ```kotlin
   @Serializable
   enum class MpinPurpose { CREATE_MPIN, TRANSFER, QRIS, UNSPECIFIED }
   ```
2. **Implement `MpinStrategy`** in your feature module (e.g. `:qris`):
   ```kotlin
   class QrisMpinStrategy @Inject constructor(
       private val confirmQrisUseCase: ConfirmQrisUseCase
   ) : MpinStrategy {
       override val purposes = setOf(MpinPurpose.QRIS)
       override fun getTopBarTitle(step: MpinStep) = R.string.title_enter_mpin
       override fun onNextAction(mpin: String, param: MpinParam): Flow<Any> = flow {
           emit(confirmQrisUseCase(param.quoteId, mpin))
       }
       override suspend fun onSuccess(result: Any, param: MpinParam, emitEffect: suspend (MpinNavEffect) -> Unit) {
           emitEffect(MpinNavEffect.NavigateToAck((result as QrisReceipt).reference))
       }
       override suspend fun onFailed(throwable: Throwable, param: MpinParam, emitEffect: suspend (MpinNavEffect) -> Unit) =
           MpinFailureResult.CustomError(isError = true, errorMessage = throwable.message, autoClearErrorMs = 1500L)
   }
   ```
3. **Register Hilt `@IntoSet` Binding** in your feature's DI module:
   ```kotlin
   @Module
   @InstallIn(SingletonComponent::class)
   abstract class QrisMpinModule {
       @Binds @IntoSet
       abstract fun bindQrisMpinStrategy(impl: QrisMpinStrategy): MpinStrategy
   }
   ```
4. **Navigate to `MpinDestination`**:
   ```kotlin
   backStack.goTo(MpinDestination(purpose = MpinPurpose.QRIS, quoteId = qrisId))
   ```

---

## 📩 Reusable OTP Strategy Pattern

OTP verification follows the same **Strategy + Dagger Multibinding (`@IntoSet`)** pattern as MPIN. The shared `OtpScreen` and `OtpViewModel` (`:authorization`) take their copy, verify/resend calls, success navigation and error mapping from an `OtpStrategy` picked by `OtpPurpose`.

| Purpose | Strategy | Flow | Layout |
| :--- | :--- | :--- | :--- |
| `ACTIVATION` | `ActivationOtpStrategy` (`:authorization`) | Phone number → OTP → Create password | `LEGACY` |
| `TRANSFER` | `TransferOtpStrategy` (`:transfer`) | Transfer Detail → OTP (only when the configurable limit is reached) → MPIN | `STANDARD` |

```mermaid
classDiagram
    class OtpStrategy {
        <<interface>>
        +purposes: Set~OtpPurpose~
        +config: OtpScreenConfig
        +onVerify(otp, param): Any
        +onResend(param): OtpSession
        +onSuccess(result, param): OtpNavEffect
        +onFailed(throwable, param): OtpFailureResult
        +onBackPressed(param): OtpNavEffect
    }

    class ActivationOtpStrategy {
        +purposes: Set~ACTIVATION~
        +layout: LEGACY
    }

    class TransferOtpStrategy {
        +purposes: Set~TRANSFER~
        +layout: STANDARD
    }

    class OtpStrategyProvider {
        -strategyMap: Map~OtpPurpose, OtpStrategy~
        +getStrategy(purpose): OtpStrategy
    }

    class OtpViewModel {
        -strategy: OtpStrategy
        +onIntent(OtpIntent)
    }

    OtpStrategy <|.. ActivationOtpStrategy
    OtpStrategy <|.. TransferOtpStrategy
    OtpStrategyProvider o--> OtpStrategy : contains Set
    OtpViewModel --> OtpStrategyProvider : resolves strategy
    OtpViewModel --> OtpStrategy : delegates to
```

### Adding a New OTP Strategy or Purpose (Step-by-Step)

1. **Add an `OtpPurpose` value** in `:navigation` (`com.bsb.newmobile.navigation.utils.enums.OtpPurpose.kt`).
2. **Implement `OtpStrategy`** in your feature module. New flows use `OtpScreenLayout.STANDARD`; `LEGACY` stays for activation until its redesign is confirmed:
   ```kotlin
   class QrisOtpStrategy @Inject constructor(
       private val verifyQrisOtpUseCase: VerifyQrisOtpUseCase,
       private val resendQrisOtpUseCase: ResendQrisOtpUseCase
   ) : OtpStrategy {
       override val purposes = setOf(OtpPurpose.QRIS)
       override val config = OtpScreenConfig(
           topBarTitleRes = R.string.title_qris_otp,
           instructionRes = R.string.message_qris_otp_instruction,
           highlightPhone = false,
           invalidMessageRes = R.string.error_qris_otp_invalid,
           expiredMessageRes = R.string.error_qris_otp_expired,
           sendFailedMessageRes = coreUiR.string.otp_send_failed,
           preferApiErrorMessage = false,
           layout = OtpScreenLayout.STANDARD
       )
       override suspend fun onVerify(otp: String, param: OtpParam): Any =
           verifyQrisOtpUseCase(param.quoteId, param.otpRef, otp)
       override suspend fun onResend(param: OtpParam): OtpSession =
           resendQrisOtpUseCase(param.quoteId, param.otpRef)
       override fun onSuccess(result: Any, param: OtpParam): OtpNavEffect =
           OtpNavEffect.NavigateToMpin(MpinPurpose.QRIS, param.quoteId, param.alias)
       // onFailed (default: OtpFailureResult.Default) and onBackPressed (default: NavigateBack) are optional
   }
   ```
3. **Register a Hilt `@IntoSet` binding**:
   ```kotlin
   @Module
   @InstallIn(SingletonComponent::class)
   abstract class QrisOtpModule {
       @Binds @IntoSet
       abstract fun bindQrisOtpStrategy(impl: QrisOtpStrategy): OtpStrategy
   }
   ```
4. **Request the OTP, then navigate to `OtpDestination`** with the session from the response:
   ```kotlin
   backStack.goTo(
       OtpDestination(
           purpose = OtpPurpose.QRIS,
           otpRef = session.otpRef,
           maskedPhone = session.maskedPhone,
           expiresIn = session.expiresIn,
           resendIn = session.resendIn,
           quoteId = quoteId
       )
   )
   ```

A new kind of success navigation needs a new `OtpNavEffect` subtype, handled in `entry<OtpDestination>` (`AuthorizationNavigation.kt`). Full guide: [`agents/skills/features/otp_strategy.md`](agents/skills/features/otp_strategy.md).

---

## 🧾 Reusable ACK (Transaction Receipt) Strategy

Every transaction type shares one ACK screen (success / failed / in process). The screen, the MVI ViewModel, the footer buttons, saving/sharing the receipt image and the snackbars live in `:coreUi` (`com.bsb.newmobile.coreui.screen.ack`). A feature only maps its own receipt into an `AckReceipt` and says how to load it, through an `AckStrategy`.

Unlike MPIN and OTP there is **no multibinding, provider or purpose enum**: each ACK destination has its own one-line `@HiltViewModel`, which receives the feature's strategy directly. No feature module depends on another.

| ACK | Module | Destination | Strategy / ViewModel |
| :--- | :--- | :--- | :--- |
| Transfer (normal + scheduled) | `:transfer` | `TransferAckDestination` | `TransferAckStrategy` / `TransferAckViewModel` |
| Virtual Account | `:transaction` | `VirtualAccountAckDestination` | `VirtualAccountAckStrategy` / `VirtualAccountAckViewModel` |

```mermaid
classDiagram
    class AckStrategy {
        <<interface>>
        +load(id): AckReceipt
    }

    class AckViewModel {
        <<open, :coreUi>>
        +onIntent(AckIntent)
    }

    class TransferAckStrategy {
        +load(reference): AckReceipt
    }

    class VirtualAccountAckStrategy {
        +load(transactionId): AckReceipt
    }

    class TransferAckViewModel {
        <<HiltViewModel>>
    }

    class VirtualAccountAckViewModel {
        <<HiltViewModel>>
    }

    class AckRoute {
        <<Composable, :coreUi>>
        save / share / snackbar / back
    }

    AckStrategy <|.. TransferAckStrategy
    AckStrategy <|.. VirtualAccountAckStrategy
    AckViewModel <|-- TransferAckViewModel
    AckViewModel <|-- VirtualAccountAckViewModel
    AckViewModel --> AckStrategy : loads / rechecks with
    AckRoute --> AckViewModel : renders state
```

The screen is driven by `AckReceipt`: a title, status, date and reference, then a list of `AckSection`s (`Party` for recipient/sender, `Details` for label–value rows with an optional total), optional additional info (the "Informasi Tambahan" accordion), banners, a footer note and the footer type (`ByStatus` or `Scheduled`). The saved/shared receipt image is drawn from the same sections by `AckReceiptRenderer`.

### Adding a New ACK (Step-by-Step)

Example: a QRIS payment ACK in `:qris`, on top of an existing `GetQrisReceiptUseCase`.

1. **Map the receipt** in `presentation/ack/QrisAckMapper.kt`. All display decisions live here:
   ```kotlin
   fun QrisReceipt.toAckReceipt(): AckReceipt {
       val status = AckStatus.from(status)
       return AckReceipt(
           id = transactionId,
           status = status,
           title = AckText.Res(status.titleRes()), // your own SUCCESS / FAILED / PENDING titles
           transactedAt = formatTransactionDate(transactionTime),
           reference = referenceNumber,
           failureMessage = failureMessage.takeIf { status == AckStatus.FAILED && it.isNotBlank() }?.let(AckText::Raw),
           sections = listOf(
               AckSection.Party(AckText.Res(R.string.label_qris_merchant), merchantName, AckText.Raw(merchantCity)),
               AckSection.Details(
                   title = AckText.Res(R.string.label_qris_transaction_detail),
                   rows = listOf(
                       AckRow.Amount(AckText.Res(R.string.label_qris_amount), amount),
                       ackFeeRow(AckText.Res(R.string.label_qris_fee), fee), // 0 → "Gratis"
                   ),
                   total = AckRow.Amount(AckText.Res(R.string.label_qris_total), total),
               ),
               AckSection.Party(AckText.Res(R.string.label_qris_sender), sourceAccountName.uppercase(), AckText.Raw(sourceAccountMasked)),
           ),
           footerNote = AckText.Res(CoreUiR.string.ack_message_valid_receipt),
       )
   }
   ```
2. **Implement `AckStrategy`.** `load` runs when the screen opens and on "Perbarui Status":
   ```kotlin
   class QrisAckStrategy @Inject constructor(
       private val getQrisReceiptUseCase: GetQrisReceiptUseCase
   ) : AckStrategy {
       override suspend fun load(id: String): AckReceipt = getQrisReceiptUseCase(id).toAckReceipt()
   }
   ```
3. **Add a one-line ViewModel** (no Hilt module needed):
   ```kotlin
   @HiltViewModel
   class QrisAckViewModel @Inject constructor(strategy: QrisAckStrategy) : AckViewModel(strategy)
   ```
4. **Add a destination** in `:navigation` (`GlobalDestination.kt`):
   ```kotlin
   @Serializable
   data class QrisAckDestination(val transactionId: String, val isFromMpin: Boolean = false) : LaunchableDestination {
       companion object { const val RESULT_KEY = "QrisAckResultKey" }
   }
   ```
5. **Add the nav entry** in the feature's navigation file:
   ```kotlin
   entry<QrisAckDestination> { key ->
       val resultBus = LocalResultEventBus.current
       val goHome = {
           resultBus.sendResult(QrisAckDestination.RESULT_KEY, true)
           backStack.clearAndGoTo(HomeDashboardDestination)
       }
       AckRoute(
           id = key.transactionId,
           viewModel = hiltViewModel<QrisAckViewModel>(),
           isCloseButtonVisible = !key.isFromMpin, // no close button at the end of a payment flow
           onNavigateToHome = goHome,
           onNavigateBack = { if (key.isFromMpin) goHome() else backStack.back() },
       )
   }
   ```
6. **Wire it into the app:** add `QrisAckDestination::class` to `capturableScreens` in `SecureScreenConfig` (and to `SecureScreenPolicyTest`), and listen to `QrisAckDestination.RESULT_KEY` in `HomeDashboardNavigation` to refresh the dashboard.
7. **Coming from MPIN?** `MpinNavEffect.NavigateToAck` always opens the transfer ACK. Add a new `MpinNavEffect` subtype (e.g. `NavigateToQrisAck`) and handle it in `entry<MpinDestination>` (`AuthorizationNavigation.kt`) with `QrisAckDestination(id, isFromMpin = true)`.

Don't copy `AckScreen` or add per-feature flags to `AckReceipt`: a new layout need becomes a new `AckSection` / `AckRow` type, supported in both `AckComponents` and `AckReceiptRenderer`. Add previews that run the real mapper (see `TransferAckPreviews.kt`) and unit-test the mapper and strategy. Full guide: [`agents/skills/features/ack_strategy.md`](agents/skills/features/ack_strategy.md).

---

## 🧪 Testing Strategy
- **Unit Tests**: JUnit4, Kotlin Coroutines Test (`runTest`, `UnconfinedTestDispatcher`), MockK, and Flow testing with Cash App **Turbine**.
- **Datastore Tests**: Isolated in-memory temporary file tests for both standard and secured preference data stores.
- **Encryption Tests**: Verified cryptographic round-trips using Tink AEAD primitives.

---

## 🚀 Getting Started

1. Copy `env.properties.example` to `env.properties` in the project root and fill in the base URLs
   and anonymous session credentials. A flavor can't be built while these are blank. To sign release
   builds, put the flavor's `.jks`
   file in `keystore/` and fill in its `KEYSTORE_*` and `KEY_*` values. Release builds stay unsigned
   while a flavor's whole set is blank.
2. Open the project in **Android Studio**.
3. Sync project with Gradle files.
4. Run `:app:assembleDevDebug` or deploy to a connected Android device/emulator.
