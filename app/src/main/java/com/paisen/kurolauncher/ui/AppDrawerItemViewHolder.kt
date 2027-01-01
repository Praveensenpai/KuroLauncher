package com.paisen.kurolauncher.ui

import android.os.UserHandle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.AppLockStore
import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.databinding.AdapterAppDrawerBinding
import com.paisen.kurolauncher.databinding.AdapterAppHideActionsBinding
import com.paisen.kurolauncher.databinding.AdapterAppRenameBinding
import com.paisen.kurolauncher.helper.formatTextCase
import com.paisen.kurolauncher.helper.getTextToneColor
import com.paisen.kurolauncher.helper.hideKeyboard
import com.paisen.kurolauncher.helper.isSystemApp
import com.paisen.kurolauncher.helper.resolveAppLabel
import com.paisen.kurolauncher.helper.showKeyboard
import com.paisen.kurolauncher.helper.triggerHapticFeedback

internal class AppDrawerItemViewHolder(private val binding: AdapterAppDrawerBinding) :
    RecyclerView.ViewHolder(binding.root) {

    var lockAction: (AppModel) -> Unit = {}
    private val locks = AppLockStore(binding.root.context)
    private var hideBinding: AdapterAppHideActionsBinding? = null
    private var renameBinding: AdapterAppRenameBinding? = null
    private var boundApp: AppModel? = null
    private var boundFlag: Int = Constants.FLAG_LAUNCH_APP
    private var clickAction: ((AppModel) -> Unit)? = null
    private var deleteAction: ((AppModel) -> Unit)? = null
    private var infoAction: ((AppModel) -> Unit)? = null
    private var hideAction: ((AppModel) -> Unit)? = null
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
                hb.appLock.isVisible = app is AppModel.App &&
                    (boundFlag == Constants.FLAG_LAUNCH_APP || boundFlag == Constants.FLAG_HIDDEN_APPS)
                hb.appLock.setText(if (locks.isLocked(app)) R.string.app_lock_disable else R.string.app_lock_enable)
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
        hb.appLock.setOnClickListener {
            val app = boundApp ?: return@setOnClickListener
            hb.appHideLayout.visibility = View.GONE
            binding.appTitle.visibility = View.VISIBLE
            lockAction(app)
        }
        hb.appHide.setOnClickListener {
            boundApp?.let { hideAction?.invoke(it) }
        }
        hb.appRename.setOnClickListener {
            val app = boundApp ?: return@setOnClickListener
            if (app.appPackage.isNotEmpty()) {
                val rb = ensureRenameBinding()
                rb.etAppRename.hint = resolveAppLabel(rb.etAppRename.context, app.appPackage, app.user)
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
                rb.etAppRename.hint = resolveAppLabel(rb.etAppRename.context, app.appPackage, app.user)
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
                    resolveAppLabel(rb.etAppRename.context, app.appPackage, app.user)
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
        appHideListener: (AppModel) -> Unit,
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
        appTitle.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0,
            if (appModel.appPackage.isNotBlank() && locks.isLocked(appModel)) R.drawable.ic_app_lock else 0, 0)
        appTitle.gravity = appLabelGravity
        appTitle.setTextColor(root.context.getTextToneColor())
        otherProfileIndicator.isVisible = appModel.user != myUserHandle
    }
}
