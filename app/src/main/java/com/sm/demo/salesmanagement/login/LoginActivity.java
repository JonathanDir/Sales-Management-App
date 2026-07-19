package com.sm.demo.salesmanagement.login;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.sm.demo.salesmanagement.HomeActivity;
import com.sm.demo.salesmanagement.R;
import com.sm.demo.salesmanagement.users.UsersActivity;
import com.sm.demo.salesmanagement.users.UsersModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class LoginActivity extends AppCompatActivity {

    public static final String TAG = "LoginActivity";
    private Button button;
    private EditText userName, passWord;
    private ImageView imageView;
    private TextView textView;
    private LoginService loginService;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        this.loginService = new LoginService(LoginActivity.this);

        this.textView = findViewById(R.id.for_registration);
        this.imageView = findViewById(R.id.login_photo);
        this.userName = findViewById(R.id.login_username);
        this.passWord = findViewById(R.id.login_password);
        this.button = findViewById(R.id.login_button);

        //===============================================| SharedPreferences Check |===========================================
        preferences = getSharedPreferences("loginInfo", Context.MODE_PRIVATE);
        boolean isLoggedIn = preferences.getBoolean("isLoggedIn", false);
        if (isLoggedIn) {
            goToHome();
        } else {

            // Jika belum login, lakukan validasi dari database
            passWord.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) { }

                @Override
                public void afterTextChanged(Editable s) {
                    UsersModel data = loginService.loginByUserPass(
                            userName.getText().toString(),
                            passWord.getText().toString()
                    );

                    if (data != null) {
                        try {
                            Log.d(TAG, data.getPhotoPath() + "/" + data.getPhotoName());
                            Log.d(TAG, new File(getFilesDir() + "/UsersPhoto/").getAbsolutePath());
                            imageView.setImageBitmap(BitmapFactory.decodeFile(data.getPhotoPath() + "/" + data.getPhotoName()));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        button.setOnClickListener(v -> {
                            SharedPreferences.Editor editor = preferences.edit();
                            editor.putBoolean("isLoggedIn", true);
                            editor.putString("userName", userName.getText().toString());
                            editor.putString("userPass", passWord.getText().toString());
                            editor.apply();

                            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                            startActivity(intent);
                            Toast.makeText(getApplicationContext(), "Login successfully", Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
        }

        //====================================================| Ke Halaman Registrasi |====================================================
        textView.setOnClickListener(v -> {
            ProgressDialog progressBar = ProgressDialog.show(
                    LoginActivity.this,
                    "Registration",
                    "Please wait to create a new account"
            );
            progressBar.setCancelable(true);
            Intent i = new Intent(getApplicationContext(), UsersActivity.class);
            startActivity(i);
        });

        saveAdminImageToInternalStorage();
    }

    //====================================================| Navigasi ke Home |====================================================
    private void goToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        startActivity(intent);
    }

    //=================================================| Simpan Gambar Admin di Internal Storage |=================================================
    protected String saveAdminImageToInternalStorage() {
        File directory = new File(getFilesDir() + "/UsersPhoto/");
        directory.mkdir();
        File file = new File(directory, "img_admin.png");

        try {
            OutputStream output = new FileOutputStream(file);
            Bitmap b = BitmapFactory.decodeResource(getApplicationContext().getResources(), R.drawable.admin);
            b.compress(Bitmap.CompressFormat.PNG, 100, output);
            output.flush();
            output.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return directory.getAbsolutePath();
    }
}
