
package com.example.cafeteria;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String uid;

    ArrayList<Product> products = new ArrayList<>();
    ProductAdapter adapter;

    EditText etItem, etExtra, etMinutes, etCost;
    TextView tvStatus;
    TextView tvTotalCost, tvTotalMinutes;
    ListView lvProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etItem = findViewById(R.id.etItem);
        etExtra = findViewById(R.id.etExtra);
        etMinutes = findViewById(R.id.etMinutes);
        etCost = findViewById(R.id.etCost);


        tvStatus = findViewById(R.id.tvStatus);
        tvTotalCost = findViewById(R.id.tvTotalCost);
        tvTotalMinutes = findViewById(R.id.tvTotalMinutes);
        lvProducts = findViewById(R.id.lvProducts);

        adapter = new ProductAdapter(this, products);
        lvProducts.setAdapter(adapter);
        lvProducts.setOnItemClickListener((parent, view, position, id) -> {

            Product product = products.get(position);

            Intent intent = new Intent(MainActivity.this,
                    ProductDetailsActivity.class);

            intent.putExtra("productId", product.getId());
            intent.putExtra("Item", product.getItem());
            intent.putExtra("extra", product.getExtra());
            intent.putExtra("minutes", product.getMinutes());
            intent.putExtra("cost", product.getCost());

            startActivity(intent);
        });
        Button btnAdd = findViewById(R.id.btnAdd);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addProduct();
            }
        });

        lvProducts.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {

                Product product = products.get(position);

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("מחיקת מוצר")
                        .setMessage("למחוק את \"" + product.getItem() + "\"?")
                        .setPositiveButton("מחיקה", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteProduct(product);
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .show();

                return true;
            }
        });

        Button btnLogout = findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    void addProduct() {

        String item = etItem.getText().toString().trim();
        String extra = etExtra.getText().toString().trim();
        String minutesText = etMinutes.getText().toString();
        String costText = etCost.getText().toString();

        if (item.isEmpty()) {
            etItem.setError("חובה למלא מוצר");
            return;
        }

        if (extra.isEmpty()) {
            etExtra.setError("חובה למלא תוספות");
            return;
        }

        if (minutesText.isEmpty()) {
            etMinutes.setError("חובה למלא דקות");
            return;
        }

        if (costText.isEmpty()) {
            etCost.setError("חובה למלא מחיר");
            return;
        }

        int minutes;
        int cost;

        try {
            minutes = Integer.parseInt(minutesText);
            cost = Integer.parseInt(costText);
        } catch (NumberFormatException e) {
            etMinutes.setError("יש להזין מספר תקין");
            etCost.setError("יש להזין מספר תקין");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("Item", item);
        data.put("extra", extra);
        data.put("minutes", minutes);
        data.put("cost", cost);

        tvStatus.setText("מוסיף מוצר...");

        db.collection("users").document(uid).collection("products").add(data)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference ref) {
                        etItem.setText("");
                        etExtra.setText("");
                        etMinutes.setText("");
                        etCost.setText("");
                        loadProducts();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("ההוספה נכשלה: " + e.getMessage());
                    }
                });
    }

    void loadProducts() {

        tvStatus.setText("טוען מוצרים...");

        db.collection("users").document(uid).collection("products").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot result) {

                        products.clear();

                        List<DocumentSnapshot> docs = result.getDocuments();

                        for (int i = 0; i < docs.size(); i++) {

                            DocumentSnapshot doc = docs.get(i);

                            String Item = doc.getString("Item");
                            String extra = doc.getString("extra");

                            Long minutesLong = doc.getLong("minutes");
                            int minutes = 0;

                            if (minutesLong != null) {
                                minutes = minutesLong.intValue();
                            }

                            Long costLong = doc.getLong("cost");
                            int cost = 0;

                            if (costLong != null) {
                                cost = costLong.intValue();
                            }

                            Product product = new Product(Item, extra, minutes, cost);
                            product.setId(doc.getId());
                            products.add(product);
                        }

                        adapter.notifyDataSetChanged();

// חישוב המחיר וזמן ההכנה הכוללים
                        int totalCost = 0;
                        int totalMinutes = 0;

                        for (int i = 0; i < products.size(); i++) {
                            Product product = products.get(i);

                            totalCost += product.getCost();
                            totalMinutes += product.getMinutes();
                        }

// הצגת הסכומים במסך
                        tvTotalCost.setText("מחיר כולל: " + totalCost + " ₪");
                        tvTotalMinutes.setText("זמן הכנה כולל: " + totalMinutes + " דקות");

                        tvStatus.setText("מוצרים: " + products.size());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("טעינת המוצרים נכשלה: " + e.getMessage());
                    }
                });
    }

    void deleteProduct(Product product) {

        db.collection("users").document(uid)
                .collection("products")
                .document(product.getId())
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(MainActivity.this, "המוצר נמחק", Toast.LENGTH_SHORT).show();
                        loadProducts();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("מחיקת המוצר נכשלה: " + e.getMessage());
                    }
                });
    }
}
