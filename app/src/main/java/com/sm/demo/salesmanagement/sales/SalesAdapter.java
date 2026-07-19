package com.sm.demo.salesmanagement.sales;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.sm.demo.salesmanagement.R;

import java.util.ArrayList;

public class SalesAdapter extends BaseAdapter {

    private Activity context;
    private ArrayList<SalesModel> salesModelArrayList;
    private SalesService salesService;

    public SalesAdapter(Activity context, ArrayList<SalesModel> arrayList, SalesService service) {
        this.context = context;
        this.salesModelArrayList = arrayList;
        this.salesService = service;
    }

    // ✅ Setter resmi untuk memperbarui daftar data
    public void setSalesList(ArrayList<SalesModel> newList) {
        this.salesModelArrayList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder {
        TextView productName, productQuantity, salesDate, salesAmount, salesId;
    }

    @Override
    public int getCount() {
        return salesModelArrayList.size();
    }

    @Override
    public Object getItem(int position) {
        return salesModelArrayList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View convertView, final ViewGroup parent) {
        ViewHolder holder;
        final SalesModel dataModel = salesModelArrayList.get(position);

        if (convertView == null) {
            holder = new ViewHolder();
            convertView = LayoutInflater.from(context).inflate(R.layout.sales_list_row, parent, false);

            holder.productName = convertView.findViewById(R.id.sale_list_1);
            holder.productQuantity = convertView.findViewById(R.id.sale_list_2);
            holder.salesDate = convertView.findViewById(R.id.sale_list_3);
            holder.salesAmount = convertView.findViewById(R.id.sale_list_4);
            holder.salesId = convertView.findViewById(R.id.sale_list_5);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.productName.setText(dataModel.getProductName());
        holder.productQuantity.setText(String.valueOf(dataModel.getPurchaseProductQuantity()));
        holder.salesDate.setText(dataModel.getSalesDate());
        holder.salesAmount.setText(String.valueOf(dataModel.getSalesAmount()));
        holder.salesId.setText(String.valueOf(dataModel.getSalesId()));

        // Klik lama = hapus data
        convertView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Apakah kamu yakin ingin menghapus data ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        long result = salesService.deleteDataById(String.valueOf(dataModel.getSalesId()));
                        if (result > 0) {
                            // ✅ Gunakan setter untuk update list
                            setSalesList(new ArrayList<>(salesService.getAllData()));
                            Toast.makeText(context, "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Gagal menghapus data", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Tidak", (dialog, which) -> dialog.dismiss())
                    .show();
            return true;
        });

        // Klik biasa = edit data
        convertView.setOnClickListener(v -> editListItem(position));

        return convertView;
    }

    // Fungsi untuk edit data
    private void editListItem(final int position) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View layout = inflater.inflate(R.layout.sales_alert_dialog, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Edit Data Penjualan");
        builder.setView(layout);
        builder.setCancelable(true);
        AlertDialog dialog = builder.create();

        final Spinner sl1 = layout.findViewById(R.id.sl_product_name);
        final TextView sl1d = layout.findViewById(R.id.s1_product_id);
        final EditText sl2 = layout.findViewById(R.id.sl_product_quantity);
        final EditText sl3 = layout.findViewById(R.id.sl_purchase_product_quantity);
        final Spinner sl4 = layout.findViewById(R.id.sl_customer_name);
        final TextView sl2d = layout.findViewById(R.id.sl_customer_id);
        final EditText sl5 = layout.findViewById(R.id.sl_sales_date);
        final EditText sl6 = layout.findViewById(R.id.sl_sales_discount);
        final EditText sl7 = layout.findViewById(R.id.sl_sales_vat);
        final EditText sl8 = layout.findViewById(R.id.sl_sales_amount);
        final EditText sl9 = layout.findViewById(R.id.sl_sales_payment);
        final EditText sl10 = layout.findViewById(R.id.sl_sales_balance);
        final EditText sl11 = layout.findViewById(R.id.sl_sales_description);

        // Set nilai awal
        SalesModel model = salesModelArrayList.get(position);
        sl1d.setText(model.getProductId());
        sl2.setText(String.valueOf(model.getProductQuantity()));
        sl3.setText(String.valueOf(model.getPurchaseProductQuantity()));
        sl2d.setText(model.getCustomerId());
        sl5.setText(model.getSalesDate());
        sl6.setText(String.valueOf(model.getSalesDiscount()));
        sl7.setText(String.valueOf(model.getSalesVat()));
        sl8.setText(String.valueOf(model.getSalesAmount()));
        sl9.setText(String.valueOf(model.getSalesPayment()));
        sl10.setText(String.valueOf(model.getSalesBalance()));
        sl11.setText(model.getSalesDescription());

        Button saveButton = layout.findViewById(R.id.sale_save_button);
        saveButton.setOnClickListener(v -> {
            try {
                model.setProductName(sl1.getSelectedItem() != null ? sl1.getSelectedItem().toString() : "");
                model.setProductId(sl1d.getText().toString());
                model.setProductQuantity(Integer.parseInt(sl2.getText().toString()));
                model.setPurchaseProductQuantity(Integer.parseInt(sl3.getText().toString()));
                model.setCustomerName(sl4.getSelectedItem() != null ? sl4.getSelectedItem().toString() : "");
                model.setCustomerId(sl2d.getText().toString());
                model.setSalesDate(sl5.getText().toString());
                model.setSalesDiscount(Double.parseDouble(sl6.getText().toString()));
                model.setSalesVat(Double.parseDouble(sl7.getText().toString()));
                model.setSalesAmount(Double.parseDouble(sl8.getText().toString()));
                model.setSalesPayment(Double.parseDouble(sl9.getText().toString()));
                model.setSalesBalance(Double.parseDouble(sl10.getText().toString()));
                model.setSalesDescription(sl11.getText().toString());

                salesService.updateDataById(model, String.valueOf(model.getSalesId()));

                // ✅ Update list via setter
                setSalesList(new ArrayList<>(salesService.getAllData()));

                Toast.makeText(context, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } catch (Exception ex) {
                Toast.makeText(context, "Terjadi kesalahan saat update data", Toast.LENGTH_SHORT).show();
                ex.printStackTrace();
            }
        });

        dialog.show();
    }
}
