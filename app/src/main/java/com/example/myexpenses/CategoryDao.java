package com.example.myexpenses;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CategoryDao {
    @Insert
    void insert(Category category);

    @Delete
    void delete(Category category);

    @Query("SELECT c.id AS id, c.name AS name, c.budget AS budget, "
            + "COALESCE(SUM(e.amount), 0) AS total "
            + "FROM categories c LEFT JOIN expenses e ON e.category_id = c.id "
            + "GROUP BY c.id, c.name, c.budget "
            + "ORDER BY c.id")
    LiveData<List<CategoryTotal>> getCategoriesWithTotal();
}
