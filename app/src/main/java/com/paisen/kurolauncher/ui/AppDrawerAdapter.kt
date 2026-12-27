package com.paisen.kurolauncher.ui

import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserHandle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Filter
import android.widget.Filterable
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.databinding.AdapterAppDrawerBinding
import com.paisen.kurolauncher.databinding.AdapterAppHideActionsBinding
import com.paisen.kurolauncher.databinding.AdapterAppRenameBinding
import com.paisen.kurolauncher.databinding.AdapterPrivateSpaceHeaderBinding
import com.paisen.kurolauncher.helper.formatTextCase
import com.paisen.kurolauncher.helper.getTextToneColor
import com.paisen.kurolauncher.helper.hideKeyboard
import com.paisen.kurolauncher.helper.isSystemApp
import com.paisen.kurolauncher.helper.showKeyboard
import com.paisen.kurolauncher.helper.triggerHapticFeedback

class AppDrawerAdapter(
    private var flag: Int,
    private val appLabelGravity: Int,
    private val textCase: Int = Constants.TextCase.DEFAULT,
    private val appClickListener: (AppModel) -> Unit,
    private val appInfoListener: (AppModel) -> Unit,
    private val appDeleteListener: (AppModel) -> Unit,
    private val appHideListener: (AppModel, Int) -> Unit,
    private val appRenameListener: (AppModel, String) -> Unit,
    private val privateSpaceToggleListener: () -> Unit = {},
    private val privateSpaceSettingsListener: () -> Unit = {},
) : ListAdapter<AppModel, RecyclerView.ViewHolder>(DIFF_CALLBACK), Filterable {

    companion object {
        const val VIEW_TYPE_APP = 0
        const val VIEW_TYPE_PRIVATE_HEADER = 1

        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<AppModel>() {
            override fun areItemsTheSame(oldItem: AppModel, newItem: AppModel): Boolean = when {
                oldItem is AppModel.App && newItem is AppModel.App ->
                    oldItem.appPackage == newItem.appPackage && oldItem.user == newItem.user

                oldItem is AppModel.PinnedShortcut && newItem is AppModel.PinnedShortcut ->
                    oldItem.identity == newItem.identity

                oldItem is AppModel.PrivateSpaceHeader && newItem is AppModel.PrivateSpaceHeader -> true

                else -> false
            }

            override fun areContentsTheSame(oldItem: AppModel, newItem: AppModel): Boolean =
                oldItem == newItem
        }
    }

    private var autoLaunch = true
    private var isBangSearch = false
    var allowAutoLaunch = true
    private val appFilter = createAppFilter()
    private val myUserHandle = android.os.Process.myUserHandle()

    var appsList: MutableList<AppModel> = mutableListOf()
    var appFilteredList: MutableList<AppModel> = mutableListOf()

    override fun getItemViewType(position: Int): Int {
        return when (appFilteredList.getOrNull(position)) {
            is AppModel.PrivateSpaceHeader -> VIEW_TYPE_PRIVATE_HEADER
            else -> VIEW_TYPE_APP
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_PRIVATE_HEADER -> PrivateSpaceHeaderViewHolder(
                AdapterPrivateSpaceHeaderBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            else -> ViewHolder(
                AdapterAppDrawerBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            if (appFilteredList.isEmpty() || position == RecyclerView.NO_POSITION) return
            val appModel = appFilteredList[holder.bindingAdapterPosition]
            when (holder) {
                is PrivateSpaceHeaderViewHolder -> {
                    holder.bind(
                        appLabelGravity,
                        privateSpaceToggleListener,
                        privateSpaceSettingsListener,
                    )
                }

                is ViewHolder -> holder.bind(
                    flag,
                    appLabelGravity,
                    textCase,
                    myUserHandle,
                    appModel,
                    appClickListener,
                    appDeleteListener,
                    appInfoListener,
                    appHideListener,
                    appRenameListener
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun getFilter(): Filter = this.appFilter

    private fun createAppFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(charSearch: CharSequence?): FilterResults {
                isBangSearch = charSearch?.startsWith("!") ?: false
                autoLaunch = allowAutoLaunch && (charSearch?.startsWith(" ")?.not() ?: true)

                val appFilteredList = if (charSearch.isNullOrBlank()) {
                    appsList
                } else {
                    val query = charSearch.trim().toString()
                    appsList
                        .filter { it !is AppModel.PrivateSpaceHeader && it.appLabel.isNotBlank() }
                        .mapNotNull { app ->
                            val score = AppSearchMatcher.getMatchScore(app, query)
                            if (score != null) Pair(app, score) else null
                        }
                        .sortedWith(compareBy({ it.second }, { it.first.appLabel.lowercase() }))
                        .map { it.first }
                        .toMutableList()
                }

                val filterResults = FilterResults()
                filterResults.values = appFilteredList
                return filterResults
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                results?.values?.let {
                    val items = it as MutableList<AppModel>
                    appFilteredList = items
                    submitList(appFilteredList) {
                        autoLaunch()
                    }
                }
            }
        }
    }

    private fun autoLaunch() {
        try {
            if (itemCount == 1
                && autoLaunch
                && isBangSearch.not()
                && flag == Constants.FLAG_LAUNCH_APP
                && appFilteredList.isNotEmpty()
                && appFilteredList[0] !is AppModel.PrivateSpaceHeader
            ) appClickListener(appFilteredList[0])
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setAppList(appsList: MutableList<AppModel>) {
        // Add empty app for bottom padding in recyclerview and assign to list
        appsList.add(
            AppModel.App(
                appLabel = "",
                key = null,
                appPackage = "",
                activityClassName = "",
                isNew = false,
                user = android.os.Process.myUserHandle()
            )
        )
        this.appsList = appsList
        this.appFilteredList = appsList
        submitList(appsList)
    }

    fun launchFirstInList() {
        val first = appFilteredList.firstOrNull { it !is AppModel.PrivateSpaceHeader }
        if (first != null) appClickListener(first)
    }

    class PrivateSpaceHeaderViewHolder(private val binding: AdapterPrivateSpaceHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            appLabelGravity: Int,
            toggleListener: () -> Unit,
            settingsListener: () -> Unit,
        ) = with(binding) {
            privateSpaceTitle.gravity = appLabelGravity
            privateSpaceTitle.setOnClickListener { toggleListener() }
            privateSpaceTitle.setOnLongClickListener {
                settingsListener()
                true
            }
        }
    }

    class ViewHolder(private val binding: AdapterAppDrawerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var hideBinding: AdapterAppHideActionsBinding? = null
        private var renameBinding: AdapterAppRenameBinding? = null
        private var boundApp: AppModel? = null
        private var boundFlag: Int = Constants.FLAG_LAUNCH_APP
        private var clickAction: ((AppModel) -> Unit)? = null
        private var deleteAction: ((AppModel) -> Unit)? = null
        private var infoAction: ((AppModel) -> Unit)? = null
        private var hideAction: ((AppModel, Int) -> Unit)? = null
        private var renameAction: ((AppModel, String) -> Unit)? = null

        init {
            binding.appTitle.setOnClickListener {
                val app = boundApp ?: return@setOnClickListener
                binding.root.triggerHapticFeedback(binding.root.context)
                clickAction?.invoke(app)
            }
            binding.appTitle.setOnLongClickListener {
                val app = boundApp ?: return@setOnLongClickListener true
                if (app.appPackage.isNotEmpty()) {
                    val hb = ensureHideBinding()
                    hb.appDelete.alpha = if (
                        app is AppModel.PinnedShortcut || !binding.root.context.isSystemApp(app.appPackage, app.user)
                    ) 1.0f else 0.5f
                    hb.appHide.text = if (boundFlag == Constants.FLAG_HIDDEN_APPS)
                        binding.root.context.getString(R.string.adapter_show)
                    else
                        binding.root.context.getString(R.string.adapter_hide)
                    binding.appTitle.visibility = View.INVISIBLE
                    hb.appHide.alpha = if (app is AppModel.PinnedShortcut) 0.5f else 1.0f
                    hb.appHideLayout.visibility = View.VISIBLE
                    hb.appRename.isVisible = boundFlag != Constants.FLAG_HIDDEN_APPS
                }
                true
            }
        }

        private fun ensureHideBinding(): AdapterAppHideActionsBinding {
            hideBinding?.let { return it }
            val hb = AdapterAppHideActionsBinding.bind(binding.stubAppHide.inflate())
            hb.appInfo.setOnClickListener { boundApp?.let { infoAction?.invoke(it) } }
            hb.appDelete.setOnClickListener { boundApp?.let { deleteAction?.invoke(it) } }
            hb.appMenuClose.setOnClickListener {
                hb.appHideLayout.visibility = View.GONE
                binding.appTitle.visibility = View.VISIBLE
            }
            hb.appHide.setOnClickListener {
                boundApp?.let { hideAction?.invoke(it, bindingAdapterPosition) }
            }
            hb.appRename.setOnClickListener {
                val app = boundApp ?: return@setOnClickListener
                if (app.appPackage.isNotEmpty()) {
                    val rb = ensureRenameBinding()
                    rb.etAppRename.hint = getAppName(rb.etAppRename.context, app.appPackage, app.user)
                    rb.etAppRename.setText(app.appLabel)
                    rb.etAppRename.setSelectAllOnFocus(true)
                    rb.renameLayout.visibility = View.VISIBLE
                    hb.appHideLayout.visibility = View.GONE
                    rb.etAppRename.showKeyboard()
                    rb.etAppRename.imeOptions = EditorInfo.IME_ACTION_DONE
                }
            }
            hideBinding = hb
            return hb
        }

        private fun ensureRenameBinding(): AdapterAppRenameBinding {
            renameBinding?.let { return it }
            val rb = AdapterAppRenameBinding.bind(binding.stubAppRename.inflate())
            rb.etAppRename.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
                binding.appTitle.visibility = if (hasFocus) View.INVISIBLE else View.VISIBLE
            }
            rb.etAppRename.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    val app = boundApp ?: return
                    rb.etAppRename.hint = getAppName(rb.etAppRename.context, app.appPackage, app.user)
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    rb.etAppRename.hint = ""
                }
            })
            rb.etAppRename.setOnEditorActionListener { _, actionCode, _ ->
                if (actionCode == EditorInfo.IME_ACTION_DONE) {
                    val app = boundApp ?: return@setOnEditorActionListener false
                    val renameLabel = rb.etAppRename.text.toString().trim()
                    if (renameLabel.isNotBlank() && app.appPackage.isNotBlank()) {
                        renameAction?.invoke(app, renameLabel)
                        rb.renameLayout.visibility = View.GONE
                    }
                    true
                } else {
                    false
                }
            }
            rb.tvSaveRename.setOnClickListener {
                val app = boundApp ?: return@setOnClickListener
                rb.etAppRename.hideKeyboard()
                val renameLabel = rb.etAppRename.text.toString().trim()
                if (renameLabel.isNotBlank() && app.appPackage.isNotBlank()) {
                    renameAction?.invoke(app, renameLabel)
                } else {
                    renameAction?.invoke(
                        app,
                        getAppName(rb.etAppRename.context, app.appPackage, app.user)
                    )
                }
                rb.renameLayout.visibility = View.GONE
            }
            rb.appRenameClose.setOnClickListener {
                rb.renameLayout.visibility = View.GONE
                binding.appTitle.visibility = View.VISIBLE
            }
            renameBinding = rb
            return rb
        }

        fun bind(
            flag: Int,
            appLabelGravity: Int,
            textCase: Int,
            myUserHandle: UserHandle,
            appModel: AppModel,
            clickListener: (AppModel) -> Unit,
            appDeleteListener: (AppModel) -> Unit,
            appInfoListener: (AppModel) -> Unit,
            appHideListener: (AppModel, Int) -> Unit,
            appRenameListener: (AppModel, String) -> Unit,
        ) = with(binding) {
            boundApp = appModel
            boundFlag = flag
            clickAction = clickListener
            deleteAction = appDeleteListener
            infoAction = appInfoListener
            hideAction = appHideListener
            renameAction = appRenameListener

            hideBinding?.appHideLayout?.visibility = View.GONE
            renameBinding?.renameLayout?.visibility = View.GONE
            appTitle.visibility = View.VISIBLE

            // Show indicators in title based on app type and state
            appTitle.text = buildString {
                append(appModel.appLabel.formatTextCase(textCase))
                if (appModel.isNew) append(" ✦")
            }
            appTitle.gravity = appLabelGravity
            appTitle.setTextColor(root.context.getTextToneColor())
            otherProfileIndicator.isVisible = appModel.user != myUserHandle
        }

        private fun getAppName(context: Context, appPackage: String, user: UserHandle): String {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            return try {
                val activityList = launcherApps.getActivityList(appPackage, user)
                if (activityList.isNotEmpty()) {
                    activityList.first().label.toString()
                } else {
                    val packageManager = context.packageManager
                    packageManager.getApplicationLabel(
                        packageManager.getApplicationInfo(appPackage, 0)
                    ).toString()
                }
            } catch (_: Exception) {
                "" // As a fallback, display an empty string.
            }
        }
    }
}
