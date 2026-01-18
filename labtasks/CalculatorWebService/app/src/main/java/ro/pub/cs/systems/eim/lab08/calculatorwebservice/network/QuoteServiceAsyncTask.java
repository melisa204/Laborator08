package ro.pub.cs.systems.eim.lab08.calculatorwebservice.network;

import android.os.AsyncTask;
import android.util.JsonReader;
import android.util.Log;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants;

public class QuoteServiceAsyncTask extends AsyncTask<Integer, Void, String> {
    private TextView quoteTextView;

    public QuoteServiceAsyncTask(TextView resultTextView) {
        this.quoteTextView = resultTextView;
    }

    @Override
    protected String doInBackground(Integer... params) {
        int quoteIndex = params.length > 0 && params[0] != null ? params[0] : 0;
        // create an instance of a okhttp object
        OkHttpClient client = new OkHttpClient();
        Request request = null;

        // skip = peste cate sare
        // limit = cate returneaza
        String getstr = "https://dummyjson.com/quotes?skip=" + quoteIndex + "&limit=1";
//        String getstr = "https://dummyjson.com/quotes";
        request = new Request.Builder()
                .url(getstr)
                .build();

        // executam requestul si salvam resultul
        try (Response response = client.newCall(request).execute()) {
            String result;
            if (response.isSuccessful() && response.body() != null) {
                JsonReader jsonReader = new JsonReader(response.body().charStream());
                result = jsonReader.toString();

                String jsonResponse = response.body().string();
                JSONObject jsonObject = new JSONObject(jsonResponse);
                JSONArray quotesArray = jsonObject.getJSONArray("quotes");

                if (quotesArray.length() > 0) {
                    JSONObject quote = quotesArray.getJSONObject(0);
                    String quoteText = quote.getString("quote");
                    String quoteAuthor = quote.getString("author");
                    return "\"" + quoteText + "\"\n\n- " + quoteAuthor;
                } else {
                    // If we've reached the end, wrap around to the beginning
                    Request fallbackRequest = new Request.Builder()
                            .url("https://dummyjson.com/quotes?skip=0&limit=1")
                            .build();
                    Response fallbackResponse = client.newCall(fallbackRequest).execute();
                    if (fallbackResponse.isSuccessful() && fallbackResponse.body() != null) {
                        JSONObject fallbackJson = new JSONObject(fallbackResponse.body().string());
                        JSONArray fallbackArray = fallbackJson.getJSONArray("quotes");
                        if (fallbackArray.length() > 0) {
                            JSONObject quote = fallbackArray.getJSONObject(0);
                            String quoteText = quote.getString("quote");
                            String quoteAuthor = quote.getString("author");
                            return "\"" + quoteText + "\"\n\n- " + quoteAuthor;
                        }
                    }
                    return "No quotes available";
                }
            } else {
                result = "Error: " + response.code() + " " + response.message();
            }

            return result;
        } catch (IOException e) {
            Log.e(Constants.TAG, "OkHttp request failed: " + e.getMessage());
            String errorMessage = "Error: " + e.getMessage();

            return errorMessage;
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        // 1. GET
        // a) build the URL into a Get object (append the operators / operations to the Internet address)
        // b) create an instance of a HttpUrl.Builder object
        // c) execute the request, thus generating the result

        // 2. POST
        // a) build the URL into a PostBody object
        // b) create an instance of a RequestBuilder object
        // c) execute the request, thus generating the result
    }

    @Override
    protected void onPostExecute(String result) { // mesajul dupa ce s a executat
        // display the result in resultTextView
        quoteTextView.setText(result);
    }

//    @Override
//    protected void onPreExecute() { // inainte sa inceapa executia
//        // display the result in resultTextView
//        quoteTextView.setText("Se calculeaza");
//    }

}