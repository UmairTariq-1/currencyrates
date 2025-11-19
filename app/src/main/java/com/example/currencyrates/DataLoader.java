package com.example.currencyrates;

import android.os.AsyncTask;

import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;

/**
 * DataLoader is responsible for downloading and parsing data
 * from the given URL in the background.
 */
public class DataLoader extends AsyncTask<String, Void, List<CurrencyRate>> {

    public interface OnDataLoadedListener {
        void onDataLoaded(List<CurrencyRate> rates);
        void onError(String message);
    }

    private final OnDataLoadedListener listener;
    private String errorMessage = null;

    public DataLoader(OnDataLoadedListener listener) {
        this.listener = listener;
    }

    @Override
    protected List<CurrencyRate> doInBackground(String... params) {
        if (params == null || params.length == 0) {
            errorMessage = "No URL provided.";
            return null;
        }

        String urlString = params[0];

        InputStream inputStream = null;
        try {
            inputStream = downloadUrlContent(urlString);

            XmlRatesParser parser = new XmlRatesParser();
            return parser.parse(inputStream);

        } catch (IOException e) {
            errorMessage = "Network error: " + e.getMessage();
        } catch (ParserConfigurationException e) {
            errorMessage = "Parser configuration error: " + e.getMessage();
        } catch (SAXException e) {
            errorMessage = "XML parsing error: " + e.getMessage();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException ignored) {
                }
            }
        }
        return null;
    }

    @Override
    protected void onPostExecute(List<CurrencyRate> result) {
        super.onPostExecute(result);

        if (listener == null) {
            return;
        }

        if (result != null) {
            listener.onDataLoaded(result);
        } else {
            if (errorMessage == null) {
                errorMessage = "Unknown error occurred.";
            }
            listener.onError(errorMessage);
        }
    }

    private InputStream downloadUrlContent(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        connection.setReadTimeout(10000);
        connection.setConnectTimeout(15000);
        connection.setRequestMethod("GET");
        connection.setDoInput(true);

        connection.connect();
        return connection.getInputStream();
    }
}
