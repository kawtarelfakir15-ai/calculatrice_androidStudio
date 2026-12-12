package ma.ensaf.myfirstapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.navigation.NavigationView;

public class MainActivity2 extends AppCompatActivity implements View.OnClickListener {

    private TextView tvDisplay;
    private String currentInput = "";
    private String previousInput = "";
    private String operator = "";
    private boolean isNewInput = true;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        tvDisplay = findViewById(R.id.tvDisplay);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.calc_standard) {
                Toast.makeText(MainActivity2.this, "You are in Standard", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.calc_science) {
                Intent intent = new Intent(MainActivity2.this, ScientificActivity.class);
                startActivity(intent);
            } else if (id == R.id.action_logout) {
                Intent intent = new Intent(MainActivity2.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        int[] numberButtons = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        for (int id : numberButtons) findViewById(id).setOnClickListener(this);

        findViewById(R.id.btnAdd).setOnClickListener(this);
        findViewById(R.id.btnSubtract).setOnClickListener(this);
        findViewById(R.id.btnMultiply).setOnClickListener(this);
        findViewById(R.id.btnDivide).setOnClickListener(this);
        findViewById(R.id.btnEquals).setOnClickListener(this);
        findViewById(R.id.btnClear).setOnClickListener(this);
        findViewById(R.id.btnDot).setOnClickListener(this);
        findViewById(R.id.btnPlusMinus).setOnClickListener(this);
        findViewById(R.id.btnBackspace).setOnClickListener(this);
        findViewById(R.id.btnPercent).setOnClickListener(this);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (toggle.onOptionsItemSelected(item)) return true;
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View v) {
        String buttonText = ((Button) v).getText().toString();
        int id = v.getId();

        if (id == R.id.btnClear) {
            currentInput = ""; previousInput = ""; operator = ""; tvDisplay.setText("0"); isNewInput = true;
        } else if (id == R.id.btnBackspace) {
            if (currentInput.length() > 1) currentInput = currentInput.substring(0, currentInput.length() - 1);
            else { currentInput = "0"; isNewInput = true; }
            tvDisplay.setText(currentInput);
        } else if (id == R.id.btnDot) {
            if (!currentInput.contains(".")) {
                if (currentInput.isEmpty() || isNewInput) { currentInput = "0."; isNewInput = false; }
                else currentInput += ".";
                tvDisplay.setText(currentInput);
            }
        } else if (id == R.id.btnPlusMinus) {
            if (!currentInput.isEmpty() && !currentInput.equals("0")) {
                if (currentInput.startsWith("-")) currentInput = currentInput.substring(1);
                else currentInput = "-" + currentInput;
                tvDisplay.setText(currentInput);
            }
        } else if (id == R.id.btnPercent) {
            if (!currentInput.isEmpty()) {
                double val = Double.parseDouble(currentInput) / 100;
                currentInput = String.valueOf(val);
                tvDisplay.setText(currentInput);
                isNewInput = true;
            }
        } else if (id == R.id.btnAdd || id == R.id.btnSubtract || id == R.id.btnMultiply || id == R.id.btnDivide) {
            if (!currentInput.isEmpty()) {
                if (!previousInput.isEmpty() && !operator.isEmpty()) calculate();
                operator = buttonText; previousInput = currentInput; isNewInput = true;
            }
        } else if (id == R.id.btnEquals) {
            if (!currentInput.isEmpty() && !previousInput.isEmpty() && !operator.isEmpty()) {
                calculate(); operator = ""; previousInput = ""; isNewInput = true;
            }
        } else {
            if (isNewInput) { currentInput = buttonText; isNewInput = false; }
            else { currentInput += buttonText; }
            tvDisplay.setText(currentInput);
        }
    }

    private void calculate() {
        double num1 = Double.parseDouble(previousInput);
        double num2 = Double.parseDouble(currentInput);
        double result = 0;

        switch (operator) {
            case "+": result = num1 + num2; break;
            case "−": result = num1 - num2; break;
            case "×": result = num1 * num2; break;
            case "÷":
                if (num2 != 0) result = num1 / num2;
                else { tvDisplay.setText("Erreur"); currentInput = ""; previousInput = ""; operator = ""; isNewInput = true; return; }
                break;
        }

        if (result == (long) result) currentInput = String.format("%d", (long) result);
        else currentInput = String.valueOf(result);
        tvDisplay.setText(currentInput);
    }
}