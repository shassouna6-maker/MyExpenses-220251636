package com.example.myexpenses;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private ExpenseDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = ExpenseDatabase.getInstance(this);

        EditText etName = findViewById(R.id.etName);
        EditText etBudget = findViewById(R.id.etBudget);
        Button btnAdd = findViewById(R.id.btnAdd);
        RecyclerView rv = findViewById(R.id.rvCategories);

        CategoryAdapter adapter = new CategoryAdapter(new CategoryAdapter.Listener() {
            @Override
            public void onClick(CategoryTotal item) {
                // تمرير رقم التصنيف واسمه عبر Intent
                Intent i = new Intent(MainActivity.this, ExpensesActivity.class);
                i.putExtra(ExpensesActivity.EXTRA_CATEGORY_ID, item.id);
                i.putExtra(ExpensesActivity.EXTRA_CATEGORY_NAME, item.name);
                startActivity(i);
            }

            @Override
            public void onLongClick(CategoryTotal item) {
                confirmDelete(item);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // تحديث تلقائي للقائمة عند أي تغيير في القاعدة
        db.categoryDao().getCategoriesWithTotal().observe(this, adapter::submit);

        // إضافي (+1): مجموع كل المصاريف في شريط العنوان
        db.expenseDao().getTotalAll().observe(this, total ->
                setTitle("Total: " + Fmt.num(total == null ? 0 : total)));

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String budgetText = etBudget.getText().toString().trim();
            if (name.isEmpty() || budgetText.isEmpty()) {
                Toast.makeText(this, "أدخل الاسم والميزانية", Toast.LENGTH_SHORT).show();
                return;
            }
            double budget;
            try {
                budget = Double.parseDouble(budgetText);
            } catch (NumberFormatException ex) {
                Toast.makeText(this, "ميزانية غير صالحة", Toast.LENGTH_SHORT).show();
                return;
            }
            if (budget < 0) {
                Toast.makeText(this, "الميزانية لا تكون سالبة", Toast.LENGTH_SHORT).show();
                return;
            }
            final Category category = new Category(name, budget);
            ExpenseDatabase.ioExecutor.execute(() -> db.categoryDao().insert(category));
            etName.setText("");
            etBudget.setText("");
        });
    }

    private void confirmDelete(CategoryTotal item) {
        new AlertDialog.Builder(this)
                .setTitle("حذف التصنيف")
                .setMessage("سيتم حذف التصنيف \"" + item.name + "\" وكل مصاريفه أيضًا. متأكد؟")
                .setPositiveButton("حذف", (d, w) -> {
                    Category c = new Category(item.name, item.budget);
                    c.id = item.id;
                    ExpenseDatabase.ioExecutor.execute(() -> db.categoryDao().delete(c));
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
}
