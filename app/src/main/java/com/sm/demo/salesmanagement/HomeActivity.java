package com.sm.demo.salesmanagement;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import com.sm.demo.salesmanagement.login.LoginActivity;
import com.sm.demo.salesmanagement.users.UsersActivity;
import com.sm.demo.salesmanagement.customers.CustomersActivity;
import com.sm.demo.salesmanagement.products.ProductsActivity;
import com.sm.demo.salesmanagement.profiles.ProfilesActivity;
import com.sm.demo.salesmanagement.purchases.PurchasesActivity;
import com.sm.demo.salesmanagement.sales.SalesActivity;
import com.sm.demo.salesmanagement.suppliers.SuppliersActivity;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    DrawerLayout drawerLayout;
    ActionBarDrawerToggle toggle;
    NavigationView navigationView;

    PieChart pieChart;
    BarChart barChart;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawerLayout = findViewById(R.id.drawer_id);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        navigationView = findViewById(R.id.navigation_id);
        navigationView.setNavigationItemSelectedListener(this);

        // Hyperlink TextViews
        TextView fb = findViewById(R.id.facebook_link);
        if (fb != null) {
            fb.setClickable(true);
            fb.setMovementMethod(LinkMovementMethod.getInstance());
            fb.setText(Html.fromHtml("<a href='http://www.facebook.com/hikamal'>f</a>"));
        }

        TextView twitter = findViewById(R.id.twitter_link);
        if (twitter != null) {
            twitter.setClickable(true);
            twitter.setMovementMethod(LinkMovementMethod.getInstance());
            twitter.setText(Html.fromHtml("<a href='http://www.twitter.com/himustofa'>t</a>"));
        }

        TextView yt = findViewById(R.id.youtube_link);
        if (yt != null) {
            yt.setClickable(true);
            yt.setMovementMethod(LinkMovementMethod.getInstance());
            yt.setText(Html.fromHtml("<a href='http://www.youtube.com'>y</a>"));
        }

        setupPieChart();
        setupBarChart();

        preferences = getSharedPreferences("loginInfo", MODE_PRIVATE);
        boolean isLoggedIn = preferences.getBoolean("isLoggedIn", false);
        String name = preferences.getString("userName", "Data not found");
        Toast.makeText(this, "SharedPreferences is " + isLoggedIn + " for " + name, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        // Disable back press (keep empty intentionally)
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (toggle != null && toggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Replaced switch-case with if/else checks to avoid "constant expression required" compile error
     * which sometimes appears when the wrong R is imported or resources aren't generated yet.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        int id = menuItem.getItemId();

        if (id == R.id.sales_id) {
            startActivity(new Intent(this, SalesActivity.class));
            return true;
        } else if (id == R.id.customers_id) {
            startActivity(new Intent(this, CustomersActivity.class));
            return true;
        } else if (id == R.id.purchases_id) {
            startActivity(new Intent(this, PurchasesActivity.class));
            return true;
        } else if (id == R.id.products_id) {
            startActivity(new Intent(this, ProductsActivity.class));
            return true;
        } else if (id == R.id.suppliers_id) {
            startActivity(new Intent(this, SuppliersActivity.class));
            return true;
        } else if (id == R.id.profiles_id) {
            startActivity(new Intent(this, ProfilesActivity.class));
            return true;
        } else if (id == R.id.users_id) {
            startActivity(new Intent(this, UsersActivity.class));
            return true;
        } else if (id == R.id.about_id) {
            aboutMe();
            return true;
        } else if (id == R.id.log_out) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.clear();
            editor.apply();
            startActivity(new Intent(this, LoginActivity.class));
            return true;
        }

        return false;
    }

    public void aboutMe() {
        new AlertDialog.Builder(this)
                .setTitle("About")
                .setMessage("Sales Management 2025\nVersion 1.0\n" + getString(R.string.developed_by))
                .setPositiveButton("OK", (dialogInterface, i) ->
                        Toast.makeText(getApplicationContext(), "Thank You", Toast.LENGTH_SHORT).show()
                ).show();
    }

    private void setupPieChart() {
        pieChart = findViewById(R.id.pie_chart);
        if (pieChart == null) return;

        pieChart.setUsePercentValues(true);
        Description d = new Description();
        d.setText("Sales by Region");
        d.setTextSize(15);
        pieChart.setDescription(d);

        pieChart.setExtraOffsets(5, 10, 5, 5);
        pieChart.setDragDecelerationFrictionCoef(0.99f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setTransparentCircleRadius(61f);

        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(30f, "Dhaka"));
        entries.add(new PieEntry(20f, "Chittagong"));
        entries.add(new PieEntry(2f, "Sylhet"));
        entries.add(new PieEntry(8f, "Madaripur"));
        entries.add(new PieEntry(40f, "Rajshahi"));

        // Easing depends on MPAndroidChart version — this usage works with recent versions
        pieChart.animateY(1000, Easing.EaseInCubic);

        PieDataSet dataSet = new PieDataSet(entries, "Districts");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);
        dataSet.setColors(ColorTemplate.JOYFUL_COLORS);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(10f);
        data.setValueTextColor(Color.YELLOW);
        pieChart.setData(data);
    }

    private void setupBarChart() {
        barChart = findViewById(R.id.bar_chart);
        if (barChart == null) return;

        barChart.setDrawBarShadow(false);
        barChart.setDrawValueAboveBar(true);
        barChart.setMaxVisibleValueCount(50);
        barChart.setPinchZoom(false);
        barChart.setDrawGridBackground(true);

        ArrayList<BarEntry> barList = new ArrayList<>();
        barList.add(new BarEntry(0, 40f));
        barList.add(new BarEntry(1, 44f));
        barList.add(new BarEntry(2, 30f));
        barList.add(new BarEntry(3, 10f));

        BarDataSet barDataSet = new BarDataSet(barList, "Monthly Data");
        barDataSet.setColors(ColorTemplate.COLORFUL_COLORS);

        BarData bData = new BarData(barDataSet);
        bData.setBarWidth(0.9f);
        barChart.setData(bData);

        final String[] months = new String[]{"Jan", "Feb", "Mar", "Apr"};

        XAxis ax = barChart.getXAxis();
        ax.setGranularity(1f);
        ax.setPosition(XAxis.XAxisPosition.BOTTOM);
        ax.setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                if (value >= 0 && value < months.length)
                    return months[(int) value];
                else
                    return "";
            }
        });
        barChart.invalidate(); // refresh chart
    }
}
