package com.paisen.kurolauncher.ui

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.paisen.kurolauncher.MainViewModel
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.data.Prefs
import com.paisen.kurolauncher.databinding.FragmentHomeBinding
import com.paisen.kurolauncher.helper.appUsagePermissionGranted
import com.paisen.kurolauncher.helper.expandNotificationDrawer
import com.paisen.kurolauncher.helper.getTextToneColor
import com.paisen.kurolauncher.helper.getUserHandleFromString
import com.paisen.kurolauncher.helper.openAlarmApp
import com.paisen.kurolauncher.helper.openCalendar
import com.paisen.kurolauncher.helper.openCameraApp
import com.paisen.kurolauncher.helper.openDialerApp
import com.paisen.kurolauncher.helper.showToast
import com.paisen.kurolauncher.helper.triggerHapticFeedback
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : BaseFragment(), View.OnClickListener, View.OnLongClickListener {

    private lateinit var prefs: Prefs
    private lateinit var viewModel: MainViewModel
    private lateinit var deviceManager: DevicePolicyManager

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeAppViews: List<TextView>
        get() = listOf(
            binding.homeApp1, binding.homeApp2, binding.homeApp3, binding.homeApp4,
            binding.homeApp5, binding.homeApp6, binding.homeApp7, binding.homeApp8,
        )

    private val setHomeAppFlags = intArrayOf(
        Constants.FLAG_SET_HOME_APP_1, Constants.FLAG_SET_HOME_APP_2,
        Constants.FLAG_SET_HOME_APP_3, Constants.FLAG_SET_HOME_APP_4,
        Constants.FLAG_SET_HOME_APP_5, Constants.FLAG_SET_HOME_APP_6,
        Constants.FLAG_SET_HOME_APP_7, Constants.FLAG_SET_HOME_APP_8,
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = Prefs(requireContext())
        viewModel = activity?.run {
            ViewModelProvider(this)[MainViewModel::class.java]
        } ?: throw Exception("Invalid Activity")

        deviceManager = context?.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

        initObservers()
        setHomeAlignment(prefs.homeAlignment)
        initSwipeTouchListener()
        initClickListeners()
    }

    override fun onResume() {
        super.onResume()
        populateHomeScreen(false)
        viewModel.isOlauncherDefault()
        setHomeStatusBarVisible(prefs.showStatusBar)
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.lock -> {}
            R.id.clock -> {
                view.triggerHapticFeedback(requireContext())
                openClockApp()
            }
            R.id.date -> {
                view.triggerHapticFeedback(requireContext())
                openCalendarApp()
            }
            R.id.setDefaultLauncher -> viewModel.resetLauncherLiveData.call()
            R.id.tvScreenTime -> {
                view.triggerHapticFeedback(requireContext())
                openScreenTimeDigitalWellbeing()
            }
            else -> try {
                view.triggerHapticFeedback(requireContext())
                homeAppClicked(view.tag.toString().toInt())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onLongClick(view: View): Boolean {
        val homeIndex = homeAppViews.indexOf(view)
        if (homeIndex >= 0) {
            val location = homeIndex + 1
            showAppList(setHomeAppFlags[homeIndex], prefs.getAppName(location).isNotEmpty(), true)
            return true
        }
        when (view.id) {
            R.id.clock -> {
                showAppList(Constants.FLAG_SET_CLOCK_APP)
                prefs.clockAppPackage = ""
                prefs.clockAppClassName = ""
                prefs.clockAppUser = ""
            }
            R.id.date -> {
                showAppList(Constants.FLAG_SET_CALENDAR_APP)
                prefs.calendarAppPackage = ""
                prefs.calendarAppClassName = ""
                prefs.calendarAppUser = ""
            }
            R.id.tvScreenTime -> {
                showAppList(Constants.FLAG_SET_SCREEN_TIME_APP)
                prefs.screenTimeAppPackage = ""
                prefs.screenTimeAppClassName = ""
                prefs.screenTimeAppUser = ""
            }
            R.id.setDefaultLauncher -> {
                prefs.hideSetDefaultLauncher = true
                binding.setDefaultLauncher.visibility = View.GONE
                if (viewModel.isOlauncherDefault.value != true) {
                    requireContext().showToast(R.string.set_as_default_launcher)
                    findNavController().navigate(R.id.action_mainFragment_to_settingsFragment)
                }
            }
        }
        return true
    }

    private fun openClockApp() {
        if (prefs.clockAppPackage.isBlank()) openAlarmApp(requireContext())
        else launchApp("Clock", prefs.clockAppPackage, prefs.clockAppClassName, prefs.clockAppUser)
    }

    private fun openCalendarApp() {
        if (prefs.calendarAppPackage.isBlank()) openCalendar(requireContext())
        else launchApp("Calendar", prefs.calendarAppPackage, prefs.calendarAppClassName, prefs.calendarAppUser)
    }

    private fun initObservers() {
        if (prefs.firstSettingsOpen) {
            binding.firstRunTips.visibility = View.VISIBLE
            binding.setDefaultLauncher.visibility = View.GONE
        } else {
            binding.firstRunTips.visibility = View.GONE
        }
        viewModel.refreshHome.observe(viewLifecycleOwner) { populateHomeScreen(it) }
        viewModel.isOlauncherDefault.observe(viewLifecycleOwner, Observer {
            if (it != true) {
                prefs.homeBottomAlignment = false
                setHomeAlignment()
            }
            if (binding.firstRunTips.isVisible) return@Observer
            binding.setDefaultLauncher.isVisible = it.not() && prefs.hideSetDefaultLauncher.not()
        })
        viewModel.homeAppAlignment.observe(viewLifecycleOwner) { setHomeAlignment(it) }
        viewModel.toggleDateTime.observe(viewLifecycleOwner) { populateDateTime() }
        viewModel.screenTimeValue.observe(viewLifecycleOwner) { it?.let { binding.tvScreenTime.text = it } }
    }

    private fun initSwipeTouchListener() {
        val context = requireContext()
        binding.mainLayout.setOnTouchListener(
            createHomeSwipeListener(
                context = context,
                hapticTarget = binding.mainLayout,
                onSwipeLeft = ::openSwipeLeftApp,
                onSwipeRight = ::openSwipeRightApp,
                onSwipeUp = { showAppList(Constants.FLAG_LAUNCH_APP) },
                onSwipeDown = { expandNotificationDrawer(requireContext()) },
                onLongClick = {
                    try {
                        findNavController().navigate(R.id.action_mainFragment_to_settingsFragment)
                        viewModel.firstOpen(false)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                },
                onDoubleClick = ::handleDoubleClick,
                onClick = { viewModel.checkForMessages.call() },
            )
        )
        homeAppViews.forEach { appView ->
            appView.setOnTouchListener(
                createHomeAppSwipeListener(
                    context = context,
                    view = appView,
                    onSwipeLeft = ::openSwipeLeftApp,
                    onSwipeRight = ::openSwipeRightApp,
                    onSwipeUp = { showAppList(Constants.FLAG_LAUNCH_APP) },
                    onSwipeDown = { expandNotificationDrawer(requireContext()) },
                    onLongClick = ::onLongClick,
                    onClick = ::onClick,
                )
            )
        }
    }

    private fun handleDoubleClick() {
        if (!prefs.lockModeOn) return
        binding.mainLayout.triggerHapticFeedback(requireContext())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) binding.lock.performClick()
        else lockDeviceOrPrompt(deviceManager, prefs)
    }

    private fun initClickListeners() {
        listOf(binding.lock, binding.clock, binding.date, binding.setDefaultLauncher, binding.tvScreenTime)
            .forEach { it.setOnClickListener(this) }
        listOf(binding.clock, binding.date, binding.setDefaultLauncher, binding.tvScreenTime)
            .forEach { it.setOnLongClickListener(this) }
        homeAppViews.forEach {
            it.setOnClickListener(this)
            it.setOnLongClickListener(this)
        }
    }

    private fun setHomeAlignment(horizontalGravity: Int = prefs.homeAlignment) {
        val verticalGravity = if (prefs.homeBottomAlignment) Gravity.BOTTOM else Gravity.CENTER_VERTICAL
        binding.homeAppsLayout.gravity = horizontalGravity or verticalGravity
        binding.dateTimeLayout.gravity = horizontalGravity
        homeAppViews.forEach { it.gravity = horizontalGravity }
    }

    private fun populateDateTime() {
        binding.dateTimeLayout.isVisible = prefs.dateTimeVisibility != Constants.DateTime.OFF
        binding.clock.isVisible = Constants.DateTime.isTimeVisible(prefs.dateTimeVisibility)
        binding.date.isVisible = Constants.DateTime.isDateVisible(prefs.dateTimeVisibility)

        var dateText = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
        if (!prefs.showStatusBar) {
            val battery = (requireContext().getSystemService(Context.BATTERY_SERVICE) as BatteryManager)
                .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            if (battery > 0) dateText = getString(R.string.day_battery, dateText, battery)
        }
        binding.date.text = dateText.replace(".,", ",")
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun populateScreenTime() {
        if (requireContext().appUsagePermissionGranted().not()) return
        viewModel.getTodaysScreenTime()
        binding.tvScreenTime.visibility = View.VISIBLE
        layoutScreenTimeBadge(binding.tvScreenTime, prefs)
    }

    private fun applyTextToneColor() {
        val color = requireContext().getTextToneColor()
        homeAppViews.forEach { it.setTextColor(color) }
        binding.clock.setTextColor(color)
        binding.date.setTextColor(color)
        binding.tvScreenTime.setTextColor(color)
    }

    private fun populateHomeScreen(appCountUpdated: Boolean) {
        val views = homeAppViews
        if (appCountUpdated) views.forEach { it.visibility = View.GONE }
        applyTextToneColor()
        populateDateTime()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) populateScreenTime()

        val count = prefs.homeAppsNum.coerceIn(0, views.size)
        for (idx in 0 until count) {
            val location = idx + 1
            views[idx].visibility = View.VISIBLE
            applyHomeAppText(
                views[idx],
                prefs.getAppName(location),
                prefs.getAppPackage(location),
                prefs.getAppUser(location),
                prefs.getIsShortcut(location),
                prefs.getShortcutId(location),
                prefs.textCase,
            )
        }
    }

    private fun launchAppOrShortcut(
        appName: String, packageName: String, activityClassName: String?,
        shortcutId: String?, isShortcut: Boolean, userString: String,
        fallback: (() -> Unit)? = null,
    ) {
        if (appName.isEmpty()) {
            requireContext().showToast(getString(R.string.long_press_to_select_app))
            return
        }
        if (isShortcut && !shortcutId.isNullOrEmpty()) {
            viewModel.selectedApp(
                AppModel.PinnedShortcut(
                    shortcutId = shortcutId, appLabel = appName,
                    user = getUserHandleFromString(requireContext(), userString),
                    key = null, appPackage = packageName, isNew = false,
                ),
                Constants.FLAG_LAUNCH_APP
            )
        } else if (packageName.isNotEmpty()) {
            launchApp(appName, packageName, activityClassName, userString)
        } else fallback?.invoke()
    }

    private fun launchApp(appName: String, packageName: String, activityClassName: String?, userString: String) {
        viewModel.selectedApp(
            AppModel.App(
                appLabel = appName, key = null, appPackage = packageName,
                activityClassName = activityClassName, isNew = false,
                user = getUserHandleFromString(requireContext(), userString),
            ),
            Constants.FLAG_LAUNCH_APP
        )
    }

    private fun homeAppClicked(location: Int) = launchAppOrShortcut(
        prefs.getAppName(location), prefs.getAppPackage(location), prefs.getAppActivityClassName(location),
        prefs.getShortcutId(location), prefs.getIsShortcut(location), prefs.getAppUser(location)
    )

    private fun openSwipeRightApp() {
        if (!prefs.swipeRightEnabled) return
        launchAppOrShortcut(
            prefs.appNameSwipeRight, prefs.appPackageSwipeRight, prefs.appActivityClassNameRight,
            prefs.shortcutIdSwipeRight, prefs.isShortcutSwipeRight, prefs.appUserSwipeRight,
            fallback = { openDialerApp(requireContext()) }
        )
    }

    private fun openSwipeLeftApp() {
        if (!prefs.swipeLeftEnabled) return
        launchAppOrShortcut(
            prefs.appNameSwipeLeft, prefs.appPackageSwipeLeft, prefs.appActivityClassNameSwipeLeft,
            prefs.shortcutIdSwipeLeft, prefs.isShortcutSwipeLeft, prefs.appUserSwipeLeft,
            fallback = { openCameraApp(requireContext()) }
        )
    }

    private fun showAppList(flag: Int, rename: Boolean = false, includeHiddenApps: Boolean = false) {
        val cacheMissing = if (includeHiddenApps) viewModel.pickerAppList.value == null else viewModel.appList.value == null
        if (cacheMissing) viewModel.getAppList()
        val args = bundleOf(
            Constants.Key.FLAG to flag,
            Constants.Key.RENAME to rename,
            Constants.Key.INCLUDE_HIDDEN to includeHiddenApps,
        )
        try {
            findNavController().navigate(R.id.action_mainFragment_to_appListFragment, args)
        } catch (e: Exception) {
            findNavController().navigate(R.id.appListFragment, args)
            e.printStackTrace()
        }
    }

    private fun openScreenTimeDigitalWellbeing() {
        if (prefs.screenTimeAppPackage.isNotBlank()) {
            launchApp("Screen Time", prefs.screenTimeAppPackage, prefs.screenTimeAppClassName, prefs.screenTimeAppUser)
            return
        }
        openDigitalWellbeingFallback()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
