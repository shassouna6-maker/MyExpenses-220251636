package com.example.myexpenses;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ExpensesActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "category_id";
    public static final String EXTRA_CATEGORY_NAME = "category_name";

    private ExpenseDatabase db;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        categoryId = getIntent().getIntExtra(EXTRA_CATEGORY_ID, -1);
        if (categoryId == -1) {
            finish();
            return;
        }
        // اسم التصنيف في شريط العنوان
        setTitle(getIntent().getStringExtra(EXTRA_CATEGORY_NAME));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = ExpenseDatabase.getInstance(this);

        EditText etTitle = findViewById(R.id.etTitle);
        EditText etAmount = findViewById(R.id.etAmount);
        Button btnAdd = findViewById(R.id.btnAddExpense);
        RecyclerView rv = findViewById(R.id.rvExpenses);

        ExpenseAdapter adapter = new ExpenseAdapter(this::confirmDelete);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // مصاريف هذا التصنيف فقط، من الأحدث إلى الأقدم، وتتحدث وحدها
        db.expenseDao().getByCategory(categoryId).observe(this, adapter::submit);

        btnAdd.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountText = etAmount.getText().toString().trim();
            if (title.isEmpty() || amountText.isEmpty()) {
                Toast.makeText(this, "أدخل الوصف والمبلغ", Toast.LENGTH_SHORT).show();
                return;
            }
            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException ex) {
                Toast.makeText(this, "مبلغ غير صالح", Toast.LENGTH_SHORT).show();
                return;
            }
            if (amount <= 0) {
                Toast.makeText(this, "المبلغ يجب أن يكون أكبر من صفر", Toast.LENGTH_SHORT).show();
                return;
            }
            final Expense expense = new Expense(categoryId, title, amount);
            ExpenseDatabase.ioExecutor.execute(() -> db.expenseDao().insert(expense));
            etTitle.setText("");
            etAmount.setText("");
        });
    }

    private void confirmDelete(Expense item) {
        new AlertDialog.Builder(this)
                .setTitle("حذف المصروف")
                .setMessage("حذف \"" + item.title + "\"؟")
                .setPositiveButton("حذف", (d, w) ->
                        ExpenseDatabase.ioExecutor.execute(() -> db.expenseDao().delete(item)))
                .setNegativeButton("إلغاء", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
