package com.sm.demo.salesmanagement.suppliers;

import android.app.Activity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.sm.demo.salesmanagement.R;

import java.util.ArrayList;

public class SuppliersAdapter extends BaseAdapter {

    private Activity context;
    private ArrayList<SuppliersModel> suppliersArrayList;
    private SuppliersService suppliersService;

    public SuppliersAdapter(Activity context, ArrayList<SuppliersModel> arrayList, SuppliersService service) {
        this.context = context;
        this.suppliersArrayList = arrayList;
        this.suppliersService = service;
    }

    // Setter untuk update list dari luar
    public void setSuppliersList(ArrayList<SuppliersModel> list) {
        this.suppliersArrayList = list;
        notifyDataSetChanged();
    }

    // ViewHolder untuk efisiensi ListView
    public static class ViewHolder {
        TextView EL1, EL2, EL3, EL4, EL5, EL6;
    }

    @Override
    public int getCount() {
        return suppliersArrayList.size();
    }

    @Override
    public Object getItem(int position) {
        return suppliersArrayList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View viewRow, ViewGroup parent) {
        ViewHolder holder;
        final SuppliersModel dataModel = suppliersArrayList.get(position);

        if (viewRow == null) {
            holder = new ViewHolder();
            viewRow = LayoutInflater.from(context).inflate(R.layout.suppliers_list_row, parent, false);

            holder.EL1.setText(dataModel.getSupplierName());
            holder.EL2.setText(dataModel.getSupplierCompanyName());
            holder.EL3.setText(dataModel.getSupplierPhoneNumber());
            holder.EL4.setText(dataModel.getSupplierEmail());
            holder.EL5.setText(dataModel.getSupplierAddress());
            holder.EL6.setText(String.valueOf(dataModel.getSupplierId()));

            viewRow.setTag(holder);
        } else {
            holder = (ViewHolder) viewRow.getTag();
        }

        holder.EL1.setText(dataModel.getSupplierName());
        holder.EL2.setText(dataModel.getSupplierCompanyName());
        holder.EL3.setText(dataModel.getSupplierPhoneNumber());
        holder.EL4.setText(dataModel.getSupplierEmail());
        holder.EL5.setText(dataModel.getSupplierAddress());
        holder.EL6.setText(String.valueOf(dataModel.getSupplierId()));

        // Long click untuk hapus
        final int pos = position;
        viewRow.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Apakah kamu yakin ingin menghapus supplier ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        long result = suppliersService.deleteDataById(String.valueOf(dataModel.getSupplierId()));
                        if (result > 0) {
                            suppliersArrayList = (ArrayList<SuppliersModel>) suppliersService.getAllData();
                            notifyDataSetChanged();
                            Toast.makeText(context, "Supplier berhasil dihapus", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Gagal menghapus supplier", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Tidak", (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        });

        // Single click untuk edit
        viewRow.setOnClickListener(v -> editListItem(pos, dataModel));

        return viewRow;
    }

    // Popup edit supplier
    private void editListItem(final int positionPopup, SuppliersModel model) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setIcon(R.mipmap.ic_launcher);
        builder.setTitle("Edit Supplier");

        View layout = LayoutInflater.from(context).inflate(R.layout.supplier_alert_dialog, null);
        builder.setView(layout);
        builder.setCancelable(true);

        AlertDialog dialog = builder.create();
        dialog.show();

        final EditText a = layout.findViewById(R.id.suppliers_alert_1);
        final EditText b = layout.findViewById(R.id.suppliers_alert_2);
        final EditText c = layout.findViewById(R.id.suppliers_alert_3);
        final EditText d = layout.findViewById(R.id.suppliers_alert_4);
        final EditText e = layout.findViewById(R.id.suppliers_alert_5);
        final EditText f = layout.findViewById(R.id.suppliers_alert_6);
        final EditText g = layout.findViewById(R.id.suppliers_alert_7);
        final EditText h = layout.findViewById(R.id.suppliers_alert_8);
        final EditText i = layout.findViewById(R.id.suppliers_alert_9);

        // Set nilai awal
        a.setText(model.getSupplierName());
        b.setText(model.getSupplierCompanyName());
        c.setText(model.getSupplierContactPerson());
        d.setText(model.getSupplierPhoneNumber());
        e.setText(model.getSupplierAddress());
        f.setText(model.getSupplierBankName());
        g.setText(model.getSupplierBankAccount());
        h.setText(model.getSupplierEmail());
        i.setText(model.getSupplierWebsite());

        Button saveButton = layout.findViewById(R.id.supplier_save_button);
        saveButton.setOnClickListener(v -> {
            try {
                model.setSupplierName(a.getText().toString());
                model.setSupplierCompanyName(b.getText().toString());
                model.setSupplierContactPerson(c.getText().toString());
                model.setSupplierPhoneNumber(d.getText().toString());
                model.setSupplierAddress(e.getText().toString());
                model.setSupplierBankName(f.getText().toString());
                model.setSupplierBankAccount(g.getText().toString());
                model.setSupplierEmail(h.getText().toString());
                model.setSupplierWebsite(i.getText().toString());

                suppliersService.updateDataById(model, String.valueOf(model.getSupplierId()));
                suppliersArrayList = (ArrayList<SuppliersModel>) suppliersService.getAllData();
                notifyDataSetChanged();
                dialog.dismiss();
                Toast.makeText(context, "Supplier berhasil diperbarui", Toast.LENGTH_SHORT).show();
            } catch (Exception ex) {
                Log.e("SuppliersAdapter", "Error updating data", ex);
                Toast.makeText(context, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
