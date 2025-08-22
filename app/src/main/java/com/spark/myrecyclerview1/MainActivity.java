package com.spark.myrecyclerview1;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    RecyclerContactAdapter adapter;
    ArrayList<item> arrContact = new ArrayList<>();
    FloatingActionButton btnAdd;
    EditText etName, etEmail;   // ✅ new fields

    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAdd = findViewById(R.id.btnAdd);
        etName = findViewById(R.id.etName);   // ✅ initialize
        etEmail = findViewById(R.id.etEmail); // ✅ initialize

        adapter = new RecyclerContactAdapter(this, arrContact);
        recyclerView.setAdapter(adapter);

        ref = FirebaseDatabase.getInstance().getReference("contacts");

        // ✅ Load data from Firebase
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                arrContact.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    item contact = ds.getValue(item.class);
                    if (contact != null) {
                        arrContact.add(contact);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
            }
        });

        // ✅ Add Button Click
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();

                if (name.isEmpty() || email.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter both name and email", Toast.LENGTH_SHORT).show();
                    return;
                }

                item newItem = new item(name, email, R.drawable.img); // ✅ uses your item.java

                String key = ref.push().getKey();
                ref.child(key).setValue(newItem);

                etName.setText("");
                etEmail.setText("");

                Toast.makeText(MainActivity.this, "Data added successfully", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
