package com.mobos.launcher;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

final class AppsAdapter extends BaseAdapter {

    private final Context context;
    private final List<AppInfo> items;

    AppsAdapter(Context context, List<AppInfo> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public AppInfo getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_app, parent, false);
            MotionEffects.press(view);
        }
        AppInfo app = getItem(position);
        ImageView icon = view.findViewById(R.id.appIcon);
        TextView label = view.findViewById(R.id.appLabel);

        int customIcon = IconPack.forPackage(app.packageName);
        if (customIcon != 0) {
            icon.setImageResource(customIcon);
        } else {
            icon.setImageDrawable(app.systemIcon);
        }
        IconStyle.applyGrid(icon, customIcon != 0);
        icon.setContentDescription(app.label);
        label.setText(app.label);
        return view;
    }
}
