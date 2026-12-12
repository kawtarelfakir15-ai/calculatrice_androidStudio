package ma.ensaf.myfirstapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.navigation.NavigationView;

public class ScientificActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvDisplay;
    private StringBuilder displayText = new StringBuilder();
    private WebView webView;
    private boolean isNewCalculation = true;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scientific);

        tvDisplay = findViewById(R.id.tvSciDisplay);
        webView = findViewById(R.id.webView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient());

        drawerLayout = findViewById(R.id.drawer_layout_sci);
        navigationView = findViewById(R.id.nav_view_sci);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.calc_standard) {
                Intent intent = new Intent(ScientificActivity.this, MainActivity2.class);
                startActivity(intent);
                finish();
            } else if (id == R.id.calc_science) {
                Toast.makeText(ScientificActivity.this, "You are already in Scientific", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.action_logout) {
                Intent intent = new Intent(ScientificActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        int[] buttons = {
                R.id.btnSin, R.id.btnCos, R.id.btnTan, R.id.btnLog, R.id.btnLn,
                R.id.btnSqrt, R.id.btnPowY, R.id.btnPow2, R.id.btnPi, R.id.btnE,
                R.id.btnClear, R.id.btnBackspace, R.id.btnOpenParen, R.id.btnCloseParen, R.id.btnDivide,
                R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnMultiply, R.id.btnSubtract,
                R.id.btn4, R.id.btn5, R.id.btn6, R.id.btnAdd, R.id.btnFact,
                R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn0, R.id.btnDot,
                R.id.btnEquals, R.id.btnMore
        };

        for (int id : buttons) {
            findViewById(id).setOnClickListener(this);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void appendText(String text) {
        if (isNewCalculation) {

            boolean isOperator = text.equals("+") || text.equals("-") || text.equals("*") || text.equals("/") || text.equals("^") || text.equals("!");

            if (!isOperator) {
                displayText.setLength(0);
            }
            isNewCalculation = false;
        }
        displayText.append(text);
        updateDisplay();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        String buttonText = ((Button) v).getText().toString();

        if (id == R.id.btnClear) {
            displayText.setLength(0);
            tvDisplay.setText("0");
            isNewCalculation = true;
        } else if (id == R.id.btnBackspace) {
            if (displayText.length() > 0) {
                displayText.deleteCharAt(displayText.length() - 1);
                updateDisplay();
            }
        } else if (id == R.id.btnEquals) {
            calculateResult();
            isNewCalculation = true;
        } else if (id == R.id.btnMore) {
            showAdvancedDialog();
        } else {

            if (id == R.id.btnSin) appendText("sin(");
            else if (id == R.id.btnCos) appendText("cos(");
            else if (id == R.id.btnTan) appendText("tan(");
            else if (id == R.id.btnLog) appendText("log(");
            else if (id == R.id.btnLn) appendText("ln(");
            else if (id == R.id.btnSqrt) appendText("√(");
            else if (id == R.id.btnPowY) appendText("^");
            else if (id == R.id.btnPow2) appendText("^2");
            else if (id == R.id.btnPi) appendText("π");
            else if (id == R.id.btnE) appendText("e");
            else if (id == R.id.btnFact) appendText("!");
            else appendText(buttonText);
        }
    }

    private void updateDisplay() {
        if (displayText.length() == 0) tvDisplay.setText("0");
        else tvDisplay.setText(displayText.toString());
    }

    private void calculateResult() {
        String expr = displayText.toString();
        if (expr.isEmpty() || expr.equals("0")) return;

        expr = fixExpression(expr);

        String jsExpr = expr
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("π", "Math.PI")
                .replace("√(", "sqrt(")
                .replace("^", "**");

        jsExpr = jsExpr.replaceAll("([0-9.]+)!", "fact($1)");

        String jsFunctions =
                "var e = Math.E;" +
                        "function sin(x){return Math.sin(x*Math.PI/180);}" +
                        "function cos(x){return Math.cos(x*Math.PI/180);}" +
                        "function tan(x){return Math.tan(x*Math.PI/180);}" +
                        "function asin(x){return Math.asin(x)*180/Math.PI;}" +
                        "function acos(x){return Math.acos(x)*180/Math.PI;}" +
                        "function atan(x){return Math.atan(x)*180/Math.PI;}" +
                        "function sinh(x){return Math.sinh(x);}" +
                        "function cosh(x){return Math.cosh(x);}" +
                        "function tanh(x){return Math.tanh(x);}" +
                        "function log(x){return Math.log10(x);}" +
                        "function ln(x){return Math.log(x);}" +
                        "function log2(x){return Math.log2(x);}" +
                        "function sqrt(x){return Math.sqrt(x);}" +
                        "function exp(x){return Math.exp(x);}" +
                        "function abs(x){return Math.abs(x);}" +
                        "function fact(n){if(n<0)return NaN;let r=1;for(let i=2;i<=n;i++)r*=i;return r;}" +
                        "function evalMath(){" +
                        "  try{" +
                        "    var result = eval('" + jsExpr + "');" +
                        "    if (!isFinite(result)) return 'Erreur';" +
                        "    return result;" +
                        "  } catch(err) {" +
                        "    return 'Erreur';" +
                        "  }" +
                        "}";

        webView.evaluateJavascript(jsFunctions + " evalMath();", value -> {
            String result = value.replace("\"", "");
            if (result.equals("Erreur") || result.equals("null") || result.equals("undefined") || result.equals("NaN")) {
                tvDisplay.setText("Erreur");
            } else {
                if (result.endsWith(".0")) result = result.substring(0, result.length() - 2);

                if (result.length() > 10 && result.contains(".")) {
                    try {
                        double d = Double.parseDouble(result);
                        result = String.format("%.6f", d);
                        if(result.contains(".")) {
                            result = result.replaceAll("0*$", "").replaceAll("\\.$", "");
                        }
                    } catch (Exception ignored) {}
                }

                tvDisplay.setText(result);
                displayText.setLength(0);
                displayText.append(result);
            }
        });
    }

    private String fixExpression(String expr) {
        while (expr.matches(".*[+\\-*/^.]$")) {
            expr = expr.substring(0, expr.length() - 1);
        }

        int openParens = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') openParens++;
            if (c == ')') openParens--;
        }
        while (openParens > 0) {
            expr += ")";
            openParens--;
        }

        expr = expr.replace("()", "(0)");

        return expr;
    }

    private void showAdvancedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_advanced, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        dialogView.findViewById(R.id.btnAbs).setOnClickListener(v -> { appendText("abs("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnAsin).setOnClickListener(v -> { appendText("asin("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnAcos).setOnClickListener(v -> { appendText("acos("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnAtan).setOnClickListener(v -> { appendText("atan("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnLog2).setOnClickListener(v -> { appendText("log2("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnSinh).setOnClickListener(v -> { appendText("sinh("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnCosh).setOnClickListener(v -> { appendText("cosh("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnTanh).setOnClickListener(v -> { appendText("tanh("); dialog.dismiss(); });
        dialogView.findViewById(R.id.btnExp).setOnClickListener(v -> { appendText("exp("); dialog.dismiss(); });

        dialogView.findViewById(R.id.btnCancelDialog).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}