package com.sm.demo.salesmanagement.products;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.sm.demo.salesmanagement.R;

import java.util.ArrayList;

public class ProductsActivity extends AppCompatActivity {

    private EditText E1, E2, E3, E4, E5, E6, E7;
    private ListView productsListView;

    protected static final String TAG = "ProductsActivity";

    ProductsModel model;
    private ProductsService pServie;
    protected ProductsAdapter customAdapter;
    private ArrayList<ProductsModel> pArrayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        this.pServie = new ProductsService(this);

        // FloatingActionButton Add Button (AndroidX)
        FloatingActionButton fab = findViewById(R.id.add_product_button);
        fab.setOnClickListener(view -> customAlertDialog());

        // Get all data in ListView
        productsListView = findViewById(R.id.products_list_view_id);
        try {
            pArrayList = (ArrayList<ProductsModel>) pServie.getAllProducts();
            customAdapter = new ProductsAdapter(ProductsActivity.this, pArrayList, pServie);
            productsListView.setAdapter(customAdapter);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Search filter
        E7 = findViewById(R.id.product_search);
        E7.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence cs, int arg1, int arg2, int arg3) {
                int textlength = cs.length();
                ArrayList<ProductsModel> tempArrayList = new ArrayList<>();
                for (ProductsModel c : pArrayList) {
                    if (textlength <= c.getProductName().length()) {
                        if (c.getProductName().toLowerCase().contains(cs.toString().toLowerCase())) {
                            tempArrayList.add(c);
                        }
                    }
                }
                customAdapter = new ProductsAdapter(ProductsActivity.this, tempArrayList, pServie);
                productsListView.setAdapter(customAdapter);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.products_option_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.add_product_option_menu) {
            customAlertDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // Disable back button
    }

    protected void customAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ProductsActivity.this);
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setTitle("Add Product");

        final View inflateForm = getLayoutInflater().inflate(R.layout.product_alert_dialog, null);
        builder.setView(inflateForm);
        builder.setCancelable(true);
        builder.create();

        final AlertDialog dialog = builder.show();

        this.E1 = inflateForm.findViewById(R.id.product_name);
        this.E2 = inflateForm.findViewById(R.id.product_code);
        this.E3 = inflateForm.findViewById(R.id.product_quantity);
        this.E4 = inflateForm.findViewById(R.id.product_price);
        this.E5 = inflateForm.findViewById(R.id.product_expire_date);
        this.E6 = inflateForm.findViewById(R.id.product_description);

        Button supplierSaveButton = inflateForm.findViewById(R.id.product_save_button);
        supplierSaveButton.setOnClickListener(view -> {
            try {
                addData(E1, E2, E3, E4, E5, E6);

                if (customAdapter == null) {
                    customAdapter = new ProductsAdapter(ProductsActivity.this, pArrayList, pServie);
                    productsListView.setAdapter(customAdapter);
                }

                try {
                    customAdapter.productsModelArrayList = (ArrayList<ProductsModel>) pServie.getAllProducts();
                    ((BaseAdapter) productsListView.getAdapter()).notifyDataSetChanged();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                dialog.cancel();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private void addData(EditText e1, EditText e2, EditText e3, EditText e4, EditText e5, EditText e6) {
        model = new ProductsModel(
                e1.getText().toString(),
                e2.getText().toString(),
                Integer.parseInt(e3.getText().toString()),
                Double.parseDouble(e4.getText().toString()),
                e5.getText().toString(),
                e6.getText().toString()
        );

        long data = ProductsActivity.this.pServie.addProduct(model);
        Log.d("Add Data ====== : ", String.valueOf(data));
        if (data > 0) {
            Toast.makeText(getApplicationContext(), "Saved successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getApplicationContext(), "Do not saved unsuccessfully", Toast.LENGTH_LONG).show();
        }
    }
}
