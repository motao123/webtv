package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.bean.Danmaku;
import com.fongmi.android.tv.databinding.DialogDanmakuBinding;
import com.fongmi.android.tv.impl.DanmakuListener;
import com.fongmi.android.tv.player.PlayerManager;
import com.fongmi.android.tv.setting.DanmakuSetting;
import com.fongmi.android.tv.ui.adapter.DanmakuAdapter;
import com.fongmi.android.tv.ui.custom.SpaceItemDecoration;
import com.fongmi.android.tv.utils.FileChooser;
import com.fongmi.android.tv.utils.Notify;
import com.fongmi.android.tv.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class DanmakuDialog extends BaseBottomSheetDialog implements DanmakuAdapter.OnClickListener, DanmakuListener {

    private final DanmakuAdapter adapter;
    private DialogDanmakuBinding binding;
    private PlayerManager player;

    public static DanmakuDialog create() {
        return new DanmakuDialog();
    }

    public DanmakuDialog() {
        this.adapter = new DanmakuAdapter(this);
    }

    public DanmakuDialog player(PlayerManager player) {
        this.player = player;
        return this;
    }

    public void show(FragmentActivity activity) {
        for (Fragment f : activity.getSupportFragmentManager().getFragments()) if (f instanceof DanmakuDialog) return;
        show(activity.getSupportFragmentManager(), null);
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return binding = DialogDanmakuBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        binding.recycler.setItemAnimator(null);
        binding.recycler.setHasFixedSize(true);
        binding.recycler.setAdapter(adapter.addAll(player.getDanmakus()));
        binding.recycler.addItemDecoration(new SpaceItemDecoration(1, 16));
        binding.recycler.post(() -> binding.recycler.scrollToPosition(adapter.getSelected()));
        binding.recycler.setVisibility(adapter.getItemCount() == 0 ? View.GONE : View.VISIBLE);
        // Keep the search action reachable even before an endpoint exists. Hiding it made
        // "no data source configured yet" indistinguishable from "this feature does nothing",
        // and left no way to fix it from the player. Metadata is still required: the search
        // dialog reads the title from it.
        binding.search.setVisibility(player.getMetadata() == null ? View.GONE : View.VISIBLE);
        updateShowIcon();
    }

    @Override
    protected void initEvent() {
        binding.search.setOnClickListener(this::onSearch);
        binding.choose.setOnClickListener(this::onChoose);
        binding.setting.setOnClickListener(this::onSetting);
        binding.show.setOnClickListener(this::onShow);
    }

    private void onShow(View view) {
        DanmakuSetting.putShow(!DanmakuSetting.isShow());
        player.applyDanmakuState();
        updateShowIcon();
    }

    private void updateShowIcon() {
        binding.show.setImageResource(DanmakuSetting.isEnabled() ? R.drawable.ic_control_danmaku_on : R.drawable.ic_control_danmaku_off);
    }

    private void onSearch(View view) {
        // Danmaku cannot be produced locally: the data comes from an endpoint that answers a
        // name/episode query. Say so instead of opening a search that can only fail.
        if (TextUtils.isEmpty(DanmakuSetting.getEffectiveApiUrl())) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.danmaku_api)
                    .setMessage(R.string.danmaku_api_missing)
                    .setPositiveButton(R.string.danmaku_api_configure, (dialog, which) -> showApiDialog())
                    .setNegativeButton(R.string.dialog_negative, null)
                    .show();
            return;
        }
        DanmakuSearchDialog.create().player(player).show(getActivity());
        dismiss();
    }

    private void showApiDialog() {
        // Shown from this dialog, so DanmakuApiDialog hands the result back to requireParentFragment
        // — that is this class, which is why it implements DanmakuListener.
        DanmakuApiDialog.show(this);
    }

    @Override
    public void setDanmakuApi(String url) {
        DanmakuSetting.putApiUrl(url);
        if (!TextUtils.isEmpty(url)) Notify.show(R.string.danmaku_api_saved);
    }

    private void onChoose(View view) {
        FileChooser.from(launcher).show(new String[]{"text/*"});
        player.pause();
    }

    private void onSetting(View view) {
        DanmakuSettingDialog.create().player(player).show(getActivity());
        dismiss();
    }

    @Override
    public void onItemClick(Danmaku item) {
        player.setDanmaku(item.isSelected() ? Danmaku.empty() : item);
        dismiss();
    }

    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null || result.getData().getData() == null) return;
        player.setDanmaku(Danmaku.from(FileChooser.getPathFromUri(result.getData().getData())));
        dismiss();
    });
}