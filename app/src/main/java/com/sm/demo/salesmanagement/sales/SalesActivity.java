package com.sm.demo.salesmanagement.sales;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.sm.demo.salesmanagement.R;

import java.util.ArrayList;

public class SalesActivity extends AppCompatActivity {

    private EditText E1, E2, E3, E4, E5, E6, E7, E8, E9, saleSearchView;
    private ListView salesListView;
    private Spinner S1, S2;
    private TextView T1, T2;

    private SalesModel salModel;
    private SalesService salService;
    private SalesAdapter salAdapter;
    private ArrayList<SalesModel> salArrayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sales);

        salService = new SalesService(this);

        // FloatingActionButton
        FloatingActionButton fab = findViewById(R.id.add_sale_button);
        fab.setOnClickListener(view -> customAlertDialog());

        // ListView setup
        salesListView = findViewById(R.id.sales_list_view_id);
        try {
            salArrayList = new ArrayList<>(salService.getAllData());
            salAdapter = new SalesAdapter(SalesActivity.this, salArrayList, salService);
            salesListView.setAdapter(salAdapter);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Search bar
        saleSearchView = findViewById(R.id.sale_search);
        saleSearchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence cs, int arg1, int arg2, int arg3) {
                String searchText = cs.toString().toLowerCase();
                ArrayList<SalesModel> filteredList = new ArrayList<>();

                for (SalesModel item : salArrayList) {
                    if (item.getProductName().toLowerCase().contains(searchText)) {
                        filteredList.add(item);
                    }
                }

                salAdapter.setSalesList(filteredList); // ✅ gunakan setter
                ((BaseAdapter) salesListView.getAdapter()).notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.sales_option_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.add_sale_option_menu) {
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
        AlertDialog.Builder builder = new AlertDialog.Builder(SalesActivity.this);
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setTitle("Add Sale");
        final View inflateForm = getLayoutInflater().inflate(R.layout.sales_alert_dialog, null);
        builder.setView(inflateForm);
        builder.setCancelable(true);
        final AlertDialog dialog = builder.show();

        this.S1 = inflateForm.findViewById(R.id.sl_product_name);
        this.T1 = inflateForm.findViewById(R.id.s1_product_id);
        this.E1 = inflateForm.findViewById(R.id.sl_product_quantity);
        this.E2 = inflateForm.findViewById(R.id.sl_purchase_product_quantity);
        this.S2 = inflateForm.findViewById(R.id.sl_customer_name);
        this.T2 = inflateForm.findViewById(R.id.sl_customer_id);
        this.E3 = inflateForm.findViewById(R.id.sl_sales_date);
        this.E4 = inflateForm.findViewById(R.id.sl_sales_discount);
        this.E5 = inflateForm.findViewById(R.id.sl_sales_vat);
        this.E6 = inflateForm.findViewById(R.id.sl_sales_amount);
        this.E7 = inflateForm.findViewById(R.id.sl_sales_payment);
        this.E8 = inflateForm.findViewById(R.id.sl_sales_balance);
        this.E9 = inflateForm.findViewById(R.id.sl_sales_description);

        E3.setOnClickListener(v -> saleDate());

        Button saveButton = inflateForm.findViewById(R.id.sale_save_button);
        saveButton.setOnClickListener(view -> {
            try {
                addData(S1, T1, E1, E2, S2, T2, E3, E4, E5, E6, E7, E8, E9);

                // ✅ Perbaikan utama: gunakan setter, bukan akses langsung field private
                if (salAdapter == null) {
                    salAdapter = new SalesAdapter(SalesActivity.this, salArrayList, salService);
                    salesListView.setAdapter(salAdapter);
                }

                salAdapter.setSalesList(new ArrayList<>(salService.getAllData()));
                ((BaseAdapter) salesListView.getAdapter()).notifyDataSetChanged();

                dialog.dismiss();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    private void saleDate() {
        final java.util.Calendar calendar = java.util.Calendar.getInstance();
        int curYear = calendar.get(java.util.Calendar.YEAR);
        int curMonth = calendar.get(java.util.Calendar.MONTH);
        int curDayOfMonth = calendar.get(java.util.Calendar.DAY_OF_MONTH);

        DatePickerDialog pickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) ->
                        E3.setText(dayOfMonth + "/" + (month + 1) + "/" + year),
                curYear, curMonth, curDayOfMonth);
        pickerDialog.show();
    }

    private void addData(
            Spinner s1, TextView t1, EditText e1, EditText e2, Spinner s2, TextView t2,
            EditText e3, EditText e4, EditText e5, EditText e6, EditText e7, EditText e8, EditText e9) {

        try {
            String salS1 = s1.getSelectedItem().toString();
            String salT1 = t1.getText().toString();
            int salE1 = Integer.parseInt(e1.getText().toString());
            int salE2 = Integer.parseInt(e2.getText().toString());
            String salS2 = s2.getSelectedItem().toString();
            String salT2 = t2.getText().toString();
            String salE3 = e3.getText().toString();
            double salE4 = Double.parseDouble(e4.getText().toString());
            double salE5 = Double.parseDouble(e5.getText().toString());
            double salE6 = Double.parseDouble(e6.getText().toString());
            double salE7 = Double.parseDouble(e7.getText().toString());
            double salE8 = Double.parseDouble(e8.getText().toString());
            String salE9 = e9.getText().toString();

            SalesModel model = new SalesModel(
                    salS1, salT1, salE1, salE2, salS2, salT2,
                    salE3, salE4, salE5, salE6, salE7, salE8, salE9);

            if (!e1.getText().toString().trim().isEmpty()
                    && !e3.getText().toString().trim().isEmpty()
                    && !e6.getText().toString().trim().isEmpty()) {

                long data = salService.addAdd(model);
                Log.d("Add Data ====== : ", String.valueOf(data));

                if (data > 0) {
                    Toast.makeText(getApplicationContext(), "Saved successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Failed to save data", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(getApplicationContext(),
                        "Please insert the values into the required fields.",
                        Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
