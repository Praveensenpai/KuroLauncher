package com.paisen.kurolauncher.ui

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.LayoutInflater
import android.view.Menu
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.paisen.kurolauncher.BuildConfig
import com.paisen.kurolauncher.MainViewModel
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.data.Prefs
import com.paisen.kurolauncher.databinding.DialogTextSizeBinding
import com.paisen.kurolauncher.databinding.FragmentSettingsBinding
import com.paisen.kurolauncher.helper.OlDialog
import com.paisen.kurolauncher.helper.UpdateChecker
import com.paisen.kurolauncher.helper.createDialog
import com.paisen.kurolauncher.helper.hideStatusBar
import com.paisen.kurolauncher.helper.isTablet
import com.paisen.kurolauncher.helper.openAppInfo
import com.paisen.kurolauncher.helper.setDefaultPitchBlackWallpaper
import com.paisen.kurolauncher.helper.setWallpaperFromUri
import com.paisen.kurolauncher.helper.showPopupMenu
import com.paisen.kurolauncher.helper.showStatusBar
import com.paisen.kurolauncher.helper.showToast
import com.paisen.kurolauncher.helper.triggerHapticFeedback
import com.paisen.kurolauncher.listener.DeviceAdmin
import kotlinx.coroutines.launch

class SettingsFragment : BaseFragment(), View.OnClickListener, View.OnLongClickListener {

    private lateinit var prefs: Prefs
    private lateinit var viewModel: MainViewModel
    private lateinit var deviceManager: DevicePolicyManager
    private lateinit var componentName: ComponentName

    companion object {
        private const val KEY_SCROLL_Y = "settings_scroll_y"
    }

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private var dialog: OlDialog? = null
    private var pendingTextSizeScale: Float = -1f
    private var lastScrollY: Int = 0

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        viewModel.isPickingFile = false
        uri?.let { applyGalleryWallpaper(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())
        viewModel = activity?.run {
            ViewModelProvider(this)[MainViewModel::class.java]
        } ?: throw Exception("Invalid Activity")
        viewModel.isOlauncherDefault()

        deviceManager = requireContext().getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        componentName = ComponentName(requireContext(), DeviceAdmin::class.java)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            prefs.lockModeOn = deviceManager.isAdminActive(componentName)
        }

        populateAllSettings(binding, prefs, requireContext())
        populateStatusBar()
        binding.currentVersion.text = UpdateChecker.formatVersion(BuildConfig.VERSION_NAME)
        initClickListeners()
        initObservers()
        val savedScrollY = savedInstanceState?.getInt(KEY_SCROLL_Y) ?: 0
        if (savedScrollY > 0) {
            binding.scrollView.post { _binding?.scrollView?.scrollTo(0, savedScrollY) }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val scrollY = _binding?.scrollView?.scrollY ?: lastScrollY
        outState.putInt(KEY_SCROLL_Y, scrollY)
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.olauncherHiddenApps -> showHiddenApps()
            R.id.screenTimeOnOff -> viewModel.showDialog.postValue(Constants.Dialog.DIGITAL_WELLBEING)
            R.id.appInfo -> {
                if (openAppInfo(requireContext(), Process.myUserHandle(), BuildConfig.APPLICATION_ID)) {
                    viewModel.isLaunchingExternalSettings = true
                }
            }
            R.id.setLauncher -> viewModel.resetLauncherLiveData.call()
            R.id.toggleLock -> toggleLockMode()
            R.id.autoShowKeyboard -> toggleKeyboardText()
            R.id.homeAppsNum -> showHomeAppsNumMenu(view)
            R.id.galleryWallpaper, R.id.galleryWallpaperLabel -> {
                viewModel.isPickingFile = true
                selectImageLauncher.launch("image/*")
            }
            R.id.alignment -> showAlignmentMenu(view)
            R.id.statusBar -> {
                prefs.showStatusBar = !prefs.showStatusBar
                populateStatusBar()
            }
            R.id.dateTime -> showDateTimeMenu(view)
            R.id.textSizeValue -> showTextSizeDialog()
            R.id.boldFont -> {
                prefs.boldFont = !prefs.boldFont
                binding.boldFont.text = getString(if (prefs.boldFont) R.string.on else R.string.off)
                requireActivity().recreate()
            }
            R.id.textCase -> showTextCasePopup(view) { selected ->
                prefs.textCase = selected
                populateAllSettings(binding, prefs, requireContext())
            }
            R.id.textTone -> showTextTonePopup(view) { selected ->
                if (prefs.textTone != selected) {
                    prefs.textTone = selected
                    requireActivity().recreate()
                }
            }
            R.id.hapticFeedback -> {
                prefs.hapticFeedback = !prefs.hapticFeedback
                binding.hapticFeedback.text = getString(if (prefs.hapticFeedback) R.string.on else R.string.off)
                if (prefs.hapticFeedback) binding.hapticFeedback.triggerHapticFeedback(requireContext())
            }
            R.id.swipeLeftApp -> showAppListIfEnabled(Constants.FLAG_SET_SWIPE_LEFT_APP)
            R.id.swipeRightApp -> showAppListIfEnabled(Constants.FLAG_SET_SWIPE_RIGHT_APP)
            R.id.checkUpdates -> checkForUpdates()
        }
    }

    override fun onLongClick(view: View): Boolean {
        when (view.id) {
            R.id.alignment -> {
                prefs.appLabelAlignment = prefs.homeAlignment
                findNavController().navigate(R.id.action_settingsFragment_to_appListFragment)
                requireContext().showToast(getString(R.string.alignment_changed))
            }
            R.id.galleryWallpaper, R.id.galleryWallpaperLabel -> {
                removeWallpaper()
                requireContext().showToast(getString(R.string.wallpaper_from_gallery_cleared))
            }
            R.id.swipeLeftApp -> toggleSettingsSwipeApp(requireContext(), prefs, binding, isLeft = true)
            R.id.swipeRightApp -> toggleSettingsSwipeApp(requireContext(), prefs, binding, isLeft = false)
            R.id.toggleLock -> {
                viewModel.isLaunchingExternalSettings = true
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        return true
    }

    private fun initClickListeners() {
        listOfNotNull(
            binding.olauncherHiddenApps, binding.appInfo, binding.setLauncher,
            binding.autoShowKeyboard, binding.toggleLock, binding.homeAppsNum,
            binding.screenTimeOnOff, binding.galleryWallpaper, binding.galleryWallpaperLabel,
            binding.alignment, binding.statusBar, binding.dateTime, binding.swipeLeftApp,
            binding.swipeRightApp, binding.textSizeValue, binding.boldFont, binding.textCase,
            binding.textTone, binding.hapticFeedback, binding.checkUpdates,
        ).forEach { it.setOnClickListener(this) }

        listOfNotNull(
            binding.galleryWallpaper, binding.galleryWallpaperLabel, binding.alignment,
            binding.swipeLeftApp, binding.swipeRightApp, binding.toggleLock,
        ).forEach { it.setOnLongClickListener(this) }
    }

    private fun initObservers() {
        prefs.firstSettingsOpen = false
        viewModel.isOlauncherDefault.observe(viewLifecycleOwner) { isDefault ->
            binding.setLauncher.text = getString(
                if (isDefault) R.string.change_default_launcher else R.string.set_as_default_launcher
            )
            if (isDefault) {
                prefs.toShowHintCounter += 1
            }
        }
        viewModel.homeAppAlignment.observe(viewLifecycleOwner) { populateAlignmentSetting(binding, prefs) }
        viewModel.updateSwipeApps.observe(viewLifecycleOwner) { populateSwipeAppsSetting(binding, prefs, requireContext()) }
    }

    private fun showHomeAppsNumMenu(anchor: View) {
        anchor.showPopupMenu(configure = { menu ->
            for (num in 0..8) menu.add(Menu.NONE, num, num, num.toString())
        }) { item ->
            binding.homeAppsNum.text = item.itemId.toString()
            prefs.homeAppsNum = item.itemId
            viewModel.refreshHome(true)
        }
    }

    private fun showDateTimeMenu(anchor: View) {
        showSettingsDateTimePopup(anchor) { selected ->
            prefs.dateTimeVisibility = selected
            populateDateTimeSetting(binding, prefs)
            viewModel.toggleDateTime()
        }
    }

    private fun showAlignmentMenu(anchor: View) {
        showSettingsAlignmentPopup(
            anchor,
            prefs.homeBottomAlignment,
            onGravity = { viewModel.updateHomeAlignment(it) },
            onBottomToggle = ::updateHomeBottomAlignment,
        )
    }

    private fun showDialog(newDialog: OlDialog) {
        dialog?.dismiss()
        dialog = newDialog
        newDialog.showRespectingStatusBar()
    }

    private fun showTextSizeDialog() {
        var stepper: DialogTextSizeBinding? = null
        val textDialog = requireContext().createDialog(R.string.text_size, R.string.okay) { container ->
            DialogTextSizeBinding.inflate(layoutInflater, container, false).also { stepper = it }.root
        }
        stepper?.apply {
            textSizeCurrent.text = String.format("%.1f", pendingOrCurrentTextSizeScale())
            textSizeMinus.setOnClickListener { adjustTextSizePreview(-0.1f, this) }
            textSizePlus.setOnClickListener { adjustTextSizePreview(0.1f, this) }
        }
        textDialog.setOnDismissListener { applyTextSizeScale() }
        showDialog(textDialog)
    }

    private fun showAccessibilityDialog() {
        showDialog(
            createAccessibilityDialog(binding, prefs) {
                viewModel.isLaunchingExternalSettings = true
            }
        )
    }

    private fun populateStatusBar() {
        if (prefs.showStatusBar) {
            requireActivity().window.showStatusBar()
            binding.statusBar.text = getString(R.string.on)
        } else {
            requireActivity().window.hideStatusBar()
            binding.statusBar.text = getString(R.string.off)
        }
    }

    private fun openHiddenAppsDirectly() {
        viewModel.getHiddenApps()
        findNavController().navigate(
            R.id.action_settingsFragment_to_appListFragment,
            bundleOf(Constants.Key.FLAG to Constants.FLAG_HIDDEN_APPS)
        )
    }

    private fun showHiddenApps() {
        if (prefs.hiddenApps.isEmpty()) {
            requireContext().showToast(getString(R.string.no_hidden_apps))
            return
        }
        if (!prefs.biometricHiddenApps) {
            openHiddenAppsDirectly()
            return
        }
        authenticateHiddenApps(
            requireActivity(),
            requireContext(),
            getString(R.string.unlock_hidden_apps),
            ::openHiddenAppsDirectly
        )
    }

    private fun toggleLockMode() = toggleSettingsLockMode(
        deviceManager,
        componentName,
        prefs,
        binding,
        onBeforeLaunchAdmin = { viewModel.isLaunchingExternalSettings = true },
        showAccessibility = ::showAccessibilityDialog,
    )

    private fun removeWallpaper() {
        setDefaultPitchBlackWallpaper(requireContext())
        prefs.galleryWallpaperSet = false
        binding.galleryWallpaper?.text = getString(R.string.off)
    }

    private fun applyGalleryWallpaper(uri: Uri) = lifecycleScope.launch {
        if (setWallpaperFromUri(requireContext(), uri)) {
            prefs.galleryWallpaperSet = true
            binding.galleryWallpaper?.text = getString(R.string.on)
            requireContext().showToast(getString(R.string.wallpaper_set_successfully))
        } else {
            requireContext().showToast(getString(R.string.failed_to_set_wallpaper))
        }
    }

    private fun pendingOrCurrentTextSizeScale(): Float =
        if (pendingTextSizeScale > 0) pendingTextSizeScale else prefs.textSizeScale

    private fun adjustTextSizePreview(delta: Float, dialogBinding: DialogTextSizeBinding) {
        val maxScale = if (isTablet(requireContext())) 2.0f else 1.5f
        val current = pendingOrCurrentTextSizeScale()
        val clamped = (Math.round((current + delta) * 10f) / 10f).coerceIn(0.5f, maxScale)
        if (clamped == current) return
        pendingTextSizeScale = clamped
        val formatted = String.format("%.1f", clamped)
        binding.textSizeValue.text = formatted
        dialogBinding.textSizeCurrent.text = formatted
    }

    private fun applyTextSizeScale() {
        if (pendingTextSizeScale < 0 || prefs.textSizeScale == pendingTextSizeScale) {
            pendingTextSizeScale = -1f
            return
        }
        prefs.textSizeScale = pendingTextSizeScale
        pendingTextSizeScale = -1f
        val host = activity ?: return
        if (!host.isChangingConfigurations) host.recreate()
    }

    private fun toggleKeyboardText() {
        if (prefs.autoShowKeyboard && !prefs.keyboardMessageShown) {
            viewModel.showDialog.postValue(Constants.Dialog.KEYBOARD)
            prefs.keyboardMessageShown = true
        } else {
            prefs.autoShowKeyboard = !prefs.autoShowKeyboard
            binding.autoShowKeyboard.text = getString(if (prefs.autoShowKeyboard) R.string.on else R.string.off)
        }
    }

    private fun updateHomeBottomAlignment() {
        if (viewModel.isOlauncherDefault.value != true) {
            requireContext().showToast(getString(R.string.please_set_olauncher_as_default_first), Toast.LENGTH_LONG)
            return
        }
        prefs.homeBottomAlignment = !prefs.homeBottomAlignment
        populateAlignmentSetting(binding, prefs)
        viewModel.updateHomeAlignment(prefs.homeAlignment)
    }

    private fun showAppListIfEnabled(flag: Int) {
        val disabled = (flag == Constants.FLAG_SET_SWIPE_LEFT_APP && !prefs.swipeLeftEnabled) ||
            (flag == Constants.FLAG_SET_SWIPE_RIGHT_APP && !prefs.swipeRightEnabled)
        if (disabled) {
            requireContext().showToast(getString(R.string.long_press_to_enable))
            return
        }
        if (viewModel.pickerAppList.value == null) viewModel.getAppList()
        findNavController().navigate(
            R.id.action_settingsFragment_to_appListFragment,
            bundleOf(
                Constants.Key.FLAG to flag,
                Constants.Key.INCLUDE_HIDDEN to true,
            )
        )
    }

    private fun checkForUpdates() = checkSettingsUpdates(
        binding,
        isActive = { isAdded && _binding != null },
        showUpdateDialog = ::showDialog,
    )

    override fun onDestroyView() {
        lastScrollY = _binding?.scrollView?.scrollY ?: lastScrollY
        dialog?.dismiss()
        dialog = null
        applyTextSizeScale()
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        viewModel.checkForMessages.call()
        super.onDestroy()
    }
}
