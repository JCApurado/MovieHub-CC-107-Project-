package com.example.movie;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";
    private DatabaseHelper myDb;
    private EditText textViewName, textViewBirthday, textViewEmail, textViewPhone;
    private SwitchCompat switchAdultContent;
    private Button buttonLogout, buttonDeleteAccount, buttonSaveChanges;
    private String username;
    private boolean isProgrammaticChange = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        myDb = new DatabaseHelper(getContext());
        textViewName = view.findViewById(R.id.textViewName);
        textViewBirthday = view.findViewById(R.id.textViewBirthday);
        textViewEmail = view.findViewById(R.id.textViewEmail);
        textViewPhone = view.findViewById(R.id.textViewPhone);
        switchAdultContent = view.findViewById(R.id.switchAdultContent);
        buttonLogout = view.findViewById(R.id.buttonLogout);
        buttonDeleteAccount = view.findViewById(R.id.buttonDeleteAccount);
        buttonSaveChanges = view.findViewById(R.id.buttonSaveChanges);

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sharedPreferences.getString("username", null);
        Log.d(TAG, "Username: " + username);

        if (username != null) {
            loadUserData(username);
        } else {
            disableProfileFeatures();
        }

        switchAdultContent.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isProgrammaticChange) {
                return;
            }
            Log.d(TAG, "Switch toggled by user. isChecked: " + isChecked);
            if (username != null) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(DatabaseHelper.COL_ADULT_CONTENT, isChecked ? 1 : 0);
                myDb.updateUser(username, contentValues);
                Log.d(TAG, "Adult content setting instantly saved: " + isChecked);
            }
        });

        buttonLogout.setOnClickListener(v -> logout());
        buttonDeleteAccount.setOnClickListener(v -> deleteAccount(username));
        buttonSaveChanges.setOnClickListener(v -> saveChanges(username));

        return view;
    }

    private void loadUserData(String username) {
        try (Cursor cursor = myDb.getUserData(username)) {
            if (cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                String birthday = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_BIRTHDAY));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMAIL));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE));

                textViewName.setText(name);
                textViewBirthday.setText(birthday);
                textViewEmail.setText(email);
                textViewPhone.setText(phone);

                int age = calculateAge(birthday);
                Log.d(TAG, "Age: " + age);
                if (age < 18) {
                    setSwitchState(false, false);
                    Log.d(TAG, "User is under 18, adult content disabled.");
                } else {
                    int adultContentIndex = cursor.getColumnIndex(DatabaseHelper.COL_ADULT_CONTENT);
                    if (adultContentIndex != -1) {
                        boolean includeAdult = cursor.getInt(adultContentIndex) == 1;
                        setSwitchState(includeAdult, true);
                        Log.d(TAG, "Adult content switch set to: " + includeAdult);
                    }
                }
            }
        }
    }

    private void setSwitchState(boolean isChecked, boolean isEnabled) {
        isProgrammaticChange = true;
        switchAdultContent.setChecked(isChecked);
        switchAdultContent.setEnabled(isEnabled);
        isProgrammaticChange = false;
    }

    private int calculateAge(String birthday) {
        if (birthday == null || birthday.isEmpty()) {
            return 0;
        }
        try {
            Date birthDate = new SimpleDateFormat("MM/dd/yyyy", Locale.US).parse(birthday);
            Calendar birthDay = Calendar.getInstance();
            birthDay.setTime(birthDate);
            Calendar today = Calendar.getInstance();
            int age = today.get(Calendar.YEAR) - birthDay.get(Calendar.YEAR);
            if (today.get(Calendar.DAY_OF_YEAR) < birthDay.get(Calendar.DAY_OF_YEAR)) {
                age--;
            }
            return age;
        } catch (ParseException e) {
            Log.e(TAG, "Error parsing birthday: " + birthday, e);
            return 0;
        }
    }

    private void disableProfileFeatures() {
        Log.d(TAG, "Disabling profile features for guest user.");
        textViewName.setText("Guest");
        textViewBirthday.setText("");
        textViewEmail.setText("");
        textViewPhone.setText("");
        switchAdultContent.setEnabled(false);
        buttonDeleteAccount.setEnabled(false);
        buttonSaveChanges.setEnabled(false);
    }

    private void logout() {
        Log.d(TAG, "Logging out user.");
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(getActivity(), Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void deleteAccount(String username) {
        if (username != null) {
            Log.d(TAG, "Deleting account for user: " + username);
            myDb.deleteUser(username);
            logout();
        }
    }

    private void saveChanges(String username) {
        if (username != null) {
            ContentValues contentValues = new ContentValues();
            contentValues.put(DatabaseHelper.COL_NAME, textViewName.getText().toString());
            contentValues.put(DatabaseHelper.COL_BIRTHDAY, textViewBirthday.getText().toString());
            contentValues.put(DatabaseHelper.COL_EMAIL, textViewEmail.getText().toString());
            contentValues.put(DatabaseHelper.COL_PHONE, textViewPhone.getText().toString());
            contentValues.put(DatabaseHelper.COL_ADULT_CONTENT, switchAdultContent.isChecked() ? 1 : 0);
            Log.d(TAG, "Saving changes for user: " + username + ", Adult Content: " + switchAdultContent.isChecked());

            myDb.updateUser(username, contentValues);
            Toast.makeText(getContext(), "Changes saved", Toast.LENGTH_SHORT).show();
        }
    }
}
