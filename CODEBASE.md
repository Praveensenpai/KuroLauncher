# CODEBASE.md: KuroLauncher Semantic Digest

> **Notice**: AI-optimized semantic index. Do not write narrative prose. Keep token density high.

## 1. System Topology & Data Flow
```text
Entrypoint ──> CLI/Parser ──> Domain Logic ──> Infra/IO
```

## 2. Global Constraints & Architecture Patterns
- **Primary Language**: Kotlin / Android (Gradle)
- **Architectural Paradigm**: Role-based (domain/, infra/, api/cli/, tui/)
- **Hard Constraints**: <400 lines/file, <60 lines/fn, zero production unwrap(), 0 warnings.
- **Target Distribution**: Linux x86_64 standalone binary

## 3. Module & Interface Skeleton

### `app/src/main/java/com/paisen/kurolauncher/MainActivity.kt` (Role: general, Lines: 327)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/MainActivity.kt
- **Imports**: import android.annotation.SuppressLint, import android.app.Activity, import android.content.BroadcastReceiver, import android.content.Context, import android.content.Intent, import android.content.IntentFilter, import android.content.pm.ActivityInfo, import android.content.pm.LauncherApps, import android.content.pm.ShortcutInfo, import android.content.res.Configuration, import android.os.Build, import android.os.Bundle, import android.provider.Settings, import android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, import androidx.activity.OnBackPressedCallback, import androidx.appcompat.app.AppCompatActivity, import androidx.appcompat.app.AppCompatDelegate, import androidx.lifecycle.ViewModelProvider, import androidx.navigation.NavController, import androidx.navigation.findNavController, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.databinding.ActivityMainBinding, import com.paisen.kurolauncher.helper.AppLockAuthenticator, import com.paisen.kurolauncher.helper.AppLockIntents, import com.paisen.kurolauncher.helper.showToast, import com.paisen.kurolauncher.helper.OlDialog, import com.paisen.kurolauncher.helper.isDefaultLauncher, import com.paisen.kurolauncher.helper.isEinkDisplay, import com.paisen.kurolauncher.helper.isSystemAnimationsDisabled, import com.paisen.kurolauncher.helper.isTablet, import com.paisen.kurolauncher.helper.resetLauncherViaFakeActivity, import com.paisen.kurolauncher.helper.setDefaultPitchBlackWallpaper, import com.paisen.kurolauncher.helper.showLauncherSelector, import com.paisen.kurolauncher.helper.showMessageDialog
- **Types & Enums**:
  ```kotlin
  class MainActivity : AppCompatActivity()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun attachBaseContext(context: Context)
  override fun onCreate(savedInstanceState: Bundle?)
  override fun handleOnBackPressed()
  override fun onReceive(context: Context?, intent: Intent?)
  override fun onResume()
  override fun onPackageRemoved(packageName: String, user: android.os.UserHandle)
  override fun onPackageAdded(packageName: String, user: android.os.UserHandle)
  override fun onPackageChanged(packageName: String, user: android.os.UserHandle)
  override fun onPackagesAvailable(
  override fun onPackagesUnavailable(
  override fun onShortcutsChanged(
  override fun onStop()
  override fun onUserLeaveHint()
  override fun onNewIntent(intent: Intent?)
  override fun onConfigurationChanged(newConfig: Configuration)
  internal fun launchAppIntent(intent: Intent)
  override fun onDestroy()
  override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?)
  ```

### `app/src/main/java/com/paisen/kurolauncher/MainViewModel.kt` (Role: general, Lines: 371)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/MainViewModel.kt
- **Imports**: import android.app.Application, import android.content.ComponentName, import android.content.Context, import android.content.Intent, import android.content.pm.LauncherApps, import android.os.Build, import android.os.UserHandle, import android.os.UserManager, import androidx.lifecycle.AndroidViewModel, import androidx.lifecycle.MutableLiveData, import androidx.lifecycle.viewModelScope, import com.paisen.kurolauncher.data.AppLockRequest, import com.paisen.kurolauncher.data.AppLockStore, import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.helper.SingleLiveEvent, import com.paisen.kurolauncher.helper.formattedTimeSpent, import com.paisen.kurolauncher.helper.getPrivateSpaceApps, import com.paisen.kurolauncher.helper.getPrivateSpaceUserHandle, import com.paisen.kurolauncher.helper.isOlauncherDefault, import com.paisen.kurolauncher.helper.isPackageInstalled, import com.paisen.kurolauncher.helper.isPrivateSpaceLocked, import com.paisen.kurolauncher.helper.loadAllApps, import com.paisen.kurolauncher.helper.mergeSortedApps, import com.paisen.kurolauncher.helper.showToast, import com.paisen.kurolauncher.helper.usageStats.EventLogWrapper, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.Job, import kotlinx.coroutines.launch, import java.util.Calendar
- **Types & Enums**:
  ```kotlin
  class MainViewModel(application: Application) : AndroidViewModel(application)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  internal fun shouldRefreshScreenTime(
  fun selectedApp(appModel: AppModel, flag: Int)
  internal fun isAppLocked(app: AppModel): Boolean = appLocks.isLocked(app)
  internal fun toggleAppLock(app: AppModel)
  internal fun finishAppLockRequest(request: AppLockRequest)
  fun firstOpen(value: Boolean)
  fun refreshHome(appCountUpdated: Boolean)
  fun toggleDateTime()
  fun getAppList()
  fun getHiddenApps()
  fun isOlauncherDefault()
  fun updateHomeAlignment(gravity: Int)
  fun getTodaysScreenTime()
  fun getPrivateSpaceAppList()
  fun openPrivateSpaceSettings()
  fun togglePrivateSpaceLock()
  fun setDefaultClockApp()
  ```

### `app/src/main/java/com/paisen/kurolauncher/MainViewModelSlots.kt` (Role: general, Lines: 84)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/MainViewModelSlots.kt
- **Imports**: import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.data.Prefs
- **Types & Enums**:
  ```kotlin
  private data class SwipeSlotData(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  internal fun Prefs.saveHomeSlot(appModel: AppModel, position: Int): Boolean
  internal fun Prefs.saveSwipeSlot(appModel: AppModel, isLeft: Boolean): Boolean
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/AppLockPolicy.kt` (Role: general, Lines: 13)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/AppLockPolicy.kt
- **Types & Enums**:
  ```kotlin
  internal object AppLockPolicy
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun identity(packageName: String, user: String): String = "$packageName|$user"
  fun isLocked(lockedApps: Set<String>, packageName: String, user: String): Boolean
  fun setLocked(lockedApps: Set<String>, packageName: String, user: String, locked: Boolean): Set<String>
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/AppLockRequest.kt` (Role: general, Lines: 8)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/AppLockRequest.kt
- **Types & Enums**:
  ```kotlin
  internal sealed interface AppLockRequest
  data class Launch(override val app: AppModel) : AppLockRequest
  data class Change(override val app: AppModel, val locked: Boolean) : AppLockRequest
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/AppLockSession.kt` (Role: general, Lines: 32)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/AppLockSession.kt
- **Types & Enums**:
  ```kotlin
  internal class AppLockSession
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun begin(onApproved: () -> Unit): Boolean
  fun cancel()
  fun finish(approved: Boolean)
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/AppLockStore.kt` (Role: general, Lines: 23)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/AppLockStore.kt
- **Imports**: import android.content.Context
- **Types & Enums**:
  ```kotlin
  internal class AppLockStore(context: Context)
  private companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun isLocked(app: AppModel): Boolean = isLocked(app.appPackage, app.user.toString())
  fun isLocked(packageName: String, user: String): Boolean
  fun setLocked(app: AppModel, locked: Boolean): Boolean
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/AppModel.kt` (Role: general, Lines: 52)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/AppModel.kt
- **Imports**: import android.os.UserHandle, import java.text.CollationKey
- **Types & Enums**:
  ```kotlin
  sealed class AppModel : Comparable<AppModel>
  data class App(
  data class PinnedShortcut(
  data class PrivateSpaceHeader(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun compareTo(other: AppModel): Int = when
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/Constants.kt` (Role: general, Lines: 94)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/Constants.kt
- **Types & Enums**:
  ```kotlin
  object Constants
  object Key
  object Dialog
  object DateTime
  object TextCase
  object TextTone
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun isTimeVisible(dateTimeVisibility: Int): Boolean
  fun isDateVisible(dateTimeVisibility: Int): Boolean
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/DrawerCharacterModel.kt` (Role: general, Lines: 6)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/DrawerCharacterModel.kt
- **Types & Enums**:
  ```kotlin
  data class DrawerCharacterModel(
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/Prefs.kt` (Role: general, Lines: 237)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/Prefs.kt
- **Imports**: import android.content.Context, import android.content.SharedPreferences, import android.view.Gravity, import androidx.appcompat.app.AppCompatDelegate, import androidx.core.content.edit, import kotlin.properties.ReadWriteProperty, import kotlin.reflect.KProperty
- **Types & Enums**:
  ```kotlin
  class Prefs(context: Context)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun getValue(thisRef: Any?, property: KProperty<*>): Boolean = prefs.getBoolean(key, default)
  override fun setValue(thisRef: Any?, property: KProperty<*>, value: Boolean) = prefs.edit
  override fun getValue(thisRef: Any?, property: KProperty<*>): Int = prefs.getInt(key, default)
  override fun setValue(thisRef: Any?, property: KProperty<*>, value: Int) = prefs.edit
  override fun getValue(thisRef: Any?, property: KProperty<*>): Long = prefs.getLong(key, default)
  override fun setValue(thisRef: Any?, property: KProperty<*>, value: Long) = prefs.edit
  override fun getValue(thisRef: Any?, property: KProperty<*>): Float = prefs.getFloat(key, default)
  override fun setValue(thisRef: Any?, property: KProperty<*>, value: Float) = prefs.edit
  override fun getValue(thisRef: Any?, property: KProperty<*>): String = prefs.getString(key, default).toString()
  override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) = prefs.edit
  override fun getValue(thisRef: Any?, property: KProperty<*>): String? = prefs.getString(key, "").toString()
  override fun setValue(thisRef: Any?, property: KProperty<*>, value: String?) = prefs.edit
  fun getAppName(location: Int): String
  fun getAppPackage(location: Int): String
  fun getAppActivityClassName(location: Int): String
  fun getAppUser(location: Int): String
  fun getShortcutId(location: Int): String
  fun getIsShortcut(location: Int): Boolean
  fun setAppActivityClassName(location: Int, activityClassName: String)
  internal fun clearHomeSlot(location: Int)
  internal fun setHomeSlot(
  fun updateAppActivityClassName(packageName: String, activityClassName: String)
  fun getAppRenameLabel(appPackage: String): String = prefs.getString(appPackage, "").toString()
  fun setAppRenameLabel(appPackage: String, renameLabel: String) = prefs.edit
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/PrefsKeys.kt` (Role: general, Lines: 145)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/PrefsKeys.kt
- **Types & Enums**:
  ```kotlin
  internal object PrefsKeys
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun appNameKey(location: Int): String? = when (location)
  fun appPackageKey(location: Int): String? = when (location)
  fun appActivityKey(location: Int): String? = when (location)
  fun appUserKey(location: Int): String? = when (location)
  fun isShortcutKey(location: Int): String? = when (location)
  fun shortcutIdKey(location: Int): String? = when (location)
  ```

### `app/src/main/java/com/paisen/kurolauncher/data/ShortcutIdentity.kt` (Role: general, Lines: 4)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/data/ShortcutIdentity.kt
- **Public Functions & Signatures**:
  ```kotlin
  fun shortcutIdentity(packageName: String, shortcutId: String, user: String): String
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/AppFilterHelper.kt` (Role: utils, Lines: 7)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/AppFilterHelper.kt
- **Imports**: import com.paisen.kurolauncher.data.AppModel
- **Types & Enums**:
  ```kotlin
  interface AppFilterHelper
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun onAppFiltered(items:List<AppModel>)
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/AppLockAuthenticator.kt` (Role: utils, Lines: 64)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/AppLockAuthenticator.kt
- **Imports**: import android.app.KeyguardManager, import android.os.Build, import androidx.biometric.BiometricManager, import androidx.biometric.BiometricPrompt, import androidx.core.content.ContextCompat, import androidx.fragment.app.FragmentActivity, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.AppLockSession
- **Types & Enums**:
  ```kotlin
  internal class AppLockAuthenticator(
  object : BiometricPrompt.AuthenticationCallback()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult)
  override fun onAuthenticationError(errorCode: Int, errString: CharSequence)
  fun authenticate(title: String, action: () -> Unit)
  fun cancel()
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/AppLockIntents.kt` (Role: utils, Lines: 27)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/AppLockIntents.kt
- **Imports**: import android.content.Context, import android.content.Intent, import android.content.pm.PackageManager, import android.os.Process, import com.paisen.kurolauncher.MainActivity, import com.paisen.kurolauncher.data.AppLockStore
- **Types & Enums**:
  ```kotlin
  internal object AppLockIntents
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun requiresAuthentication(context: Context, intent: Intent): Boolean
  internal fun Context.launchKuroAppIntent(intent: Intent)
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/AppUsageStats.kt` (Role: utils, Lines: 21)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/AppUsageStats.kt
- **Imports**: import android.os.Build, import androidx.annotation.RequiresApi
- **Types & Enums**:
  ```kotlin
  class AppUsageStats(
  class AppUsageStatsBucket
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun addTotalTime()
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/Dialogs.kt` (Role: utils, Lines: 124)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/Dialogs.kt
- **Imports**: import android.content.Context, import android.view.Gravity, import android.view.LayoutInflater, import android.view.Menu, import android.view.MenuItem, import android.view.View, import android.view.ViewGroup, import android.view.WindowManager, import androidx.annotation.MenuRes, import androidx.annotation.StringRes, import androidx.appcompat.app.AlertDialog, import androidx.appcompat.widget.PopupMenu, import androidx.core.view.isVisible, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.databinding.DialogBaseBinding
- **Types & Enums**:
  ```kotlin
  class OlDialog(context: Context) : AlertDialog(context)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun View.showPopupMenu(
  fun showRespectingStatusBar()
  override fun dismiss()
  fun Context.createDialog(
  fun Context.showMessageDialog(
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/Extensions.kt` (Role: utils, Lines: 235)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/Extensions.kt
- **Imports**: import android.app.Activity, import android.app.AppOpsManager, import android.app.SearchManager, import android.app.role.RoleManager, import android.content.ComponentName, import android.content.Context, import android.content.Intent, import android.content.pm.LauncherApps, import android.content.pm.PackageManager, import android.content.res.Resources, import android.net.Uri, import android.os.Build, import android.os.UserHandle, import android.provider.Settings, import android.telephony.TelephonyManager, import android.view.View, import android.view.Window, import android.view.WindowInsets, import android.view.WindowManager, import android.view.inputmethod.InputMethodManager, import androidx.annotation.RequiresApi, import com.paisen.kurolauncher.BuildConfig, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.Constants, import java.util.Calendar, import java.util.Locale
- **Public Functions & Signatures**:
  ```kotlin
  fun Window.showStatusBar()
  fun Window.hideStatusBar()
  fun View.hideKeyboard()
  fun View.showKeyboard(show: Boolean = true)
  fun Activity.showLauncherSelector(requestCode: Int)
  fun Context.resetDefaultLauncher()
  fun Context.isDefaultLauncher(): Boolean
  fun Context.resetLauncherViaFakeActivity()
  fun Context.openSearch(query: String? = null)
  fun Context.isEinkDisplay(): Boolean
  fun Context.isSystemAnimationsDisabled(): Boolean
  fun Context.isPackageInstalled(packageName: String, userHandle: UserHandle = android.os.Process.myUserHandle()): Boolean
  fun Context.isCountryIn(): Boolean
  fun Context.appUsagePermissionGranted(): Boolean
  fun Context.formattedTimeSpent(timeSpent: Long): String
  fun Long.convertEpochToMidnight(): Long
  fun Long.isDaySince(): Int = ((System.currentTimeMillis().convertEpochToMidnight() - this.convertEpochToMidnight())
  fun Long.hasBeenDays(days: Int): Boolean
  fun Long.hasBeenHours(hours: Int): Boolean
  fun Long.hasBeenMinutes(minutes: Int): Boolean
  fun Int.dpToPx(): Int
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/FakeHomeActivity.kt` (Role: utils, Lines: 12)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/FakeHomeActivity.kt
- **Imports**: import android.os.Bundle, import androidx.appcompat.app.AppCompatActivity, import com.paisen.kurolauncher.R
- **Types & Enums**:
  ```kotlin
  class FakeHomeActivity : AppCompatActivity()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreate(savedInstanceState: Bundle?)
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/JapaneseKanaData.kt` (Role: utils, Lines: 193)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/JapaneseKanaData.kt
- **Types & Enums**:
  ```kotlin
  object JapaneseKanaData
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/JapaneseSearchHelper.kt` (Role: utils, Lines: 330)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/JapaneseSearchHelper.kt
- **Imports**: import java.util.Locale
- **Types & Enums**:
  ```kotlin
  object JapaneseSearchHelper
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun isHiragana(c: Char): Boolean = c in '\u3041'..'\u3096'
  fun isKatakana(c: Char): Boolean = c in '\u30A1'..'\u30FA' || c == 'ー'
  fun isKana(c: Char): Boolean = isHiragana(c) || isKatakana(c)
  fun isKanji(c: Char): Boolean = c in '\u4E00'..'\u9FAF' || c in '\u3400'..'\u4DBF'
  fun containsJapanese(text: String): Boolean = text.any
  fun hiraganaToKatakana(text: String): String
  fun katakanaToHiragana(text: String): String
  fun kanaToRomaji(input: String): List<String>
  fun romajiToKana(query: String): Pair<String, String>
  fun extractPackageKeywords(packageName: String): List<String>
  fun generateSearchTerms(label: String, packageName: String): List<String>
  fun getJapaneseMatchScore(appLabel: String, searchTerms: List<String>, query: String): Int?
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/MyAccessibilityService.kt` (Role: utils, Lines: 45)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/MyAccessibilityService.kt
- **Imports**: import android.accessibilityservice.AccessibilityService, import android.content.Intent, import android.os.Build, import android.view.accessibility.AccessibilityEvent, import android.view.accessibility.AccessibilityNodeInfo, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.Prefs
- **Types & Enums**:
  ```kotlin
  class MyAccessibilityService : AccessibilityService()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int
  override fun onServiceConnected()
  override fun onAccessibilityEvent(event: AccessibilityEvent)
  override fun onInterrupt()
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/PinItemActivity.kt` (Role: utils, Lines: 61)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/PinItemActivity.kt
- **Imports**: import android.content.pm.LauncherApps, import android.os.Build, import android.os.Bundle, import androidx.annotation.RequiresApi, import androidx.appcompat.app.AppCompatActivity, import com.paisen.kurolauncher.R
- **Types & Enums**:
  ```kotlin
  class PinItemActivity : AppCompatActivity()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreate(savedInstanceState: Bundle?)
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/SingleLiveEvent.kt` (Role: utils, Lines: 36)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/SingleLiveEvent.kt
- **Imports**: import android.util.Log, import androidx.annotation.MainThread, import androidx.lifecycle.LifecycleOwner, import androidx.lifecycle.MutableLiveData, import androidx.lifecycle.Observer, import java.util.concurrent.atomic.AtomicBoolean
- **Types & Enums**:
  ```kotlin
  class SingleLiveEvent<T> : MutableLiveData<T>()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun observe(owner: LifecycleOwner, observer: Observer<in T>)
  override fun setValue(t: T?)
  fun call()
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/SystemUtils.kt` (Role: utils, Lines: 238)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/SystemUtils.kt
- **Imports**: import android.annotation.SuppressLint, import android.content.ClipData, import android.content.ClipboardManager, import android.content.Context, import android.content.Intent, import android.content.pm.ApplicationInfo, import android.content.pm.LauncherApps, import android.content.res.Configuration, import android.content.res.Configuration.UI_MODE_NIGHT_YES, import android.net.Uri, import android.os.Build, import android.os.UserHandle, import android.os.VibrationEffect, import android.os.Vibrator, import android.os.VibratorManager, import android.provider.AlarmClock, import android.provider.CalendarContract, import android.provider.MediaStore, import android.provider.Settings, import android.util.Log, import android.util.TypedValue, import android.view.HapticFeedbackConstants, import android.view.View, import androidx.annotation.AttrRes, import androidx.annotation.ColorInt, import androidx.annotation.RequiresApi, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs
- **Public Functions & Signatures**:
  ```kotlin
  fun expandNotificationDrawer(context: Context)
  fun openDialerApp(context: Context)
  fun openCameraApp(context: Context)
  fun openAlarmApp(context: Context)
  fun openCalendar(context: Context)
  fun isAccessServiceEnabled(context: Context): Boolean
  fun Context.isDarkThemeOn(): Boolean
  fun Context.copyToClipboard(text: String)
  fun Context.openUrl(url: String)
  fun Context.isSystemApp(packageName: String, user: UserHandle? = null): Boolean
  fun Context.uninstall(packageName: String)
  fun Context.getColorFromAttr(
  fun Context.deletePinnedShortcut(packageName: String, shortcutIdToDelete: String, user: UserHandle)
  fun String.formatTextCase(textCase: Int): String = when (textCase)
  fun View?.triggerHapticFeedback(context: Context)
  fun Context.getTextToneColor(): Int
  fun getTextToneColor(percent: Int): Int
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/UpdateChecker.kt` (Role: utils, Lines: 87)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/UpdateChecker.kt
- **Imports**: import com.paisen.kurolauncher.data.Constants, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.withContext, import org.json.JSONObject, import java.net.HttpURLConnection, import java.net.URL
- **Types & Enums**:
  ```kotlin
  sealed class UpdateCheckResult
  data class UpdateAvailable(val latestVersion: String, val releaseUrl: String) : UpdateCheckResult()
  data class UpToDate(val currentVersion: String) : UpdateCheckResult()
  data object Error : UpdateCheckResult()
  object UpdateChecker
  ```
- **Public Functions & Signatures**:
  ```kotlin
  suspend fun checkLatestRelease(currentVersion: String): UpdateCheckResult = withContext(Dispatchers.IO)
  fun isNewerVersion(latest: String, current: String): Boolean
  fun formatVersion(version: String): String
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/Utils.kt` (Role: utils, Lines: 293)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/Utils.kt
- **Imports**: import android.content.Context, import android.content.Intent, import android.content.pm.LauncherApps, import android.os.Build, import android.os.UserHandle, import android.os.UserManager, import android.widget.Toast, import androidx.annotation.RequiresApi, import androidx.appcompat.app.AppCompatDelegate, import com.paisen.kurolauncher.BuildConfig, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.data.shortcutIdentity, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.withContext, import java.text.Collator
- **Types & Enums**:
  ```kotlin
  data class CachedApps(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun Context.showToast(message: String?, duration: Int = Toast.LENGTH_SHORT)
  fun Context.showToast(stringResource: Int, duration: Int = Toast.LENGTH_SHORT)
  suspend fun loadAllApps(
  internal fun mergeSortedApps(regular: List<AppModel>, hidden: List<AppModel>): List<AppModel>
  fun isPackageInstalled(context: Context, packageName: String, userString: String): Boolean
  fun isPrivateSpaceProfile(context: Context, userHandle: UserHandle): Boolean
  fun isPrivateSpaceLocked(context: Context, userHandle: UserHandle): Boolean
  fun getPrivateSpaceUserHandle(context: Context): UserHandle?
  suspend fun getPrivateSpaceApps(
  fun getUserHandleFromString(context: Context, userHandleString: String): UserHandle
  fun isOlauncherDefault(context: Context): Boolean
  fun getDefaultLauncherPackage(context: Context): String
  fun getChangedAppTheme(context: Context, currentAppTheme: Int): Int
  fun openAppInfo(context: Context, userHandle: UserHandle, packageName: String): Boolean
  internal fun resolveAppLabel(context: Context, appPackage: String, user: UserHandle): String
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/WallpaperUtils.kt` (Role: utils, Lines: 212)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/WallpaperUtils.kt
- **Imports**: import android.app.WallpaperManager, import android.content.Context, import android.content.res.Configuration, import android.graphics.Bitmap, import android.graphics.BitmapFactory, import android.graphics.Canvas, import android.graphics.ImageDecoder, import android.graphics.Matrix, import android.graphics.Paint, import android.graphics.Point, import android.net.Uri, import android.os.Build, import android.util.DisplayMetrics, import android.view.WindowManager, import androidx.core.graphics.createBitmap, import com.paisen.kurolauncher.R, import kotlinx.coroutines.Dispatchers, import kotlinx.coroutines.withContext, import kotlin.math.ceil, import kotlin.math.pow, import kotlin.math.sqrt
- **Public Functions & Signatures**:
  ```kotlin
  fun setDefaultPitchBlackWallpaper(context: Context)
  fun setPlainWallpaper(context: Context, color: Int)
  internal fun calculateSampleSize(
  internal fun calculateTargetDimensions(
  suspend fun getWallpaperBitmap(originalImage: Bitmap, width: Int, height: Int): Bitmap
  suspend fun setWallpaperFromUri(appContext: Context, uri: Uri): Boolean
  fun getScreenDimensions(context: Context): Pair<Int, Int>
  fun isTablet(context: Context): Boolean
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/WindowBlur.kt` (Role: utils, Lines: 95)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/WindowBlur.kt
- **Imports**: import android.animation.ValueAnimator, import android.os.Build, import android.view.View, import android.view.Window, import android.view.WindowManager, import android.view.animation.DecelerateInterpolator, import androidx.annotation.RequiresApi, import com.paisen.kurolauncher.R, import java.util.function.Consumer, import kotlin.math.abs
- **Types & Enums**:
  ```kotlin
  class WindowBlur(private val window: Window)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun fadeIn()
  fun fadeOut(onEnd: () -> Unit)
  override fun onViewAttachedToWindow(v: View) = Unit
  override fun onViewDetachedFromWindow(v: View)
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/usageStats/ComponentForegroundStat.kt` (Role: utils, Lines: 28)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/usageStats/ComponentForegroundStat.kt
- **Imports**: import java.util.Date
- **Types & Enums**:
  ```kotlin
  data class ComponentForegroundStat(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun toString(): String
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/usageStats/EventLogWrapper.kt` (Role: utils, Lines: 391)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/usageStats/EventLogWrapper.kt
- **Imports**: import android.app.ActivityManager, import android.app.usage.UsageEvents, import android.app.usage.UsageStatsManager, import android.content.Context, import android.icu.util.Calendar, import android.util.Log, import java.util.concurrent.TimeUnit, import java.util.function.BiConsumer, import kotlin.math.max, import kotlin.math.min
- **Types & Enums**:
  ```kotlin
  class EventLogWrapper(private val context: Context)
  private data class AppClass(val packageName: String, val className: String?)
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun getForegroundStatsByTimestamps(start: Long, end: Long): List<ComponentForegroundStat>
  fun getForegroundStatsByRelativeDay(offset: Int): List<ComponentForegroundStat>
  fun getForegroundStatsByPartialDay(start: Long): List<ComponentForegroundStat>
  fun aggregateForegroundStats(
  fun getAllSimpleUsageStats(daySince: Long, endConsumer: BiConsumer<String, Long>): List<SimpleUsageStat>
  fun getIncrementalSimpleUsageStats(timestamp: Long, endConsumer: BiConsumer<String, Long>): List<SimpleUsageStat>
  fun aggregateSimpleUsageStats(usageStats: List<SimpleUsageStat>): Long
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/usageStats/SimpleUsageStat.kt` (Role: utils, Lines: 48)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/usageStats/SimpleUsageStat.kt
- **Imports**: import android.app.usage.UsageStats, import android.icu.util.Calendar, import java.util.concurrent.TimeUnit
- **Types & Enums**:
  ```kotlin
  data class SimpleUsageStat(
  companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun asSimpleStats(usageStats: List<UsageStats>): List<SimpleUsageStat>
  ```

### `app/src/main/java/com/paisen/kurolauncher/helper/usageStats/UnmatchedCloseEventGuardian.kt` (Role: utils, Lines: 65)
- **Responsibility**: Core utils logic in app/src/main/java/com/paisen/kurolauncher/helper/usageStats/UnmatchedCloseEventGuardian.kt
- **Imports**: import android.app.usage.UsageEvents, import android.app.usage.UsageStatsManager, import android.util.Log
- **Types & Enums**:
  ```kotlin
  class UnmatchedCloseEventGuardian(private val usageStatsManager: UsageStatsManager)
  companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun test(event: UsageEvents.Event, queryStart: Long): Boolean
  ```

### `app/src/main/java/com/paisen/kurolauncher/listener/DeviceAdmin.kt` (Role: general, Lines: 19)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/listener/DeviceAdmin.kt
- **Imports**: import android.app.admin.DeviceAdminReceiver, import android.content.Context, import android.content.Intent, import android.widget.Toast, import com.paisen.kurolauncher.R
- **Types & Enums**:
  ```kotlin
  class DeviceAdmin : DeviceAdminReceiver()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun onEnabled(intent: Intent?, context: Context)
  fun onDisabled(intent: Intent?, context: Context)
  ```

### `app/src/main/java/com/paisen/kurolauncher/listener/OnSwipeTouchListener.kt` (Role: general, Lines: 86)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/listener/OnSwipeTouchListener.kt
- **Imports**: import android.content.Context, import android.view.GestureDetector, import android.view.GestureDetector.SimpleOnGestureListener, import android.view.MotionEvent, import android.view.View, import android.view.View.OnTouchListener, import kotlin.math.abs
- **Types & Enums**:
  ```kotlin
  internal open class OnSwipeTouchListener(c: Context?) : OnTouchListener
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onTouch(view: View, motionEvent: MotionEvent): Boolean
  override fun onDown(e: MotionEvent): Boolean
  override fun onSingleTapUp(e: MotionEvent): Boolean
  override fun onDoubleTap(e: MotionEvent): Boolean
  override fun onLongPress(e: MotionEvent)
  override fun onFling(
  open fun onSwipeRight()
  open fun onSwipeLeft()
  open fun onSwipeUp()
  open fun onSwipeDown()
  open fun onLongClick()
  open fun onDoubleClick()
  open fun onTripleClick()
  open fun onClick()
  ```

### `app/src/main/java/com/paisen/kurolauncher/listener/ViewSwipeTouchListener.kt` (Role: general, Lines: 75)
- **Responsibility**: Core general logic in app/src/main/java/com/paisen/kurolauncher/listener/ViewSwipeTouchListener.kt
- **Imports**: import android.content.Context, import android.view.GestureDetector, import android.view.GestureDetector.SimpleOnGestureListener, import android.view.MotionEvent, import android.view.View, import android.view.View.OnTouchListener, import kotlin.math.abs
- **Types & Enums**:
  ```kotlin
  internal open class ViewSwipeTouchListener(c: Context?, v: View) : OnTouchListener
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onTouch(view: View, motionEvent: MotionEvent): Boolean
  override fun onDown(e: MotionEvent): Boolean
  override fun onSingleTapUp(e: MotionEvent): Boolean
  override fun onLongPress(e: MotionEvent)
  override fun onFling(
  open fun onSwipeRight()
  open fun onSwipeLeft()
  open fun onSwipeUp()
  open fun onSwipeDown()
  open fun onLongClick(view: View)
  open fun onClick(view: View)
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/AppDrawerAdapter.kt` (Role: tui, Lines: 229)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/AppDrawerAdapter.kt
- **Imports**: import android.view.LayoutInflater, import android.view.ViewGroup, import android.widget.Filter, import android.widget.Filterable, import androidx.recyclerview.widget.DiffUtil, import androidx.recyclerview.widget.ListAdapter, import androidx.recyclerview.widget.RecyclerView, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.databinding.AdapterAppDrawerBinding, import com.paisen.kurolauncher.databinding.AdapterPrivateSpaceHeaderBinding
- **Types & Enums**:
  ```kotlin
  class AppDrawerAdapter(
  companion object
  class PrivateSpaceHeaderViewHolder(private val binding: AdapterPrivateSpaceHeaderBinding) :
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun areItemsTheSame(oldItem: AppModel, newItem: AppModel): Boolean = when
  override fun areContentsTheSame(oldItem: AppModel, newItem: AppModel): Boolean
  override fun getItemViewType(position: Int): Int
  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder
  override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int)
  override fun getFilter(): Filter = this.appFilter
  override fun performFiltering(charSearch: CharSequence?): FilterResults
  override fun publishResults(constraint: CharSequence?, results: FilterResults?)
  fun setAppList(apps: List<AppModel>)
  fun removeAppItem(appModel: AppModel)
  fun refreshLock(app: AppModel)
  fun launchFirstInList()
  fun bind(
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/AppDrawerFragment.kt` (Role: tui, Lines: 394)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/AppDrawerFragment.kt
- **Imports**: import android.content.Context, import android.os.Build, import android.os.Bundle, import android.os.Process, import android.text.Spannable, import android.view.LayoutInflater, import android.view.View, import android.view.ViewGroup, import android.view.animation.AnimationUtils, import android.view.inputmethod.BaseInputConnection, import android.view.inputmethod.InputMethodManager, import android.widget.TextView, import androidx.activity.OnBackPressedCallback, import androidx.appcompat.widget.SearchView, import androidx.fragment.app.activityViewModels, import androidx.navigation.fragment.findNavController, import androidx.recyclerview.widget.LinearLayoutManager, import androidx.recyclerview.widget.RecyclerView, import androidx.recyclerview.widget.RecyclerView.Recycler, import com.paisen.kurolauncher.MainViewModel, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.databinding.FragmentAppDrawerBinding, import com.paisen.kurolauncher.helper.JapaneseSearchHelper, import com.paisen.kurolauncher.helper.deletePinnedShortcut, import com.paisen.kurolauncher.helper.hideKeyboard, import com.paisen.kurolauncher.helper.isEinkDisplay, import com.paisen.kurolauncher.helper.isSystemAnimationsDisabled, import com.paisen.kurolauncher.helper.isSystemApp, import com.paisen.kurolauncher.helper.openAppInfo, import com.paisen.kurolauncher.helper.openSearch, import com.paisen.kurolauncher.helper.openUrl, import com.paisen.kurolauncher.helper.showKeyboard, import com.paisen.kurolauncher.helper.showToast, import com.paisen.kurolauncher.helper.uninstall
- **Types & Enums**:
  ```kotlin
  class AppDrawerFragment : BaseFragment()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreateView(
  override fun onViewCreated(view: View, savedInstanceState: Bundle?)
  override fun handleOnBackPressed()
  override fun onQueryTextSubmit(query: String?): Boolean
  override fun onQueryTextChange(newText: String): Boolean
  override fun scrollVerticallyBy(
  override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int)
  override fun onStart()
  override fun onStop()
  override fun onDestroyView()
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/AppDrawerItemViewHolder.kt` (Role: tui, Lines: 192)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/AppDrawerItemViewHolder.kt
- **Imports**: import android.os.UserHandle, import android.text.Editable, import android.text.TextWatcher, import android.view.View, import android.view.inputmethod.EditorInfo, import androidx.core.view.isVisible, import androidx.recyclerview.widget.RecyclerView, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.AppLockStore, import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.databinding.AdapterAppDrawerBinding, import com.paisen.kurolauncher.databinding.AdapterAppHideActionsBinding, import com.paisen.kurolauncher.databinding.AdapterAppRenameBinding, import com.paisen.kurolauncher.helper.formatTextCase, import com.paisen.kurolauncher.helper.getTextToneColor, import com.paisen.kurolauncher.helper.hideKeyboard, import com.paisen.kurolauncher.helper.isSystemApp, import com.paisen.kurolauncher.helper.resolveAppLabel, import com.paisen.kurolauncher.helper.showKeyboard, import com.paisen.kurolauncher.helper.triggerHapticFeedback
- **Types & Enums**:
  ```kotlin
  internal class AppDrawerItemViewHolder(private val binding: AdapterAppDrawerBinding) :
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun afterTextChanged(s: Editable?)
  override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
  override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int)
  fun bind(
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/AppSearchMatcher.kt` (Role: tui, Lines: 99)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/AppSearchMatcher.kt
- **Imports**: import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.helper.JapaneseSearchHelper, import java.text.Normalizer
- **Types & Enums**:
  ```kotlin
  internal object AppSearchMatcher
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun getMatchScore(app: AppModel, rawQuery: String): Int?
  internal fun getDirectMatchScore(appLabel: String, rawQuery: String): Int?
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/BaseFragment.kt` (Role: tui, Lines: 16)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/BaseFragment.kt
- **Imports**: import android.animation.Animator, import android.animation.ValueAnimator, import androidx.fragment.app.Fragment, import com.paisen.kurolauncher.helper.isEinkDisplay, import com.paisen.kurolauncher.helper.isSystemAnimationsDisabled
- **Types & Enums**:
  ```kotlin
  open class BaseFragment : Fragment()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreateAnimator(transit: Int, enter: Boolean, nextAnim: Int): Animator?
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/HomeFragment.kt` (Role: tui, Lines: 383)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/HomeFragment.kt
- **Imports**: import android.app.admin.DevicePolicyManager, import android.content.Context, import android.os.BatteryManager, import android.os.Build, import android.os.Bundle, import android.view.Gravity, import android.view.LayoutInflater, import android.view.View, import android.view.ViewGroup, import android.widget.TextView, import androidx.annotation.RequiresApi, import androidx.core.os.bundleOf, import androidx.core.view.isVisible, import androidx.lifecycle.Observer, import androidx.lifecycle.ViewModelProvider, import androidx.navigation.fragment.findNavController, import com.paisen.kurolauncher.MainViewModel, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.AppModel, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.databinding.FragmentHomeBinding, import com.paisen.kurolauncher.helper.appUsagePermissionGranted, import com.paisen.kurolauncher.helper.expandNotificationDrawer, import com.paisen.kurolauncher.helper.getTextToneColor, import com.paisen.kurolauncher.helper.getUserHandleFromString, import com.paisen.kurolauncher.helper.openAlarmApp, import com.paisen.kurolauncher.helper.openCalendar, import com.paisen.kurolauncher.helper.openCameraApp, import com.paisen.kurolauncher.helper.openDialerApp, import com.paisen.kurolauncher.helper.showToast, import com.paisen.kurolauncher.helper.triggerHapticFeedback, import java.text.SimpleDateFormat, import java.util.Date, import java.util.Locale
- **Types & Enums**:
  ```kotlin
  class HomeFragment : BaseFragment(), View.OnClickListener, View.OnLongClickListener
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View
  override fun onViewCreated(view: View, savedInstanceState: Bundle?)
  override fun onResume()
  override fun onClick(view: View)
  override fun onLongClick(view: View): Boolean
  override fun onDestroyView()
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/HomeFragmentActions.kt` (Role: tui, Lines: 136)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/HomeFragmentActions.kt
- **Imports**: import android.app.admin.DevicePolicyManager, import android.content.Context, import android.content.Intent, import android.content.pm.LauncherApps, import android.content.res.Configuration, import android.os.Build, import android.view.Gravity, import android.view.View, import android.view.WindowInsets, import android.widget.FrameLayout, import android.widget.TextView, import android.widget.Toast, import androidx.annotation.RequiresApi, import androidx.core.view.setPadding, import androidx.fragment.app.Fragment, import androidx.navigation.fragment.findNavController, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.helper.dpToPx, import com.paisen.kurolauncher.helper.formatTextCase, import com.paisen.kurolauncher.helper.getUserHandleFromString, import com.paisen.kurolauncher.helper.isPackageInstalled, import com.paisen.kurolauncher.helper.launchKuroAppIntent, import com.paisen.kurolauncher.helper.showToast
- **Public Functions & Signatures**:
  ```kotlin
  internal fun Fragment.layoutScreenTimeBadge(view: TextView, prefs: Prefs)
  internal fun Fragment.applyHomeAppText(
  internal fun Fragment.lockDeviceOrPrompt(deviceManager: DevicePolicyManager, prefs: Prefs)
  internal fun Fragment.setHomeStatusBarVisible(visible: Boolean)
  internal fun Fragment.openDigitalWellbeingFallback()
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/HomeFragmentGestures.kt` (Role: tui, Lines: 107)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/HomeFragmentGestures.kt
- **Imports**: import android.content.Context, import android.view.View, import com.paisen.kurolauncher.helper.triggerHapticFeedback, import com.paisen.kurolauncher.listener.OnSwipeTouchListener, import com.paisen.kurolauncher.listener.ViewSwipeTouchListener
- **Public Functions & Signatures**:
  ```kotlin
  internal fun createHomeSwipeListener(
  override fun onSwipeLeft()
  override fun onSwipeRight()
  override fun onSwipeUp()
  override fun onSwipeDown()
  override fun onLongClick()
  override fun onDoubleClick()
  override fun onClick()
  internal fun createHomeAppSwipeListener(
  override fun onSwipeLeft()
  override fun onSwipeRight()
  override fun onSwipeUp()
  override fun onSwipeDown()
  override fun onLongClick(view: View)
  override fun onClick(view: View)
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/SettingsFragment.kt` (Role: tui, Lines: 399)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/SettingsFragment.kt
- **Imports**: import android.app.admin.DevicePolicyManager, import android.content.ComponentName, import android.content.Context, import android.content.Intent, import android.net.Uri, import android.os.Build, import android.os.Bundle, import android.os.Process, import android.provider.Settings, import android.view.LayoutInflater, import android.view.Menu, import android.view.View, import android.view.ViewGroup, import android.widget.Toast, import androidx.activity.result.contract.ActivityResultContracts, import androidx.core.os.bundleOf, import androidx.lifecycle.ViewModelProvider, import androidx.lifecycle.lifecycleScope, import androidx.navigation.fragment.findNavController, import com.paisen.kurolauncher.BuildConfig, import com.paisen.kurolauncher.MainViewModel, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.databinding.DialogTextSizeBinding, import com.paisen.kurolauncher.databinding.FragmentSettingsBinding, import com.paisen.kurolauncher.helper.OlDialog, import com.paisen.kurolauncher.helper.UpdateChecker, import com.paisen.kurolauncher.helper.createDialog, import com.paisen.kurolauncher.helper.hideStatusBar, import com.paisen.kurolauncher.helper.isTablet, import com.paisen.kurolauncher.helper.openAppInfo, import com.paisen.kurolauncher.helper.setDefaultPitchBlackWallpaper, import com.paisen.kurolauncher.helper.setWallpaperFromUri, import com.paisen.kurolauncher.helper.showPopupMenu, import com.paisen.kurolauncher.helper.showStatusBar, import com.paisen.kurolauncher.helper.showToast, import com.paisen.kurolauncher.helper.triggerHapticFeedback, import com.paisen.kurolauncher.listener.DeviceAdmin, import kotlinx.coroutines.launch
- **Types & Enums**:
  ```kotlin
  class SettingsFragment : BaseFragment(), View.OnClickListener, View.OnLongClickListener
  companion object
  ```
- **Public Functions & Signatures**:
  ```kotlin
  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View
  override fun onViewCreated(view: View, savedInstanceState: Bundle?)
  override fun onSaveInstanceState(outState: Bundle)
  override fun onClick(view: View)
  override fun onLongClick(view: View): Boolean
  override fun onDestroyView()
  override fun onDestroy()
  ```

### `app/src/main/java/com/paisen/kurolauncher/ui/SettingsFragmentMenus.kt` (Role: tui, Lines: 321)
- **Responsibility**: Core tui logic in app/src/main/java/com/paisen/kurolauncher/ui/SettingsFragmentMenus.kt
- **Imports**: import android.app.KeyguardManager, import android.app.admin.DevicePolicyManager, import android.content.ComponentName, import android.content.Context, import android.content.Intent, import android.hardware.biometrics.BiometricManager, import android.hardware.biometrics.BiometricPrompt, import android.os.Build, import android.os.CancellationSignal, import android.provider.Settings, import android.view.Gravity, import android.view.Menu, import android.view.View, import androidx.fragment.app.FragmentActivity, import androidx.lifecycle.lifecycleScope, import com.paisen.kurolauncher.BuildConfig, import com.paisen.kurolauncher.R, import com.paisen.kurolauncher.data.Constants, import com.paisen.kurolauncher.data.Prefs, import com.paisen.kurolauncher.databinding.FragmentSettingsBinding, import com.paisen.kurolauncher.helper.OlDialog, import com.paisen.kurolauncher.helper.UpdateCheckResult, import com.paisen.kurolauncher.helper.UpdateChecker, import com.paisen.kurolauncher.helper.appUsagePermissionGranted, import com.paisen.kurolauncher.helper.createDialog, import com.paisen.kurolauncher.helper.getColorFromAttr, import com.paisen.kurolauncher.helper.isAccessServiceEnabled, import com.paisen.kurolauncher.helper.openUrl, import com.paisen.kurolauncher.helper.showPopupMenu, import com.paisen.kurolauncher.helper.showToast, import kotlinx.coroutines.launch
- **Types & Enums**:
  ```kotlin
  object : BiometricPrompt.AuthenticationCallback()
  ```
- **Public Functions & Signatures**:
  ```kotlin
  internal fun SettingsFragment.populateAllSettings(
  internal fun SettingsFragment.populateLockSetting(
  internal fun SettingsFragment.populateAlignmentSetting(binding: FragmentSettingsBinding, prefs: Prefs)
  internal fun SettingsFragment.populateDateTimeSetting(binding: FragmentSettingsBinding, prefs: Prefs)
  internal fun SettingsFragment.populateSwipeAppsSetting(
  internal fun showTextCasePopup(anchor: View, onSelect: (Int) -> Unit)
  internal fun showTextTonePopup(anchor: View, onSelect: (Int) -> Unit)
  internal fun toggleSettingsSwipeApp(
  internal fun showSettingsDateTimePopup(anchor: View, onSelected: (Int) -> Unit)
  internal fun showSettingsAlignmentPopup(
  internal fun SettingsFragment.checkSettingsUpdates(
  internal fun SettingsFragment.createAccessibilityDialog(
  internal fun SettingsFragment.toggleSettingsLockMode(
  internal fun authenticateHiddenApps(
  override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?)
  ```

## 4. Execution Lifecycle Trace
1. **Startup**: Entrypoint parses CLI flags & dispatches command.
2. **Execution**: Core domain logic processes inputs and evaluates rules.
3. **Persistence / I/O**: Domain logic calls infra for disk/terminal I/O.
4. **Exit**: Graceful termination with standard exit codes.

## 5. Build, Test & Lint Gates (Not Runtime Verification)
```bash
./gradlew :app:compileDebugKotlin --no-daemon
./gradlew testDebugUnitTest --no-daemon
./gradlew lint --no-daemon
# Gates only; verify changed behavior by running the app/binary/UI.
```
