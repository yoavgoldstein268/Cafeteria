package com.example.cafeteria;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProductDetailsActivity extends AppCompatActivity {

    EditText etDetailItem, etDetailExtra, etDetailMinutes, etDetailCost;
    Button btnUpdateProduct;

    FirebaseFirestore db;
    String uid;
    String productId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        db = FirebaseFirestore.getInstance();

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        productId = getIntent().getStringExtra("productId");

        etDetailItem = findViewById(R.id.etDetailItem);
        etDetailExtra = findViewById(R.id.etDetailExtra);
        etDetailMinutes = findViewById(R.id.etDetailMinutes);
        etDetailCost = findViewById(R.id.etDetailCost);
        btnUpdateProduct = findViewById(R.id.btnUpdateProduct);

        // מציגים את פרטי המוצר שהגיעו מהמסך הקודם
        etDetailItem.setText(getIntent().getStringExtra("Item"));
        etDetailExtra.setText(getIntent().getStringExtra("extra"));
        etDetailMinutes.setText(
                String.valueOf(getIntent().getIntExtra("minutes", 0)));
        etDetailCost.setText(
                String.valueOf(getIntent().getIntExtra("cost", 0)));

        btnUpdateProduct.setOnClickListener(v -> updateProduct());
    }

    private void updateProduct() {

        String item = etDetailItem.getText().toString().trim();
        String extra = etDetailExtra.getText().toString().trim();
        String minutesText = etDetailMinutes.getText().toString().trim();
        String costText = etDetailCost.getText().toString().trim();

        if (item.isEmpty() || extra.isEmpty()
                || minutesText.isEmpty() || costText.isEmpty()) {
            Toast.makeText(this, "יש למלא את כל השדות",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes;
        int cost;

        try {
            minutes = Integer.parseInt(minutesText);
            cost = Integer.parseInt(costText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "יש להזין מספרים תקינים",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("Item", item);
        data.put("extra", extra);
        data.put("minutes", minutes);
        data.put("cost", cost);

        // מעדכנים את המסמך הקיים לפי ה-ID שלו
        db.collection("users")
                .document(uid)
                .collection("products")
                .document(productId)
                .update(data)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "המוצר עודכן בהצלחה",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "שגיאה בעדכון המוצר",
                            Toast.LENGTH_SHORT).show();
                });
    }
}