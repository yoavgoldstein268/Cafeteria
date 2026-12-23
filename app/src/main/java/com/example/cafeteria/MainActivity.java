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
    ArrayList<Todo> todos = new ArrayList<>();
    TodoAdapter adapter;
    EditText etTitle, etCategory, etMinutes;
    TextView tvStatus;
    ListView lvTodos;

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

        etTitle = findViewById(R.id.etTitle);
        etCategory = findViewById(R.id.etCategory);
        etMinutes = findViewById(R.id.etMinutes);
        tvStatus = findViewById(R.id.tvStatus);
        lvTodos = findViewById(R.id.lvTodos);

        adapter = new TodoAdapter(this, todos);
        lvTodos.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addTodo();
            }
        });

        lvTodos.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Todo todo = todos.get(position);
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("מחיקת משימה")
                        .setMessage("למחוק את \"" + todo.getTitle() + "\"?")
                        .setPositiveButton("מחיקה", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteTodo(todo);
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
        loadTodos();
    }

    void addTodo() {
        String title = etTitle.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String minutesText = etMinutes.getText().toString();
        if (title.isEmpty()) {
            etTitle.setError("חובה למלא משימה");
            return;
        }
        if (category.isEmpty()) {
            etCategory.setError("חובה למלא קטגוריה");
            return;
        }
        if (minutesText.isEmpty()) {
            etMinutes.setError("חובה למלא דקות");
            return;
        }
        int minutes = Integer.parseInt(minutesText);

        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("category", category);
        data.put("minutes", minutes);

        tvStatus.setText("מוסיף...");
        db.collection("users").document(uid).collection("todos").add(data)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference ref) {
                        etTitle.setText("");
                        etCategory.setText("");
                        etMinutes.setText("");
                        loadTodos();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("ההוספה נכשלה: " + e.getMessage());
                    }
                });
    }

    void loadTodos() {
        tvStatus.setText("טוען...");
        db.collection("users").document(uid).collection("todos").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot result) {
                        todos.clear();
                        List<DocumentSnapshot> docs = result.getDocuments();
                        for (int i = 0; i < docs.size(); i++) {
                            DocumentSnapshot doc = docs.get(i);
                            String title = doc.getString("title");
                            String category = doc.getString("category");
                            Long minutesLong = doc.getLong("minutes");
                            int minutes = 0;
                            if (minutesLong != null) {
                                minutes = minutesLong.intValue();
                            }
                            Todo todo = new Todo(title, category, minutes);
                            todo.setId(doc.getId());
                            todos.add(todo);
                        }
                        adapter.notifyDataSetChanged();
                        tvStatus.setText("במשימות: " + todos.size());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                    }
                });
    }

    void deleteTodo(Todo todo) {
        db.collection("users").document(uid).collection("todos").document(todo.getId()).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(MainActivity.this, "נמחק", Toast.LENGTH_SHORT).show();
                        loadTodos();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("המחיקה נכשלה: " + e.getMessage());
                    }
                });
    }
}