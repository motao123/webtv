package com.fongmi.android.tv.api;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.collection.ArrayMap;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.bean.Danmaku;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.setting.DanmakuSetting;
import com.github.catvod.crawler.SpiderDebug;
import com.github.catvod.net.OkHttp;
import com.github.catvod.utils.Trans;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import okhttp3.Call;
import okhttp3.Response;

public class DanmakuApi {

    private static final String TAG = DanmakuApi.class.getSimpleName();
    private static final DanmakuSearchGeneration GENERATIONS = new DanmakuSearchGeneration();

    public static boolean canSearch() {
        return DanmakuSetting.isLoad() && DanmakuSetting.isAuto() && !TextUtils.isEmpty(DanmakuSetting.getEffectiveApiUrl());
    }

    public static Call newCall(String name, String episode) {
        return newCall(name, episode, TAG);
    }

    public static Call newCall(String name, String episode, String tag) {
        OkHttp.cancel(tag);
        name = Trans.t2s(name);
        episode = Trans.t2s(episode);
        String url = DanmakuSetting.getEffectiveApiUrl();
        if (url.contains("{name}") || url.contains("{episode}")) {
            return OkHttp.newCall(url.replace("{name}", name).replace("{episode}", episode), tag);
        } else {
            ArrayMap<String, String> params = new ArrayMap<>();
            params.put("name", name);
            params.put("episode", episode);
            return OkHttp.newCall(url, OkHttp.toBody(params), tag);
        }
    }

    public static void search(String name, String episode, String context, Supplier<String> currentContext, Consumer<Danmaku> found) {
        DanmakuSearchGeneration.Token token = GENERATIONS.begin(context);
        String url = DanmakuSetting.getEffectiveApiUrl();
        newCall(name, episode).enqueue(new Callback() {
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                String body = null;
                try {
                    body = response.body() == null ? null : response.body().string();
                    if (!response.isSuccessful()) {
                        // A danmaku endpoint is commonly a spider proxy call; an unimplemented
                        // "do" yields an error body, which used to be swallowed whole.
                        SpiderDebug.log(TAG, "search failed HTTP %d name=%s episode=%s body=%s", response.code(), name, episode, abbreviate(body));
                        return;
                    }
                    List<Danmaku> items = Danmaku.arrayFrom(body);
                    if (items.isEmpty()) {
                        // Silence here is what makes the feature look broken: the caller only
                        // ever reacts to a hit, so nothing at all happens on an empty answer.
                        SpiderDebug.log(TAG, "search returned nothing name=%s episode=%s endpoint=%s body=%s", name, episode, endpoint(url), abbreviate(body));
                        return;
                    }
                    items.stream().findFirst().ifPresent(item -> App.post(() -> {
                        if (GENERATIONS.isCurrent(token, currentContext.get())) found.accept(item);
                    }));
                } catch (Exception e) {
                    SpiderDebug.log(TAG, "search parse failed name=%s episode=%s body=%s", name, episode, abbreviate(body));
                }
            }

            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                SpiderDebug.log(TAG, "search call failed name=%s episode=%s endpoint=%s error=%s", name, episode, endpoint(url), e);
            }
        });
    }

    /** Keeps the endpoint host in the log without spilling a full query into it. */
    private static String endpoint(String url) {
        int cut = url.indexOf('?');
        return cut < 0 ? url : url.substring(0, cut);
    }

    private static String abbreviate(String body) {
        if (body == null) return "null";
        return body.length() <= 160 ? body : body.substring(0, 160) + "...";
    }

    public static void cancel(String tag) {
        OkHttp.cancel(tag);
    }

    public static void cancel() {
        GENERATIONS.invalidate();
        cancel(TAG);
    }
}
