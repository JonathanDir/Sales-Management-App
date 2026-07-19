package com.sm.demo.salesmanagement.customers;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.sm.demo.salesmanagement.R;
import com.sm.demo.salesmanagement.databinding.ActivityCustomersBinding;

import java.util.ArrayList;

public class CustomersActivity extends AppCompatActivity {

    private CustomersModel custModel;
    private CustomersService cService;
    private CustomersAdapter custAdapter;
    private ArrayList<CustomersModel> custArrayList;

    // ViewBinding instance
    private ActivityCustomersBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ======== Initialize ViewBinding ========
        binding = ActivityCustomersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        cService = new CustomersService(this);

        // ======== Load initial data into ListView ========
        custArrayList = (ArrayList<CustomersModel>) cService.getAllCustomers();
        custAdapter = new CustomersAdapter(CustomersActivity.this, custArrayList, cService);
        binding.customersListViewId.setAdapter(custAdapter);

        // ======== FloatingActionButton add customer ========
        binding.addCustomerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAddCustomerDialog();
            }
        });

        // ======== Search functionality ========
        binding.customerSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override
            public void onTextChanged(CharSequence cs, int start, int before, int count) {
                filterCustomerList(cs.toString());
            }
            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    // ======== Filter list by search ========
    private void filterCustomerList(String query) {
        ArrayList<CustomersModel> filteredList = new ArrayList<>();
        for (CustomersModel customer : custArrayList) {
            if (customer.getCustomerName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(customer);
            }
        }
        custAdapter = new CustomersAdapter(CustomersActivity.this, filteredList, cService);
        binding.customersListViewId.setAdapter(custAdapter);
    }

    // ======== Show dialog to add customer ========
    private void showAddCustomerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Customer");
        View dialogView = getLayoutInflater().inflate(R.layout.customer_alert_dialog, null);
        builder.setView(dialogView);
        builder.setCancelable(true);

        final AlertDialog dialog = builder.show();

        final EditText name = dialogView.findViewById(R.id.customer_name);
        final EditText phone = dialogView.findViewById(R.id.customer_phone_number);
        final EditText email = dialogView.findViewById(R.id.customer_email);
        final EditText contactPerson = dialogView.findViewById(R.id.customer_contact_person);
        final EditText discount = dialogView.findViewById(R.id.customer_discount);
        final EditText address = dialogView.findViewById(R.id.customer_address);
        final EditText description = dialogView.findViewById(R.id.customer_description);

        Button saveButton = dialogView.findViewById(R.id.customer_save_button);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addCustomer(name, phone, email, contactPerson, discount, address, description);
                refreshCustomerList();
                dialog.dismiss();
            }
        });
    }

    // ======== Add customer to database ========
    private void addCustomer(EditText name, EditText phone, EditText email, EditText contactPerson,
                             EditText discount, EditText address, EditText description) {
        try {
            double discountValue = 0;
            if (!discount.getText().toString().isEmpty()) {
                discountValue = Double.parseDouble(discount.getText().toString());
            }

            custModel = new CustomersModel(
                    name.getText().toString(),
                    phone.getText().toString(),
                    email.getText().toString(),
                    contactPerson.getText().toString(),
                    discountValue,
                    address.getText().toString(),
                    description.getText().toString()
            );

            long result = cService.addCustomer(custModel);
            if (result > 0) {
                Toast.makeText(this, "Customer saved successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to save customer", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error adding customer", Toast.LENGTH_LONG).show();
        }
    }

    // ======== Refresh ListView ========
    private void refreshCustomerList() {
        custArrayList = (ArrayList<CustomersModel>) cService.getAllCustomers();
        custAdapter = new CustomersAdapter(CustomersActivity.this, custArrayList, cService);
        binding.customersListViewId.setAdapter(custAdapter);
    }

    @Override
    public void onBackPressed() {
        // Disable back press
    }
}
