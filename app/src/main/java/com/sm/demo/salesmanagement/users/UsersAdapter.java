package com.sm.demo.salesmanagement.users;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import androidx.appcompat.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.sm.demo.salesmanagement.R;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;

public class UsersAdapter extends BaseAdapter {

    private Activity context;
    private ArrayList<UsersModel> arrayList;
    private UsersService service;

    public UsersAdapter(Activity context, ArrayList<UsersModel> arrayList, UsersService service) {
        this.context = context;
        this.arrayList = arrayList;
        this.service = service;
    }

    // Setter untuk update list dari luar
    public void setUsersList(ArrayList<UsersModel> newList) {
        this.arrayList = newList;
        notifyDataSetChanged();
    }

    // ViewHolder pattern
    public static class ViewHolder {
        TextView userId, userName, userEmail, userRole, userPhone;
        ImageView userPhoto;
    }

    @Override
    public int getCount() {
        return arrayList.size();
    }

    @Override
    public Object getItem(int position) {
        return arrayList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        final UsersModel user = arrayList.get(position);

        if (convertView == null) {
            holder = new ViewHolder();
            convertView = LayoutInflater.from(context).inflate(R.layout.users_list_row, parent, false);

            holder.userId = convertView.findViewById(R.id.user_id);
            holder.userName = convertView.findViewById(R.id.user_name);
            holder.userEmail = convertView.findViewById(R.id.user_email);
            holder.userRole = convertView.findViewById(R.id.user_role);
            holder.userPhone = convertView.findViewById(R.id.user_phone);
            holder.userPhoto = convertView.findViewById(R.id.reg_passport);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.userId.setText(String.valueOf(user.getUserId()));
        holder.userName.setText(user.getFullName());
        holder.userEmail.setText(user.getEmail());
        holder.userRole.setText(user.getDesignation());
        holder.userPhone.setText(user.getPhoneNumber());

        Bitmap bitmap = loadImageToListView(position);
        if (bitmap != null) {
            holder.userPhoto.setImageBitmap(bitmap);
        }

        // Long click untuk hapus
        convertView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Confirm Delete")
                    .setMessage("Do you want to delete this user?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        long result = service.deleteDataById(String.valueOf(user.getUserId()));
                        if (result > 0) {
                            // Hapus file photo jika ada
                            try {
                                new File(user.getPhotoPath(), user.getPhotoName()).delete();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            setUsersList((ArrayList<UsersModel>) service.getUsers());
                            Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Delete failed", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        });

        // Single click untuk edit
        convertView.setOnClickListener(v -> editListItem(position));

        return convertView;
    }

    // Edit user
    private void editListItem(int position) {
        UsersModel user = arrayList.get(position);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit User");
        builder.setIcon(R.mipmap.ic_launcher);

        View layout = LayoutInflater.from(context).inflate(R.layout.user_alert_dialog, null);
        builder.setView(layout);
        builder.setCancelable(true);

        AlertDialog dialog = builder.show();

        ImageView userPhoto = layout.findViewById(R.id.reg_passport);
        userPhoto.setImageBitmap(loadImageToListView(position));

        EditText fullName = layout.findViewById(R.id.reg_full_name);
        EditText email = layout.findViewById(R.id.reg_email);
        EditText phone = layout.findViewById(R.id.reg_phone_number);
        EditText role = layout.findViewById(R.id.reg_role);
        EditText username = layout.findViewById(R.id.reg_username);
        EditText password = layout.findViewById(R.id.reg_password);
        EditText confirmPassword = layout.findViewById(R.id.reg_confirm_password);
        Button saveButton = layout.findViewById(R.id.reg_save_button);

        fullName.setText(user.getFullName());
        email.setText(user.getEmail());
        phone.setText(user.getPhoneNumber());
        role.setText(user.getDesignation());
        username.setText(user.getUsername());
        password.setText(user.getPassword());
        confirmPassword.setText(user.getPassword());

        saveButton.setOnClickListener(v -> {
            try {
                user.setFullName(fullName.getText().toString());
                user.setEmail(email.getText().toString());
                user.setPhoneNumber(phone.getText().toString());
                user.setRole(role.getText().toString());
                user.setUsername(username.getText().toString());
                user.setPassword(password.getText().toString());

                service.updateDataById(user, String.valueOf(user.getUserId()));
                setUsersList((ArrayList<UsersModel>) service.getUsers());
                dialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        userPhoto.setOnClickListener(v -> {
            Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            context.startActivityForResult(galleryIntent, position);
        });
    }

    // Load photo dari storage
    private Bitmap loadImageToListView(int position) {
        Bitmap bitmap = null;
        try {
            UsersModel user = arrayList.get(position);
            File file = new File(user.getPhotoPath(), user.getPhotoName());
            bitmap = BitmapFactory.decodeStream(new FileInputStream(file));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return bitmap;
    }
}
