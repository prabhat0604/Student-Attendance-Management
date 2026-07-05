package com.example.attendace;

import android.content.Intent;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Internal extends AppCompatActivity {
    private Button scan, yourattendance, aboutteam, yourprofile;
    private TextView userNameTextView;
    private ImageView InternalProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_internal);

        scan = findViewById(R.id.qr);
        yourattendance = findViewById(R.id.atten);
        aboutteam = findViewById(R.id.AboutTeam);
        yourprofile = findViewById(R.id.YourProfile);
        userNameTextView = findViewById(R.id.userNameTextView);
        InternalProfile = findViewById(R.id.InternalProfile);

        scan.setOnClickListener(v -> scan());
        yourattendance.setOnClickListener(v -> yourattendance());
        aboutteam.setOnClickListener(v -> aboutteam());
        yourprofile.setOnClickListener(v -> yourprofile());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userEmail = user.getEmail();
            checkUserRollNumber(userEmail);
        } else {
            userNameTextView.setText("Guest");
        }
    }

    private void checkUserRollNumber(String userEmail) {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("Users").child("students");
        usersRef.orderByChild("email").equalTo(userEmail).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        String profilePhotoUrl = userSnapshot.child("profilePhotoUrl").getValue(String.class);
                        String name = userSnapshot.child("name").getValue(String.class);
                        userNameTextView.setText(name != null ? name : "Student");
                        
                        if (profilePhotoUrl != null && !profilePhotoUrl.isEmpty()) {
                            Glide.with(Internal.this)
                                    .load(profilePhotoUrl)
                                    .apply(RequestOptions.circleCropTransform())
                                    .into(InternalProfile);
                        }
                    }
                } else {
                    userNameTextView.setText("Welcome, Guest");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(Internal.this, "Error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void yourattendance() {
        String spreadsheetUrl = "https://docs.google.com/spreadsheets/d/1QiLAG5u_Xz5qyGbPWUjNAOHYrKewS4c_K_ghoUuI5Pk/edit#gid=63758129";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(spreadsheetUrl));
        startActivity(intent);
    }

    private void aboutteam() {
        startActivity(new Intent(this, AboutTeam.class));
    }

    private void yourprofile() {
        startActivity(new Intent(this, YourProfile.class));
    }

    private void scan() {
        if (isNetworkConnectedToDesiredIP()) {
            startActivity(new Intent(this, QRCodeScannerActivity.class));
        } else {
            Toast.makeText(this, "Network warning: Not on campus Wi-Fi, but proceeding...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, QRCodeScannerActivity.class));
        }
    }

    public boolean isNetworkConnectedToDesiredIP() {
        String desiredIpAddressPrefix = "192.168.1";
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        int ipAddress = wifiInfo.getIpAddress();

        String deviceIpAddress = String.format(
                "%d.%d.%d.%d",
                (ipAddress & 0xff),
                (ipAddress >> 8 & 0xff),
                (ipAddress >> 16 & 0xff),
                (ipAddress >> 24 & 0xff)
        );

        Log.d("NetworkStatus", "Device IP Address: " + deviceIpAddress);
        return deviceIpAddress.startsWith(desiredIpAddressPrefix);
    }
}