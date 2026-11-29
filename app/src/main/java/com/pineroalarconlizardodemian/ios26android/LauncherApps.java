package com.pineroalarconlizardodemian.ios26android;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class LauncherApps {

    public static List<AppEntry> getInstalledApps(Context context) {

        List<AppEntry> apps = new ArrayList<>();

        PackageManager pm = context.getPackageManager();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> activities =
                pm.queryIntentActivities(intent, 0);

        for (ResolveInfo info : activities) {

            String label = info.loadLabel(pm).toString();

            String packageName =
                    info.activityInfo.packageName;

            android.graphics.drawable.Drawable icon =
                    info.loadIcon(pm);

            apps.add(
                    new AppEntry(
                            label,
                            packageName,
                            icon
                    )
            );
        }

        Collections.sort(
                apps,
                Comparator.comparing(
                        app -> app.label.toLowerCase()
                )
        );

        return apps;
    }
}
