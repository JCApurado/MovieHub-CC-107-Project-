package com.example.movie;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {

    private DatabaseHelper myDb;
    private EditText editTextName, editTextBirthday, editTextEmail, editTextPhone;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        myDb = new DatabaseHelper(getContext());
        editTextName = view.findViewById(R.id.editTextName);
        editTextBirthday = view.findViewById(R.id.editTextBirthday);
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextPhone = view.findViewById(R.id.editTextPhone);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String username = sharedPreferences.getString("username", null);

        if (username != null) {
            try {
                Cursor cursor = myDb.getUserData(username);
                if (cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(DatabaseHelper.COL_4);
                    int birthdayIndex = cursor.getColumnIndex(DatabaseHelper.COL_5);
                    int emailIndex = cursor.getColumnIndex(DatabaseHelper.COL_6);
                    int phoneIndex = cursor.getColumnIndex(DatabaseHelper.COL_7);

                    if (nameIndex != -1) {
                        String name = cursor.getString(nameIndex);
                        editTextName.setText(name);
                    }

                    if (birthdayIndex != -1) {
                        String birthday = cursor.getString(birthdayIndex);
                        editTextBirthday.setText(birthday);
                    }

                    if (emailIndex != -1) {
                        String email = cursor.getString(emailIndex);
                        editTextEmail.setText(email);
                    }

                    if (phoneIndex != -1) {
                        String phone = cursor.getString(phoneIndex);
                        editTextPhone.setText(phone);
                    }
                }
                cursor.close();
            } catch (Exception e) {
                Toast.makeText(getContext(), "Error loading profile data.", Toast.LENGTH_SHORT).show();
            }
        } else {
            editTextName.setEnabled(false);
            editTextBirthday.setEnabled(false);
            editTextEmail.setEnabled(false);
            editTextPhone.setEnabled(false);
        }

        Button buttonLogout = view.findViewById(R.id.buttonLogout);
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.clear();
                editor.apply();

                Intent intent = new Intent(getActivity(), Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });

        return view;
    }
}
