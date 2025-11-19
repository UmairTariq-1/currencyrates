package com.example.currencyrates;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity displays the list of currency rates in the format:
 * "EUR - 0.9100" and allows the user to filter by currency code.
 */
public class MainActivity extends AppCompatActivity
        implements DataLoader.OnDataLoadedListener {

    private static final String RATES_URL = "https://www.floatrates.com/daily/usd.xml";

    private EditText edtFilterCurrency;
    private ListView listCurrencyRates;
    private TextView txtStatus;

    private ArrayAdapter<String> listAdapter;

    private final List<CurrencyRate> allRates = new ArrayList<>();
    private final List<String> displayedRates = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtFilterCurrency = findViewById(R.id.edtFilterCurrency);
        listCurrencyRates = findViewById(R.id.listCurrencyRates);
        txtStatus = findViewById(R.id.txtStatus);

        listAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayedRates
        );
        listCurrencyRates.setAdapter(listAdapter);

        initFilterBehaviour();
        loadCurrencyRates();
    }

    private void initFilterBehaviour() {
        edtFilterCurrency.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
                // No action needed before text changes.
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                applyFilter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed after text changes.
            }
        });
    }

    private void loadCurrencyRates() {
        txtStatus.setText(R.string.status_loading);
        new DataLoader(this).execute(RATES_URL);
    }

    private void applyFilter(String filterText) {
        displayedRates.clear();

        if (filterText == null) {
            filterText = "";
        }

        String filter = filterText.trim().toUpperCase();

        for (CurrencyRate rate : allRates) {
            if (filter.isEmpty()) {
                displayedRates.add(rate.toString());
            } else {
                if (rate.getCurrencyCode().contains(filter)) {
                    displayedRates.add(rate.toString());
                }
            }
        }

        listAdapter.notifyDataSetChanged();
    }

    //region DataLoader.OnDataLoadedListener implementation

    @Override
    public void onDataLoaded(List<CurrencyRate> rates) {
        allRates.clear();
        allRates.addAll(rates);

        displayedRates.clear();
        for (CurrencyRate rate : allRates) {
            displayedRates.add(rate.toString());
        }

        listAdapter.notifyDataSetChanged();
        txtStatus.setText(R.string.status_loaded);
    }

    @Override
    public void onError(String message) {
        txtStatus.setText(R.string.status_error);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    //endregion
}
