package com.example.attendace;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class TeacherView extends AppCompatActivity {

    private EditText textEmailAddress, textPassword;
    private Button LoginAdmin, reglogin, adminForpassword, studentgo;
    private FirebaseAuth firebaseAuth;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "teacher_login_pref";
    private static final String KEY_IS_LOGGED_IN = "is_teacher_logged_in";
    private CheckBox showPasswordCheckBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_view);

        textEmailAddress = findViewById(R.id.TeacherEmail);
        textPassword = findViewById(R.id.TeacherPassword);
        LoginAdmin = findViewById(R.id.LoginAdmin);
        showPasswordCheckBox = findViewById(R.id.showPasswordCheckBox);
        reglogin = findViewById(R.id.regAdmin);
        adminForpassword = findViewById(R.id.adminFP);
        studentgo = findViewById(R.id.studentgo);

        firebaseAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        showPasswordCheckBox.setOnClickListener(v -> {
            boolean isChecked = showPasswordCheckBox.isChecked();
            if (isChecked) {
                textPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                textPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
        });

        LoginAdmin.setOnClickListener(v -> signInTeacher());

        reglogin.setOnClickListener(v -> {
            startActivity(new Intent(TeacherView.this, Teacher_Register.class));
        });

        adminForpassword.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherView.this, ForgotPassword.class);
            intent.putExtra("userType", "teacher");
            startActivity(intent);
        });

        studentgo.setOnClickListener(v -> {
            startActivity(new Intent(TeacherView.this, MainActivity.class));
            finish();
        });

        if (isLoggedIn()) {
            navigateToTeacherInternalActivity();
        }
    }

    private void saveLoginStatus(boolean isLoggedIn) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn);
        editor.apply();
    }

    private boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private void navigateToTeacherInternalActivity() {
        startActivity(new Intent(TeacherView.this, TeacherHome.class));
        finish();
    }

    private void signInTeacher() {
        final String email = textEmailAddress.getText().toString().trim();
        String password = textPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        checkUserDetails(email);
                    } else {
                        Toast.makeText(TeacherView.this, "Sign-in failed. Check credentials.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkUserDetails(final String email) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference().child("Users").child("teachers");
        Query query = userRef.orderByChild("email").equalTo(email);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    saveLoginStatus(true);
                    navigateToTeacherInternalActivity();
                } else {
                    Toast.makeText(TeacherView.this, "Teacher account not found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(TeacherView.this, "Error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}