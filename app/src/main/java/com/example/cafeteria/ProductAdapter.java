
package com.example.cafeteria;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class ProductAdapter extends ArrayAdapter<Product> {

    public ProductAdapter(Context context, ArrayList<Product> products) {
        super(context, 0, products);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.row_product, parent, false);
        }

        Product product = getItem(position);

        TextView tvRowTitle = convertView.findViewById(R.id.tvRowTitle);
        TextView tvRowCategory = convertView.findViewById(R.id.tvRowCategory);
        TextView tvRowMinutes = convertView.findViewById(R.id.tvRowMinutes);
        TextView tvRowCost = convertView.findViewById(R.id.tvRowCost);

        tvRowTitle.setText(product.getItem());
        tvRowCategory.setText(product.getExtra());
        tvRowMinutes.setText(product.getMinutes() + " דק'");
        tvRowCost.setText(product.getCost() + " ₪");

        return convertView;
    }
}
