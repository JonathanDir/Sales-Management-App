package com.sm.demo.salesmanagement.users;

import android.content.Intent;
import android.view.View;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.sm.demo.salesmanagement.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class UsersActivity extends AppCompatActivity {

    private static final int RESULT_LOAD_IMAGE = 1;
    private OutputStream output;
    private String userPhotoName;

    private UsersService usersService;
    private UsersAdapter customAdapter;

    private ArrayList<UsersModel> arrayList;
    private ImageView userPhoto;
    private EditText fullName, designation, email, phoneNumber, address, username, password, confirmPassword, search;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        usersService = new UsersService(this);

        listView = findViewById(R.id.users_list_view_id);
        arrayList = (ArrayList<UsersModel>) usersService.getUsers();
        customAdapter = new UsersAdapter(this, arrayList, usersService);
        listView.setAdapter(customAdapter);

        FloatingActionButton fab = findViewById(R.id.add_user_button);
        fab.setOnClickListener(view -> customAlertDialog());

        // Search
        search = findViewById(R.id.user_search);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence cs, int start, int before, int count) {
                int textlength = cs.length();
                ArrayList<UsersModel> tempArrayList = new ArrayList<>();
                for (UsersModel c : arrayList) {
                    if (textlength <= c.getUsername().length()) {
                        if (c.getUsername().toLowerCase().contains(cs.toString().toLowerCase())) {
                            tempArrayList.add(c);
                        }
                    }
                }
                customAdapter.setUsersList(tempArrayList);
            }
        });
    }

    @Override
    public void onBackPressed() {
        // disable back
    }

    private void customAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setTitle("Add User");
        final View layout = getLayoutInflater().inflate(R.layout.user_alert_dialog, null);
        builder.setView(layout);
        builder.setCancelable(true);

        final AlertDialog dialog = builder.show();

        userPhoto = layout.findViewById(R.id.reg_passport);
        fullName = layout.findViewById(R.id.reg_full_name);
        designation = layout.findViewById(R.id.reg_designation);
        email = layout.findViewById(R.id.reg_email);
        phoneNumber = layout.findViewById(R.id.reg_phone_number);
        address = layout.findViewById(R.id.reg_address);
        username = layout.findViewById(R.id.reg_username);
        password = layout.findViewById(R.id.reg_password);
        confirmPassword = layout.findViewById(R.id.reg_confirm_password);
        Button saveButton = layout.findViewById(R.id.reg_save_button);

        saveButton.setOnClickListener(v -> {
            addData();
            customAdapter.setUsersList((ArrayList<UsersModel>) usersService.getUsers());
            dialog.dismiss();
        });

        userPhoto.setOnClickListener(v -> {
            Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(galleryIntent, RESULT_LOAD_IMAGE);
        });
    }

    private void addData() {
        if (!fullName.getText().toString().trim().isEmpty()
                && !designation.getText().toString().trim().isEmpty()
                && !phoneNumber.getText().toString().trim().isEmpty()
                && !username.getText().toString().trim().isEmpty()
                && !password.getText().toString().trim().isEmpty()) {

            UsersModel model = new UsersModel(
                    fullName.getText().toString(),
                    designation.getText().toString(),
                    email.getText().toString(),
                    phoneNumber.getText().toString(),
                    address.getText().toString(),
                    username.getText().toString(),
                    password.getText().toString(),
                    userPhotoName,
                    new File(getFilesDir() + "/UsersPhoto/").getAbsolutePath()
            );

            long result = usersService.addUser(model);
            if (result > 0) {
                Bitmap bitmap = ((BitmapDrawable) userPhoto.getDrawable()).getBitmap();
                saveToInternalStorage(bitmap);
                Toast.makeText(this, "User added successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to add user", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RESULT_LOAD_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri selectImage = data.getData();
            userPhotoName = "img_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".png";
            userPhoto.setImageURI(selectImage);
        }
    }

    private void saveToInternalStorage(Bitmap bitmapImage) {
        File directory = new File(getFilesDir() + "/UsersPhoto/");
        directory.mkdir();
        File file = new File(directory, userPhotoName);
        try {
            output = new FileOutputStream(file);
            bitmapImage.compress(Bitmap.CompressFormat.PNG, 100, output);
            output.flush();
            output.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
