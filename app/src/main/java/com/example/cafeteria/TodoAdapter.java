package com.example.cafeteria;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class TodoAdapter extends ArrayAdapter<Todo> {

    public TodoAdapter(Context context, ArrayList<Todo> todos) {
        super(context, 0, todos);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_todo, parent, false);
        }

        Todo todo = getItem(position);

        TextView tvRowTitle = convertView.findViewById(R.id.tvRowTitle);
        TextView tvRowCategory = convertView.findViewById(R.id.tvRowCategory);
        TextView tvRowMinutes = convertView.findViewById(R.id.tvRowMinutes);

        tvRowTitle.setText(todo.getTitle());
        tvRowCategory.setText(todo.getCategory());
        tvRowMinutes.setText(todo.getMinutes() + " דק'");

        return convertView;
    }
}
