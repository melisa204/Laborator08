package ro.pub.cs.systems.eim.lab08.calculatorwebservice.view;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import ro.pub.cs.systems.eim.lab08.calculatorwebservice.OperationRecord;
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.OperationsDatabaseHelper;
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.R;
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants;
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.network.CalculatorWebServiceAsyncTask;
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.network.QuoteServiceAsyncTask;

public class CalculatorWebServiceActivity extends AppCompatActivity {

    private EditText operator1EditText, operator2EditText;
    private TextView resultTextView;
    private Spinner operationSpinner, methodSpinner;
    private TextView quoteTextView;

    private final DisplayResultButtonClickListener displayResultButtonClickListener = new DisplayResultButtonClickListener();
    private final DisplayQuoteButtonClickListener displayQuoteButtonClickListener = new DisplayQuoteButtonClickListener();
    private final ShowHistoryButtonClickListener showHistoryButtonClickListener = new ShowHistoryButtonClickListener();
    private class DisplayResultButtonClickListener implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            String operator1 = operator1EditText.getText().toString();
            String operator2 = operator2EditText.getText().toString();
            String operation = operationSpinner.getSelectedItem().toString(); // direct textul
            String method = String.valueOf(methodSpinner.getSelectedItemPosition()); // pozitia ca sa transforme mai tarziu in int direct -> pozitia din vetorul din res/values/strings

            CalculatorWebServiceAsyncTask calculatorWebServiceAsyncTask = new CalculatorWebServiceAsyncTask(resultTextView, CalculatorWebServiceActivity.this);
            calculatorWebServiceAsyncTask.execute(operator1, operator2, operation, method);
        }

    }

    private class DisplayQuoteButtonClickListener implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            QuoteServiceAsyncTask quoteServiceAsyncTask = new QuoteServiceAsyncTask(quoteTextView);
            quoteServiceAsyncTask.execute(0);
        }

    }

    private class ShowHistoryButtonClickListener implements View.OnClickListener {

        @Override
        public void onClick(View view) {
            // trimit contextul bazei de date -> CalculatorWebServiceActivity.this
            OperationsDatabaseHelper dbHelper = new OperationsDatabaseHelper(CalculatorWebServiceActivity.this);
            List<OperationRecord> operations = dbHelper.getAllOperations();

            Log.d(Constants.TAG, "========== OPERATIONS HISTORY ==========");
            if (operations.isEmpty()) {
                Log.d(Constants.TAG, "No operations found in database.");
            } else {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                for (int i = 0; i < operations.size(); i++) {
                    OperationRecord operation = operations.get(i);
                    String timestamp = dateFormat.format(new Date(operation.getTimestamp()));
                    Log.d(Constants.TAG, "Operation #" + (i + 1) + ":");
                    Log.d(Constants.TAG, "  Operator 1: " + operation.getOperator1());
                    Log.d(Constants.TAG, "  Operator 2: " + operation.getOperator2());
                    Log.d(Constants.TAG, "  Operation: " + operation.getOperation());
                    Log.d(Constants.TAG, "  Method: " + operation.getMethod());
                    Log.d(Constants.TAG, "  Result: " + operation.getResult());
                    Log.d(Constants.TAG, "  Timestamp: " + timestamp);
                    Log.d(Constants.TAG, "  ---");
                }
            }
            Log.d(Constants.TAG, "========================================");
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator_web_service);

        operator1EditText = (EditText)findViewById(R.id.operator1_edit_text);
        operator2EditText = (EditText)findViewById(R.id.operator2_edit_text);
        resultTextView = (TextView)findViewById(R.id.result_text_view);
        operationSpinner = (Spinner)findViewById(R.id.operation_spinner);
        methodSpinner = (Spinner)findViewById(R.id.method_spinner);
        Button displayResultButton = (Button) findViewById(R.id.display_result_button);
        displayResultButton.setOnClickListener(displayResultButtonClickListener);
        quoteTextView = (TextView)findViewById(R.id.quote_text_view);

        Button displayQuoteButton = (Button)findViewById(R.id.button_quote);
        displayQuoteButton.setOnClickListener(displayQuoteButtonClickListener);

        Button showHistoryButton = (Button)findViewById(R.id.show_history_button);
        showHistoryButton.setOnClickListener(showHistoryButtonClickListener);
    }
}
