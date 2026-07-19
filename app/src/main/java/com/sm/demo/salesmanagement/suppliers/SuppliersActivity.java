package com.sm.demo.salesmanagement.suppliers;

import android.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.os.Bundle;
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

import com.sm.demo.salesmanagement.R;

import java.util.ArrayList;

public class SuppliersActivity extends AppCompatActivity {

    private EditText E1, E2, E3, E4, E5, E6, E7, E8, E9, searchEditText;
    private ListView listView;

    private SuppliersService suppliersService;
    private SuppliersAdapter customAdapter;
    private ArrayList<SuppliersModel> modelArrayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suppliers);

        suppliersService = new SuppliersService(this);

        // FloatingActionButton untuk tambah supplier
        FloatingActionButton fab = findViewById(R.id.supplier_add_button);
        fab.setOnClickListener(view -> customAlertDialog());

        // Setup ListView dan adapter
        listView = findViewById(R.id.suppliers_list_view_id);
        modelArrayList = (ArrayList<SuppliersModel>) suppliersService.getAllData();
        customAdapter = new SuppliersAdapter(this, modelArrayList, suppliersService);
        listView.setAdapter(customAdapter);

        // Search field
        searchEditText = findViewById(R.id.supplier_search);
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence cs, int arg1, int arg2, int arg3) {
                filterList(cs.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Filter data untuk search
    private void filterList(String query) {
        ArrayList<SuppliersModel> filteredList = new ArrayList<>();
        for (SuppliersModel supplier : modelArrayList) {
            if (supplier.getSupplierName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(supplier);
            }
        }
        // Gunakan setter adapter, jangan akses private langsung
        customAdapter.setSuppliersList(filteredList);
    }

    // Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.suppliers_option_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.add_supplier_option_menu) {
            customAlertDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // Disabled back press
    }

    // AlertDialog untuk tambah supplier
    private void customAlertDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setTitle("Add Supplier");

        final View inflateForm = getLayoutInflater().inflate(R.layout.supplier_alert_dialog, null);
        builder.setView(inflateForm);
        builder.setCancelable(true);
        builder.create();

        final AlertDialog dialog = builder.show();

        E1 = inflateForm.findViewById(R.id.suppliers_alert_1);
        E2 = inflateForm.findViewById(R.id.suppliers_alert_2);
        E3 = inflateForm.findViewById(R.id.suppliers_alert_3);
        E4 = inflateForm.findViewById(R.id.suppliers_alert_4);
        E5 = inflateForm.findViewById(R.id.suppliers_alert_5);
        E6 = inflateForm.findViewById(R.id.suppliers_alert_6);
        E7 = inflateForm.findViewById(R.id.suppliers_alert_7);
        E8 = inflateForm.findViewById(R.id.suppliers_alert_8);
        E9 = inflateForm.findViewById(R.id.suppliers_alert_9);

        Button supplierSaveButton = inflateForm.findViewById(R.id.supplier_save_button);
        supplierSaveButton.setOnClickListener(view -> {
            try {
                addData(E1, E2, E3, E4, E5, E6, E7, E8, E9);

                // Gunakan setter adapter, jangan akses private langsung
                customAdapter.setSuppliersList((ArrayList<SuppliersModel>) suppliersService.getAllData());

                dialog.dismiss();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    // Menambahkan data supplier baru
    private void addData(EditText e1, EditText e2, EditText e3, EditText e4,
                         EditText e5, EditText e6, EditText e7, EditText e8, EditText e9) {

        if (!e1.getText().toString().trim().isEmpty() && !e4.getText().toString().trim().isEmpty()) {
            SuppliersModel model = new SuppliersModel(
                    e1.getText().toString(),
                    e2.getText().toString(),
                    e3.getText().toString(),
                    e4.getText().toString(),
                    e5.getText().toString(),
                    e6.getText().toString(),
                    e7.getText().toString(),
                    e8.getText().toString(),
                    e9.getText().toString()
            );

            long data = suppliersService.addData(model);
            Log.d("Add Data ====== : ", String.valueOf(data));
            if (data > 0) {
                Toast.makeText(getApplicationContext(), "Saved successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getApplicationContext(), "Save failed", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(getApplicationContext(), "Please fill mandatory fields.", Toast.LENGTH_LONG).show();
        }
    }
}
