package com.example.learningresourceactivity.activities;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.fragments.AdminDashboardFragment;
import com.example.learningresourceactivity.fragments.LibraryFragment;
import com.example.learningresourceactivity.fragments.NotificationsFragment;
import com.example.learningresourceactivity.fragments.ProfileFragment;
import com.example.learningresourceactivity.fragments.UploadFragment;
import com.example.learningresourceactivity.models.NotificationsModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String userRole = "Student"; // default
    private long lastCheckedTimestamp = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        hideAllMenuItems();
        loadUserRole(currentUser.getUid());

        listenForNewUploads();
    }

    private void hideAllMenuItems() {
        bottomNavigationView.getMenu().findItem(R.id.nav_library).setVisible(false);
        bottomNavigationView.getMenu().findItem(R.id.nav_upload).setVisible(false);
        bottomNavigationView.getMenu().findItem(R.id.nav_notifications).setVisible(false);
        bottomNavigationView.getMenu().findItem(R.id.nav_profile).setVisible(false);
        bottomNavigationView.getMenu().findItem(R.id.nav_dashboard).setVisible(false);
    }

    private void loadUserRole(String uid) {
        db.collection("users").document(uid).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                userRole = snapshot.getString("role");
                if (userRole == null) userRole = "Student";

                if (userRole.equalsIgnoreCase("admin")) {
                    bottomNavigationView.getMenu().findItem(R.id.nav_dashboard).setVisible(true);
                    bottomNavigationView.getMenu().findItem(R.id.nav_profile).setVisible(true);
                    loadFragment(new AdminDashboardFragment());
                } else {
                    bottomNavigationView.getMenu().findItem(R.id.nav_library).setVisible(true);
                    bottomNavigationView.getMenu().findItem(R.id.nav_upload).setVisible(true);
                    bottomNavigationView.getMenu().findItem(R.id.nav_notifications).setVisible(true);
                    bottomNavigationView.getMenu().findItem(R.id.nav_profile).setVisible(true);
                    loadFragment(new LibraryFragment());
                }

                setupNavigationListener();
            }
        });
    }

    private void setupNavigationListener() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();

            if (id == R.id.nav_library) {
                selected = new LibraryFragment();
            } else if (id == R.id.nav_upload) {
                selected = new UploadFragment();
            } else if (id == R.id.nav_notifications) {
                selected = new NotificationsFragment();
            } else if (id == R.id.nav_profile) {
                selected = new ProfileFragment();
            } else if (id == R.id.nav_dashboard) {
                selected = new AdminDashboardFragment();
            }

            if (selected != null) loadFragment(selected);
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    /** LISTEN FOR NEW UPLOADS AND SHOW LOCAL NOTIFICATIONS **/
    private void listenForNewUploads() {
        db.collection("resources")
                .orderBy("timestamp")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null || value == null) return;

                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Long timestamp = doc.getLong("timestamp");

                            if (timestamp != null && timestamp > lastCheckedTimestamp) {
                                String title = doc.getString("title");
                                String subject = doc.getString("subject");

                                String finalTitle = title != null ? title : "New Resource";
                                String finalMessage = subject != null ? "Uploaded for: " + subject : "";

                                showLocalNotification(finalTitle, finalMessage);

                                // SAVE FIRESTORE NOTIFICATION
                                String uid = auth.getCurrentUser().getUid();
                                saveNotificationToFirestore(uid, finalTitle, finalMessage);
                            }
                        }

                        // Update lastCheckedTimestamp
                        if (!value.getDocuments().isEmpty()) {
                            DocumentSnapshot lastDoc = value.getDocuments().get(value.getDocuments().size() - 1);
                            Long ts = lastDoc.getLong("timestamp");
                            if (ts != null) lastCheckedTimestamp = ts;
                        }
                    }
                });
    }

    private void saveNotificationToFirestore(String userId, String title, String message) {
        long timestamp = System.currentTimeMillis();

        NotificationsModel notif = new NotificationsModel(title, message, timestamp);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .collection("notifications")
                .add(notif);
    }

    /** SHOW LOCAL NOTIFICATION **/
    private void showLocalNotification(String title, String subject) {
        String channelId = "resource_channel";
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId,
                    "Resource Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_notification) // replace with your drawable
                .setContentTitle("New Resource: " + title)
                .setContentText("Uploaded for: " + subject)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        int notificationId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        notificationManager.notify(notificationId, builder.build());
    }
}
