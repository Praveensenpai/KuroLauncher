package com.paisen.kurolauncher.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.paisen.kurolauncher.R
import com.paisen.kurolauncher.data.AppModel
import com.paisen.kurolauncher.data.Constants
import com.paisen.kurolauncher.databinding.AdapterAppDrawerBinding
import com.paisen.kurolauncher.databinding.AdapterPrivateSpaceHeaderBinding

class AppDrawerAdapter(
    private var flag: Int,
    private val appLabelGravity: Int,
    private val textCase: Int = Constants.TextCase.DEFAULT,
    private val appClickListener: (AppModel) -> Unit,
    private val appInfoListener: (AppModel) -> Unit,
    private val appDeleteListener: (AppModel) -> Unit,
    private val appHideListener: (AppModel) -> Unit,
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
    var appLockListener: (AppModel) -> Unit = {}
    private val appFilter = createAppFilter()
    private val myUserHandle = android.os.Process.myUserHandle()

    private var appsList: List<AppModel> = emptyList()
    private var appFilteredList: List<AppModel> = emptyList()

    override fun getItemViewType(position: Int): Int {
        return when (currentList.getOrNull(position)) {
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

            else -> AppDrawerItemViewHolder(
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
            val adapterPos = holder.bindingAdapterPosition
            if (adapterPos == RecyclerView.NO_POSITION || adapterPos >= itemCount) return
            val appModel = getItem(adapterPos)
            when (holder) {
                is PrivateSpaceHeaderViewHolder -> {
                    val header = appModel as? AppModel.PrivateSpaceHeader ?: return
                    holder.bind(
                        header.isLocked,
                        appLabelGravity,
                        privateSpaceToggleListener,
                        privateSpaceSettingsListener,
                    )
                }

                is AppDrawerItemViewHolder -> holder.bind(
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
                ).also { holder.lockAction = appLockListener }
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

                val filtered = if (charSearch.isNullOrBlank()) {
                    appsList.toList()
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
                }

                val filterResults = FilterResults()
                filterResults.values = filtered
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                val rawItems = results?.values as? List<*> ?: return
                val snapshot = rawItems.filterIsInstance<AppModel>().toList()
                appFilteredList = snapshot
                submitList(snapshot) {
                    autoLaunch()
                }
            }
        }
    }

    private fun autoLaunch() {
        try {
            val items = currentList
            if (items.size == 1
                && autoLaunch
                && isBangSearch.not()
                && flag == Constants.FLAG_LAUNCH_APP
                && items[0] !is AppModel.PrivateSpaceHeader
            ) appClickListener(items[0])
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setAppList(apps: List<AppModel>) {
        // Add empty app for bottom padding in recyclerview and submit immutable snapshot
        val paddingItem = AppModel.App(
            appLabel = "",
            key = null,
            appPackage = "",
            activityClassName = "",
            isNew = false,
            user = android.os.Process.myUserHandle()
        )
        val snapshot = apps + paddingItem
        this.appsList = snapshot
        this.appFilteredList = snapshot
        submitList(snapshot.toList())
    }

    fun removeAppItem(appModel: AppModel) {
        val updatedApps = appsList.filterNot { it == appModel }
        val updatedFiltered = appFilteredList.filterNot { it == appModel }
        appsList = updatedApps
        appFilteredList = updatedFiltered
        submitList(updatedFiltered.toList())
    }

    fun refreshLock(app: AppModel) {
        currentList.forEachIndexed { index, item ->
            if (item.appPackage == app.appPackage && item.user == app.user) notifyItemChanged(index)
        }
    }

    fun launchFirstInList() {
        val first = currentList.firstOrNull { it !is AppModel.PrivateSpaceHeader }
        if (first != null) appClickListener(first)
    }

    class PrivateSpaceHeaderViewHolder(private val binding: AdapterPrivateSpaceHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            isLocked: Boolean,
            appLabelGravity: Int,
            toggleListener: () -> Unit,
            settingsListener: () -> Unit,
        ) = with(binding) {
            privateSpaceTitle.setText(
                if (isLocked) R.string.private_space_locked else R.string.private_space
            )
            privateSpaceTitle.gravity = appLabelGravity
            privateSpaceTitle.setOnClickListener { toggleListener() }
            privateSpaceTitle.setOnLongClickListener {
                settingsListener()
                true
            }
        }
    }

}
