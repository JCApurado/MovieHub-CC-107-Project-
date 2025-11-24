
package com.example.movie;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class CreateAcc extends AppCompatActivity implements DatePickerDialog.OnDateSetListener {

    DatabaseHelper myDb;
    EditText editTextUsername, editTextPassword, editTextName, editTextEmail, editTextPhone;
    TextView textViewBirthday;
    Button buttonCreate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_acc);

        myDb = new DatabaseHelper(this);
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextName = findViewById(R.id.editTextName);
        textViewBirthday = findViewById(R.id.textViewBirthday);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPhone = findViewById(R.id.editTextPhone);
        buttonCreate = findViewById(R.id.buttonCreate);

        buttonCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = editTextUsername.getText().toString();
                String password = editTextPassword.getText().toString();
                String name = editTextName.getText().toString();
                String birthday = textViewBirthday.getText().toString();
                String email = editTextEmail.getText().toString();
                String phone = editTextPhone.getText().toString();

                if (username.isEmpty() || password.isEmpty() || name.isEmpty() || birthday.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(CreateAcc.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                } else {
                    if (isUserExists(username)) {
                        Toast.makeText(CreateAcc.this, "Username already exists", Toast.LENGTH_SHORT).show();
                    } else {
                        addUser(username, password, name, birthday, email, phone);
                        Toast.makeText(CreateAcc.this, "Account Created Successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(CreateAcc.this, Login.class);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        });
    }

    public void showDatePickerDialog(View v) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                this,
                Calendar.getInstance().get(Calendar.YEAR),
                Calendar.getInstance().get(Calendar.MONTH),
                Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
        String date = (month + 1) + "/" + dayOfMonth + "/" + year;
        textViewBirthday.setText(date);
    }

    private boolean isUserExists(String username) {
        SQLiteDatabase db = myDb.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS + " WHERE USERNAME = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    private void addUser(String username, String password, String name, String birthday, String email, String phone) {
        SQLiteDatabase db = myDb.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseHelper.COL_USER, username);
        contentValues.put(DatabaseHelper.COL_PASSWORD, password);
        contentValues.put(DatabaseHelper.COL_NAME, name);
        contentValues.put(DatabaseHelper.COL_BIRTHDAY, birthday);
        contentValues.put(DatabaseHelper.COL_EMAIL, email);
        contentValues.put(DatabaseHelper.COL_PHONE, phone);
        db.insert(DatabaseHelper.TABLE_USERS, null, contentValues);
    }
}
